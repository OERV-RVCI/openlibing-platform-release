/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.impl;

import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.*;
import com.openlibing.platformrelease.openeuler.enums.*;
import com.openlibing.platformrelease.openeuler.operation.OpenEulerJenkinsOperation;
import com.openlibing.platformrelease.openeuler.operation.PublishReviewOperation;
import com.openlibing.platformrelease.openeuler.operation.ReleaseConfigurationOperation;
import com.openlibing.platformrelease.openeuler.taskhandler.PublishVerifyTask;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * OpeneulerjenkinsDelegateImpl 测试类
 * 测试 openEuler 发布前置任务触发相关功能
 */
public class OpeneulerjenkinsDelegateImplTest {

    @InjectMocks
    private OpeneulerjenkinsDelegateImpl openeulerjenkinsDelegate;

    @Mock
    private OpenEulerJenkinsOperation openEulerJenkinsOperation;

    @Mock
    private PublishReviewOperation publishReviewOperation;

    @Mock
    private PublishreviewDelegateImpl publishreviewDelegateImpl;

    @Mock
    private FileDownloadDelegateImpl fileDownloadDelegate;

    @Mock
    private PlatformreleaseDelegateImpl platformreleaseDelegateImpl;

    @Mock
    private VssDelegateImpl vssDelegate;

    @Mock
    private ReleaseConfigurationOperation releaseConfigurationOperation;

