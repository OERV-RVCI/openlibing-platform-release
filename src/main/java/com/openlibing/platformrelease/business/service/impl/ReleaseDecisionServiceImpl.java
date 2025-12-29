package com.openlibing.platformrelease.business.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.cloud.apigateway.sdk.utils.Client;
import com.cloud.apigateway.sdk.utils.Request;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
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
import com.openlibing.platformrelease.business.entity.base.ReleaseResultEntity;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewEntity;
import com.openlibing.platformrelease.business.entity.config.ReleaseCentralRepoInfoEntity;
import com.openlibing.platformrelease.business.entity.decision.HwProjectInfoEntity;
import com.openlibing.platformrelease.business.entity.decision.ProjectCommonAccountInfoEntity;
import com.openlibing.platformrelease.business.enums.ReleaseMethod;
import com.openlibing.platformrelease.business.enums.ReleaseStatus;
import com.openlibing.platformrelease.business.enums.SoftwareDownloadTypeEnum;
import com.openlibing.platformrelease.business.enums.YesOrNoEnum;
import com.openlibing.platformrelease.business.mapper.base.ReleaseResultDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewVirusScanDao;
import com.openlibing.platformrelease.business.mapper.config.ReleaseCentralRepoInfoDao;
import com.openlibing.platformrelease.business.mapper.decision.HwProjectInfoDao;
import com.openlibing.platformrelease.business.service.PyPiUploadService;
import com.openlibing.platformrelease.business.service.ReleaseDecisionService;
import com.openlibing.platformrelease.business.service.SoftwareDownloadService;
import com.openlibing.platformrelease.common.constants.GlobalConstant;
import com.openlibing.platformrelease.common.constants.NumberConstant;
import com.openlibing.platformrelease.common.constants.pipeline.PipelineConstant;
import com.openlibing.platformrelease.common.constants.pipeline.SSLCipherSuiteUtil;
import com.openlibing.platformrelease.common.exception.BusinessException;
import com.openlibing.platformrelease.common.factory.SoftwareDownloadFactory;
import com.openlibing.platformrelease.common.job.AutoReviewJobs;
import com.openlibing.platformrelease.common.utils.FileUtil;
import com.openlibing.platformrelease.common.utils.HttpRequestUtil;
import com.openlibing.platformrelease.common.utils.StringUtil;

