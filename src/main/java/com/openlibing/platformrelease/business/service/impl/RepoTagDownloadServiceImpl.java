/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2025. All rights reserved.
 */

package com.openlibing.platformrelease.business.service.impl;

import com.openlibing.common.security.security.SecurityUtil;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewEntity;
import com.openlibing.platformrelease.business.entity.decision.ProjectCommonAccountInfoEntity;
import com.openlibing.platformrelease.business.enums.SoftwareDownloadTypeEnum;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewDao;
import com.openlibing.platformrelease.business.service.SoftwareDownloadService;
import com.openlibing.platformrelease.common.constants.GlobalConstant;
import com.openlibing.platformrelease.common.factory.SoftwareDownloadFactory;
import com.openlibing.platformrelease.common.utils.GitUtil;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
@Slf4j
public class RepoTagDownloadServiceImpl implements SoftwareDownloadService, InitializingBean {
    @Value("${security.part1}")
    private String part1;

    @Autowired
    private ReleaseReviewDao releaseReviewDao;

    @Override
    public List<String> softwareDownload(String projectId, ReleaseReviewEntity reviewEntity, String localFolder) {
        ProjectCommonAccountInfoEntity projectCommonAccountInfoEntity =
            releaseReviewDao.queryProjectCommonAccountInfoEntity(projectId);
        GitUtil.GitInfo gitInfo = new GitUtil.GitInfo();
        gitInfo.setGitUrl(reviewEntity.getRepoUrl());
        gitInfo.setGitTagName(reviewEntity.getTagName());
        String gitToken = "";
        String gitUserName = "";
        if (reviewEntity.getRepoUrl().contains(GlobalConstant.GITEE)) {
            gitToken = SecurityUtil.decrypt(projectCommonAccountInfoEntity.getGiteeToken(), part1);
            gitUserName = projectCommonAccountInfoEntity.getGiteeLogin();
        } else if (reviewEntity.getRepoUrl().contains(GlobalConstant.GITCODE)) {
            gitToken = SecurityUtil.decrypt(projectCommonAccountInfoEntity.getGitcodeToken(), part1);
            gitUserName = projectCommonAccountInfoEntity.getGitcodeLogin();
        }
        gitInfo.setGitToken(gitToken);
        gitInfo.setGitUserName(gitUserName);

        try {
            String clonePath = GitUtil.gitCloneRepository(localFolder, gitInfo);
            if (zipDirectory(clonePath, clonePath + ".zip")) {
                log.info("file {} zip success", clonePath);
                return List.of(clonePath + ".zip");
            } else {
                // 压缩失败直接返回文件夹路径,进行扫描
                log.warn("file {} zip failed", clonePath);
                return List.of(clonePath);
            }
        } catch (IOException e) {
            log.error("download {}/{} failed", gitInfo.getGitUrl(), gitInfo.getGitTagName());
        }
        return Collections.emptyList();
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        SoftwareDownloadFactory.register(SoftwareDownloadTypeEnum.TWO.getCode(),this);
    }

    private boolean zipDirectory(String sourceFilePath, String zipFilePath) {
        log.info("start zip file {} to {} ", sourceFilePath, zipFilePath);
        Path sourcePath = Paths.get(sourceFilePath);
        // 记录压缩失败文件数量
        AtomicInteger failedCount = new AtomicInteger(0);
        try (ZipOutputStream zipOutputStream = new ZipOutputStream(new FileOutputStream(zipFilePath))) {
            try (Stream<Path> pathStream = Files.walk(sourcePath).filter(path -> !Files.isDirectory(path))) {
                pathStream.forEach(path -> {
                    ZipEntry zipEntry = new ZipEntry(sourcePath.relativize(path).toString());
                    try {
                        zipOutputStream.putNextEntry(zipEntry);
                        Files.copy(path ,zipOutputStream);
                    } catch (IOException e) {
                        failedCount.incrementAndGet();
                        log.error("压缩失败,{}", path);
                    } finally {
                        try {
                            zipOutputStream.closeEntry();
                        } catch (IOException ignore) {
                            log.error("忽略关闭当前file写入zip流中的异常");
                        }
                    }

                });
            }
        } catch (IOException e) {
            log.error("zip file {} failed", sourceFilePath);
            return false;
        }
        // 如果有文件压缩失败，返回false
        if (failedCount.get() > 0) {
            log.warn("zip文件创建完成，但有{}个文件压缩失败", failedCount.get());
            return false;
        }
        return true;
    }
}
