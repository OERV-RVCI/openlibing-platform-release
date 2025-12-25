/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2012-2020. All rights reserved.
 */

package com.openlibing.platformrelease.business.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewEntity;
import com.openlibing.platformrelease.business.entity.base.ReleaseSoftwareBuildDataEntity;
import com.openlibing.platformrelease.business.entity.decision.ProjectCommonAccountInfoEntity;
import com.openlibing.platformrelease.business.enums.ExecuteStatusEnum;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseSoftwareBuildDataDao;
import com.openlibing.platformrelease.business.service.ReleaseRepoTagHandleService;
import com.openlibing.platformrelease.business.vo.base.RepoTagVo;
import com.openlibing.platformrelease.common.constants.NumberConstant;
import com.openlibing.platformrelease.common.exception.BusinessException;
import com.openlibing.platformrelease.common.utils.HttpRequestUtil;
import com.openlibing.platformrelease.common.utils.SecurityManagerUtil;

import jakarta.annotation.Resource;
import okhttp3.Response;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Title: ReleasePackageHandleServiceImpl
 * @Package: com.openlibing.platformrelease.business.service.impl
 * @Description:
 * @Author: lidebin
 * @Date: 2025/12/21 14:34
 * @Version: 1.0
 */

@Service
public class ReleaseRepoTagHandleServiceImpl implements ReleaseRepoTagHandleService {

    private static final Logger LOGGER = LoggerFactory.getLogger(SafeScanServiceImpl.class);

    @Resource
    private ReleaseReviewDao releaseReviewDao;// 发布评审单

    @Resource
    ReleaseSoftwareBuildDataDao releaseSoftwareBuildDataDao;

    @Value("${gitcode.url.prefix}")
    private String GITCODE_URL_PREFIX;

    @Value("${gitee.url.prefix}")
    private String GITEE_URL_PREFIX;

    /**
     * 查询仓库的tag列表
     *
     * @param projectId
     * @param repoUrl
     * @return
     * @throws Exception
     */
    public List<String> queryRepoTagList(String projectId, String repoUrl) throws Exception {
        // 获取项目的gitcode账号信息
        ProjectCommonAccountInfoEntity projectCommonAccountInfoEntity
            = releaseReviewDao.queryProjectCommonAccountInfoEntity(projectId);
        String accessToken = SecurityManagerUtil.decrypt(projectCommonAccountInfoEntity.getGitcodeToken());
        String[] split = repoUrl.split("//")[1].split("/");
        String owner = split[1];
        String repo = split[2].replace(".git", "");
        String queryTagUrl = GITCODE_URL_PREFIX + "repos/" + owner + "/" + repo + "/tags" + "?access_token="
            + accessToken;
        try (Response queryTagResponse = HttpRequestUtil.getResponse(queryTagUrl)) {
            if (queryTagResponse.body() == null) {
                throw new BusinessException("获取Tags失败：响应体为空", 400);
            }

            String queryTagResponseString = queryTagResponse.body().string();
            JSONArray queryTagResponseJson;
            JsonObject queryTagErrorResponseJson;
            if (queryTagResponse.code() == 200 || queryTagResponse.code() == 201) {
                queryTagResponseJson = JSON.parseArray(queryTagResponseString);
            } else {
                queryTagErrorResponseJson = new Gson().fromJson(queryTagResponseString, JsonObject.class);
                String errorMessage = "未知错误";
                if (queryTagErrorResponseJson.has("error_message") && !queryTagErrorResponseJson.get("error_message")
                    .isJsonNull()) {
                    errorMessage = queryTagErrorResponseJson.get("error_message").getAsString();
                }
                throw new BusinessException("获取tag失败: " + errorMessage, queryTagResponse.code());
            }
            List<String> tagNames = new ArrayList<>();
            for (Object tagObj : queryTagResponseJson) {
                JSONObject tagJson = (JSONObject) tagObj;
                String tagName = tagJson.getString("name");
                tagNames.add(tagName);
            }
            return tagNames;
        } catch (Exception e) {
            LOGGER.error("获取Gitcode Tag时发生错误", e);
            if (e instanceof BusinessException) {
                throw e;
            } else {
                throw new BusinessException("处理Gitcode Tag时发生未知错误: " + e.getMessage(), 500);
            }
        }

    }

