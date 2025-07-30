package com.openlibing.platformrelease.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.cloud.apigateway.sdk.utils.Client;
import com.cloud.apigateway.sdk.utils.Request;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.huaweicloud.sdk.codeartspipeline.v2.CodeArtsPipelineClient;
import com.huaweicloud.sdk.codeartspipeline.v2.model.*;
import com.huaweicloud.sdk.codeartspipeline.v2.region.CodeArtsPipelineRegion;
import com.huaweicloud.sdk.core.auth.BasicCredentials;
import com.huaweicloud.sdk.core.auth.ICredential;
import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.common.security.security.SecurityUtil;
import com.openlibing.platformrelease.business.dto.decison.ReleaseDecisionDTO;
import com.openlibing.platformrelease.business.dto.pipeline.ListRunVariablesRespDTO;
import com.openlibing.platformrelease.business.dto.pipeline.RunVariablesDTO;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewEntity;
import com.openlibing.platformrelease.business.entity.decision.HwProjectInfoEntity;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewDao;
import com.openlibing.platformrelease.business.mapper.decision.HwProjectInfoDao;
import com.openlibing.platformrelease.business.service.ReleaseDecisionService;
import com.openlibing.platformrelease.common.constants.pipeline.PipelineConstant;
import com.openlibing.platformrelease.common.constants.pipeline.SSLCipherSuiteUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.impl.client.CloseableHttpClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import jakarta.ws.rs.HttpMethod;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * @Title: ReleaseDecisionServiceImpl
 * @Package: com.openlibing.releaseplatform.business.service.impl
 * @Description:
 * @Author: lidebin
 * @Date: 2025/3/26 15:57
 * @Version: 1.0
 */

