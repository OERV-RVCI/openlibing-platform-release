/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2012-2020. All rights reserved.
 */

package com.openlibing.platformrelease.business.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.obs.services.ObsClient;
import com.openlibing.common.security.security.SecurityUtil;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewEntity;
import com.openlibing.platformrelease.business.entity.base.ReleaseSoftwareBuildDataEntity;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewVirusScanDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseSoftwareBuildDataDao;
import com.openlibing.platformrelease.business.service.ReleaseSoftwareBuildDataService;
import com.openlibing.platformrelease.business.vo.base.ReleaseReviewVirusScanVo;
import com.openlibing.platformrelease.business.vo.config.HwProjectInfoVo;
import com.openlibing.platformrelease.common.constants.NumberConstant;
import com.openlibing.platformrelease.common.exception.BusinessException;

import jakarta.annotation.Resource;
import lombok.SneakyThrows;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Description: 软件包构建json文件解析
 *
 * @since 2025-12-08 15:36
 */
@Service
public class ReleaseSoftwareBuildDataServiceImpl implements ReleaseSoftwareBuildDataService {
    private static final Logger logger = LoggerFactory.getLogger(ReleaseSoftwareBuildDataService.class);

    @Resource
    ReleaseReviewVirusScanDao releaseReviewVirusScanDao;

    @Resource
    ReleaseReviewDao releaseReviewDao;

    @Resource
    ReleaseSoftwareBuildDataDao releaseSoftwareBuildDataDao;

    @Value("${security.part1}")
    private String part1;

    /**
     * 刷新当前评审单的构建数据
     *
     * @param reviewId 评审单ID
     * @return DataResult
     */
    @SneakyThrows
    @Override
    public void refreshReleaseSoftwareBuildData(Integer reviewId) {
        logger.info("开始获取构建包构建信息");
        if (Objects.isNull(reviewId)) {
            throw new BusinessException("评审单ID不能为空", 400);
        }
        // 查询发布评审单
        ReleaseReviewEntity reviewEntity = releaseReviewDao.selectById(reviewId);
        if (Objects.isNull(reviewEntity)) {
            throw new BusinessException("未查询到发布评审单信息", 400);
        }
        // 软件包下载途径非华为云OBS
        if (Objects.isNull(reviewEntity.getSoftwareDownloadType())) {
            logger.info("非制品包，不处理");
            return;
        }
        // 1-华为云OBS
        if (!NumberConstant.INTEGER_ONE.equals(reviewEntity.getSoftwareDownloadType())) {
            logger.info("1，不处理");
            return;
        }
        // 发布方式非代码仓发行版或pypi仓库
        if (StringUtils.isBlank(reviewEntity.getReleaseMethod())) {
            logger.info("2，不处理");
            return;
        }
        // 2-代码仓发行版  3-pypi仓库
        List<String> releaseMethods = Arrays.asList(reviewEntity.getReleaseMethod().split(","));
        if (!releaseMethods.contains("2") && !releaseMethods.contains("3")) {
            logger.info("3，不处理");
            return;
        }
        // 查询发布评审病毒扫描详情表
        List<ReleaseReviewVirusScanVo> list = releaseReviewVirusScanDao.querySoftwareListByReviewId(reviewId);
        if (CollectionUtils.isEmpty(list)) {
            throw new BusinessException("未查询到发布评审病毒扫描详情信息", 400);
        }
        // 解析obs桶相关信息
        HwProjectInfoVo hwProjectInfoVo = releaseReviewDao.queryHwProjectInfoVo(reviewEntity.getProjectId());
        if (hwProjectInfoVo == null || hwProjectInfoVo.getAk() == null || hwProjectInfoVo.getSk() == null) {
            throw new BusinessException("未获取到相关的华为云账号信息", 400);
        }
        String accessKey = SecurityUtil.decrypt(hwProjectInfoVo.getAk(), part1);
        String securityKey = SecurityUtil.decrypt(hwProjectInfoVo.getSk(), part1);
        String endpoint = reviewEntity.getObsEndpoint();
        String bucketName = reviewEntity.getObsBucketName();
        if (endpoint == null || bucketName == null) {
            throw new BusinessException("未获取到obs终端节点和桶名称", 400);
        }
        // 解析构建json文件内容
        List<ReleaseSoftwareBuildDataEntity> releaseSoftwareBuildDataEntities = getJsonFileContent(list, accessKey,
            securityKey, endpoint, bucketName);
        logger.info("构建包构建信息获取成功：{}", CollectionUtils.isEmpty(releaseSoftwareBuildDataEntities));
        // 如果有旧数据，就先删除
        long count = releaseSoftwareBuildDataDao.countByReviewId(reviewId);
        if (count > 0) {
            long deleteCount = releaseSoftwareBuildDataDao.deleteByReviewId(reviewId);
            if (deleteCount != count) {
                throw new BusinessException("刷新流水线出包附带文本信息失败", 400);
            }
        }
        // 新增最新的数据
        if (CollectionUtils.isNotEmpty(releaseSoftwareBuildDataEntities)) {
            long insertCount = releaseSoftwareBuildDataDao.insertBatch(releaseSoftwareBuildDataEntities);
            if (insertCount != releaseSoftwareBuildDataEntities.size()) {
                throw new BusinessException("刷新流水线出包附带文本信息失败", 400);
            }
        }
    }

