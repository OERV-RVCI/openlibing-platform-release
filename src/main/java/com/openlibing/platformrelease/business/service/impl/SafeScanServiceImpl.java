package com.openlibing.platformrelease.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewEntity;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewVirusScanEntity;
import com.openlibing.platformrelease.business.entity.base.ReleaseSoftwareBuildDataEntity;
import com.openlibing.platformrelease.business.enums.ExecuteStatusEnum;
import com.openlibing.platformrelease.business.enums.SoftwareDownloadTypeEnum;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewVirusScanDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseSoftwareBuildDataDao;
import com.openlibing.platformrelease.business.service.ReleaseSoftwareBuildDataService;
import com.openlibing.platformrelease.business.service.SafeScanService;
import com.openlibing.platformrelease.business.service.SoftwareDownloadService;
import com.openlibing.platformrelease.business.vo.base.ReleaseReviewVirusScanVo;
import com.openlibing.platformrelease.common.constants.GlobalConstant;
import com.openlibing.platformrelease.common.constants.NumberConstant;
import com.openlibing.platformrelease.common.exception.BusinessException;
import com.openlibing.platformrelease.common.factory.SoftwareDownloadFactory;
import com.openlibing.platformrelease.common.job.AutoReviewJobs;
import com.openlibing.platformrelease.common.utils.ExecCmdUtil;
import com.openlibing.platformrelease.common.utils.FileUtil;
import com.openlibing.platformrelease.common.utils.LinuxCommandInjectCheck;
import com.openlibing.platformrelease.common.utils.Sha256Utils;
import com.openlibing.platformrelease.common.utils.StringUtil;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;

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

    @Autowired
    private AutoReviewJobs autoReviewJobs;
    @Autowired
    private ReleaseSoftwareBuildDataDao releaseSoftwareBuildDataDao;

    @Resource
    ReleaseSoftwareBuildDataService releaseSoftwareBuildDataService;

    @Resource
    ReleaseRepoTagHandleServiceImpl releaseRepoTagHandleService;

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
    public DataResult<Integer> virusScan(String userId, String projectId,
        Integer reviewId, ReleaseReviewEntity reviewEntityOld, Boolean promiseVirusScan) {
        ReleaseReviewEntity reviewEntity = releaseReviewDao.selectOne(
                new LambdaQueryWrapper<ReleaseReviewEntity>()
                        .eq(ReleaseReviewEntity::getId, reviewId)
                        .eq(ReleaseReviewEntity::getProjectId, projectId)
        );
        if (reviewEntity == null) {
            return DataResult.failureMessage("发布评审单不存在");
        }

        if (Objects.equals(reviewEntity.getVirusScanStatus(), ExecuteStatusEnum.EXECUTING.getCode())) {
            return DataResult.failureMessage("病毒扫描正在执行中");
        }

        if (promiseVirusScan) {
            // 更新病毒扫描状态为执行中
            releaseReviewDao.update(
                null,
                new LambdaUpdateWrapper<ReleaseReviewEntity>()
                    .eq(ReleaseReviewEntity::getId, reviewId)
                    .set(ReleaseReviewEntity::getVirusScanStatus, ExecuteStatusEnum.EXECUTING.getCode())
            );
        }
        List<ReleaseReviewVirusScanVo> list = releaseReviewVirusScanDao.querySoftwareListByReviewId(reviewId);
        CompletableFuture.runAsync(() ->
            performVirusScan(projectId, reviewEntity, reviewEntityOld, promiseVirusScan, list));

        return DataResult.successData(reviewEntity.getId());
    }

    /**
     * 执行病毒扫描
     *
     * @param projectId
     * @param reviewEntity
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean performVirusScan(String projectId, ReleaseReviewEntity reviewEntity,
        ReleaseReviewEntity reviewEntityOld, Boolean promiseVirusScan, List<ReleaseReviewVirusScanVo> list) {
        Integer reviewId = reviewEntity.getId();
        String localFolder = GlobalConstant.LOCAL_FOLDER + projectId + File.separator + reviewEntity.getProductName()
            + File.separator + reviewEntity.getProductVersion();

        try {
            // 如果为制品包发布，执行获取软件包构建信息
            if(NumberConstant.INTEGER_ONE.equals(reviewEntity.getSoftwareDownloadType())){
                releaseSoftwareBuildDataService.refreshReleaseSoftwareBuildData(reviewEntity, list);
            }

            // 如果为源码包发布，执行打tag
            if (NumberConstant.INTEGER_TWO.equals(reviewEntity.getSoftwareDownloadType())){
                releaseRepoTagHandleService.createAndSubmitTags(reviewEntity, reviewEntityOld);
            }

            // 防止路径穿越校验
            if (!validatePathDir(localFolder, GlobalConstant.LOCAL_FOLDER)) {
                throw new BusinessException("dir check fail", 400);
            }

            if (promiseVirusScan) {
                // 下载软件包
                int downloadType = reviewEntity.getSoftwareDownloadType() == null ?
                    1 : reviewEntity.getSoftwareDownloadType();
                SoftwareDownloadService downloadService = SoftwareDownloadFactory.getDownloadType(downloadType);
                List<String> downloadUrlList = downloadService.softwareDownload(projectId, reviewEntity, localFolder);

                if (CollectionUtils.isEmpty(downloadUrlList)) {
                    log.error("{}软件列表下载为空", reviewEntity.getId());
                    throw new BusinessException("没有可扫描的文件", 400);
                }
                Map<String, ReleaseReviewVirusScanVo> releaseReviewVirusScanVosMapOld = releaseReviewVirusScanDao
                    .querySoftwareListByReviewId(reviewEntity.getId())
                    .stream().collect(Collectors.toMap(ReleaseReviewVirusScanVo::getFileName, Function.identity()));

                // 提前查出列表，防止在循环中频繁请求数据
                HashMap<String, String> fileNameToSha256Sum = getFileSha256SumFromBuildInfo(reviewEntity);

                for (String downloadUrl : downloadUrlList) {
                    // Linux命令注入校验
                    if (!LinuxCommandInjectCheck.checkCommand(downloadUrl)) {
                        throw new BusinessException("command check fail", 400);
                    }
                    // 验证完整性,将完整性结果存入表
                    File file = new File(downloadUrl);
                    sha256Verify result = getSha256Verify(file, fileNameToSha256Sum);

                    String scanDetails = ExecCmdUtil.executeCmd("clamscan -r " + downloadUrl);
                    String scanResult = (StringUtils.isBlank(scanDetails)
                        || !scanDetails.contains(": OK")) ? "fail" : "success";
                    String cleanedScanDetails = (scanDetails != null) ? scanDetails.replace(localFolder, "") : "";
                    // 防止超长存入数据库
                    cleanedScanDetails = StringUtil.truncateByBytesOfUTF8(cleanedScanDetails, 500);

                    // 源码扫描情况下,病毒表存的是文件名称,将压缩后的名字进行转换,要考虑到压缩失败扫描的是文件目录名称
                    String virusScaName = file.getName();
                    if (Objects.equals(reviewEntity.getSoftwareDownloadType(),
                        SoftwareDownloadTypeEnum.TWO.getCode())) {
                        virusScaName = FileUtil.getFileNameWithoutExtFromFileName(file.getName());
                    }
                    Integer releaseReviewVirusScanId = releaseReviewVirusScanVosMapOld.get(virusScaName) != null
                        ? releaseReviewVirusScanVosMapOld.get(virusScaName).getId() : null;

                    releaseReviewVirusScanDao.update(new LambdaUpdateWrapper<ReleaseReviewVirusScanEntity>()
                        .eq(ReleaseReviewVirusScanEntity::getId, releaseReviewVirusScanId)
                        .set(ReleaseReviewVirusScanEntity::getScanDetails, cleanedScanDetails)
                        .set(ReleaseReviewVirusScanEntity::getScanResult, scanResult)
                        .set(ReleaseReviewVirusScanEntity::getIntegrityCheck, result.integrityCheck())
                        .set(ReleaseReviewVirusScanEntity::getSha256Sum, result.fileSha256()));
                }
                // 更新病毒扫描状态为执行成功
                releaseReviewDao.update(
                    null,
                    new LambdaUpdateWrapper<ReleaseReviewEntity>()
                        .eq(ReleaseReviewEntity::getId, reviewId)
                        .set(ReleaseReviewEntity::getVirusScanStatus, ExecuteStatusEnum.SUCCESS.getCode())
                );
            }
            return true;
        } catch (Exception e) {
            log.error("Virus scan failed", e);
            // 更新病毒扫描状态为失败
            releaseReviewDao.update(
                    null,
                    new LambdaUpdateWrapper<ReleaseReviewEntity>()
                            .eq(ReleaseReviewEntity::getId, reviewId)
                            .set(ReleaseReviewEntity::getVirusScanStatus, ExecuteStatusEnum.FAIL.getCode())
            );
            return false;
        } finally {
            try {
                FileUtil.deleteFile(localFolder);
            } catch (Exception e) {
                log.error("删除病毒扫描临时文件夹失败", e);
            }
        }
    }

    @NotNull
    private HashMap<String, String> getFileSha256SumFromBuildInfo(ReleaseReviewEntity reviewEntity) {
        HashMap<String, String> fileNameToSha256Sum = new HashMap<>();
        // 华为云桶下载和选择社区/Pypi发布进行校验sha256值
        if (reviewEntity.getSoftwareDownloadType() != null && reviewEntity.getSoftwareDownloadType() == 1
            && StringUtils.isNotBlank(reviewEntity.getReleaseMethod())
            && (reviewEntity.getReleaseMethod().contains("2")
            || reviewEntity.getReleaseMethod().contains("3"))) {
            List<ReleaseSoftwareBuildDataEntity> buildDataEntities
                = releaseSoftwareBuildDataDao.queryByReviewId(reviewEntity.getId());
            if (!CollectionUtils.isEmpty(buildDataEntities)) {
                for (ReleaseSoftwareBuildDataEntity buildDataEntity : buildDataEntities) {
                    fileNameToSha256Sum.put(buildDataEntity.getFileName(), buildDataEntity.getSha256Sum());
                }
            }
            fileNameToSha256Sum.put("sha256Verify", "true");
        }
        return fileNameToSha256Sum;
    }

    @NotNull
    private static sha256Verify getSha256Verify(File file, HashMap<String, String> fileNameToSha256Sum) {
        if (!"true".equals(fileNameToSha256Sum.get("sha256Verify"))) {
            return new sha256Verify("", "NotVerified");
        }
        String fileSha256 = "";
        try {
            fileSha256 = Sha256Utils.generateFileSha256(file);
        } catch (NoSuchAlgorithmException | IOException e) {
            log.error("文件{} sha256 sum失败", file.getPath());
        }
        String expectedSha256 = fileNameToSha256Sum.get(file.getName());
        boolean integrityCheck = fileSha256.equalsIgnoreCase(expectedSha256);
        return new sha256Verify(fileSha256, integrityCheck ? "success" : "failed");
    }

    private record sha256Verify(String fileSha256, String integrityCheck) { }

    /**
     * 清理临时文件
     *
     * @param deleteFolder
     */
    public void cleanUpTempFiles(String deleteFolder) {
        try {
            // Linux命令注入校验
            if (!LinuxCommandInjectCheck.checkCommand(deleteFolder)) {
                throw new BusinessException("command check fail", 400);
            }
            ExecCmdUtil.executeCmd("rm -rf " + deleteFolder);
        } catch (Exception e) {
            log.error("Failed to delete temporary files", e);
        }
    }

    /**
     * 校验路径是否合法
     *
     * @param path
     * @param tempDirPath
     * @return
     */
    public static Boolean validatePathDir(String path, String tempDirPath) {
        if (System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("")) {
            return true;
        }
        try {
            File dirFile = new File(path);
            return dirFile.getCanonicalPath().startsWith(tempDirPath);
        } catch (IOException e) {
            log.error("Failed to validate path", e);
        }
        return false;
    }

    /**
     * 保存软件包列表
     *
     * @param softwarePackageSet
     * @param reviewEntity
     *
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveSoftwarePackageList(LinkedHashSet<ReleaseReviewVirusScanVo> softwarePackageSet,
        ReleaseReviewEntity reviewEntity, ReleaseReviewEntity reviewEntityOld) {
        List<ReleaseReviewVirusScanVo> softwarePackageList = new ArrayList<>();
        if (NumberConstant.INTEGER_TWO.equals(reviewEntity.getSoftwareDownloadType())) {
            String repoUrl = reviewEntity.getRepoUrl();
            String repo = repoUrl.replace(".git", "");
            ReleaseReviewVirusScanVo softwarePackage = new ReleaseReviewVirusScanVo();
            softwarePackage.setFilePath(repo);
            softwarePackageList.add(softwarePackage);
        } else {
            softwarePackageList = softwarePackageSet.stream().toList();
            if (ExecuteStatusEnum.SUCCESS.getCode().equals(reviewEntityOld.getVirusScanStatus()) ) {
                List<ReleaseReviewVirusScanEntity> existingRecords = releaseReviewVirusScanDao.selectList(
                    new LambdaQueryWrapper<ReleaseReviewVirusScanEntity>()
                        .eq(ReleaseReviewVirusScanEntity::getReviewId, reviewEntity.getId())
                );
                List<String> filePathList = softwarePackageSet.stream()
                    .map(ReleaseReviewVirusScanVo::getFilePath)
                    .toList();
                LinkedHashSet<ReleaseReviewVirusScanEntity> existingRecordsSet =  new LinkedHashSet<>(existingRecords);
                List<String> existingFilePathList = existingRecordsSet.stream()
                    .map(ReleaseReviewVirusScanEntity::getFilePath)
                    .toList();
                // 2.1 软件包前后一致，则删除所有记录，重新保存软件包并执行病毒扫描
                if (filePathList.equals(existingFilePathList)) {
                    return;
                }
            }
        }
        if (!CollectionUtils.isEmpty(softwarePackageList)) {
            releaseReviewVirusScanDao.delete(new LambdaQueryWrapper<ReleaseReviewVirusScanEntity>()
                .eq(ReleaseReviewVirusScanEntity::getReviewId, reviewEntity.getId()));
        }
        for (ReleaseReviewVirusScanVo softwarePackage : softwarePackageList) {
            String filePath = softwarePackage.getFilePath();
            String fileName = filePath.substring(filePath.lastIndexOf('/') + 1);
            ReleaseReviewVirusScanEntity releaseReviewVirusScanEntity = new ReleaseReviewVirusScanEntity();
            releaseReviewVirusScanEntity.setReviewId(reviewEntity.getId());
            releaseReviewVirusScanEntity.setFileName(fileName);
            releaseReviewVirusScanEntity.setFilePath(filePath);
            releaseReviewVirusScanEntity.setContentLength(softwarePackage.getContentLength());
            releaseReviewVirusScanEntity.setLastModified(softwarePackage.getLastModified());
            releaseReviewVirusScanDao.insert(releaseReviewVirusScanEntity);
        }

    }

}