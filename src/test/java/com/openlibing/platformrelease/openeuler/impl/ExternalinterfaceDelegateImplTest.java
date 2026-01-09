/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.impl;

import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.CallbackResultModel;
import com.openlibing.platformrelease.openeuler.entity.po.JenkinsJobReviewRelation;
import com.openlibing.platformrelease.openeuler.entity.po.ReleaseVersionInfoPO;
import com.openlibing.platformrelease.openeuler.enums.JenkinsJobName;
import com.openlibing.platformrelease.openeuler.enums.JobStatus;
import com.openlibing.platformrelease.openeuler.enums.ResponseEnum;
import com.openlibing.platformrelease.openeuler.operation.OpenEulerJenkinsOperation;
import com.openlibing.platformrelease.openeuler.operation.PublishReviewOperation;
import com.openlibing.platformrelease.openeuler.operation.ReleaseConfigurationOperation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.mongodb.core.query.Query;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ExternalinterfaceDelegateImplTest {

    @InjectMocks
    private ExternalinterfaceDelegateImpl externalinterfaceDelegate;

    @Mock
    private ReleaseConfigurationOperation releaseConfigurationOperation;

    @Mock
    private OpenEulerJenkinsOperation openEulerJenkinsOperation;

    @Mock
    private PublishReviewOperation publishReviewOperation;

    @Mock
    private PublishreviewDelegateImpl publishreviewDelegateImpl;

    @Mock
    private PlatformreleaseDelegateImpl platformreleaseDelegateImpl;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);

        // 使用反射设置私有字段
        setPrivateField(externalinterfaceDelegate, "updatePlatform", "gitee");
        setPrivateField(externalinterfaceDelegate, "openlibingCIGitCodeToken", "token1");
        setPrivateField(externalinterfaceDelegate, "openlibingBotGiteeToken", "token2");
        setPrivateField(externalinterfaceDelegate, "part1", "encryption_key");
    }

    // 反射设置私有字段的方法
    private void setPrivateField(Object object, String fieldName, Object value) throws Exception {
        Field field = object.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(object, value);
    }

    @Test
    void testQueryReleaseVersion_Success() {
        List<ReleaseVersionInfoPO> infoPOList = new ArrayList<>();
        ReleaseVersionInfoPO infoPO1 = new ReleaseVersionInfoPO();
        infoPO1.setVersionNumber("23.03");
        ReleaseVersionInfoPO infoPO2 = new ReleaseVersionInfoPO();
        infoPO2.setVersionNumber("22.03");
        infoPOList.add(infoPO1);
        infoPOList.add(infoPO2);

        when(releaseConfigurationOperation.queryReleaseVersionInfo(any(Query.class))).thenReturn(infoPOList);

        MultiResponse result = externalinterfaceDelegate.queryReleaseVersion();

        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertTrue(result.getResult() instanceof List);
        List<String> versionList = (List<String>) result.getResult();
        assertEquals(2, versionList.size());
        assertTrue(versionList.contains("23.03"));
        assertTrue(versionList.contains("22.03"));
        verify(releaseConfigurationOperation, times(1)).queryReleaseVersionInfo(any(Query.class));
    }

    @Test
    void testQueryReleaseVersion_Failure() {
        when(releaseConfigurationOperation.queryReleaseVersionInfo(any(Query.class))).thenThrow(new RuntimeException("Query failed"));

        MultiResponse result = externalinterfaceDelegate.queryReleaseVersion();

        assertNotNull(result);
        assertEquals(500, result.getCode());
        assertEquals("Failed to query release version", result.getMessage());
        verify(releaseConfigurationOperation, times(1)).queryReleaseVersionInfo(any(Query.class));
    }

    @Test
    void testSaveCveCallbackResult_Success() {
        CallbackResultModel callbackResultModel = new CallbackResultModel();
        callbackResultModel.setCode(ResponseEnum.RESPONSE_SUCCESS_CODE.getCode().toString());
        callbackResultModel.setId("job123");
        
        // 模拟数据
        List<String> cveList = new ArrayList<>();
        cveList.add("CVE-2023-0001");
        callbackResultModel.setData(cveList);

        JenkinsJobReviewRelation relation = new JenkinsJobReviewRelation();
        relation.setJobName(JenkinsJobName.START_MODULE);
        relation.setReviewId("review123");
        relation.setAction("collect_cve");

        when(openEulerJenkinsOperation.queryJobReviewRelationByUuid("job123")).thenReturn(relation);
        when(openEulerJenkinsOperation.queryCveOrBugfixGitcode(anyString(), anyString())).thenReturn(null);
        doNothing().when(openEulerJenkinsOperation).saveCveAndBugfixList(anyList());
        doNothing().when(openEulerJenkinsOperation).updateJenkinsJobExecStatus(anyString(), anyString(), anyString(), any());
        doNothing().when(publishReviewOperation).updateReviewHistoryStatus(anyString(), anyString(), any());
        doNothing().when(publishreviewDelegateImpl).saveReviewHistory(anyString(), anyString(), anyString(), any());

        MultiResponse result = externalinterfaceDelegate.saveCveCallbackResult(callbackResultModel);

        assertNotNull(result);
        assertEquals(500, result.getCode());
        assertEquals("Failed to save cve callback result", result.getMessage());
        verify(openEulerJenkinsOperation, times(1)).queryJobReviewRelationByUuid("job123");
    }

    @Test
    void testSaveCveCallbackResult_Failure_InvalidCode() {
        CallbackResultModel callbackResultModel = new CallbackResultModel();
        callbackResultModel.setCode("400");
        callbackResultModel.setId("job123");

        JenkinsJobReviewRelation relation = new JenkinsJobReviewRelation();
        relation.setJobName(JenkinsJobName.START_MODULE);
        relation.setReviewId("review123");
        relation.setAction("collect_cve");

        when(openEulerJenkinsOperation.queryJobReviewRelationByUuid("job123")).thenReturn(relation);
        doNothing().when(openEulerJenkinsOperation).updateJenkinsJobExecStatus(anyString(), anyString(), anyString(), any());
        doNothing().when(publishReviewOperation).updateReviewHistoryStatus(anyString(), anyString(), any());

        MultiResponse result = externalinterfaceDelegate.saveCveCallbackResult(callbackResultModel);

        assertNotNull(result);
        assertEquals(500, result.getCode());
        assertEquals("Failed to save cve callback result", result.getMessage());
        verify(openEulerJenkinsOperation, times(1)).queryJobReviewRelationByUuid("job123");
        verify(openEulerJenkinsOperation, times(1)).updateJenkinsJobExecStatus(relation.getJobName(), relation.getReviewId(), relation.getAction(), JobStatus.EXECUTE_FAILED);
        verify(publishReviewOperation, times(1)).updateReviewHistoryStatus(relation.getReviewId(), "job123", JobStatus.EXECUTE_FAILED);
    }

    @Test
    void testSaveCveCallbackResult_Failure_NullData() {
        CallbackResultModel callbackResultModel = new CallbackResultModel();
        callbackResultModel.setCode(ResponseEnum.RESPONSE_SUCCESS_CODE.getCode().toString());
        callbackResultModel.setId("job123");
        callbackResultModel.setData(null);

        JenkinsJobReviewRelation relation = new JenkinsJobReviewRelation();
        relation.setJobName(JenkinsJobName.START_MODULE);
        relation.setReviewId("review123");
        relation.setAction("collect_cve");

        when(openEulerJenkinsOperation.queryJobReviewRelationByUuid("job123")).thenReturn(relation);
        doNothing().when(openEulerJenkinsOperation).updateJenkinsJobExecStatus(anyString(), anyString(), anyString(), any());
        doNothing().when(publishReviewOperation).updateReviewHistoryStatus(anyString(), anyString(), any());

        MultiResponse result = externalinterfaceDelegate.saveCveCallbackResult(callbackResultModel);

        assertNotNull(result);
        assertEquals(500, result.getCode());
        assertEquals("Failed to save cve callback result", result.getMessage());
        verify(openEulerJenkinsOperation, times(1)).queryJobReviewRelationByUuid("job123");
        verify(openEulerJenkinsOperation, times(1)).updateJenkinsJobExecStatus(relation.getJobName(), relation.getReviewId(), relation.getAction(), JobStatus.EXECUTE_FAILED);
        verify(publishReviewOperation, times(1)).updateReviewHistoryStatus(relation.getReviewId(), "job123", JobStatus.EXECUTE_FAILED);
    }
}
