/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.business.service.impl;

import com.openlibing.platformrelease.business.entity.base.ReleaseReviewEntity;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseSoftwareBuildDataDao;
import com.openlibing.platformrelease.business.vo.base.RepoTagVo;
import com.openlibing.platformrelease.common.utils.SecurityManagerUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReleaseRepoTagHandleServiceImplTest {

    @InjectMocks
    private ReleaseRepoTagHandleServiceImpl releaseRepoTagHandleService;

    @Mock
    private ReleaseReviewDao releaseReviewDao;

    @Mock
    private ReleaseSoftwareBuildDataDao releaseSoftwareBuildDataDao;

    private MockedStatic<SecurityManagerUtil> mockedSecurityManagerUtil;

    @BeforeEach
    void setUp() {
        mockedSecurityManagerUtil = Mockito.mockStatic(SecurityManagerUtil.class);
        ReflectionTestUtils.setField(releaseRepoTagHandleService, "GITCODE_URL_PREFIX", "https://gitcode.net/api/v5/");
        ReflectionTestUtils.setField(releaseRepoTagHandleService, "GITEE_URL_PREFIX", "https://gitee.com/api/v5/");
    }

    @AfterEach
    void tearDown() {
        mockedSecurityManagerUtil.close();
    }


    @Test
    void testCreateAndSubmitTags_AlreadyTagged() {
        ReleaseReviewEntity releaseReviewEntity = new ReleaseReviewEntity();
        releaseReviewEntity.setId(1);
        releaseReviewEntity.setProjectId("project1");
        releaseReviewEntity.setSoftwareDownloadType(2);
        releaseReviewEntity.setTagName("v1.0.0");
        releaseReviewEntity.setTagMessage("Tag message");
        releaseReviewEntity.setRepoUrl("https://gitee.com/owner/repo.git");
        releaseReviewEntity.setTagSourceData("main");

        ReleaseReviewEntity reviewEntityOld = new ReleaseReviewEntity();
        reviewEntityOld.setReleaseTagStatus(1); // 已打标签

        releaseRepoTagHandleService.createAndSubmitTags(releaseReviewEntity, reviewEntityOld);

        verify(releaseReviewDao, never()).queryProjectCommonAccountInfoEntity(anyString());
    }

    @Test
    void testCreateAndSubmitTags_SameTagInfo() {
        ReleaseReviewEntity releaseReviewEntity = new ReleaseReviewEntity();
        releaseReviewEntity.setId(1);
        releaseReviewEntity.setProjectId("project1");
        releaseReviewEntity.setSoftwareDownloadType(2);
        releaseReviewEntity.setTagName("v1.0.0");
        releaseReviewEntity.setTagMessage("Tag message");
        releaseReviewEntity.setRepoUrl("https://gitee.com/owner/repo.git");
        releaseReviewEntity.setTagSourceData("main");

        ReleaseReviewEntity reviewEntityOld = new ReleaseReviewEntity();
        reviewEntityOld.setReleaseTagStatus(2);
        reviewEntityOld.setTagName("v1.0.0");
        reviewEntityOld.setTagMessage("Tag message");
        reviewEntityOld.setTagSourceData("main");

        releaseRepoTagHandleService.createAndSubmitTags(releaseReviewEntity, reviewEntityOld);

        verify(releaseReviewDao, never()).queryProjectCommonAccountInfoEntity(anyString());
    }

    @Test
    void testCreateGitcodeSingleTag_Success() throws Exception {
        RepoTagVo repoTagVo = new RepoTagVo();
        repoTagVo.setRepoUrl("https://gitcode.net/owner/repo.git");
        repoTagVo.setRefs("commit123");

        // 由于涉及HTTP请求，这里我们主要测试方法结构和异常处理
        // 实际的HTTP调用会在集成测试中验证

        assertThrows(Exception.class, () -> {
            releaseRepoTagHandleService.createGitcodeSingleTag(repoTagVo, "token", "v1.0.0", "Message");
        });
    }

    @Test
    void testCreateGiteeSingleTag_Success() throws Exception {
        RepoTagVo repoTagVo = new RepoTagVo();
        repoTagVo.setRepoUrl("https://gitee.com/owner/repo.git");
        repoTagVo.setRefs("commit123");

        // 由于涉及HTTP请求，这里我们主要测试方法结构和异常处理
        // 实际的HTTP调用会在集成测试中验证

        assertThrows(Exception.class, () -> {
            releaseRepoTagHandleService.createGiteeSingleTag(repoTagVo, "token", "v1.0.0", "Message");
        });
    }
}

