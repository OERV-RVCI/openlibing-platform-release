/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.business.service.impl;

import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.common.security.security.SecurityUtil;
import com.openlibing.platformrelease.business.dto.decison.ReleaseDecisionDTO;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewEntity;
import com.openlibing.platformrelease.business.enums.ReleaseStatus;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewDao;
import com.openlibing.platformrelease.business.mapper.config.ReleaseCentralRepoInfoDao;
import com.openlibing.platformrelease.business.service.PyPiUploadService;
import com.openlibing.platformrelease.common.job.AutoReviewJobs;
import com.openlibing.platformrelease.common.utils.FileUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReleaseDecisionServiceImplTest {

    @InjectMocks
    private ReleaseDecisionServiceImpl releaseDecisionService;

    @Mock
    private ReleaseReviewDao releaseReviewDao;

    @Mock
    private SafeScanServiceImpl safeScanServiceImpl;

    @Mock
    private AutoReviewJobs autoReviewJobs;

    @Mock
    private PyPiUploadService pyPiUploadService;

    @Mock
    private ReleaseCentralRepoInfoDao releaseCentralRepoInfoDao;

    @Mock
    private ReleaseRepoTagHandleServiceImpl releaseRepoTagHandleService;

    private MockedStatic<SecurityUtil> mockedSecurityUtil;
    private MockedStatic<FileUtil> mockedFileUtil;

    @BeforeEach
    void setUp() {
        mockedSecurityUtil = mockStatic(SecurityUtil.class);
        mockedFileUtil = mockStatic(FileUtil.class);
        ReflectionTestUtils.setField(releaseDecisionService, "part1", "testPart1");
        ReflectionTestUtils.setField(releaseDecisionService, "HW_CLOUD_URL_PREFIX", "https://api");
        ReflectionTestUtils.setField(releaseDecisionService, "OPENUBMC_RELEASE_REPO_URL", "https://repo.openubmc.org");
        ReflectionTestUtils.setField(releaseDecisionService, "GITEE_URL_PREFIX", "https://gitee.com/api/v5/");
        ReflectionTestUtils.setField(releaseDecisionService, "GITCODE_URL_PREFIX", "https://gitcode.net/api/v5/");
    }

    @AfterEach
    void tearDown() {
        mockedSecurityUtil.close();
        mockedFileUtil.close();
    }


    @Test
    void testReleaseDecision_ReviewNotFound() {
        String userId = "1";
        String projectId = "project1";
        ReleaseDecisionDTO dto = new ReleaseDecisionDTO();
        dto.setReviewId(1);

        when(releaseReviewDao.selectOne(any())).thenReturn(null);

        DataResult<Integer> result = releaseDecisionService.releaseDecision(userId, projectId, dto);

        assertFalse(result.ok());
        assertEquals("发布评审单不存在", result.getMsg());
    }

    @Test
    void testReleaseDecision_InvalidStatus() {
        String userId = "1";
        String projectId = "project1";
        ReleaseDecisionDTO dto = new ReleaseDecisionDTO();
        dto.setReviewId(1);

        ReleaseReviewEntity reviewEntity = new ReleaseReviewEntity();
        reviewEntity.setId(1);
        reviewEntity.setProjectId(projectId);
        reviewEntity.setReviewStatus(ReleaseStatus.SAVE.code); // 草稿状态，不允许发布

        when(releaseReviewDao.selectOne(any())).thenReturn(reviewEntity);

        DataResult<Integer> result = releaseDecisionService.releaseDecision(userId, projectId, dto);

        assertFalse(result.ok());
        assertEquals("发布评审单当前状态无法发布", result.getMsg());
    }

    @Test
    void testReleaseDecision_NoPermission() {
        String userId = "1";
        String projectId = "project1";
        ReleaseDecisionDTO dto = new ReleaseDecisionDTO();
        dto.setReviewId(1);

        ReleaseReviewEntity reviewEntity = new ReleaseReviewEntity();
        reviewEntity.setId(1);
        reviewEntity.setProjectId(projectId);
        reviewEntity.setReviewStatus(ReleaseStatus.IN_SIGNED.code);

        when(releaseReviewDao.selectOne(any())).thenReturn(reviewEntity);
        when(releaseReviewDao.queryHasPermissions(userId, projectId, "project_manager")).thenReturn(false);

        DataResult<Integer> result = releaseDecisionService.releaseDecision(userId, projectId, dto);

        assertFalse(result.ok());
        assertEquals("您不是该发布评审单的发布决策角色，无权限操作", result.getMsg());
    }

}

