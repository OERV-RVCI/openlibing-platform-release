package com.openlibing.platformrelease.business.service.impl;

import com.obs.services.ObsClient;
import com.obs.services.model.ListObjectsRequest;
import com.obs.services.model.ObjectListing;
import com.obs.services.model.ObsObject;
import com.openlibing.common.security.security.SecurityUtil;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewEntity;
import com.openlibing.platformrelease.business.enums.SoftwareDownloadTypeEnum;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewDao;
import com.openlibing.platformrelease.business.service.SoftwareDownloadService;
import com.openlibing.platformrelease.business.vo.config.HwProjectInfoVo;
import com.openlibing.platformrelease.common.factory.SoftwareDownloadFactory;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Description: 策略模式+工厂模式执行下载软件包
 * Description: 华为云OBS
 *
 * @author lzl
 * @since 2025-03-26 09:36
 */
@Slf4j
@Service
public class SoftwareObsDownloadServiceImpl implements SoftwareDownloadService, InitializingBean {

    @Value("${security.part1}")
    private String part1;

    @Resource
    private ReleaseReviewDao releaseReviewDao;// 发布评审单

    /**
     * 初始化
     */
    @Override
    public void afterPropertiesSet() {
        SoftwareDownloadFactory.register(SoftwareDownloadTypeEnum.ONE.getCode(),this);
    }


    /**
     * 华为云OBS下载软件包
     * @param projectId
     * @param reviewEntity
     * @return
     */
    @Override
    public List<String> softwareDownload(String projectId, ReleaseReviewEntity reviewEntity, String localFolder) {
        try {
            HwProjectInfoVo hwProjectInfoVo = releaseReviewDao.queryHwProjectInfoVo(projectId);
            if (hwProjectInfoVo == null || hwProjectInfoVo.getAk() == null || hwProjectInfoVo.getSk() == null) {
                log.error("Failed to retrieve project info for projectId: {}", projectId);
                return Collections.emptyList();
            }
            String accessKey = SecurityUtil.decrypt(hwProjectInfoVo.getAk(), part1);
            String securityKey = SecurityUtil.decrypt(hwProjectInfoVo.getSk(), part1);

            String endpoint = reviewEntity.getObsEndpoint();
            String bucketName = reviewEntity.getObsBucketName();
            String repoName = reviewEntity.getRepoName();
            Integer runNumber = reviewEntity.getRunNumber();
            if (endpoint == null || bucketName == null || repoName == null || runNumber == null) {
                log.error("Invalid endpoint, bucketName, repoName, or runNumber for projectId: {}", projectId);
                return Collections.emptyList();
            }

            // 获取obs软件包路径
            String objectAddress = repoName + File.separator + runNumber + File.separator;
            if (StringUtils.isNotBlank(reviewEntity.getReviewTag())) {
                String reviewTag = reviewEntity.getReviewTag();
                // 处理分隔符
                if (reviewTag.startsWith(File.separator)) {
                    reviewTag = reviewTag.substring(1);
                }
                if (!reviewTag.endsWith(File.separator)) {
                    reviewTag += File.separator;
                }

                objectAddress = reviewTag;
            }
            return downloadFolder(accessKey, securityKey, endpoint, bucketName, objectAddress, localFolder);
        } catch (Exception e) {
            log.error("Failed to download software", e);
            return Collections.emptyList();
        }
    }

    // 华为云OBS下载软件包
    private List<String> downloadFolder(String accessKey, String securityKey, String endpoint, String bucketName, String objectAddress, String localFolder) {
        if (accessKey == null || securityKey == null || endpoint == null || bucketName == null || objectAddress == null) {
            log.error("Invalid parameters in downloadFolder");
            return Collections.emptyList();
        }

        List<String> downloadPathList = new ArrayList<>();
        try (ObsClient obsClient = new ObsClient(accessKey, securityKey, endpoint)) {
            ListObjectsRequest listRequest = new ListObjectsRequest(bucketName);
            listRequest.setPrefix(objectAddress); // 设置前缀为文件夹路径
            listRequest.setDelimiter("/"); // 设置分隔符为文件夹分隔符

            ObjectListing objectListing = obsClient.listObjects(listRequest);

            for (ObsObject obsObject : objectListing.getObjects()) {
                String objectKey = obsObject.getObjectKey();
                log.info("objectKey: {}", objectKey);

                if (StringUtils.isEmpty(objectKey) || objectKey.endsWith("/")) {
                    continue; // 跳过无效或文件夹对象
                }

                // 提取文件名，不保留原有目录结构
                Path objectPath = Paths.get(objectKey);
                Path fileNamePath = objectPath.getFileName();
                if (fileNamePath == null) {
                    log.warn("Invalid object key format: {}", objectKey);
                    continue;
                }
                String fileName = fileNamePath.toString();
                Path localFilePath = Paths.get(localFolder, fileName);

                try {
                    Files.createDirectories(localFilePath.getParent()); // 确保目录存在
                    try (InputStream input = obsClient.getObject(bucketName, objectKey).getObjectContent();
                         OutputStream output = Files.newOutputStream(localFilePath, StandardOpenOption.CREATE_NEW)) {
                        byte[] buffer = new byte[8192]; // 调整缓冲区大小以提高性能
                        int len;
                        while ((len = input.read(buffer)) != -1) {
                            output.write(buffer, 0, len);
                        }
                        downloadPathList.add(localFilePath.toString());
                        log.info("Downloaded file: {}", localFilePath);
                    }
                } catch (IOException e) {
                    log.error("Failed to download file: {} from bucket: {}", objectKey, bucketName, e);
                }
            }
        } catch (Exception e) {
            log.error("Failed to download folder from bucket: {}, error: {}", bucketName, e.getMessage(), e);
        }
        return downloadPathList;
    }

}