import jakarta.annotation.Resource;
import jakarta.ws.rs.HttpMethod;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.impl.client.CloseableHttpClient;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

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

    @Resource
    private ReleaseReviewVirusScanDao releaseReviewVirusScanDao;

    @Autowired
    private SafeScanServiceImpl safeScanServiceImpl;

    @Autowired
    private AutoReviewJobs autoReviewJobs;

    @Autowired
    private ReleaseResultDao releaseResultDao;

    @Autowired
    ReleaseRepoTagHandleServiceImpl releaseRepoTagHandleService;

    @Value("${hwcloud.url_prefix}")
    private String HW_CLOUD_URL_PREFIX;

    @Value("${openubmc.release.repo.url}")
    private String OPENUBMC_RELEASE_REPO_URL;

    @Value("${security.part1}")
    private String part1;

    @Value("${gitee.url.prefix}")
    private String GITEE_URL_PREFIX;

    @Value("${gitcode.url.prefix}")
    private String GITCODE_URL_PREFIX;

    private static final String HW_CLOUD_URL_SUFFIX = ".myhuaweicloud.com/v5/";

    @Autowired
    private PyPiUploadService pyPiUploadService;

    @Autowired
    private ReleaseCentralRepoInfoDao releaseCentralRepoInfoDao;

    @Override
    public DataResult<Integer> releaseDecision(String userId, String projectId, ReleaseDecisionDTO dto) {
        // 1.查询发布评审单
        ReleaseReviewEntity reviewEntity = releaseReviewDao.selectOne(
                new LambdaQueryWrapper<ReleaseReviewEntity>()
                        .eq(ReleaseReviewEntity::getId, dto.getReviewId())
                        .eq(ReleaseReviewEntity::getProjectId, projectId)
        );
        if (reviewEntity == null) {
            return DataResult.failureMessage("发布评审单不存在");
        }
        if (reviewEntity.getReviewStatus() != ReleaseStatus.IN_SIGNED.code
                && reviewEntity.getReviewStatus() != ReleaseStatus.RELEASE_FAILED.code) {
            // 只有审核通过和发布失败才可以启动发布流程
            return DataResult.failureMessage("发布评审单当前状态无法发布");
        }
        // 2.校验操作人是否是发布决策人
        Boolean hasPermissions = releaseReviewDao.queryHasPermissions(userId, projectId, "project_manager");
        if (!hasPermissions) {
            return DataResult.failureMessage("您不是该发布评审单的发布决策角色，无权限操作");
        }

        // 3.校验构建流水线是否完成
        if (StringUtils.isNotBlank(reviewEntity.getCicdPipelineId()) && StringUtils.isNotBlank(reviewEntity.getCicdPipelineRunId())) {
            try {
                String pipelineStatus = autoReviewJobs.getPipelineRunDetail(reviewEntity);
                if (!"COMPLETED".equals(pipelineStatus)) {
                    return DataResult.failureMessage("构建流水线未完成");
                }
            } catch (Exception e) {
                return DataResult.failureMessage("获取构建流水线运行状态异常");
            }
        }

        // 3.更新评审单发布决策内容和决策状态
        this.updateReleaseDecisionInfo(dto, reviewEntity);
        // 4.触发发布
        return this.runRelease(projectId, reviewEntity, dto);
    }

    /**
     * 触发发布
     * @param projectId
     * @param reviewEntity
     */
    public DataResult<Integer> runRelease(String projectId, ReleaseReviewEntity reviewEntity, ReleaseDecisionDTO dto) {
        if (reviewEntity.getReleaseMethod() == null) {
            log.info("releaseMethod is null");
            return DataResult.failureMessage("发布方式不能为空");
        }
        CompletableFuture.runAsync(() -> {
            List<CompletableFuture<Boolean>> tasks = new ArrayList<>();
            if (reviewEntity.getReleaseMethod().contains("1")) {
                if (StringUtils.isBlank(reviewEntity.getPipelineRunId())) {
                    List<Map<String, String>> releasePipelineParams = dto.getReleasePipelineParams();
                    if (CollectionUtils.isNotEmpty(releasePipelineParams)) {
                        // 保存流水线自定义参数
                        String releasePipelineParamsStr = JSON.toJSONString(releasePipelineParams);
                        releaseReviewDao.update(
                            new LambdaUpdateWrapper<ReleaseReviewEntity>()
                                .eq(ReleaseReviewEntity::getId, reviewEntity.getId())
                                .set(ReleaseReviewEntity::getReleasePipelineParams, releasePipelineParamsStr)
                        );
                    }
                    log.info("开始重新触发流水线");
                    // 重新触发流水线
                    tasks.add(CompletableFuture.supplyAsync(
                        () -> this.runReleasePipeline(projectId, reviewEntity, dto)
                    ));
                } else {
                    // 重新运行流水线运行实例
                    log.info("开始重新运行流水线运行实例");
                    tasks.add(CompletableFuture.supplyAsync(
                        () -> this.retryPipeline(projectId, reviewEntity)
                    ));
                }
            }

            String localFolder = GlobalConstant.LOCAL_FOLDER
                + projectId + File.separator + reviewEntity.getProductName()
                + File.separator + reviewEntity.getProductVersion();
            List<String> downloadPathList = downloadReleaseSoftware(projectId, reviewEntity, localFolder);

            if (reviewEntity.getReleaseMethod().contains(ReleaseMethod.REPO_RELEASE.code)) {
                log.info("开始发布社区仓库");
                // 触发代码仓发行版
                tasks.add(CompletableFuture.supplyAsync(
                    () -> runReleaseCodeRepo(projectId, reviewEntity, dto, downloadPathList)
                ));
            }
            if (reviewEntity.getReleaseMethod().contains(ReleaseMethod.REPO_PYPI.code)) {
                log.info("开始发布pypi仓库");
                tasks.add(CompletableFuture.supplyAsync(
                    () -> runReleasePypi(projectId, reviewEntity, downloadPathList)
                ));
            }
            CompletableFuture<Void> allTask = CompletableFuture.allOf(tasks.toArray(new CompletableFuture[0]));
            try {
                log.info("阻塞{}发布任务", reviewEntity.getId());
                allTask.get();
                log.info("{}所有发布任务都已完成,更新表单发布状态", reviewEntity.getId());
                this.updateReleaseReviewPipelineInfo(null, reviewEntity.getId(), ReleaseStatus.RELEASE_SUCCESS.code);
                try {
                    // 发布完成之后将文件目录删除
                    FileUtil.deleteFile(localFolder);
                } catch (Exception e) {
                    LOGGER.error("删除软件包下载目录失败", e);
                }
            } catch (InterruptedException | ExecutionException e) {
                log.error("阻塞任务出现异常,{}/{}", e.getClass().getTypeName(), e.getMessage());
            }
        });

        return DataResult.successData(reviewEntity.getId());
    }

    private boolean runReleasePypi(String projectId, ReleaseReviewEntity reviewEntity, List<String> downloadPathList) {
        if (downloadPathList == null) {
            this.insertReleaseResult(reviewEntity.getId(), ReleaseStatus.RELEASE_FAILED.code,
                ReleaseMethod.REPO_PYPI.code, "", "下载校验异常");
            return false;
        }
        if (reviewEntity.getPypiRepoId() == null) {
            this.insertReleaseResult(reviewEntity.getId(), ReleaseStatus.RELEASE_FAILED.code,
                ReleaseMethod.REPO_PYPI.code, "", "未选择Pypi发布仓库");
            return false;
        }
        String[] ids = reviewEntity.getPypiRepoId().split(",");
        List<ReleaseCentralRepoInfoEntity> centralRepoInfoEntities = releaseCentralRepoInfoDao.selectByIds(
            Arrays.asList(ids));
        for (ReleaseCentralRepoInfoEntity centralRepoInfoEntity : centralRepoInfoEntities) {
            PyPiUploadServiceImpl.PypiInfo pypiInfo = new PyPiUploadServiceImpl.PypiInfo();
            pypiInfo.setUsername(centralRepoInfoEntity.getUserName());
            pypiInfo.setPassword(centralRepoInfoEntity.getPassword());
            pypiInfo.setPypiRepositoryUrl(centralRepoInfoEntity.getRepoUrl());
            try {
                List<PyPiUploadServiceImpl.UploadResult> uploadResultList = pyPiUploadService.upload(downloadPathList,
                    pypiInfo);
                boolean isSuccess = true;
                StringBuilder errorMsg = new StringBuilder();
                for (PyPiUploadServiceImpl.UploadResult uploadResult : uploadResultList) {
                    if (!uploadResult.isSuccess()) {
                        isSuccess = false;
                        errorMsg.append(uploadResult.getFileName())
                            .append(":")
                            .append(uploadResult.getError());
                        if (StringUtils.isBlank(uploadResult.getError())) {
                            errorMsg.append(uploadResult.getOutput())
                                .append("\n");
                        }
                    }
                }
                if(!isSuccess) {
                    this.insertReleaseResult(reviewEntity.getId(), ReleaseStatus.RELEASE_FAILED.code,
                        ReleaseMethod.REPO_PYPI.code, "", errorMsg.toString());
                    return false;
                }
            } catch (IOException e) {
                log.error("上传pypi仓库失败, {}", e.getMessage());
                this.insertReleaseResult(reviewEntity.getId(), ReleaseStatus.RELEASE_FAILED.code,
                    ReleaseMethod.REPO_PYPI.code, "", e.getMessage());
                return false;
            }
            this.insertReleaseResult(reviewEntity.getId(), ReleaseStatus.RELEASE_SUCCESS.code,
                ReleaseMethod.REPO_PYPI.code, pypiInfo.getPypiRepositoryUrl() , "");
        }

        return true;
    }

    @Nullable
    private List<String> downloadReleaseSoftware(String projectId, ReleaseReviewEntity reviewEntity,
        String localFolder) {
        List<String> downloadPathList = new ArrayList<>();
        if (!reviewEntity.getReleaseMethod().contains(ReleaseMethod.REPO_RELEASE.code)
            && !reviewEntity.getReleaseMethod().contains(ReleaseMethod.REPO_PYPI.code)) {
            return downloadPathList;
        }
        // 防止路径穿越校验
        if (!safeScanServiceImpl.validatePathDir(localFolder, GlobalConstant.LOCAL_FOLDER)) {
            log.error("dir check failed {}", 400);
            return null;
        }
        // 下载软件包,非源码包发布需要下载软件包

        if (!Objects.equals(reviewEntity.getSoftwareDownloadType(), SoftwareDownloadTypeEnum.TWO.getCode())) {
            SoftwareDownloadService downloadService = SoftwareDownloadFactory
                .getDownloadType(SoftwareDownloadTypeEnum.ONE.getCode());
            downloadPathList = downloadService.softwareDownload(projectId, reviewEntity, localFolder);
        }
        return downloadPathList;
    }

    /**
     * 触发代码仓发行版发布流程
     * @param projectId
     * @param reviewEntity
     * @param dto
     * @return
     */
    public boolean runReleaseCodeRepo(String projectId, ReleaseReviewEntity reviewEntity,
        ReleaseDecisionDTO dto, List<String> downloadUrlList) {
        this.updateReleaseReviewPipelineInfo(null, reviewEntity.getId(), 1);
        try {
            String repoUrl = reviewEntity.getRepoUrl();
            String owner = repoUrl.split("/")[3];
            String repo = repoUrl.split("/")[4].replace(".git", "");

            ProjectCommonAccountInfoEntity projectCommonAccountInfoEntity = releaseReviewDao.queryProjectCommonAccountInfoEntity(projectId);
            if (repoUrl.contains(GlobalConstant.GITEE)) {
                handleGiteeRelease(projectCommonAccountInfoEntity, reviewEntity, dto, owner, repo, downloadUrlList);
            } else if (repoUrl.contains(GlobalConstant.GITCODE)) {
                handleGitcodeRelease(projectCommonAccountInfoEntity, reviewEntity, dto, owner, repo, downloadUrlList);
            } else {
                throw new BusinessException("不支持的仓库类型", 400);
            }

            // 更新发布信息
            this.insertReleaseResult(reviewEntity.getId(), ReleaseStatus.RELEASE_SUCCESS.code,
                ReleaseMethod.REPO_RELEASE.code, repoUrl.replace(".git", "/releases"), "");
            return true;
        } catch (Exception e) {
            this.insertReleaseResult(reviewEntity.getId(), ReleaseStatus.RELEASE_FAILED.code,
                ReleaseMethod.REPO_RELEASE.code, "", e.getMessage());
            LOGGER.error("触发代码仓发行版", e);
            return false;
        }
    }



    /**
     * 处理Gitee仓库发行版创建和文件上传
     */
    private void handleGiteeRelease(ProjectCommonAccountInfoEntity projectCommonAccountInfoEntity,
                                    ReleaseReviewEntity reviewEntity,
                                    ReleaseDecisionDTO dto,
                                    String owner,
                                    String repo,
                                    List<String> downloadUrlList) throws Exception {
        // 参数校验
        if (projectCommonAccountInfoEntity == null || reviewEntity == null || dto == null ||
                StringUtils.isBlank(owner) || StringUtils.isBlank(repo)) {
            throw new BusinessException("必要参数不能为空", 400);
        }

        String accessToken = SecurityUtil.decrypt(projectCommonAccountInfoEntity.getGiteeToken(), part1);
        if (StringUtils.isBlank(accessToken)) {
            throw new BusinessException("Gitee访问令牌获取失败", 400);
        }

        // 1.如果是制品包发布，创建仓库tag
        if (NumberConstant.INTEGER_ONE.equals(reviewEntity.getSoftwareDownloadType())) {
            try {
                releaseRepoTagHandleService.createAndSubmitTags(reviewEntity, null);
            } catch (Exception e) {
                LOGGER.error("处理Gitcode Tag时发生错误", e);
                if (e instanceof BusinessException) {
                    throw e;
                } else {
                    throw new BusinessException("处理Gitcode Tag时发生未知错误: " + e.getMessage(), 500);
                }
            }
        }

        // 1.创建仓库Release
        String createReleaseUrl = GITEE_URL_PREFIX + "repos/" + owner + "/" + repo + "/releases" + "?access_token=" + accessToken;
        Map<String, String> requestMap = new HashMap<>();
        requestMap.put("tag_name", StringUtils.defaultString(reviewEntity.getTagName()));
        requestMap.put("name", StringUtils.defaultString(reviewEntity.getReleaseName()));
        requestMap.put("body", StringUtils.defaultString(reviewEntity.getReleaseDescription()));
        requestMap.put("target_commitish", StringUtils.defaultString(reviewEntity.getTagSourceData()));

        try (Response createReleaseResponse = HttpRequestUtil.postResponse(createReleaseUrl, requestMap)) {
            if (createReleaseResponse.body() == null) {
                throw new BusinessException("创建Release失败：响应体为空", 400);
            }

            String createReleaseResponseString = createReleaseResponse.body().string();
            JsonObject createReleaseResponseJson = new Gson().fromJson(createReleaseResponseString, JsonObject.class);

            // 根据HTTP状态码判断请求是否成功
            if (createReleaseResponse.code() != 201) {
                String errorMessage = "未知错误";
                if (createReleaseResponseJson.has("message") && !createReleaseResponseJson.get("message").isJsonNull()) {
                    errorMessage = createReleaseResponseJson.get("message").getAsString();
                }
                throw new BusinessException("创建Release失败: " + errorMessage, createReleaseResponse.code());
            }

            // 2.上传附件到仓库指定 Release
            if (CollectionUtils.isNotEmpty(downloadUrlList)) {
                String releaseId = "";
                if (createReleaseResponseJson.has("id") && !createReleaseResponseJson.get("id").isJsonNull()) {
                    releaseId = createReleaseResponseJson.get("id").getAsString();
                }

                if (StringUtils.isBlank(releaseId)) {
                    throw new BusinessException("获取Release ID失败", 400);
                }

                for (String downloadUrl : downloadUrlList) {
                    String uploadAttachmentUrl = GITEE_URL_PREFIX + "repos/" + owner + "/" + repo + "/releases/" + releaseId + "/attach_files";
                    Map<String, String> paramsMap = new HashMap<>();
                    paramsMap.put("access_token", accessToken);

                    // 创建文件映射
                    Map<String, File> fileMap = new HashMap<>();
                    File file = new File(downloadUrl);
                    if (!file.exists()) {
                        LOGGER.warn("待上传文件不存在: {}", downloadUrl);
                        continue; // 跳过不存在的文件而不是中断整个过程
                    }
                    fileMap.put("file", file);

                    try (Response uploadAttachmentResponse = HttpRequestUtil.postResponse(uploadAttachmentUrl, paramsMap, fileMap)) {
                        if (uploadAttachmentResponse.code() != 201) {
                            String errorMsg = "文件上传失败";
                            if (uploadAttachmentResponse.body() != null) {
                                try {
                                    String errorBody = uploadAttachmentResponse.body().string();
                                    JsonObject errorJson = new Gson().fromJson(errorBody, JsonObject.class);
                                    if (errorJson.has("message") && !errorJson.get("message").isJsonNull()) {
                                        errorMsg = errorJson.get("message").getAsString();
                                    }
                                } catch (Exception parseException) {
                                    LOGGER.warn("解析错误响应失败", parseException);
                                }
                            }
                            LOGGER.error("文件上传失败: {} (状态码: {})", errorMsg, uploadAttachmentResponse.code());
                            throw new BusinessException(errorMsg, uploadAttachmentResponse.code());
                        }
                    } catch (Exception uploadException) {
                        LOGGER.error("文件上传过程中发生异常", uploadException);
                        if (uploadException instanceof BusinessException) {
                            throw uploadException;
                        } else {
                            throw new BusinessException("文件上传过程中发生异常: " + uploadException.getMessage(), 400);
                        }
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.error("处理Gitee Release时发生错误", e);
            if (e instanceof BusinessException) {
                throw e;
            } else {
                throw new BusinessException("处理Gitee Release时发生未知错误: " + e.getMessage(), 500);
            }
        }
    }

    /**
     * 处理Gitcode仓库发行版创建和文件上传
     */
    private void handleGitcodeRelease(ProjectCommonAccountInfoEntity projectCommonAccountInfoEntity,
                                      ReleaseReviewEntity reviewEntity,
                                      ReleaseDecisionDTO dto,
                                      String owner,
                                      String repo,
                                      List<String> downloadUrlList) throws Exception {
        // 参数校验
        if (projectCommonAccountInfoEntity == null || reviewEntity == null || dto == null ||
                StringUtils.isBlank(owner) || StringUtils.isBlank(repo)) {
            throw new BusinessException("必要参数不能为空", 400);
        }

        String accessToken = SecurityUtil.decrypt(projectCommonAccountInfoEntity.getGitcodeToken(), part1);
        if (StringUtils.isBlank(accessToken)) {
            throw new BusinessException("Gitcode访问令牌获取失败", 400);
        }

            // 1.如果是制品包发布，创建仓库tag
            if (NumberConstant.INTEGER_ONE.equals(reviewEntity.getSoftwareDownloadType())) {
                try {
                    releaseRepoTagHandleService.createAndSubmitTags(reviewEntity, null);
                } catch (Exception e) {
                    LOGGER.error("处理Gitcode Tag时发生错误", e);
                    if (e instanceof BusinessException) {
                        throw e;
                    } else {
                        throw new BusinessException("处理Gitcode Tag时发生未知错误: " + e.getMessage(), 500);
                    }
                }
            }


        // 2.创建仓库Release
        String createReleaseUrl = GITCODE_URL_PREFIX + "repos/" + owner + "/" + repo + "/releases" + "?access_token=" + accessToken;
        Map<String, String> requestMap = new HashMap<>();
        requestMap.put("tag_name", StringUtils.defaultString(reviewEntity.getTagName()));
        requestMap.put("name", StringUtils.defaultString(reviewEntity.getReleaseName()));
        requestMap.put("body", StringUtils.defaultString(reviewEntity.getReleaseDescription()));
        requestMap.put("target_commitish", StringUtils.defaultString(reviewEntity.getTagSourceData()));
        String requestMapString = JSON.toJSONString(requestMap);

        try (Response createReleaseResponse = HttpRequestUtil.postResponse(createReleaseUrl, requestMapString)) {
            // 增强响应检查
            if (createReleaseResponse.body() == null) {
                throw new BusinessException("创建Release失败：响应体为空", 400);
            }

            String createReleaseResponseString = createReleaseResponse.body().string();
            JsonObject createReleaseResponseJson = new Gson().fromJson(createReleaseResponseString, JsonObject.class);

            // 根据HTTP状态码判断请求是否成功
            if (createReleaseResponse.code() != 200) {
                String errorMessage = "未知错误";
                if (createReleaseResponseJson.has("error_message") && !createReleaseResponseJson.get("error_message").isJsonNull()) {
                    errorMessage = createReleaseResponseJson.get("error_message").getAsString();
                }
                throw new BusinessException("创建Release失败: " + errorMessage, createReleaseResponse.code());
            }

            if (CollectionUtils.isNotEmpty(downloadUrlList)) {
                String tagName = "";
                if (createReleaseResponseJson.has("tag_name") && !createReleaseResponseJson.get("tag_name").isJsonNull()) {
                    tagName = createReleaseResponseJson.get("tag_name").getAsString();
                }

                if (StringUtils.isBlank(tagName)) {
                    throw new BusinessException("获取tag名称失败", 400);
                }

                // 3.批量上传附件
                for (String downloadUrl : downloadUrlList) {
                    // 2.1获取Release附件上传地址
                    File file = new File(downloadUrl);
                    if (!file.exists()) {
                        LOGGER.warn("待上传文件不存在: {}", downloadUrl);
                        continue; // 跳过不存在的文件而不是中断整个过程
                    }

                    String getUploadUrl = GITCODE_URL_PREFIX + "repos/" + owner + "/" + repo + "/releases/" + tagName + "/upload_url"
                            + "?access_token=" + accessToken + "&file_name=" + file.getName();

                    try (Response getUploadResponse = HttpRequestUtil.getResponse(getUploadUrl)) {
                        if (getUploadResponse.code() != 200 || getUploadResponse.body() == null) {
                            String errorMsg = "获取文件上传地址失败";
                            if (getUploadResponse.body() != null) {
                                try {
                                    String errorBody = getUploadResponse.body().string();
                                    JsonObject errorJson = new Gson().fromJson(errorBody, JsonObject.class);
                                    if (errorJson.has("error_message") && !errorJson.get("error_message").isJsonNull()) {
                                        errorMsg = errorJson.get("error_message").getAsString();
                                    }
                                } catch (Exception parseException) {
                                    LOGGER.warn("解析错误响应失败", parseException);
                                }
                            }
                            LOGGER.error("获取上传地址失败: {} (状态码: {})", errorMsg, getUploadResponse.code());
                            throw new BusinessException(errorMsg, getUploadResponse.code());
                        }

                        // 解析上传信息
                        String getUploadResponseString = getUploadResponse.body().string();
                        JsonObject uploadInfoObject = new Gson().fromJson(getUploadResponseString, JsonObject.class);

                        String uploadUrl = "";
                        if (uploadInfoObject.has("url") && !uploadInfoObject.get("url").isJsonNull()) {
                            uploadUrl = uploadInfoObject.get("url").getAsString();
                        }

                        if (StringUtils.isBlank(uploadUrl)) {
                            throw new BusinessException("获取上传URL失败", 400);
                        }

                        // 2.2提取headers对象并放入Map中
                        Map<String, String> headers = new HashMap<>();
                        if (uploadInfoObject.has("headers") && !uploadInfoObject.get("headers").isJsonNull()) {
                            JsonObject headersObject = uploadInfoObject.getAsJsonObject("headers");
                            if (headersObject != null) {
                                for (String key : headersObject.keySet()) {
                                    if (!headersObject.get(key).isJsonNull()) {
                                        headers.put(key, headersObject.get(key).getAsString());
                                    }
                                }
                            }
                        }

                        // 上传附件
                        try (Response uploadFileResponse = HttpRequestUtil.putResponse(uploadUrl, headers, file)) {
                            if (uploadFileResponse.code() != 200 || uploadFileResponse.body() == null) {
                                LOGGER.error("文件上传失败,状态码: {}", uploadFileResponse.code());
                                throw new BusinessException("文件上传失败", uploadFileResponse.code());
                            }
                        }
                    } catch (Exception getUploadException) {
                        LOGGER.error("获取上传地址过程中发生异常", getUploadException);
                        throw new BusinessException("获取上传地址过程中发生异常: " + getUploadException.getMessage(), 400);
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.error("处理Gitcode Release时发生错误", e);
            if (e instanceof BusinessException) {
                throw e;
            } else {
                throw new BusinessException("处理Gitcode Release时发生未知错误: " + e.getMessage(), 500);
            }
        }
    }

    /**
     * 更新评审单发布决策内容和决策状态
     *
     * @param dto
     * @return void
     */
    public void updateReleaseDecisionInfo(ReleaseDecisionDTO dto, ReleaseReviewEntity reviewEntity) {
        LambdaUpdateWrapper<ReleaseReviewEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ReleaseReviewEntity::getId, dto.getReviewId())
                .set(StringUtils.isNotBlank(dto.getTagName()), ReleaseReviewEntity::getTagName, dto.getTagName())
                .set(StringUtils.isNotBlank(dto.getReleaseName()), ReleaseReviewEntity::getReleaseName, dto.getReleaseName())
                .set(StringUtils.isNotBlank(dto.getReleaseDescription()), ReleaseReviewEntity::getReleaseDescription, dto.getReleaseDescription())
                .set(StringUtils.isNotBlank(dto.getDecisionContent()), ReleaseReviewEntity::getDecisionContent, dto.getDecisionContent())
                .set(ReleaseReviewEntity::getDecisionStatus, YesOrNoEnum.YES.getCode());
        releaseReviewDao.update(null, wrapper);
    }


    /**
     * 触发发布流水线
     *
     * @param projectId    项目id
     * @param reviewEntity 发布评审单
     * @return DataResult
     */
    public boolean runReleasePipeline(String projectId, ReleaseReviewEntity reviewEntity, ReleaseDecisionDTO dto) {

        // 1.查询项目信息
        LambdaQueryWrapper<HwProjectInfoEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HwProjectInfoEntity::getProjectId, projectId);
        HwProjectInfoEntity hwProjectInfoEntity = hwProjectInfoDao.selectOne(wrapper);
        if (hwProjectInfoEntity == null) {
            LOGGER.error("No such HW Cloud project information found");
            return false;
        }

        // 2.构造华为云auth
        CodeArtsPipelineClient client = this.auth(hwProjectInfoEntity);
        if (client == null) {
            LOGGER.error("HW Cloud auth failed.");
            return false;
        }
        // 3.构建启动流水线的请求
        RunPipelineRequest request = new RunPipelineRequest();
        com.huaweicloud.sdk.codeartspipeline.v2.model.RunPipelineDTO body = new com.huaweicloud.sdk.codeartspipeline.v2.model.RunPipelineDTO();
        List<RunPipelineDTOVariables> listbodyVariables = new ArrayList<>();

        //3.1查询cicd流水线参数
        ListRunVariablesRespDTO cicdPipelineRunVars = this.getCicdPipelineRunVars(hwProjectInfoEntity, reviewEntity.getCicdPipelineId(), reviewEntity.getCicdPipelineRunId());
        if (cicdPipelineRunVars == null) {
            LOGGER.error("Failed to retrieve pipeline parameters");
            return false;
        }
        List<RunVariablesDTO> define = cicdPipelineRunVars.getDefine();
        //3.2添加cicd流水线自定义参数
        if (CollectionUtils.isEmpty(define)) {
            LOGGER.error("No such pipeline parameters found");
            return false;
        }
        define.forEach(defineVar -> {
            listbodyVariables.add(
                    new RunPipelineDTOVariables().withName(defineVar.getName()).withValue(defineVar.getValue())
            );
        });
        listbodyVariables.add(new RunPipelineDTOVariables().withName("pipeline").withValue(String.valueOf(reviewEntity.getRunNumber())));

        // 3.3添加cicd流水线build_params参数
        List<RunVariablesDTO> system = cicdPipelineRunVars.getSystem();
        if (CollectionUtils.isEmpty(system)) {
            LOGGER.error("Failed to retrieve system pipeline parameters");
            return false;
        }

        RunPipelineDTOParamsBuildParams buildParamsParams = new RunPipelineDTOParamsBuildParams();
        buildParamsParams.withBuildType("branch")
                .withTargetBranch(StringUtils.isNotBlank(reviewEntity.getTargetBranch()) ? reviewEntity.getTargetBranch() : "main")
                .withEventType("Manual");

        // 3.4添加流水线sources参数
        RunPipelineDTOParams paramsSources = new RunPipelineDTOParams();
        // 3.5选择代码仓
        String repoUrl = system.stream()
                .filter(systemVar -> "infrastructure_REPO_URL".equals(systemVar.getName()))
                .findFirst()
                .map(RunVariablesDTO::getValue)
                .orElse(reviewEntity.getRepoUrl());
        paramsSources.withGitType("git").
                withGitUrl(repoUrl)
                .withBuildParams(buildParamsParams).
                withEndpointId(hwProjectInfoEntity.getEndpointId());
        List<RunPipelineDTOSources> listbodySources = new ArrayList<>();
        listbodySources.add(
                new RunPipelineDTOSources().withType("code").withParams(paramsSources)
        );
        // 3.6.添加流水线自定义参数
        List<Map<String, String>> releasePipelineParams = dto.getReleasePipelineParams();
        if (CollectionUtils.isNotEmpty(releasePipelineParams)) {
            releasePipelineParams.forEach(param -> {
                listbodyVariables.add(
                        new RunPipelineDTOVariables().withName(param.get("paramName")).withValue(param.get("paramValue"))
                );
            });
        }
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
                this.insertReleaseResult(reviewEntity.getId(), ReleaseStatus.RELEASE_FAILED.code,
                    ReleaseMethod.PIPELINE.code, "", "超过单条流水线最大并发数");
                return false;
            }
            this.insertReleaseResult(reviewEntity.getId(), ReleaseStatus.RELEASE_SUCCESS.code,
                ReleaseMethod.PIPELINE.code, "", "");
        } catch (Exception e) {
            LOGGER.error("Pipeline start failed.");
            this.insertReleaseResult(reviewEntity.getId(), ReleaseStatus.RELEASE_FAILED.code,
                ReleaseMethod.PIPELINE.code, "", e.getMessage());
            return false;
        }
        return true;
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
     * 将发布结果插入数据表
     *
     * @param reviewId
     * @param releaseStatus
     * @param releaseMethod
     * @param softwareReleaseUrl
     */
    private void insertReleaseResult(Integer reviewId, Integer releaseStatus, String releaseMethod,
        String softwareReleaseUrl, String errorMsg) {
        ReleaseResultEntity releaseResultEntity = new ReleaseResultEntity();
        releaseResultEntity.setReleaseStatus(releaseStatus);
        releaseResultEntity.setReviewId(reviewId);
        releaseResultEntity.setReleaseMethod(releaseMethod);
        releaseResultEntity.setSoftwareReleaseUrl(softwareReleaseUrl);
        releaseResultEntity.setReleaseFailedMessage(StringUtil.truncateByBytesOfUTF8(errorMsg, 512));
        releaseResultDao.insert(releaseResultEntity);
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

    /**
     * 重新运行流水线运行实例-不生成新的runId
     *
     * @param projectId    项目id
     * @param reviewEntity 发布评审单
     * @return DataResult
     */
    public boolean retryPipeline(String projectId, ReleaseReviewEntity reviewEntity) {
        // 查询项目信息
        LambdaQueryWrapper<HwProjectInfoEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HwProjectInfoEntity::getProjectId, projectId);
        HwProjectInfoEntity hwProjectInfoEntity = hwProjectInfoDao.selectOne(wrapper);
        if (hwProjectInfoEntity == null) {
            return true;
        }
        CodeArtsPipelineClient client = auth(hwProjectInfoEntity);
        if (client == null) {
            return true;
        }
        RetryPipelineRunRequest request = new RetryPipelineRunRequest();
        // 选择流水线
        request.setProjectId(hwProjectInfoEntity.getHwProjectId());
        request.setPipelineId(reviewEntity.getPipelineId());
        request.setPipelineRunId(reviewEntity.getPipelineRunId());
        try {
            RetryPipelineRunResponse response = client.retryPipelineRun(request);
            // 更新发布状态
            this.insertReleaseResult(reviewEntity.getId(), ReleaseStatus.RELEASE_SUCCESS.code,
                ReleaseMethod.PIPELINE.code, "", "");
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 查询更新发布流水线结果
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
            if (reviewEntity.getReviewStatus() != ReleaseStatus.IN_SIGNED.code) {
                return;
            }
            // 判断发布方式
            if (reviewEntity.getReleaseMethod() == null || !reviewEntity.getReleaseMethod().contains("1")) {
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
