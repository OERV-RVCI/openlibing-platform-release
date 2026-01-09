/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.impl;

import com.openlibing.common.security.security.SecurityUtil;
import com.openlibing.platformrelease.common.utils.HttpRequestUtil;
import com.openlibing.platformrelease.common.utils.GitPlatformUtil;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.*;
import com.openlibing.platformrelease.openeuler.entity.model.JenkinsJobExecStatusModel;
import com.openlibing.platformrelease.openeuler.entity.po.JenkinsJobConfig;
import com.openlibing.platformrelease.openeuler.entity.po.PublishConfig;
import com.openlibing.platformrelease.openeuler.enums.JobStatus;
import com.openlibing.platformrelease.openeuler.enums.SundryConstantName;
import com.openlibing.platformrelease.openeuler.operation.OpenEulerJenkinsOperation;
import com.openlibing.platformrelease.openeuler.operation.PlatformReleaseOperation;
import com.openlibing.platformrelease.openeuler.operation.PublishReviewOperation;
import com.openlibing.platformrelease.openeuler.operation.ReleaseConfigurationOperation;
import com.openlibing.platformrelease.openeuler.taskhandler.PublishVerifyTask;

import okhttp3.MediaType;
import okhttp3.Response;
import okio.BufferedSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.client.RestTemplate;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class PlatformreleaseDelegateImplTest {

    private PlatformreleaseDelegateImpl platformreleaseDelegate;

    @Mock
    private PlatformReleaseOperation platformReleaseOperation;
    @Mock
    private ExportDelegateImpl exportDelegate;
    @Mock
    private PublishReviewOperation publishReviewOperation;
    @Mock
    private OpenEulerJenkinsOperation openEulerJenkinsOperation;
    @Mock
    private PublishreviewDelegateImpl publishreviewDelegateImpl;
    @Mock
    private OpeneulerjenkinsDelegateImpl openeulerjenkinsDelegateImpl;
    @Mock
    private ReleaseConfigurationOperation releaseConfigurationOperation;
    @Mock
    private PublishVerifyTask publishVerifyTask;
    @Mock
    private ThreadPoolTaskExecutor publishTaskExecutor;
    @Mock
    private RestTemplate restTemplate;
    @Mock
    private Response mockResponse;
    @Mock
    private InputStream mockInputStream;

    @BeforeEach
    public void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        platformreleaseDelegate = new PlatformreleaseDelegateImpl();

        // 使用反射设置私有属性
        setPrivateField(platformreleaseDelegate, "platformReleaseOperation", platformReleaseOperation);
        setPrivateField(platformreleaseDelegate, "exportDelegate", exportDelegate);
        setPrivateField(platformreleaseDelegate, "publishReviewOperation", publishReviewOperation);
        setPrivateField(platformreleaseDelegate, "openEulerJenkinsOperation", openEulerJenkinsOperation);
        setPrivateField(platformreleaseDelegate, "publishreviewDelegateImpl", publishreviewDelegateImpl);
        setPrivateField(platformreleaseDelegate, "openeulerjenkinsDelegateImpl", openeulerjenkinsDelegateImpl);
        setPrivateField(platformreleaseDelegate, "releaseConfigurationOperation", releaseConfigurationOperation);
        setPrivateField(platformreleaseDelegate, "publishVerifyTask", publishVerifyTask);
        setPrivateField(platformreleaseDelegate, "publishTaskExecutor", publishTaskExecutor);

        // 设置@Value注解的属性
        setPrivateField(platformreleaseDelegate, "environment", "dev");
        setPrivateField(platformreleaseDelegate, "transferTestEmailAccount", "test@example.com");
        setPrivateField(platformreleaseDelegate, "verificationServiceProductionToken", "token");
        setPrivateField(platformreleaseDelegate, "releaseEmailCount", "10");
        setPrivateField(platformreleaseDelegate, "updatePlatform", SundryConstantName.GITEE_KEY);
        setPrivateField(platformreleaseDelegate, "openlibingCIGitCodeToken", "token1");
        setPrivateField(platformreleaseDelegate, "openlibingBotGiteeToken", "token2");
        setPrivateField(platformreleaseDelegate, "part1", "part1");
    }

    /**
     * 使用反射设置私有字段
     */
    private void setPrivateField(Object object, String fieldName, Object value) throws Exception {
        Field field = object.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(object, value);
    }

    /**
     * 测试 startModule 方法 - 无权限场景
     */
    @Test
    public void testStartModule_NoPermission() {
        // 准备测试数据
        String reviewId = "1";
        String userId = "user1";
        ReviewInfoModel reviewInfo = new ReviewInfoModel();
        reviewInfo.setCreatorId("user2");

        // 模拟依赖方法调用
        when(publishReviewOperation.queryReviewInfoByReviewId(reviewId)).thenReturn(reviewInfo);

        // 调用方法
        MultiResponse response = platformreleaseDelegate.startModule(reviewId, userId);

        // 验证结果
        assertEquals(400, response.getCode());
        assertEquals("Modification failed, no permission", response.getMessage());
    }

    /**
     * 测试 startModule 方法 - 执行中场景
     */
    @Test
    public void testStartModule_Executing() {
        // 准备测试数据
        String reviewId = "1";
        String userId = "user1";
        ReviewInfoModel reviewInfo = new ReviewInfoModel();
        reviewInfo.setCreatorId(userId);
        reviewInfo.setVersionNum("22.03_update20230101");
        JenkinsJobExecStatusModel jobExecStatus = new JenkinsJobExecStatusModel();
        jobExecStatus.setStartModule(JobStatus.EXECUTING);

        // 模拟依赖方法调用
        when(publishReviewOperation.queryReviewInfoByReviewId(reviewId)).thenReturn(reviewInfo);
        when(openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId)).thenReturn(jobExecStatus);

        // 调用方法
        MultiResponse response = platformreleaseDelegate.startModule(reviewId, userId);

        // 验证结果
        assertEquals(200, response.getCode());
        assertEquals("success", response.getMessage());
        assertEquals(JobStatus.EXECUTING, response.getResult());
    }

    /**
     * 测试 startModule 方法 - 成功场景
     */
    @Test
    public void testStartModule_Success() throws Exception {
        // 准备测试数据
        String reviewId = "1";
        String userId = "user1";
        ReviewInfoModel reviewInfo = new ReviewInfoModel();
        reviewInfo.setCreatorId(userId);
        reviewInfo.setVersionNum("22.03_update20230101");
        JenkinsJobExecStatusModel jobExecStatus = new JenkinsJobExecStatusModel();
        jobExecStatus.setStartModule(JobStatus.EXECUTE_SUCCESS);
        JenkinsJobConfig jenkinsJobConfig = new JenkinsJobConfig();
        jenkinsJobConfig.setJenkinsUrl("http://jenkins.example.com");

        // 模拟依赖方法调用
        when(publishReviewOperation.queryReviewInfoByReviewId(reviewId)).thenReturn(reviewInfo);
        when(openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId)).thenReturn(jobExecStatus);
        when(openEulerJenkinsOperation.queryJobConfigByJobName("trigger-query-cve")).thenReturn(jenkinsJobConfig);
        doNothing().when(openEulerJenkinsOperation).updateJenkinsJobExecStatus(anyString(), anyString(), anyString(), anyString());
        doNothing().when(publishreviewDelegateImpl).saveReviewHistoryForJenkins(anyString(), anyString(), anyString(), anyString());

        // 模拟静态方法
        try (MockedStatic<HttpRequestUtil> mockedHttpRequest = mockStatic(HttpRequestUtil.class)) {
            Response mockResponse = mock(Response.class);
            when(mockResponse.code()).thenReturn(200);
            mockedHttpRequest.when(() -> HttpRequestUtil.postResponse(anyString(), anyString())).thenReturn(mockResponse);

            // 调用方法
            MultiResponse response = platformreleaseDelegate.startModule(reviewId, userId);

            // 验证结果
            assertEquals(200, response.getCode());
            assertEquals("success", response.getMessage());
            assertEquals(JobStatus.EXECUTING, response.getResult());
        }
    }

    /**
     * 测试 startModule 方法 - 异常场景
     */
    @Test
    public void testStartModule_Exception() throws Exception {
        // 准备测试数据
        String reviewId = "1";
        String userId = "user1";
        ReviewInfoModel reviewInfo = new ReviewInfoModel();
        reviewInfo.setCreatorId(userId);
        reviewInfo.setVersionNum("22.03_update20230101");
        JenkinsJobExecStatusModel jobExecStatus = new JenkinsJobExecStatusModel();
        jobExecStatus.setStartModule(JobStatus.EXECUTE_SUCCESS);
        JenkinsJobConfig jenkinsJobConfig = new JenkinsJobConfig();
        jenkinsJobConfig.setJenkinsUrl("http://jenkins.example.com");

        // 模拟依赖方法调用
        when(publishReviewOperation.queryReviewInfoByReviewId(reviewId)).thenReturn(reviewInfo);
        when(openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId)).thenReturn(jobExecStatus);
        when(openEulerJenkinsOperation.queryJobConfigByJobName("trigger-query-cve")).thenReturn(jenkinsJobConfig);
        doNothing().when(openEulerJenkinsOperation).updateJenkinsJobExecStatus(anyString(), anyString(), anyString(), anyString());
        doNothing().when(publishreviewDelegateImpl).saveReviewHistory(anyString(), anyString(), anyString(), anyString());

        // 模拟静态方法
        try (MockedStatic<HttpRequestUtil> mockedHttpRequest = mockStatic(HttpRequestUtil.class)) {
            Response mockResponse = mock(Response.class);
            when(mockResponse.code()).thenReturn(500);
            mockedHttpRequest.when(() -> HttpRequestUtil.postResponse(anyString(), anyString())).thenReturn(mockResponse);

            // 调用方法
            MultiResponse response = platformreleaseDelegate.startModule(reviewId, userId);

            // 验证结果
            assertEquals(400, response.getCode());
            assertEquals("请求异常", response.getMessage());
            assertEquals(JobStatus.EXECUTE_FAILED, response.getResult());
        }
    }

    /**
     * 测试 collectBugfix 方法 - 无权限场景
     */
    @Test
    public void testCollectBugfix_NoPermission() {
        // 准备测试数据
        String reviewId = "1";
        String userId = "user1";
        ReviewInfoModel reviewInfo = new ReviewInfoModel();
        reviewInfo.setCreatorId("user2");

        // 模拟依赖方法调用
        when(publishReviewOperation.queryReviewInfoByReviewId(reviewId)).thenReturn(reviewInfo);

        // 调用方法
        MultiResponse response = platformreleaseDelegate.collectBugfix(reviewId, userId);

        // 验证结果
        assertEquals(400, response.getCode());
        assertEquals("Modification failed, no permission", response.getMessage());
    }

    /**
     * 测试 collectBugfix 方法 - 执行中场景
     */
    @Test
    public void testCollectBugfix_Executing() {
        // 准备测试数据
        String reviewId = "1";
        String userId = "user1";
        ReviewInfoModel reviewInfo = new ReviewInfoModel();
        reviewInfo.setCreatorId(userId);
        JenkinsJobExecStatusModel jobExecStatus = new JenkinsJobExecStatusModel();
        jobExecStatus.setCollectBugfixResult(JobStatus.EXECUTING);

        // 模拟依赖方法调用
        when(publishReviewOperation.queryReviewInfoByReviewId(reviewId)).thenReturn(reviewInfo);
        when(openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId)).thenReturn(jobExecStatus);

        // 调用方法
        MultiResponse response = platformreleaseDelegate.collectBugfix(reviewId, userId);

        // 验证结果
        assertEquals(200, response.getCode());
        assertEquals("success", response.getMessage());
        assertEquals(JobStatus.EXECUTING, response.getResult());
    }

    /**
     * 测试 collectBugfix 方法 - 成功场景
     */
    @Test
    public void testCollectBugfix_Success() throws Exception {
        // 准备测试数据
        String reviewId = "1";
        String userId = "user1";
        ReviewInfoModel reviewInfo = new ReviewInfoModel();
        reviewInfo.setCreatorId(userId);
        reviewInfo.setVersionNum("22.03_update20230101");
        reviewInfo.setPublicityIssueAddress("https://gitee.com/openeuler/release/issues/123");
        reviewInfo.setProjectId("1");
        JenkinsJobExecStatusModel jobExecStatus = new JenkinsJobExecStatusModel();
        jobExecStatus.setCollectBugfixResult(JobStatus.EXECUTE_SUCCESS);
        PublishConfig publishConfig = new PublishConfig();
        publishConfig.setPublicityIssueOwner("openeuler");
        publishConfig.setPublicityIssueRepo("release");
        JenkinsJobConfig jenkinsJobConfigGitee = new JenkinsJobConfig();
        jenkinsJobConfigGitee.setJenkinsUrl("https://gitee.com");

        // 模拟依赖方法调用
        when(publishReviewOperation.queryReviewInfoByReviewId(reviewId)).thenReturn(reviewInfo);
        when(openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId)).thenReturn(jobExecStatus);
        when(openEulerJenkinsOperation.queryPublishConfigByProjectId("1")).thenReturn(publishConfig);
        when(openEulerJenkinsOperation.queryJobConfigByJobName("gitee-url-prefix")).thenReturn(jenkinsJobConfigGitee);
        doNothing().when(openEulerJenkinsOperation).updateCollectBugfixResult(anyString(), anyString());
        doNothing().when(publishreviewDelegateImpl).saveReviewHistory(anyString(), anyString(), anyString(), anyString());

        // 模拟静态方法
        try (MockedStatic<HttpRequestUtil> mockedHttpRequest = mockStatic(HttpRequestUtil.class);
             MockedStatic<SecurityUtil> mockedSecurityUtil = mockStatic(SecurityUtil.class);
             MockedStatic<GitPlatformUtil> mockedGitPlatformUtil = mockStatic(GitPlatformUtil.class)) {
            
            // 模拟SecurityUtil.decrypt
            when(SecurityUtil.decrypt(anyString(), anyString())).thenReturn("decryptedToken");
            
            // 模拟GitPlatformUtil.getGitPlatformAddress
            when(GitPlatformUtil.getGitPlatformAddress(SundryConstantName.GITEE_KEY)).thenReturn("https://gitee.com/");
            
            // 模拟HttpRequestUtil.getResponse
            Response mockResponse = mock(Response.class);
            when(mockResponse.code()).thenReturn(200);
            when(mockResponse.body()).thenReturn(new okhttp3.ResponseBody() {
                @Override
                public MediaType contentType() {
                    return MediaType.get("application/json");
                }

                @Override
                public long contentLength() {
                    return 2;
                }

                @Override
                public BufferedSource source() {
                    return null;
                }
            });
            mockedHttpRequest.when(() -> HttpRequestUtil.getResponse(anyString())).thenReturn(mockResponse);

            // 调用方法
            MultiResponse response = platformreleaseDelegate.collectBugfix(reviewId, userId);

            // 验证结果
            assertEquals(200, response.getCode());
            assertEquals("success", response.getMessage());
        }
    }
}
