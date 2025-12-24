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

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
public class RepoTagDownloadServiceImpl implements SoftwareDownloadService, InitializingBean {
    @Value("${security.part1}")
    private String part1;

    @Autowired
    private ReleaseReviewDao releaseReviewDao;

    @Override
    public List<String> softwareDownload(String projectId, ReleaseReviewEntity reviewEntity, String localFolder) {
        // todo 创建tag
        ProjectCommonAccountInfoEntity projectCommonAccountInfoEntity = releaseReviewDao.queryProjectCommonAccountInfoEntity(projectId);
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
            return List.of(clonePath);
        } catch (IOException e) {
            log.error("download {}/{} failed", gitInfo.getGitUrl(), gitInfo.getGitTagName());
        }
        return Collections.emptyList();
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        SoftwareDownloadFactory.register(SoftwareDownloadTypeEnum.TWO.getCode(),this);
    }
}
