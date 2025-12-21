/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2012-2020. All rights reserved.
 */

package com.openlibing.platformrelease.business.service.impl;

import com.alibaba.fastjson2.JSON;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewEntity;
import com.openlibing.platformrelease.business.entity.decision.ProjectCommonAccountInfoEntity;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewDao;
import com.openlibing.platformrelease.business.service.ReleaseRepoHandleService;
import com.openlibing.platformrelease.business.vo.base.RepoTagVo;
import com.openlibing.platformrelease.common.exception.BusinessException;
import com.openlibing.platformrelease.common.utils.HttpRequestUtil;
import com.openlibing.platformrelease.common.utils.SecurityManagerUtil;

import jakarta.annotation.Resource;
import okhttp3.Response;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;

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
public class ReleaseRepoHandleServiceImpl implements ReleaseRepoHandleService {

    private static final Logger LOGGER = LoggerFactory.getLogger(SafeScanServiceImpl.class);

    @Resource
    private ReleaseReviewDao releaseReviewDao;// 发布评审单

    @Value("${gitcode.url.prefix}")
    private String GITCODE_URL_PREFIX;

    /**
     * 查询仓库的tag列表
     *
     * @param reviewEntity
     * @return
     * @throws Exception
     */
    public List<String> queryRepoTagList(ReleaseReviewEntity reviewEntity) throws Exception {
        // 获取项目的gitcode账号信息
        ProjectCommonAccountInfoEntity projectCommonAccountInfoEntity
            = releaseReviewDao.queryProjectCommonAccountInfoEntity(reviewEntity.getProjectId());
        String accessToken = SecurityManagerUtil.decrypt(projectCommonAccountInfoEntity.getGitcodeToken());
        String repoUrl = reviewEntity.getRepoUrl();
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
            JsonObject queryTagResponseJson = new Gson().fromJson(queryTagResponseString, JsonObject.class);

            // 根据HTTP状态码判断请求是否成功
            if (queryTagResponse.code() != 200) {
                String errorMessage = "未知错误";
                if (queryTagResponseJson.has("error_message") && !queryTagResponseJson.get("error_message")
                    .isJsonNull()) {
                    errorMessage = queryTagResponseJson.get("error_message").getAsString();
                }
                throw new BusinessException("获取tag失败: " + errorMessage, queryTagResponse.code());
            }

            List<String> tagNames = new ArrayList<>();
            queryTagResponseJson.getAsJsonArray("tags").forEach(tagJson -> {
                String tagName = tagJson.getAsJsonObject().get("name").getAsString();
                tagNames.add(tagName);
            });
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
     * 批量创建gitcode标签
     *
     * @param reviewEntity
     * @param repoTagVos
     * @throws Exception
     */
    public void createGitcodeTags(ReleaseReviewEntity reviewEntity, List<RepoTagVo> repoTagVos) throws Exception {
        // 获取项目的gitcode账号信息
        ProjectCommonAccountInfoEntity projectCommonAccountInfoEntity
            = releaseReviewDao.queryProjectCommonAccountInfoEntity(reviewEntity.getProjectId());
        String accessToken = SecurityManagerUtil.decrypt(projectCommonAccountInfoEntity.getGitcodeToken());
        String tagName = reviewEntity.getTagName();
        String tagMessage = reviewEntity.getTagMessage();
        repoTagVos.forEach(repoTagVo -> {
            try {
                this.createGitcodeSingleTag(repoTagVo, accessToken, tagName, tagMessage);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });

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
            if (createTagResponse.code() != 200) {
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
