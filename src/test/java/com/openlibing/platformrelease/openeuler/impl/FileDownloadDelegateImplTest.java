/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.impl;

import com.openlibing.platformrelease.common.utils.GitPlatformUtil;
import com.openlibing.platformrelease.openeuler.entity.model.*;
import com.openlibing.platformrelease.openeuler.entity.po.GiteeRepoPermissionPO;
import com.openlibing.platformrelease.openeuler.entity.po.JenkinsJobConfig;
import com.openlibing.platformrelease.openeuler.enums.SundryConstantName;
import com.openlibing.platformrelease.openeuler.file.FileResponse;
import com.openlibing.platformrelease.openeuler.operation.GiteeRepoOperation;
import com.openlibing.platformrelease.openeuler.operation.OpenEulerJenkinsOperation;
import com.openlibing.platformrelease.openeuler.operation.PublishReviewOperation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FileDownloadDelegateImplTest {

    @InjectMocks
    private FileDownloadDelegateImpl fileDownloadDelegate;

    @Mock
    private PublishReviewOperation publishReviewOperation;

    @Mock
    private OpenEulerJenkinsOperation openEulerJenkinsOperation;

    @Mock
    private PublishreviewDelegateImpl publishreviewDelegate;

    @Mock
    private GiteeRepoOperation giteeRepoOperation;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testReviewDetailDownload_Success() {
        // 准备测试数据
        String reviewId = "1";
        String userId = "user1";
        ReviewInfoModel reviewInfo = new ReviewInfoModel();
        reviewInfo.setId(reviewId);
        reviewInfo.setVersionNum("22.03_LTS_SP1");
        reviewInfo.setPublishResult("成功");
        reviewInfo.setCreatorName("testUser");
        reviewInfo.setMainReviewer("reviewer1");
        reviewInfo.setReviewerContent("同意发布");

        // 模拟依赖方法
        when(publishReviewOperation.queryReviewInfoByReviewId(reviewId)).thenReturn(reviewInfo);

        // 模拟 Gitee 数据
        List<GiteeRepoPermissionPO> giteeUsers = new ArrayList<>();
        GiteeRepoPermissionPO giteeUser = new GiteeRepoPermissionPO();
        giteeUser.setUserName("reviewerName");
        giteeUsers.add(giteeUser);
        when(giteeRepoOperation.findGiteeById("reviewer1")).thenReturn(giteeUsers);

        // 模拟 CVE 和 bugfix 数据
        Map<String, List<CveAndBugfixModel>> cveBugfixMap = new HashMap<>();
        cveBugfixMap.put("cve", new ArrayList<>());
        cveBugfixMap.put("bugfix", new ArrayList<>());
        when(openEulerJenkinsOperation.queryAllCveAndBugfix(reviewId)).thenReturn(cveBugfixMap);

        // 模拟 repo 数据
        when(openEulerJenkinsOperation.queryTestingRepoInfo(reviewId)).thenReturn(new ArrayList<>());

        // 模拟评审领域数据
        when(publishreviewDelegate.queryReviewFields(reviewId)).thenReturn(new ArrayList<>());

        // 执行测试
        FileResponse result = fileDownloadDelegate.reviewDetailDownload(reviewId, userId);

        // 验证结果
        assertNotNull(result);
        assertEquals("22.03_LTS_SP1评审详情.md", result.getFilename());
    }

    @Test
    void testReviewDetailDownload_PublishNotSuccess() {
        // 准备测试数据
        String reviewId = "1";
        String userId = "user1";
        ReviewInfoModel reviewInfo = new ReviewInfoModel();
        reviewInfo.setId(reviewId);
        reviewInfo.setVersionNum("22.03_LTS_SP1");
        reviewInfo.setPublishResult("失败");

        // 模拟依赖方法
        when(publishReviewOperation.queryReviewInfoByReviewId(reviewId)).thenReturn(reviewInfo);

        // 执行测试
        FileResponse result = fileDownloadDelegate.reviewDetailDownload(reviewId, userId);

        // 验证结果
        assertNotNull(result);
        assertEquals("22.03_LTS_SP1评审详情.md", result.getFilename());
    }

    @Test
    void testBuildOpenEulerPublishBulletin_Success() {
        // 准备测试数据
        ReviewInfoModel reviewInfo = new ReviewInfoModel();
        reviewInfo.setId("1");
        reviewInfo.setVersionNum("22.03_LTS_SP1");

        // 模拟 CVE 和 bugfix 数据
        Map<String, List<CveAndBugfixModel>> cveBugfixMap = new HashMap<>();
        cveBugfixMap.put("cve", new ArrayList<>());
        cveBugfixMap.put("bugfix", new ArrayList<>());
        when(openEulerJenkinsOperation.queryAllCveAndBugfix("1")).thenReturn(cveBugfixMap);

        // 模拟 repo 数据
        when(openEulerJenkinsOperation.queryTestingRepoInfo("1")).thenReturn(new ArrayList<>());

        // 模拟 Jenkins 配置
        JenkinsJobConfig cveConfig = new JenkinsJobConfig();
        cveConfig.setJenkinsUrl("http://jenkins.example.com/cve");
        JenkinsJobConfig repoConfig = new JenkinsJobConfig();
        repoConfig.setJenkinsUrl("http://jenkins.example.com/repo");
        when(openEulerJenkinsOperation.queryJobConfigByJobName("release-email-url-prefix")).thenReturn(cveConfig);
        when(openEulerJenkinsOperation.queryJobConfigByJobName("openeuler-transfer-test-email")).thenReturn(repoConfig);

        // 模拟 GitPlatformUtil
        try (MockedStatic<GitPlatformUtil> mockedGitPlatformUtil = mockStatic(GitPlatformUtil.class)) {
            mockedGitPlatformUtil.when(() -> GitPlatformUtil.getPublicNetworkAddress(SundryConstantName.OPENEULER_REPO_KEY))
                    .thenReturn("http://repo.example.com/");
            mockedGitPlatformUtil.when(() -> GitPlatformUtil.getPublicNetworkAddress(SundryConstantName.BUILD_OPENEULER_KEY))
                    .thenReturn("http://build.example.com/");

            // 执行测试
            byte[] result = fileDownloadDelegate.buildOpenEulerPublishBulletin(reviewInfo);

            // 验证结果
            assertNotNull(result);
            assertTrue(result.length > 0);
        }
    }

    @Test
    void testBuildOpenEulerPublishBulletin_TemplateMissing() {
        // 准备测试数据
        ReviewInfoModel reviewInfo = new ReviewInfoModel();
        reviewInfo.setId("1");
        reviewInfo.setVersionNum("22.03_LTS_SP1");

        // 模拟 CVE 和 bugfix 数据
        Map<String, List<CveAndBugfixModel>> cveBugfixMap = new HashMap<>();
        cveBugfixMap.put("cve", new ArrayList<>());
        cveBugfixMap.put("bugfix", new ArrayList<>());
        when(openEulerJenkinsOperation.queryAllCveAndBugfix("1")).thenReturn(cveBugfixMap);

        // 模拟 repo 数据
        when(openEulerJenkinsOperation.queryTestingRepoInfo("1")).thenReturn(new ArrayList<>());

        // 模拟 Jenkins 配置
        JenkinsJobConfig cveConfig = new JenkinsJobConfig();
        cveConfig.setJenkinsUrl("http://jenkins.example.com/cve");
        JenkinsJobConfig repoConfig = new JenkinsJobConfig();
        repoConfig.setJenkinsUrl("http://jenkins.example.com/repo");
        when(openEulerJenkinsOperation.queryJobConfigByJobName("release-email-url-prefix")).thenReturn(cveConfig);
        when(openEulerJenkinsOperation.queryJobConfigByJobName("openeuler-transfer-test-email")).thenReturn(repoConfig);

        // 执行测试
        byte[] result = fileDownloadDelegate.buildOpenEulerPublishBulletin(reviewInfo);

        // 验证结果
        assertNotNull(result);
    }

    @Test
    void testBuildOpenEulerReviewDetail_Success() {
        // 准备测试数据
        ReviewInfoModel reviewInfo = new ReviewInfoModel();
        reviewInfo.setId("1");
        reviewInfo.setVersionNum("22.03_LTS_SP1");
        reviewInfo.setCreatorName("testUser");
        reviewInfo.setMainReviewer("reviewer1");
        reviewInfo.setReviewerContent("同意发布");

        // 模拟 Gitee 数据
        List<GiteeRepoPermissionPO> giteeUsers = new ArrayList<>();
        GiteeRepoPermissionPO giteeUser = new GiteeRepoPermissionPO();
        giteeUser.setUserName("reviewerName");
        giteeUsers.add(giteeUser);
        when(giteeRepoOperation.findGiteeById("reviewer1")).thenReturn(giteeUsers);

        // 模拟 CVE 和 bugfix 数据
        Map<String, List<CveAndBugfixModel>> cveBugfixMap = new HashMap<>();
        cveBugfixMap.put("cve", new ArrayList<>());
        cveBugfixMap.put("bugfix", new ArrayList<>());
        when(openEulerJenkinsOperation.queryAllCveAndBugfix("1")).thenReturn(cveBugfixMap);

        // 模拟 repo 数据
        when(openEulerJenkinsOperation.queryTestingRepoInfo("1")).thenReturn(new ArrayList<>());

        // 模拟评审领域数据
        when(publishreviewDelegate.queryReviewFields("1")).thenReturn(new ArrayList<>());

        // 执行测试
        byte[] result = fileDownloadDelegate.buildOpenEulerReviewDetail(reviewInfo);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.length > 0);
    }

    @Test
    void testBuildOpenEulerReviewDetail_TemplateMissing() {
        // 准备测试数据
        ReviewInfoModel reviewInfo = new ReviewInfoModel();
        reviewInfo.setId("1");
        reviewInfo.setVersionNum("22.03_LTS_SP1");
        reviewInfo.setCreatorName("testUser");
        reviewInfo.setMainReviewer("reviewer1");
        reviewInfo.setReviewerContent("同意发布");

        // 模拟 Gitee 数据
        List<GiteeRepoPermissionPO> giteeUsers = new ArrayList<>();
        GiteeRepoPermissionPO giteeUser = new GiteeRepoPermissionPO();
        giteeUser.setUserName("reviewerName");
        giteeUsers.add(giteeUser);
        when(giteeRepoOperation.findGiteeById("reviewer1")).thenReturn(giteeUsers);

        // 模拟 CVE 和 bugfix 数据
        Map<String, List<CveAndBugfixModel>> cveBugfixMap = new HashMap<>();
        cveBugfixMap.put("cve", new ArrayList<>());
        cveBugfixMap.put("bugfix", new ArrayList<>());
        when(openEulerJenkinsOperation.queryAllCveAndBugfix("1")).thenReturn(cveBugfixMap);

        // 模拟 repo 数据
        when(openEulerJenkinsOperation.queryTestingRepoInfo("1")).thenReturn(new ArrayList<>());

        // 模拟评审领域数据
        when(publishreviewDelegate.queryReviewFields("1")).thenReturn(new ArrayList<>());

        // 执行测试
        byte[] result = fileDownloadDelegate.buildOpenEulerReviewDetail(reviewInfo);

        // 验证结果
        assertNotNull(result);
    }
}
