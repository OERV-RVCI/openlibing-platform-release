package com.openlibing.platformrelease.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.platformrelease.business.dto.base.ReleaseReviewVirusScanDTO;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewEntity;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewVirusScanEntity;
import com.openlibing.platformrelease.business.enums.ExecuteStatusEnum;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewVirusScanDao;
import com.openlibing.platformrelease.business.service.SafeScanService;
import com.openlibing.platformrelease.business.service.SoftwareDownloadService;
import com.openlibing.platformrelease.common.factory.SoftwareDownloadFactory;
import com.openlibing.platformrelease.common.utils.ConvertUtils;
import com.openlibing.platformrelease.common.utils.ExecCmdUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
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
    @Resource
    private ReleaseReviewVirusScanDao releaseReviewVirusScanDao; // 发布评审单病毒扫描详情

    public static final String LOCAL_FOLDER = "/opt/app/openlibing/scan/";

    /**
     * 病毒扫描
     *
     * @param userId
     * @param projectId
     * @param reviewId
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public DataResult virusScan(String userId, String projectId, Integer reviewId) {
        ReleaseReviewEntity reviewEntity = releaseReviewDao.selectById(reviewId);
        if (reviewEntity == null) {
            return DataResult.failureMessage("发布评审单不存在");
        }

        if (Objects.equals(reviewEntity.getVirusScanStatus(), ExecuteStatusEnum.EXECUTING.getCode())) {
            return DataResult.failureMessage("病毒扫描正在执行中");
        }

        String repoName = reviewEntity.getRepoName();
        Integer runNumber = reviewEntity.getRunNumber();
        if (repoName == null || runNumber == null) {
            return DataResult.failureMessage("仓库不存在");
        }
        String objectAddress = repoName + "/" + runNumber;

        // 更新病毒扫描状态为执行中
        releaseReviewDao.update(
                null,
                new LambdaUpdateWrapper<ReleaseReviewEntity>()
                        .eq(ReleaseReviewEntity::getId, reviewId)
                        .set(ReleaseReviewEntity::getVirusScanStatus, ExecuteStatusEnum.EXECUTING.getCode())
        );

        CompletableFuture.runAsync(() -> performVirusScan(projectId, reviewEntity, reviewId, objectAddress));

        return DataResult.successData(reviewEntity.getId());
    }

    // 病毒扫描
    @Transactional(rollbackFor = Exception.class)
    public void performVirusScan(String projectId, ReleaseReviewEntity reviewEntity, Integer reviewId, String objectAddress) {
        try {
            // 下载软件包
            SoftwareDownloadService downloadService = SoftwareDownloadFactory.getDownloadType(reviewEntity.getSoftwareDownloadType());
            List<String> downloadUrlList = downloadService.softwareDownload(projectId, reviewEntity, LOCAL_FOLDER + projectId + "/");

            // 扫描文件并记录结果
            // 删除发布评审病毒扫描详情表，重新添加
            releaseReviewVirusScanDao.delete(new LambdaQueryWrapper<ReleaseReviewVirusScanEntity>()
                    .eq(ReleaseReviewVirusScanEntity::getReviewId, reviewId));
            for (String downloadUrl : downloadUrlList) {
                String scanDetails = ExecCmdUtil.executeCmd("clamscan " + downloadUrl);
                String scanResult = (StringUtils.isBlank(scanDetails) || !scanDetails.contains(": OK")) ? "failed" : "success";
                String cleanedScanDetails = (scanDetails != null) ? scanDetails.replace(LOCAL_FOLDER + projectId + "/", "") : "";

                ReleaseReviewVirusScanDTO virusScanDTO = ReleaseReviewVirusScanDTO.builder()
                        .reviewId(reviewId)
                        .fileName(downloadUrl.substring(downloadUrl.lastIndexOf('/') + 1))
                        .scanDetails(cleanedScanDetails)
                        .scanResult(scanResult)
                        .build();

                releaseReviewVirusScanDao.insert(ConvertUtils.sourceToTarget(virusScanDTO, ReleaseReviewVirusScanEntity.class));
            }
            // 更新病毒扫描状态为执行成功
            releaseReviewDao.update(
                    null,
                    new LambdaUpdateWrapper<ReleaseReviewEntity>()
                            .eq(ReleaseReviewEntity::getId, reviewId)
                            .set(ReleaseReviewEntity::getVirusScanStatus, ExecuteStatusEnum.SUCCESS.getCode())
            );
        } catch (Exception e) {
            log.error("Virus scan failed", e);
            // 更新病毒扫描状态为失败
            releaseReviewDao.update(
                    null,
                    new LambdaUpdateWrapper<ReleaseReviewEntity>()
                            .eq(ReleaseReviewEntity::getId, reviewId)
                            .set(ReleaseReviewEntity::getVirusScanStatus, ExecuteStatusEnum.FAIL.getCode())
            );
        } finally {
            cleanUpTempFiles(projectId, objectAddress);
        }
    }

    // 删除临时文件
    private void cleanUpTempFiles(String projectId, String objectAddress) {
        try {
            ExecCmdUtil.executeCmd("rm -rf " + LOCAL_FOLDER + projectId + "/" + objectAddress);
        } catch (IOException e) {
            log.error("Failed to delete temporary files", e);
        }
    }

}