    /**
     * 创建tag并提交
     *
     * @param releaseReviewEntity
     */
    public void createAndSubmitTags(ReleaseReviewEntity releaseReviewEntity, ReleaseReviewEntity reviewEntityOld) {
        String projectId = releaseReviewEntity.getProjectId();
        String tagName = releaseReviewEntity.getTagName();
        String tagMessage = releaseReviewEntity.getTagMessage();
        List<RepoTagVo> repoTagVos = new ArrayList<>();
        if (NumberConstant.INTEGER_ONE.equals(releaseReviewEntity.getSoftwareDownloadType())) {
            List<ReleaseSoftwareBuildDataEntity> releaseSoftwareBuildDataEntities
                = releaseSoftwareBuildDataDao.queryByReviewId(releaseReviewEntity.getId());
            for (ReleaseSoftwareBuildDataEntity releaseSoftwareBuildDataEntity : releaseSoftwareBuildDataEntities) {
                if (repoTagVos.stream().anyMatch(repoTagVo1 -> repoTagVo1.getRepoUrl().equals(releaseSoftwareBuildDataEntity.getRepoUrl()))) {
                    continue;
                }
                RepoTagVo repoTagVo = new RepoTagVo();
                repoTagVo.setRepoUrl(releaseSoftwareBuildDataEntity.getRepoUrl());
                repoTagVo.setRefs(releaseSoftwareBuildDataEntity.getCommitId());
                repoTagVos.add(repoTagVo);
            }
        } else if (NumberConstant.INTEGER_TWO.equals(releaseReviewEntity.getSoftwareDownloadType())) {
            RepoTagVo repoTagVo = new RepoTagVo();
            repoTagVo.setRepoUrl(releaseReviewEntity.getRepoUrl());
            repoTagVo.setRefs(releaseReviewEntity.getTagSourceData());
            repoTagVos.add(repoTagVo);
            if (NumberConstant.INTEGER_ONE.equals(reviewEntityOld.getReleaseTagStatus())) {
                return;
            }
            if (NumberConstant.INTEGER_TWO.equals(reviewEntityOld.getReleaseTagStatus()) &&
                releaseReviewEntity.getTagName().equals(reviewEntityOld.getTagName()) &&
                releaseReviewEntity.getTagSourceData().equals(reviewEntityOld.getTagSourceData()) &&
                releaseReviewEntity.getTagMessage().equals(reviewEntityOld.getTagMessage())) {
                return;
            }
        }
        // 获取项目的gitcode账号信息
        ProjectCommonAccountInfoEntity projectCommonAccountInfoEntity
            = releaseReviewDao.queryProjectCommonAccountInfoEntity(projectId);
        String accessToken;
        if (StringUtils.isNotBlank(releaseReviewEntity.getRepoUrl())) {
            String repoUrl = releaseReviewEntity.getRepoUrl();
            if (repoUrl.contains("gitcode") || repoUrl.contains("atomgit")) {
                accessToken = SecurityManagerUtil.decrypt(projectCommonAccountInfoEntity.getGitcodeToken());
                // 将tag执行状态改为执行中
                releaseReviewDao.update(
                    null,
                    new LambdaUpdateWrapper<ReleaseReviewEntity>()
                        .eq(ReleaseReviewEntity::getId, releaseReviewEntity.getId())
                        .set(ReleaseReviewEntity::getReleaseTagStatus, ExecuteStatusEnum.EXECUTING.getCode())
                );
                repoTagVos.forEach(repoTagVo -> {
                    try {
                        this.createGitcodeSingleTag(repoTagVo, accessToken, tagName, tagMessage);
                        // 将tag执行状态改为成功
                        releaseReviewDao.update(
                            null,
                            new LambdaUpdateWrapper<ReleaseReviewEntity>()
                                .eq(ReleaseReviewEntity::getId, releaseReviewEntity.getId())
                                .set(ReleaseReviewEntity::getReleaseTagStatus, ExecuteStatusEnum.SUCCESS.getCode())
                        );
                    } catch (Exception e) {
                        // 将tag执行状态改为失败
                        releaseReviewDao.update(
                            null,
                            new LambdaUpdateWrapper<ReleaseReviewEntity>()
                                .eq(ReleaseReviewEntity::getId, releaseReviewEntity.getId())
                                .set(ReleaseReviewEntity::getReleaseTagStatus, ExecuteStatusEnum.FAIL.getCode())
                        );
                        throw new RuntimeException(e);
                    }
                });
            } else if (repoUrl.contains("gitee")) {
                accessToken = SecurityManagerUtil.decrypt(projectCommonAccountInfoEntity.getGiteeToken());
                // 将tag执行状态改为执行中
                releaseReviewDao.update(
                    null,
                    new LambdaUpdateWrapper<ReleaseReviewEntity>()
                        .eq(ReleaseReviewEntity::getId, releaseReviewEntity.getId())
                        .set(ReleaseReviewEntity::getReleaseTagStatus, ExecuteStatusEnum.EXECUTING.getCode())
                );
                repoTagVos.forEach(repoTagVo -> {
                    try {
                        this.createGiteeSingleTag(repoTagVo, accessToken, tagName, tagMessage);
                        // 将tag执行状态改为成功
                        releaseReviewDao.update(
                            null,
                            new LambdaUpdateWrapper<ReleaseReviewEntity>()
                                .eq(ReleaseReviewEntity::getId, releaseReviewEntity.getId())
                                .set(ReleaseReviewEntity::getReleaseTagStatus, ExecuteStatusEnum.SUCCESS.getCode())
                        );
                    } catch (Exception e) {
                        // 将tag执行状态改为失败
                        releaseReviewDao.update(
                            null,
                            new LambdaUpdateWrapper<ReleaseReviewEntity>()
                                .eq(ReleaseReviewEntity::getId, releaseReviewEntity.getId())
                                .set(ReleaseReviewEntity::getReleaseTagStatus, ExecuteStatusEnum.FAIL.getCode())
                        );
                        throw new RuntimeException(e);
                    }
                });
            }
        }
    }