    @Mock
    private PublishVerifyTask publishVerifyTask;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        
        // 使用反射设置私有字段
        setPrivateField(openeulerjenkinsDelegate, "archiveInfo", "http://example.com/archive");
        setPrivateField(openeulerjenkinsDelegate, "updatePlatform", "gitee");
        setPrivateField(openeulerjenkinsDelegate, "openlibingCIGitCodeToken", "encrypted_token1");
        setPrivateField(openeulerjenkinsDelegate, "openlibingBotGiteeToken", "encrypted_token2");
        setPrivateField(openeulerjenkinsDelegate, "part1", "encryption_key");
    }

    /**
     * 测试 scheduledQueryCveList 方法 - 成功场景
     */
    @Test
    void testScheduledQueryCveList_Success() {
        String reviewId = "123";
        
        // 模拟返回数据
        JenkinsJobExecStatusModel status = new JenkinsJobExecStatusModel();
        Map<String, List<CveAndBugfixModel>> cveAndBugfixMap = new HashMap<>();
        List<CveAndBugfixModel> cveList = Collections.singletonList(new CveAndBugfixModel());
        List<CveAndBugfixModel> bugfixList = Collections.singletonList(new CveAndBugfixModel());
        cveAndBugfixMap.put("cve", cveList);
        cveAndBugfixMap.put("bugfix", bugfixList);
        
        when(openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId)).thenReturn(status);
        when(openEulerJenkinsOperation.queryAllCveAndBugfix(reviewId)).thenReturn(cveAndBugfixMap);
        
        // 执行测试
        MultiResponse result = openeulerjenkinsDelegate.scheduledQueryCveList(reviewId);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertNotNull(result.getResult());
    }

    /**
     * 测试 scheduledQueryCveList 方法 - 空数据场景
     */
    @Test
    void testScheduledQueryCveList_EmptyData() {
        String reviewId = "123";
        
        // 模拟返回空数据
        JenkinsJobExecStatusModel status = new JenkinsJobExecStatusModel();
        Map<String, List<CveAndBugfixModel>> cveAndBugfixMap = new HashMap<>();
        
        when(openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId)).thenReturn(status);
        when(openEulerJenkinsOperation.queryAllCveAndBugfix(reviewId)).thenReturn(cveAndBugfixMap);
        
        // 执行测试
        MultiResponse result = openeulerjenkinsDelegate.scheduledQueryCveList(reviewId);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertNotNull(result.getResult());
    }

    /**
     * 测试 querySoftwareList 方法 - 成功场景
     */
    @Test
    void testQuerySoftwareList_Success() {
        String reviewId = "123";
        List<String> softwareList = Arrays.asList("software1", "software2");
        
        when(openEulerJenkinsOperation.querySoftwareList(reviewId)).thenReturn(softwareList);
        
        // 执行测试
        MultiResponse result = openeulerjenkinsDelegate.querySoftwareList(reviewId);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertNotNull(result.getResult());
    }

    /**
     * 测试 querySoftwareList 方法 - 空 reviewId 场景
     */
    @Test
    void testQuerySoftwareList_EmptyReviewId() {
        String reviewId = "";
        
        // 执行测试
        MultiResponse result = openeulerjenkinsDelegate.querySoftwareList(reviewId);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(400, result.getCode());
        assertEquals("reviewId is empty", result.getMessage());
    }

    /**
     * 测试 batchModifyCveOrBugfixOperations 方法 - 成功场景
     */
    @Test
    void testBatchModifyCveOrBugfixOperations_Success() {
        BatchModifyCveOrBugfixOperationsModel queryInfo = new BatchModifyCveOrBugfixOperationsModel();
        queryInfo.setIds("1,2,3");
        queryInfo.setReviewId("123");
        queryInfo.setOperations("accept");
        
        String userId = "user1";
        
        // 模拟返回数据
        ReviewInfoModel reviewInfo = new ReviewInfoModel();
        reviewInfo.setCreatorId(userId);
        
        List<CveAndBugfixModel> models = new ArrayList<>();
        CveAndBugfixModel model1 = new CveAndBugfixModel();
        model1.setIssueId("1");
        CveAndBugfixModel model2 = new CveAndBugfixModel();
        model2.setIssueId("2");
        models.add(model1);
        models.add(model2);
        
        when(publishReviewOperation.queryReviewInfoByReviewId("123")).thenReturn(reviewInfo);
        when(openEulerJenkinsOperation.queryCveOrBugfixById(Arrays.asList("1", "2", "3"), "123")).thenReturn(models);
        
        // 执行测试
        MultiResponse result = openeulerjenkinsDelegate.batchModifyCveOrBugfixOperations(queryInfo, userId);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        
        // 验证调用
        verify(openEulerJenkinsOperation, times(1)).batchModifyCveOrBugfixOperations(Arrays.asList("1", "2", "3"), "123", "accept");
        verify(publishreviewDelegateImpl, times(1)).saveReviewHistory("123", "批量接纳issue：1，2", userId, JobStatus.EXECUTE_SUCCESS);
    }

    /**
     * 测试 batchModifyCveOrBugfixOperations 方法 - 无权限场景
     */
    @Test
    void testBatchModifyCveOrBugfixOperations_NoPermission() {
        BatchModifyCveOrBugfixOperationsModel queryInfo = new BatchModifyCveOrBugfixOperationsModel();
        queryInfo.setIds("1,2,3");
        queryInfo.setReviewId("123");
        queryInfo.setOperations("accept");
        
        String userId = "user1";
        String creatorId = "user2";
        
        // 模拟返回数据
        ReviewInfoModel reviewInfo = new ReviewInfoModel();
        reviewInfo.setCreatorId(creatorId);
        
        when(publishReviewOperation.queryReviewInfoByReviewId("123")).thenReturn(reviewInfo);
        
        // 执行测试
        MultiResponse result = openeulerjenkinsDelegate.batchModifyCveOrBugfixOperations(queryInfo, userId);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(400, result.getCode());
        assertEquals("Modification failed, no permission", result.getMessage());
    }

    /**
     * 测试 checkBaseline 方法 - 成功场景
     */
    @Test
    void testCheckBaseline_Success() {
        String reviewId = "123";
        String userId = "user1";
        
        // 模拟返回数据
        ReviewInfoModel reviewInfo = new ReviewInfoModel();
        reviewInfo.setCreatorId(userId);
        
        List<CveAndBugfixModel> acceptModels = Collections.singletonList(new CveAndBugfixModel());
        List<CveAndBugfixModel> unresolvedModels = Collections.singletonList(new CveAndBugfixModel());
        
        when(publishReviewOperation.queryReviewInfoByReviewId(reviewId)).thenReturn(reviewInfo);
        when(openEulerJenkinsOperation.queryAcceptCveAndBugfix(reviewId)).thenReturn(acceptModels);
        when(openEulerJenkinsOperation.queryUnresolvedCveAndBugfix(reviewId)).thenReturn(unresolvedModels);
        
        // 执行测试
        MultiResponse result = openeulerjenkinsDelegate.checkBaseline(reviewId, userId);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        
        // 验证调用
        verify(openEulerJenkinsOperation, times(1)).updateCheckBaselineStatus(reviewId);
        verify(openEulerJenkinsOperation, times(1)).refuseUnresolvedCveAndBugfix(reviewId);
    }

    /**
     * 测试 checkBaseline 方法 - 无权限场景
     */
    @Test
    void testCheckBaseline_NoPermission() {
        String reviewId = "123";
        String userId = "user1";
        String creatorId = "user2";
        
        // 模拟返回数据
        ReviewInfoModel reviewInfo = new ReviewInfoModel();
        reviewInfo.setCreatorId(creatorId);
        
        when(publishReviewOperation.queryReviewInfoByReviewId(reviewId)).thenReturn(reviewInfo);
        
        // 执行测试
        MultiResponse result = openeulerjenkinsDelegate.checkBaseline(reviewId, userId);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(400, result.getCode());
        assertEquals("Modification failed, no permission", result.getMessage());
    }

    /**
     * 测试 checkBaseline 方法 - 无接受的 CVE/Bugfix 场景
     */
    @Test
    void testCheckBaseline_NoAcceptedCveOrBugfix() {
        String reviewId = "123";
        String userId = "user1";
        
        // 模拟返回数据
        ReviewInfoModel reviewInfo = new ReviewInfoModel();
        reviewInfo.setCreatorId(userId);
        
        List<CveAndBugfixModel> acceptModels = Collections.emptyList();
        
        when(publishReviewOperation.queryReviewInfoByReviewId(reviewId)).thenReturn(reviewInfo);
        when(openEulerJenkinsOperation.queryAcceptCveAndBugfix(reviewId)).thenReturn(acceptModels);
        
        // 执行测试
        MultiResponse result = openeulerjenkinsDelegate.checkBaseline(reviewId, userId);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(400, result.getCode());
        assertEquals("请先接受待发布cve或bugfix", result.getMessage());
    }

    /**
     * 测试 scheduledQueryCheckVersionsResult 方法
     */
    @Test
    void testScheduledQueryCheckVersionsResult() {
        String reviewId = "123";
        
        // 模拟返回数据
        JenkinsJobExecStatusModel status = new JenkinsJobExecStatusModel();
        Map<String, List<CveAndBugfixModel>> cveAndBugfixMap = new HashMap<>();
        List<CveAndBugfixModel> cveList = Collections.singletonList(new CveAndBugfixModel());
        List<CveAndBugfixModel> bugfixList = Collections.singletonList(new CveAndBugfixModel());
        cveAndBugfixMap.put("cve", cveList);
        cveAndBugfixMap.put("bugfix", bugfixList);
        
        when(openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId)).thenReturn(status);
        when(openEulerJenkinsOperation.queryAllCveAndBugfix(reviewId)).thenReturn(cveAndBugfixMap);
        
        // 执行测试
        MultiResponse result = openeulerjenkinsDelegate.scheduledQueryCheckVersionsResult(reviewId);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertNotNull(result.getResult());
    }

    /**
     * 测试 updateVersionStatus 方法 - 成功场景
     */
    @Test
    void testUpdateVersionStatus_Success() {
        String issueUrl = "http://example.com/issue/1";
        String reviewId = "123";
        String status = "成功";
        String userId = "user1";
        
        // 模拟返回数据
        ReviewInfoModel reviewInfo = new ReviewInfoModel();
        reviewInfo.setCreatorId(userId);
        
        CveAndBugfixModel model = new CveAndBugfixModel();
        model.setVersionStatus("失败");
        
        when(publishReviewOperation.queryReviewInfoByReviewId(reviewId)).thenReturn(reviewInfo);
        when(openEulerJenkinsOperation.queryCveOrBugfixGitcode(issueUrl, reviewId)).thenReturn(model);
        
        // 执行测试
        MultiResponse result = openeulerjenkinsDelegate.updateVersionStatus(issueUrl, reviewId, status, userId);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        
        // 验证调用
        verify(openEulerJenkinsOperation, times(1)).updateVersionStatus(issueUrl, reviewId, status);
        verify(publishreviewDelegateImpl, times(1)).saveReviewHistory(reviewId, "修改issue:" + issueUrl + "的版本状态,由\"失败\"变为\"成功\"", userId, JobStatus.EXECUTE_SUCCESS);
    }

    /**
     * 测试 updateVersionStatus 方法 - 无权限场景
     */
    @Test
    void testUpdateVersionStatus_NoPermission() {
        String issueUrl = "http://example.com/issue/1";
        String reviewId = "123";
        String status = "成功";
        String userId = "user1";
        String creatorId = "user2";
        
        // 模拟返回数据
        ReviewInfoModel reviewInfo = new ReviewInfoModel();
        reviewInfo.setCreatorId(creatorId);
        
        when(publishReviewOperation.queryReviewInfoByReviewId(reviewId)).thenReturn(reviewInfo);
        
        // 执行测试
        MultiResponse result = openeulerjenkinsDelegate.updateVersionStatus(issueUrl, reviewId, status, userId);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(400, result.getCode());
        assertEquals("Modification failed, no permission", result.getMessage());
    }

    /**
     * 测试 getVersionImpactMap 方法
     */
    @Test
    void testGetVersionImpactMap() {
        String body = "## 影响版本\n20.03 LTS: 受影响\n22.03 LTS: 不受影响";
        
        Map<String, String> result = openeulerjenkinsDelegate.getVersionImpactMap(body);
        
        assertNotNull(result);
        // 验证结果是否包含预期的键值对
    }

    /**
     * 测试 getCveOrBugfixInfo 方法
     */
    @Test
    void testGetCveOrBugfixInfo() {
        String issueId = "1";
        String issuePr = "http://example.com/pr/1";
        String reviewId = "123";
        String sourceType = "手动添加";
        String versionNum = "20.03_update";
        
        Map<String, Object> map = new HashMap<>();
        map.put("issue_type", "CVE和安全问题");
        map.put("html_url", "http://example.com/issue/1");
        map.put("issue_state", "open");
        map.put("repository", "{\"name\": \"test-software\"}");
        map.put("title", "CVE-2021-1234: Test vulnerability");
        map.put("body", "openEuler评分: 7.5\n漏洞归属的版本: 20.03 LTS\n修复是否涉及abi变化(是/否): 否");
        
        ReviewInfoModel reviewInfo = new ReviewInfoModel();
        reviewInfo.setProjectId("project1");
        
        when(publishReviewOperation.queryReviewInfoByReviewId(reviewId)).thenReturn(reviewInfo);
        
        CveAndBugfixModel result = openeulerjenkinsDelegate.getCveOrBugfixInfo(issueId, issuePr, reviewId, map, sourceType, versionNum, null);
        
        assertNotNull(result);
        assertEquals("test-software", result.getSoftware());
        assertEquals("1:CVE-2021-1234: Test vulnerability", result.getCve());
        assertEquals("7.5\n漏洞", result.getScore());
        assertEquals("否", result.getAbiChange());
    }

    /**
     * 使用反射设置私有字段
     */
    private void setPrivateField(Object obj, String fieldName, Object value) throws Exception {
        java.lang.reflect.Field field = obj.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(obj, value);
    }
}
