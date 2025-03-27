package com.openlibing.business.service.impl;

import com.openlibing.business.entity.base.ReleaseReviewEntity;
import com.openlibing.business.mapper.base.ReleaseReviewDao;
import com.openlibing.business.service.SafeScanService;
import com.openlibing.business.service.SoftwareDownloadService;
import com.openlibing.common.domain.DataResult;
import com.openlibing.common.factory.SoftwareDownloadFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Description: 安全扫描
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
@Slf4j
@Service
public class SafeScanServiceImpl implements SafeScanService {

    @Resource
    private ReleaseReviewDao releaseReviewDao;// 发布评审单

    /**
     * 病毒扫描
     * @param userId
     * @param projectId
     * @param reviewId
     * @return
     */
    @Override
    public DataResult virusScan(String userId, String projectId, String reviewId) {
        ReleaseReviewEntity reviewEntity = releaseReviewDao.selectById(reviewId);
        if (reviewEntity == null) {
            return DataResult.failure("发布评审单不存在");
        }

        CompletableFuture.runAsync(() -> {
            // 下载软件包
            SoftwareDownloadService downloadService = SoftwareDownloadFactory.getDownloadType(reviewEntity.getSoftwareDownloadType());
            List<String> downloadUrlList = downloadService.softwareDownload(projectId, reviewEntity);
            // 病毒扫描
        });

        return DataResult.success(reviewEntity.getId());
    }
}