@Slf4j
@Service
public class ReleaseDecisionServiceImpl implements ReleaseDecisionService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ReleaseDecisionServiceImpl.class);

    @Resource
    private ReleaseReviewDao releaseReviewDao;

    @Resource
    private HwProjectInfoDao hwProjectInfoDao;

    @Value("${hwcloud.url_prefix}")
    private String HW_CLOUD_URL_PREFIX;

    @Value("${openubmc.release.repo.url}")
    private String OPENUBMC_RELEASE_REPO_URL;

    @Value("${security.part1}")
    private String part1;

    private static final String HW_CLOUD_URL_SUFFIX = ".myhuaweicloud.com/v5/";

    @Override
    public DataResult<Void> releaseDecision(String userId, String projectId, ReleaseDecisionDTO dto) {
        // 1.查询发布评审单
        ReleaseReviewEntity reviewEntity = releaseReviewDao.selectOne(
                new LambdaQueryWrapper<ReleaseReviewEntity>()
                        .eq(ReleaseReviewEntity::getId, dto.getReviewId())
                        .eq(ReleaseReviewEntity::getProjectId, projectId)
        );
        if (reviewEntity == null) {
            return DataResult.failureMessage("发布评审单不存在");
        }
        // 2.校验操作人是否是发布决策人
        List<String> userRoleList = releaseReviewDao.queryUserRole(userId, reviewEntity.getRepoId(), projectId);
        Set<String> roleList = Arrays.stream(reviewEntity.getDecisionUserId().split(","))
                .collect(Collectors.toSet());
        if (userRoleList.stream().noneMatch(roleList::contains)) {
            return DataResult.failureMessage("您不是该发布评审单的发布决策角色，无权限操作");
        }
        if (Integer.valueOf(1).equals(reviewEntity.getDecisionStatus())
                || !Integer.valueOf(0).equals(reviewEntity.getReviewStatus())) {
            return DataResult.failureMessage("该发布评审单已发布决策，请勿重复操作");
        }
        // 3.触发发布流水线
        CompletableFuture.runAsync(() -> this.runReleasePipeline(projectId, reviewEntity));

        // 4.更新评审单发布决策内容和决策状态
        this.updateReleaseDecisionInfo(dto);
        return DataResult.success();
    }

    /**
     * 更新评审单发布决策内容和决策状态
     *
     * @param dto
     * @return void
     */
    public void updateReleaseDecisionInfo(ReleaseDecisionDTO dto) {
        LambdaUpdateWrapper<ReleaseReviewEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ReleaseReviewEntity::getId, dto.getReviewId())
                .set(ReleaseReviewEntity::getDecisionContent, dto.getDecisionContent())
                .set(ReleaseReviewEntity::getDecisionStatus, 1);
        releaseReviewDao.update(null, wrapper);
    }


    /**
     * 运行流水线
     *
     * @param projectId    项目id
     * @param reviewEntity 发布评审单
     * @return DataResult
     */
    public DataResult<Void> runReleasePipeline(String projectId, ReleaseReviewEntity reviewEntity) {

        // 1.查询项目信息
        LambdaQueryWrapper<HwProjectInfoEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HwProjectInfoEntity::getProjectId, projectId);
        HwProjectInfoEntity hwProjectInfoEntity = hwProjectInfoDao.selectOne(wrapper);
        if (hwProjectInfoEntity == null) {
            LOGGER.error("No such HW Cloud project information found");
            return DataResult.success();
        }

        // 2.构造华为云auth
        CodeArtsPipelineClient client = this.auth(hwProjectInfoEntity);
        if (client == null) {
            LOGGER.error("HW Cloud auth failed.");
            return DataResult.success();
        }
        // 3.构建启动流水线的请求
        RunPipelineRequest request = new RunPipelineRequest();
        com.huaweicloud.sdk.codeartspipeline.v2.model.RunPipelineDTO body = new com.huaweicloud.sdk.codeartspipeline.v2.model.RunPipelineDTO();
        List<RunPipelineDTOVariables> listbodyVariables = new ArrayList<>();

        //3.1查询cicd流水线参数
        ListRunVariablesRespDTO cicdPipelineRunVars = this.getCicdPipelineRunVars(hwProjectInfoEntity, reviewEntity.getCicdPipelineId(), reviewEntity.getCicdPipelineRunId());
        if (cicdPipelineRunVars == null) {
            LOGGER.error("Failed to retrieve pipeline parameters");
            return DataResult.failureMessage("构建流水线参数获取异常");
        }
        List<RunVariablesDTO> define = cicdPipelineRunVars.getDefine();
        //3.2添加流水线自定义参数
        if (CollectionUtils.isEmpty(define)) {
            LOGGER.error("No such pipeline parameters found");
            return DataResult.failureMessage("构建流水线自定义参数获取异常");
        }
        define.forEach(defineVar -> {
            listbodyVariables.add(
                    new RunPipelineDTOVariables().withName(defineVar.getName()).withValue(defineVar.getValue())
            );
        });
        listbodyVariables.add(new RunPipelineDTOVariables().withName("pipeline").withValue(String.valueOf(reviewEntity.getRunNumber())));

        // 3.3添加流水线build_params参数
        List<RunVariablesDTO> system = cicdPipelineRunVars.getSystem();
        if (CollectionUtils.isEmpty(system)) {
            LOGGER.error("Failed to retrieve system pipeline parameters");
            return DataResult.failureMessage("构建流水线系统参数获取异常");
        }

        RunPipelineDTOParamsBuildParams buildParamsParams = new RunPipelineDTOParamsBuildParams();
        buildParamsParams.withBuildType("branch")
                .withTargetBranch("main")
                .withEventType("Manual");

        // 3.4添加流水线sources参数
        RunPipelineDTOParams paramsSources = new RunPipelineDTOParams();
        // 3.5选择代码仓
        String repoUrl = system.stream().filter(systemVar -> "infrastructure_REPO_URL".equals(systemVar.getName())).collect(Collectors.toList()).get(0).getValue();
        paramsSources.withGitType("git").
                withGitUrl(repoUrl)
                .withBuildParams(buildParamsParams).
                withEndpointId(hwProjectInfoEntity.getEndpointId());
        List<RunPipelineDTOSources> listbodySources = new ArrayList<>();
        listbodySources.add(
                new RunPipelineDTOSources().withType("code").withParams(paramsSources)
        );
        body.withVariables(listbodyVariables);
        body.withSources(listbodySources);
        request.withBody(body);
        // 4.选择流水线
        request.setProjectId(hwProjectInfoEntity.getHwProjectId());
        request.setPipelineId(reviewEntity.getPipelineId());
        // 5.调用接口
        try {
            RunPipelineResponse response = client.runPipeline(request);
            if (response.getHttpStatusCode() == 200 && StringUtils.isBlank(response.getPipelineRunId())) {
                LOGGER.error("Exceeded the maximum concurrency limit for a single pipeline.");
                this.updateReleaseReviewPipelineInfo(null, reviewEntity.getId(), 2);
                return DataResult.failureMessage("超过单条流水线最大并发数");
            }
            this.updateReleaseReviewPipelineInfo(response.getPipelineRunId(), reviewEntity.getId(), 1);
        } catch (Exception e) {
            LOGGER.error("Pipeline start failed.");
            this.updateReleaseReviewPipelineInfo(null, reviewEntity.getId(), 2);
            return DataResult.failureMessage("Pipeline start failed.");
        }
        return DataResult.success();
    }

    /**
     * 创建并初始化CodeArtsPipelineClient客户端
     *
     * @param hwProjectInfoEntity HwProjectInfoEntity
     * @return CodeArtsPipelineClient初始化后的客户端，如果输入为null或无效，则返回null
     */
    public CodeArtsPipelineClient auth(HwProjectInfoEntity hwProjectInfoEntity) {
        // 构建认证信息
        try {
            ICredential auth = new BasicCredentials().withAk(SecurityUtil.decrypt(hwProjectInfoEntity.getAk(), part1))
                    .withSk(SecurityUtil.decrypt(hwProjectInfoEntity.getSk(), part1));
            return CodeArtsPipelineClient.newBuilder().withCredential(auth)
                    .withRegion(CodeArtsPipelineRegion.valueOf(hwProjectInfoEntity.getRegion()))
                    .build();
        } catch (Exception e) {
            LOGGER.error("auth error");
            return null;
        }
    }

    /**
     * 获取cicd流水线运行变量
     *
     * @param hwProjectInfoEntity HwProjectInfoEntity
     * @param pipelineId          流水线id
     * @param pipelineRunId       流水线运行id
     * @return DataResult
     */
    private ListRunVariablesRespDTO getCicdPipelineRunVars(HwProjectInfoEntity hwProjectInfoEntity, String pipelineId, String pipelineRunId) {

        ListRunVariablesRespDTO respDTO = new ListRunVariablesRespDTO();
        String key = SecurityUtil.decrypt(hwProjectInfoEntity.getAk(), part1);
        String secret = SecurityUtil.decrypt(hwProjectInfoEntity.getSk(), part1);
        try {
            for (int i = 0; i < 3; i++) {
                Request httpClientRequest = new Request();
                httpClientRequest.setKey(key);
                httpClientRequest.setSecret(secret);
                httpClientRequest.setMethod(HttpMethod.GET);
                // Set a request URL in the format of https://{Endpoint}/{URI}.
                httpClientRequest.setUrl(HW_CLOUD_URL_PREFIX + hwProjectInfoEntity.getRegion() + HW_CLOUD_URL_SUFFIX
                        + hwProjectInfoEntity.getHwProjectId() + "/api/pipelines/" + pipelineId + "/pipeline-runs/"
                        + pipelineRunId + "/run-variables?mode=" + i);
                httpClientRequest.addHeader("Content-Type", "application/json;charset=UTF-8");
                CloseableHttpClient client = createHttpClient();
                HttpRequestBase signedRequest = Client.sign(httpClientRequest);
                HttpResponse response = client.execute(signedRequest);
                HttpEntity resEntity = response.getEntity();
                InputStream inputStream = resEntity.getContent();
                ObjectMapper mapper = new ObjectMapper();
                List<RunVariablesDTO> data = mapper.readValue(inputStream,
                        mapper.getTypeFactory().constructCollectionType(List.class, RunVariablesDTO.class));
                if (i == 0) {
                    respDTO.setDefine(data);
                } else if (i == 1) {
                    respDTO.setSystem(data);
                } else {
                    respDTO.setCommon(data);
                }
            }
            return respDTO;
        } catch (Exception e) {
            LOGGER.error("Error executing HTTP request: ", e);
            return respDTO;
        }
    }


    /**
     * 更新流水线运行id
     *
     * @param pipelineRunId 流水线运行id
     * @param reviewId      发布评审单id
     */
    private void updateReleaseReviewPipelineInfo(String pipelineRunId, Integer reviewId, Integer reviewStatus) {
        LambdaUpdateWrapper<ReleaseReviewEntity> updateWrapper = new LambdaUpdateWrapper<>();
        if (StringUtils.isBlank(pipelineRunId)) {
            updateWrapper.eq(ReleaseReviewEntity::getId, reviewId)
                    .set(ReleaseReviewEntity::getReviewStatus, reviewStatus);
        } else {
            updateWrapper.eq(ReleaseReviewEntity::getId, reviewId)
                    .set(ReleaseReviewEntity::getPipelineRunId, pipelineRunId)
                    .set(ReleaseReviewEntity::getReviewStatus, reviewStatus);
        }
        releaseReviewDao.update(null, updateWrapper);
    }

    /**
     * 创建一个HTTP客户端，并设置SSL验证
     *
     * @return CloseableHttpClient
     * @throws Exception
     */
    private CloseableHttpClient createHttpClient() throws Exception {
        if (PipelineConstant.DO_VERIFY) {
            return (CloseableHttpClient) SSLCipherSuiteUtil.createHttpClientWithVerify(PipelineConstant.INTERNATIONAL_PROTOCOL);
        } else {
            return (CloseableHttpClient) SSLCipherSuiteUtil.createHttpClient(PipelineConstant.INTERNATIONAL_PROTOCOL);
        }
    }

    @Override
    public DataResult<Void> reRunRelsesePipeline(String userId, String projectId, String reviewId) {
        // 1.查询发布评审单
        ReleaseReviewEntity reviewEntity = releaseReviewDao.selectOne(
                new LambdaQueryWrapper<ReleaseReviewEntity>()
                        .eq(ReleaseReviewEntity::getId, reviewId)
                        .eq(ReleaseReviewEntity::getProjectId, projectId)
        );
        if (reviewEntity == null) {
            return DataResult.failureMessage("发布评审单不存在");
        }
        // 2.校验操作人是否是发布决策人
        if (!userId.equals(reviewEntity.getDecisionUserId())) {
            return DataResult.failureMessage("您不是该发布评审单的发布决策人，无权限操作");
        }
        if (reviewEntity.getReviewStatus() != 2) {
            switch (reviewEntity.getReviewStatus()) {
                case 0:
                    return DataResult.failureMessage("请先执行发布决策");
                case 1:
                    return DataResult.failureMessage("发布流水线正在执行，请勿重复触发");
                case 3:
                    return DataResult.failureMessage("发布流水线执行完成，请勿重复触发");
                default:
                    break;
            }
        }
        if (StringUtils.isBlank(reviewEntity.getPipelineRunId())) {
            // 重新触发流水线
            CompletableFuture.runAsync(
                    () -> this.runReleasePipeline(projectId, reviewEntity)
            );
        } else {
            // 重新运行流水线运行实例
            CompletableFuture.runAsync(
                    () -> this.retryPipeline(projectId, reviewEntity)
            );
        }
        return DataResult.success();

    }

    /**
     * 重新运行流水线运行实例-不生成新的runId
     *
     * @param projectId    项目id
     * @param reviewEntity 发布评审单
     * @return DataResult
     */
    public DataResult<Boolean> retryPipeline(String projectId, ReleaseReviewEntity reviewEntity) {
        // 查询项目信息
        LambdaQueryWrapper<HwProjectInfoEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HwProjectInfoEntity::getProjectId, projectId);
        HwProjectInfoEntity hwProjectInfoEntity = hwProjectInfoDao.selectOne(wrapper);
        if (hwProjectInfoEntity == null) {
            return DataResult.success();
        }
        CodeArtsPipelineClient client = auth(hwProjectInfoEntity);
        if (client == null) {
            return DataResult.success();
        }
        RetryPipelineRunRequest request = new RetryPipelineRunRequest();
        // 选择流水线
        request.setProjectId(hwProjectInfoEntity.getHwProjectId());
        request.setPipelineId(reviewEntity.getPipelineId());
        request.setPipelineRunId(reviewEntity.getPipelineRunId());
        try {
            RetryPipelineRunResponse response = client.retryPipelineRun(request);
            // 更新发布状态
            this.updateReleaseReviewPipelineInfo(null, reviewEntity.getId(), 1);
            return DataResult.successData(response.getSuccess());
        } catch (Exception e) {
            return DataResult.failureMessage("流水线运行实例不存在");
        }
    }

    /**
     * 重新触发流水线
     *
     * @param projectId  项目id
     * @param reviewEntity 发布评审单
     */
    public void getPipelineRunDetail(String projectId, ReleaseReviewEntity reviewEntity) {
        try {
            if (reviewEntity == null) {
                LOGGER.error("getPipelineRunDetail:Review order not found.");
                return;
            }
            //1.判断发布状态是否是在发布中
            if (reviewEntity.getReviewStatus() != 1) {
                return;
            }
            // 2.查询项目信息
            LambdaQueryWrapper<HwProjectInfoEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(HwProjectInfoEntity::getProjectId, projectId);
            HwProjectInfoEntity hwProjectInfoEntity = hwProjectInfoDao.selectOne(wrapper);
            if (hwProjectInfoEntity == null) {
                LOGGER.error("No such HW Cloud project information found.");
                return;
            }

            // 3.构建认证信息
            CodeArtsPipelineClient client = auth(hwProjectInfoEntity);
            if (client == null) {
                LOGGER.error("HW Cloud authentication failed.");
                return;
            }
            ShowPipelineRunDetailRequest request = new ShowPipelineRunDetailRequest();
            // 4.选择流水线
            request.withProjectId(hwProjectInfoEntity.getHwProjectId());
            request.withPipelineId(reviewEntity.getPipelineId());
            // 选择流水线运行实例ID
            request.withPipelineRunId(reviewEntity.getPipelineRunId());
            ShowPipelineRunDetailResponse response = client.showPipelineRunDetail(request);
            if (response.getHttpStatusCode() != 200 || StringUtils.isBlank(response.getStatus())) {
                LOGGER.error("get pipeline-run detail failed");
                return;
            }
            String status = response.getStatus();
            switch (status) {
                case "COMPLETED":
                    this.updateReleaseReviewDecisionResult(reviewEntity.getId(), 3, OPENUBMC_RELEASE_REPO_URL);
                    break;
                case "RUNNING":
                case "SUSPENDED":
                    break;
                case "FAILED":
                case "CANCELED":
                case "PAUSED":
                case "IGNORED":
                    this.updateReleaseReviewDecisionResult(reviewEntity.getId(), 2, null);
                    break;
                default:
                    LOGGER.error("Unknow pipeline-run status");
                    break;
            }
        } catch (Exception e) {
            LOGGER.error("HW Cloud api error");
            this.updateReleaseReviewDecisionResult(reviewEntity.getId(), 2, null);
        }
    }

    /**
     * 更新发布评审单流水线运行实例信息
     *
     * @param reviewId       发布评审单ID
     * @param reviewStatus   发布评审单状态
     * @param releaseRepoUrl 发布仓库地址
     */
    private void updateReleaseReviewDecisionResult(Integer reviewId, Integer reviewStatus, String releaseRepoUrl) {
        LambdaUpdateWrapper<ReleaseReviewEntity> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(ReleaseReviewEntity::getId, reviewId)
                .set(ReleaseReviewEntity::getReviewStatus, reviewStatus)
                .set(ReleaseReviewEntity::getReleaseUrl, releaseRepoUrl);

        releaseReviewDao.update(null, updateWrapper);
    }
}
