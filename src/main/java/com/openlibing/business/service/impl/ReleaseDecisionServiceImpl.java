package com.openlibing.business.service.impl;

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
import com.openlibing.business.dto.decison.ReleaseDecisionDTO;
import com.openlibing.business.dto.pipeline.ListRunVariablesRespDTO;
import com.openlibing.business.dto.pipeline.RunVariablesDTO;
import com.openlibing.business.entity.base.ReleaseReviewEntity;
import com.openlibing.business.entity.decision.HwProjectInfoEntity;
import com.openlibing.business.mapper.base.ReleaseReviewDao;
import com.openlibing.business.mapper.decision.HwProjectInfoDao;
import com.openlibing.business.service.ReleaseDecisionService;
import com.openlibing.common.constants.pipeline.PipelineConstant;
import com.openlibing.common.constants.pipeline.SSLCipherSuiteUtil;
import com.openlibing.common.domain.DataResult;
import com.openlibing.common.security.security.SecurityUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.impl.client.CloseableHttpClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.ws.rs.HttpMethod;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * @Title: ReleaseDecisionServiceImpl
 * @Package: com.openlibing.business.service.impl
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

    private static final String HW_CLOUD_URL_SUFFIX = ".myhuaweicloud.com/v5/";
    @Override
    public DataResult releaseDecision(String userId, String projectId, ReleaseDecisionDTO dto) {
        // 1.查询发布评审单
        ReleaseReviewEntity reviewEntity = releaseReviewDao.selectById(dto.getReviewId());
        if (reviewEntity == null) {
            return DataResult.failure("发布评审单不存在");
        }
        // 2.校验操作人是否是发布决策人
        if (!userId.equals(reviewEntity.getDecisionUserId())) {
            return DataResult.failure("您不是该发布评审单的发布决策人，无权限操作");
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
    private void updateReleaseDecisionInfo(ReleaseDecisionDTO dto) {
        LambdaUpdateWrapper<ReleaseReviewEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ReleaseReviewEntity::getId, dto.getReviewId())
                .set(ReleaseReviewEntity::getDecisionContent, dto.getDecisionContent())
                .set(ReleaseReviewEntity::getDecisionStatus, 1);
    }


    /**
     * 运行流水线
     *
     * @param projectId 项目id
     * @param reviewEntity 发布评审单
     * @return DataResult
     */
    private DataResult runReleasePipeline(String projectId, ReleaseReviewEntity reviewEntity) {

        // 1.查询项目信息
        LambdaQueryWrapper<HwProjectInfoEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HwProjectInfoEntity::getProjectId, projectId);
        HwProjectInfoEntity hwProjectInfoEntity = hwProjectInfoDao.selectOne(wrapper);
        if (hwProjectInfoEntity == null) {
            return DataResult.success();
        }

        // 2.构造华为云auth
        CodeArtsPipelineClient client = this.auth(hwProjectInfoEntity);
        if (client == null) {
            return DataResult.success();
        }
        // 3.构建启动流水线的请求
        RunPipelineRequest request = new RunPipelineRequest();
        com.huaweicloud.sdk.codeartspipeline.v2.model.RunPipelineDTO body = new com.huaweicloud.sdk.codeartspipeline.v2.model.RunPipelineDTO();
        List<RunPipelineDTOVariables> listbodyVariables = new ArrayList<>();

        //3.1查询cicd流水线参数
        ListRunVariablesRespDTO cicdPipelineRunVars = this.getCicdPipelineRunVars(hwProjectInfoEntity, "reviewEntity.getCicdPipelineId()", "reviewEntity.getCicdPipelineRunId()");
        if (cicdPipelineRunVars == null) {
            return DataResult.failure("构建流水线参数获取异常");
        }
        List<RunVariablesDTO> define = cicdPipelineRunVars.getDefine();
        //3.2添加流水线自定义参数
        if (define.isEmpty()) {
            return DataResult.failure("构建流水线自定义参数获取异常");
        }
        define.forEach(defineVar -> {
            listbodyVariables.add(
                    new RunPipelineDTOVariables().withName(defineVar.getName()).withValue(defineVar.getValue())
            );
        });
        listbodyVariables.add(new RunPipelineDTOVariables().withName("pipeline").withValue(String.valueOf(reviewEntity.getRunNumber())));

        // 3.3添加流水线build_params参数
        List<RunVariablesDTO> system = cicdPipelineRunVars.getSystem();
        if (system.isEmpty()) {
            return DataResult.failure("构建流水线系统参数获取异常");
        }

        RunPipelineDTOParamsBuildParams buildParamsParams = new RunPipelineDTOParamsBuildParams();
        buildParamsParams.withBuildType("branch")
                .withTargetBranch("main")
                .withEventType("Manual");

        // 3.4添加流水线sources参数
        RunPipelineDTOParams paramsSources = new RunPipelineDTOParams();
        // 3.5选择代码仓
        String repoUrl = String.valueOf(system.stream().filter(systemVar -> "infrastructure_REPO_URL".equals(systemVar.getName())).findFirst().map(RunVariablesDTO::getValue));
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
        request.setPipelineId("reviewEntity.getPipelineId");
        // 5.调用接口
        try {
            RunPipelineResponse response = client.runPipeline(request);
            if (response.getHttpStatusCode() == 200 && response.getPipelineRunId() == null) {
                LOGGER.error("超过单条流水线最大并发数");

                return DataResult.failure("超过单条流水线最大并发数");
            }
            this.updateReleaseReviewPipelineRunId(response.getPipelineRunId(), reviewEntity.getId());
        } catch (Exception e) {
            LOGGER.error("流水线启动失败");
            return DataResult.failure("流水线启动失败");
        }
        return DataResult.success();
    }

    /**
     * 创建并初始化CodeArtsPipelineClient客户端
     *
     * @param hwProjectInfoEntity HwProjectInfoEntity
     * @return CodeArtsPipelineClient初始化后的客户端，如果输入为null或无效，则返回null
     */
    private CodeArtsPipelineClient auth(HwProjectInfoEntity hwProjectInfoEntity) {
        // 构建认证信息
        try {
            ICredential auth = new BasicCredentials().withAk(SecurityUtil.decrypt(hwProjectInfoEntity.getAk()))
                    .withSk(SecurityUtil.decrypt(hwProjectInfoEntity.getSk()));
            return CodeArtsPipelineClient.newBuilder().withCredential(auth)
                    .withRegion(CodeArtsPipelineRegion.valueOf(hwProjectInfoEntity.getRegion()))
                    .build();
        } catch (Exception e) {
            LOGGER.error("auth error");
            return null;
        }
    }

    /**
     * 获取流水线运行变量
     *
     * @param hwProjectInfoEntity HwProjectInfoEntity
     * @param pipelineId 流水线id
     * @param pipelineRunId 流水线运行id
     * @return DataResult
     */
    private ListRunVariablesRespDTO getCicdPipelineRunVars(HwProjectInfoEntity hwProjectInfoEntity, String pipelineId, String pipelineRunId) {

        ListRunVariablesRespDTO respDTO = new ListRunVariablesRespDTO();
        try {
            for (int i = 0; i < 3; i++) {
                Request httpClientRequest = new Request();
                httpClientRequest.setKey(SecurityUtil.decrypt(hwProjectInfoEntity.getAk()));
                httpClientRequest.setSecret(SecurityUtil.decrypt(hwProjectInfoEntity.getSk()));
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
     * @param reviewId 发布评审单id
     */
    private void updateReleaseReviewPipelineRunId(String pipelineRunId, Integer reviewId) {
        LambdaUpdateWrapper<ReleaseReviewEntity> updateWrapper = new LambdaUpdateWrapper<>();
//        updateWrapper.eq(ReleaseReviewEntity::getPipelineRunId, pipelineRunId)
//                .set(PipelineRunRelationEntity::getUserId, userId);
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
    public DataResult reRunRelsesePipeline(String userId, String projectId, String reviewId) {
        // 1.查询发布评审单
        ReleaseReviewEntity reviewEntity = releaseReviewDao.selectById(reviewId);
        if (reviewEntity == null) {
            return DataResult.failure("发布评审单不存在");
        }
        // 2.校验操作人是否是发布决策人
        if (!userId.equals(reviewEntity.getDecisionUserId())) {
            return DataResult.failure("您不是该发布评审单的发布决策人，无权限操作");
        }
        return null;
    }
}