    /**
     * 创建gitcode单tag
     *
     * @param repoTagVo
     * @param accessToken
     * @param tagName
     * @param tagMessage
     * @throws Exception
     */
    public void createGitcodeSingleTag(RepoTagVo repoTagVo, String accessToken, String tagName, String tagMessage)
        throws Exception {

        String repoUrl = repoTagVo.getRepoUrl();
        String[] split = repoUrl.split("//")[1].split("/");
        String owner = split[1];
        String repo = split[2].replace(".git", "");

        String createTagUrl = GITCODE_URL_PREFIX + "repos/" + owner + "/" + repo + "/tags" + "?access_token="
            + accessToken;

        Map<String, String> requestMap = new HashMap<>();
        requestMap.put("refs", repoTagVo.getRefs());
        requestMap.put("tag_name", tagName);
        requestMap.put("tag_message", tagMessage);
        String requestMapString = JSON.toJSONString(requestMap);

        try (Response createTagResponse = HttpRequestUtil.postResponse(createTagUrl, requestMapString)) {
            // 增强响应检查
            if (createTagResponse.body() == null) {
                throw new BusinessException("创建Tag失败：响应体为空", 400);
            }

            String createTagResponseString = createTagResponse.body().string();
            JsonObject createTagResponseJson = new Gson().fromJson(createTagResponseString, JsonObject.class);

            // 根据HTTP状态码判断请求是否成功
            if (createTagResponse.code() != 200 && createTagResponse.code() != 201) {
                String errorMessage = "未知错误";
                if (createTagResponseJson.has("error_message") && !createTagResponseJson.get("error_message")
                    .isJsonNull()) {
                    errorMessage = createTagResponseJson.get("error_message").getAsString();
                }
                throw new BusinessException("创建tag失败: " + errorMessage, createTagResponse.code());
            }
        } catch (Exception e) {
            LOGGER.error("处理Gitcode Tag时发生错误", e);
            if (e instanceof BusinessException) {
                throw e;
            } else {
                throw new BusinessException("处理Gitcode Tag时发生未知错误: " + e.getMessage(), 500);
            }
        }
    }

    /**
     * 创建gitee单tag
     *
     * @param repoTagVo
     * @param accessToken
     * @param tagName
     * @param tagMessage
     * @throws Exception
     */
    public void createGiteeSingleTag(RepoTagVo repoTagVo, String accessToken, String tagName, String tagMessage)
        throws Exception {

        String repoUrl = repoTagVo.getRepoUrl();
        String[] split = repoUrl.split("//")[1].split("/");
        String owner = split[1];
        String repo = split[2].replace(".git", "");

        String createTagUrl = GITEE_URL_PREFIX + "repos/" + owner + "/" + repo + "/tags" + "?access_token="
            + accessToken;

        Map<String, String> requestMap = new HashMap<>();
        requestMap.put("refs", repoTagVo.getRefs());
        requestMap.put("tag_name", tagName);
        requestMap.put("tag_message", tagMessage);
        String requestMapString = JSON.toJSONString(requestMap);

        try (Response createTagResponse = HttpRequestUtil.postResponse(createTagUrl, requestMapString)) {
            // 增强响应检查
            if (createTagResponse.body() == null) {
                throw new BusinessException("创建Tag失败：响应体为空", 400);
            }

            String createTagResponseString = createTagResponse.body().string();
            JsonObject createTagResponseJson = new Gson().fromJson(createTagResponseString, JsonObject.class);

            // 根据HTTP状态码判断请求是否成功
            if (createTagResponse.code() != 200 && createTagResponse.code() != 201) {
                String errorMessage = "未知错误";
                if (createTagResponseJson.has("error_message") && !createTagResponseJson.get("error_message")
                    .isJsonNull()) {
                    errorMessage = createTagResponseJson.get("error_message").getAsString();
                }
                throw new BusinessException("创建tag失败: " + errorMessage, createTagResponse.code());
            }
        } catch (Exception e) {
            LOGGER.error("处理Gitcode Tag时发生错误", e);
            if (e instanceof BusinessException) {
                throw e;
            } else {
                throw new BusinessException("处理Gitcode Tag时发生未知错误: " + e.getMessage(), 500);
            }
        }
    }
}
