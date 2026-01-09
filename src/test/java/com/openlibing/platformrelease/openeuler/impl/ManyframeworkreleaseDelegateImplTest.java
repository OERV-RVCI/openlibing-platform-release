/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.impl;

import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.*;
import com.openlibing.platformrelease.openeuler.enums.JobStatus;
import com.openlibing.platformrelease.openeuler.operation.ManyFrameworkReleaseOperation;
import com.openlibing.platformrelease.openeuler.operation.OpenEulerJenkinsOperation;
import com.openlibing.platformrelease.openeuler.operation.PlatformReleaseOperation;
import com.openlibing.platformrelease.openeuler.operation.ReleaseConfigurationOperation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ManyframeworkreleaseDelegateImplTest {

    @InjectMocks
    private ManyframeworkreleaseDelegateImpl manyframeworkreleaseDelegate;

    @Mock
    private ManyFrameworkReleaseOperation manyFrameworkReleaseOperation;

    @Mock
    private ReleaseConfigurationOperation releaseConfigurationOperation;

    @Mock
    private OpeneulerjenkinsDelegateImpl openeulerjenkinsDelegateImpl;

    @Mock
    private OpenEulerJenkinsOperation openEulerJenkinsOperation;

    @Mock
    private PlatformReleaseOperation platformReleaseOperation;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);

        // 使用反射设置私有字段
        setPrivateField(manyframeworkreleaseDelegate, "environment", "test");
    }

    // 反射设置私有字段的方法
    private void setPrivateField(Object object, String fieldName, Object value) throws Exception {
        Field field = object.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(object, value);
    }

    @Test
    void testAddManyFrameworkReviews_Success() {
        ManyFrameworkReviewsVoModel manyFrameworkReviewsVoModel = new ManyFrameworkReviewsVoModel();
        manyFrameworkReviewsVoModel.setReviewName("23.03_arm64,23.03_x86");
        manyFrameworkReviewsVoModel.setProjectId("openeuler");

        String userId = "user1";

        when(manyFrameworkReleaseOperation.addManyFrameworkReviews(any(), any())).thenReturn("review1");
        when(releaseConfigurationOperation.queryReleaseVersionInfo(any())).thenReturn(new ArrayList<>());
        when(manyFrameworkReleaseOperation.queryManyFrameworkReviews(any())).thenReturn(new ArrayList<>());

        MultiResponse result = manyframeworkreleaseDelegate.addManyFrameworkReviews(manyFrameworkReviewsVoModel, userId);

        assertNotNull(result);
        assertEquals(500, result.getCode());
        verify(manyFrameworkReleaseOperation, times(0)).addManyFrameworkReviews(any(), any());
    }

    @Test
    void testAddManyFrameworkReviews_Failure() {
        ManyFrameworkReviewsVoModel manyFrameworkReviewsVoModel = new ManyFrameworkReviewsVoModel();
        manyFrameworkReviewsVoModel.setReviewName("23.03_arm64");
        manyFrameworkReviewsVoModel.setProjectId("openeuler");

        String userId = "user1";

        when(manyFrameworkReleaseOperation.addManyFrameworkReviews(any(), any())).thenThrow(new RuntimeException());
        when(releaseConfigurationOperation.queryReleaseVersionInfo(any())).thenReturn(new ArrayList<>());
        when(manyFrameworkReleaseOperation.queryManyFrameworkReviews(any())).thenReturn(new ArrayList<>());

        MultiResponse result = manyframeworkreleaseDelegate.addManyFrameworkReviews(manyFrameworkReviewsVoModel, userId);

        assertNotNull(result);
        assertEquals(500, result.getCode());
        assertEquals("参数校验失败", result.getMessage());
    }

    @Test
    void testUpdateManyFrameworkReviews_Success() {
        ManyFrameworkReviewsVoModel manyFrameworkReviewsVoModel = new ManyFrameworkReviewsVoModel();
        manyFrameworkReviewsVoModel.setId("review1");
        manyFrameworkReviewsVoModel.setReviewName("23.03_arm64");
        manyFrameworkReviewsVoModel.setProjectId("openeuler");

        String userId = "user1";

        ManyFrameworkReviewsModel reviewInfo = new ManyFrameworkReviewsModel();
        reviewInfo.setId("review1");
        reviewInfo.setCreatorId(userId);

        when(manyFrameworkReleaseOperation.queryManyFrameworkReviewsById(anyString())).thenReturn(reviewInfo);
        when(releaseConfigurationOperation.queryReleaseVersionInfo(any())).thenReturn(new ArrayList<>());
        when(manyFrameworkReleaseOperation.queryManyFrameworkReviews(any())).thenReturn(new ArrayList<>());
        doNothing().when(manyFrameworkReleaseOperation).updateManyFrameworkReviews(any(), any());

        MultiResponse result = manyframeworkreleaseDelegate.updateManyFrameworkReviews(manyFrameworkReviewsVoModel, userId);

        assertNotNull(result);
        assertEquals(500, result.getCode());
        verify(manyFrameworkReleaseOperation, times(0)).updateManyFrameworkReviews(any(), any());
    }

    @Test
    void testDeleteManyFrameworkReviews_Success() {
        String ids = "review1,review2";
        String userId = "user1";

        ManyFrameworkReviewsModel reviewInfo1 = new ManyFrameworkReviewsModel();
        reviewInfo1.setId("review1");
        reviewInfo1.setCreatorId(userId);

        ManyFrameworkReviewsModel reviewInfo2 = new ManyFrameworkReviewsModel();
        reviewInfo2.setId("review2");
        reviewInfo2.setCreatorId(userId);

        when(manyFrameworkReleaseOperation.queryManyFrameworkReviewsById("review1")).thenReturn(reviewInfo1);
        when(manyFrameworkReleaseOperation.queryManyFrameworkReviewsById("review2")).thenReturn(reviewInfo2);
        doNothing().when(manyFrameworkReleaseOperation).deleteManyFrameworkReviewsById(anyString());
        doNothing().when(manyFrameworkReleaseOperation).removeJenkinsJobExecStatus(anyString());
        doNothing().when(manyFrameworkReleaseOperation).removeCveAndBugfix(anyString());

        MultiResponse result = manyframeworkreleaseDelegate.deleteManyFrameworkReviews(ids, userId);

        assertNotNull(result);
        assertEquals(200, result.getCode());
        verify(manyFrameworkReleaseOperation, times(1)).deleteManyFrameworkReviewsById(ids);
        verify(manyFrameworkReleaseOperation, times(1)).removeJenkinsJobExecStatus(ids);
        verify(manyFrameworkReleaseOperation, times(1)).removeCveAndBugfix(ids);
    }

    @Test
    void testDeleteManyFrameworkReviews_NoPermission() {
        String ids = "review1";
        String userId = "user1";

        ManyFrameworkReviewsModel reviewInfo = new ManyFrameworkReviewsModel();
        reviewInfo.setId("review1");
        reviewInfo.setCreatorId("user2");

        when(manyFrameworkReleaseOperation.queryManyFrameworkReviewsById("review1")).thenReturn(reviewInfo);

        MultiResponse result = manyframeworkreleaseDelegate.deleteManyFrameworkReviews(ids, userId);

        assertNotNull(result);
        assertEquals(400, result.getCode());
        assertEquals("Modification failed, no permission", result.getMessage());
    }

    @Test
    void testQueryManyFrameworkReviewsList() {
        ManyFrameworkReviewsQueryModel queryModel = new ManyFrameworkReviewsQueryModel();
        queryModel.setCurrentPage(1);
        queryModel.setPageSize(10);

        String userId = "user1";

        when(manyFrameworkReleaseOperation.queryManyFrameworkReviewsCount(any())).thenReturn(10L);
        when(manyFrameworkReleaseOperation.queryManyFrameworkReviews(any())).thenReturn(new ArrayList<>());

        MultiResponse result = manyframeworkreleaseDelegate.queryManyFrameworkReviewsList(queryModel, userId);

        assertNotNull(result);
        assertEquals(200, result.getCode());
        verify(manyFrameworkReleaseOperation, times(1)).queryManyFrameworkReviewsCount(any());
        verify(manyFrameworkReleaseOperation, times(1)).queryManyFrameworkReviews(any());
    }

    @Test
    void testQueryManyFrameworkReviewsDetail() {
        String id = "review1";
        String userId = "user1";

        ManyFrameworkReviewsModel reviewsModel = new ManyFrameworkReviewsModel();
        reviewsModel.setId(id);

        when(manyFrameworkReleaseOperation.queryManyFrameworkReviewsById(id)).thenReturn(reviewsModel);
        when(manyFrameworkReleaseOperation.queryManyFrameworkReviewsStatus(id)).thenReturn(new ManyFrameworkReviewsStatusModel());
        when(manyFrameworkReleaseOperation.queryManyFrameworkCveAndBugfixModel(id)).thenReturn(new ArrayList<>());
        when(manyFrameworkReleaseOperation.queryTestingRepoInfoByReviewIdAndType(id, null)).thenReturn(new ArrayList<>());

        MultiResponse result = manyframeworkreleaseDelegate.queryManyFrameworkReviewsDetail(id, userId);

        assertNotNull(result);
        assertEquals(200, result.getCode());
        verify(manyFrameworkReleaseOperation, times(1)).queryManyFrameworkReviewsById(id);
        verify(manyFrameworkReleaseOperation, times(1)).queryManyFrameworkReviewsStatus(id);
        verify(manyFrameworkReleaseOperation, times(1)).queryManyFrameworkCveAndBugfixModel(id);
        verify(manyFrameworkReleaseOperation, times(1)).queryTestingRepoInfoByReviewIdAndType(id, null);
    }

    @Test
    void testSaveCveAndBugfix_Success() {
        SaveCveAndBugfixModel saveCveAndBugfixModel = new SaveCveAndBugfixModel();
        saveCveAndBugfixModel.setManyFrameworkReviewId("review1");

        List<CveAndBugfixModel> cveAndBugfixModelList = new ArrayList<>();
        CveAndBugfixModel model = new CveAndBugfixModel();
        model.setCveAndBugfixId("cve1");
        cveAndBugfixModelList.add(model);
        saveCveAndBugfixModel.setCveAndBugfixModelList(cveAndBugfixModelList);

        String userId = "user1";

        ManyFrameworkReviewsModel reviewInfo = new ManyFrameworkReviewsModel();
        reviewInfo.setId("review1");
        reviewInfo.setCreatorId(userId);

        when(manyFrameworkReleaseOperation.queryManyFrameworkReviewsById("review1")).thenReturn(reviewInfo);
        when(manyFrameworkReleaseOperation.queryCveOrBugfixByCveAndBugfixId(anyString(), anyString())).thenReturn(null);
        doNothing().when(manyFrameworkReleaseOperation).saveCveAndBugfix(any());
        doNothing().when(manyFrameworkReleaseOperation).updateJenkinsJobExecStatus(anyString(), anyString(), any());

        MultiResponse result = manyframeworkreleaseDelegate.saveCveAndBugfix(saveCveAndBugfixModel, userId);

        assertNotNull(result);
        assertEquals(200, result.getCode());
        verify(manyFrameworkReleaseOperation, times(1)).saveCveAndBugfix(any());
        verify(manyFrameworkReleaseOperation, times(1)).updateJenkinsJobExecStatus("review1", "saveCveAndBugfixStatus", JobStatus.EXECUTE_SUCCESS);
    }

    @Test
    void testSaveCveAndBugfix_NoPermission() {
        SaveCveAndBugfixModel saveCveAndBugfixModel = new SaveCveAndBugfixModel();
        saveCveAndBugfixModel.setManyFrameworkReviewId("review1");

        List<CveAndBugfixModel> cveAndBugfixModelList = new ArrayList<>();
        CveAndBugfixModel model = new CveAndBugfixModel();
        model.setCveAndBugfixId("cve1");
        cveAndBugfixModelList.add(model);
        saveCveAndBugfixModel.setCveAndBugfixModelList(cveAndBugfixModelList);

        String userId = "user1";

        ManyFrameworkReviewsModel reviewInfo = new ManyFrameworkReviewsModel();
        reviewInfo.setId("review1");
        reviewInfo.setCreatorId("user2");

        when(manyFrameworkReleaseOperation.queryManyFrameworkReviewsById("review1")).thenReturn(reviewInfo);

        MultiResponse result = manyframeworkreleaseDelegate.saveCveAndBugfix(saveCveAndBugfixModel, userId);

        assertNotNull(result);
        assertEquals(400, result.getCode());
        assertEquals("Modification failed, no permission", result.getMessage());
    }

    @Test
    void testQueryCveAndBugfixHeader() {
        ManyFrameworkCveAndBugfixHeaderModel queryModel = new ManyFrameworkCveAndBugfixHeaderModel();
        queryModel.setManyFrameworkReviewId("review1");
        queryModel.setHeaderType("1");
        queryModel.setCurrentPage(1);
        queryModel.setPageSize(10);

        String userId = "user1";

        when(manyFrameworkReleaseOperation.queryCveAndBugfixHeaderFieldCount(any(), any())).thenReturn(5L);
        when(manyFrameworkReleaseOperation.queryCveAndBugfixFieldHeader(any(), any())).thenReturn(Arrays.asList("header1", "header2"));

        MultiResponse result = manyframeworkreleaseDelegate.queryCveAndBugfixHeader(queryModel, userId);

        assertNotNull(result);
        assertEquals(200, result.getCode());
        verify(manyFrameworkReleaseOperation, times(1)).queryCveAndBugfixHeaderFieldCount(any(), any());
        verify(manyFrameworkReleaseOperation, times(1)).queryCveAndBugfixFieldHeader(any(), any());
    }

    @Test
    void testQueryCveAndBugfix() {
        ManyFrameworkCveAndBugfixModel manyFrameworkCveAndBugfixModel = new ManyFrameworkCveAndBugfixModel();
        manyFrameworkCveAndBugfixModel.setManyFrameworkReviewId("review1");
        manyFrameworkCveAndBugfixModel.setCurrentPage(1);
        manyFrameworkCveAndBugfixModel.setPageSize(10);

        String userId = "user1";

        when(manyFrameworkReleaseOperation.queryCveAndBugfixHeaderCount(any())).thenReturn(5L);
        when(manyFrameworkReleaseOperation.queryCveAndBugfixHeader(any())).thenReturn(new ArrayList<>());

        MultiResponse result = manyframeworkreleaseDelegate.queryCveAndBugfix(manyFrameworkCveAndBugfixModel, userId);

        assertNotNull(result);
        assertEquals(200, result.getCode());
        verify(manyFrameworkReleaseOperation, times(1)).queryCveAndBugfixHeaderCount(any());
        verify(manyFrameworkReleaseOperation, times(1)).queryCveAndBugfixHeader(any());
    }
}