    /**
     * 解析构建json文件内容
     *
     * @param list 软件信息
     * @param accessKey 华为云认证ak
     * @param securityKey 华为云认证sk
     * @param endpoint obs终端节点
     * @param bucketName obs桶名称
     * @return ReleaseSoftwareBuildDataEntity
     */
    @SneakyThrows
    private List<ReleaseSoftwareBuildDataEntity> getJsonFileContent(List<ReleaseReviewVirusScanVo> list,
        String accessKey, String securityKey, String endpoint, String bucketName) {
        List<ReleaseSoftwareBuildDataEntity> releaseSoftwareBuildDataEntities = new ArrayList<>();
        try (ObsClient obsClient = new ObsClient(accessKey, securityKey, endpoint)) {
            // 解析构建的json文件
            for (ReleaseReviewVirusScanVo reviewVirusScanVo : list) {
                List<ReleaseSoftwareBuildDataEntity> lists = new ArrayList<>();
                int reviewId = reviewVirusScanVo.getReviewId(); // 评审单ID
                // 读取json文件
                String fileName = reviewVirusScanVo.getFileName();
                String filePath = reviewVirusScanVo.getFilePath();
                String jsonFilePath = filePath + ".json";
                logger.info("json file {} start download ", jsonFilePath);
                try (InputStream input = obsClient.getObject(bucketName, jsonFilePath).getObjectContent()) {
                    ObjectMapper objectMapper = new ObjectMapper();
                    Map<String, Object> raw = objectMapper.readValue(input,
                        new TypeReference<Map<String, Object>>() { });
                    if (MapUtils.isEmpty(raw)) {
                        logger.warn("file {} json is null", jsonFilePath);
                        continue;
                    }
                    // 解析json文件
                    String sha256Sum = Objects.toString(raw.get("sha256Sum"), "");
                    String buildTime = Objects.toString(raw.get("buildTime"), "");
                    Object repoInfo = raw.get("repoInfo");
                    List<Map<String, String>> repoInfos = new ArrayList<>();
                    if (Objects.nonNull(repoInfo) && repoInfo instanceof List) {
                        repoInfos = (List<Map<String, String>>) repoInfo;
                    }
                    if (CollectionUtils.isEmpty(repoInfos)) {
                        continue;
                    }
                    for (Map<String, String> repoInfoMap : repoInfos) {
                        ReleaseSoftwareBuildDataEntity releaseSoftwareBuildDataEntity
                            = new ReleaseSoftwareBuildDataEntity();
                        releaseSoftwareBuildDataEntity.setReviewId(reviewId);
                        releaseSoftwareBuildDataEntity.setFileName(fileName);
                        releaseSoftwareBuildDataEntity.setFilePath(filePath);
                        releaseSoftwareBuildDataEntity.setSha256Sum(sha256Sum);
                        releaseSoftwareBuildDataEntity.setRepoUrl(Objects.toString(repoInfoMap.get("repoUrl"), ""));
                        releaseSoftwareBuildDataEntity.setRepoBranch(
                            Objects.toString(repoInfoMap.get("repoBranch"), ""));
                        releaseSoftwareBuildDataEntity.setCommitId(Objects.toString(repoInfoMap.get("commitId"), ""));
                        releaseSoftwareBuildDataEntity.setBuildTime(buildTime);
                        lists.add(releaseSoftwareBuildDataEntity);
                    }
                }
                if (CollectionUtils.isEmpty(lists)) {
                    throw new BusinessException("解析构建json文件异常", 400);
                }
                releaseSoftwareBuildDataEntities.addAll(lists);
            }
        } catch (Exception e) {
            logger.error("----- get release software build data error:{} -----", e.getMessage());
            throw new BusinessException("解析构建json异常", 400);
        }
        return releaseSoftwareBuildDataEntities;
    }
}
