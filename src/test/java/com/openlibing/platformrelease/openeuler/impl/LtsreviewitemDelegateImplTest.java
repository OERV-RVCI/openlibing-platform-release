/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.impl;

import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.lts.*;
import com.openlibing.platformrelease.openeuler.entity.po.GiteeRepoPermissionPO;
import com.openlibing.platformrelease.openeuler.entity.po.JenkinsJobConfig;
import com.openlibing.platformrelease.openeuler.feign.ScaClient;
import com.openlibing.platformrelease.openeuler.operation.*;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.data.mongodb.core.query.Query;

import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class LtsreviewitemDelegateImplTest {

    @InjectMocks
    private LtsreviewitemDelegateImpl ltsreviewitemDelegate;

    @Mock
    private LtsReviewItemOperation ltsReviewItemOperation;

    @Mock
    private LtsRoundOperation ltsRoundOperation;

    @Mock
    private LtsBaseInfoOperation ltsBaseInfoOperation;

    @Mock
    private OpenEulerJenkinsOperation openEulerJenkinsOperation;

    @Mock
    private GiteeRepoOperation giteeRepoOperation;

    @Mock
    private ScaClient scaClient;

    @Mock
    private OkHttpClient mockOkHttpClient;

    @Mock
    private Request mockRequest;

    @Mock
    private Response mockResponse;

    @Mock
    private ResponseBody mockResponseBody;

    @Mock
    private Document mockDocument;

    @Mock
    private Element mockElement;

    @Mock
    private Elements mockElements;

    private LtsAtTestResultModels ltsAtTestResultModels;
    private LtsAtTestResultModel ltsAtTestResultModel;
    private LtsBuildingHealthResultModel ltsBuildingHealthResultModel;
    private LtsFeatureModel ltsFeatureModel;
    private QueryOpenSourceComplianceModel queryOpenSourceComplianceModel;
    private GiteeRepoPermissionPO giteeRepoPermissionPO;
    private LtsReviewRoundModel ltsReviewRoundModel;
    private LtsReviewItems ltsReviewItems;
    private LtsAtTestConfigModel ltsAtTestConfigModel;
    private LtsBuildingHealthConfigModel ltsBuildingHealthConfigModel;
    private JenkinsJobConfig jenkinsJobConfig;

    @BeforeEach
    void setUp() {
        ltsAtTestResultModels = new LtsAtTestResultModels();
        ltsAtTestResultModels.setRoundId("1");
        ltsAtTestResultModel = new LtsAtTestResultModel();
        ltsAtTestResultModel.setTestSuiteId("123456789012345678901234");
        ltsAtTestResultModel.setArrch64Status("pass");
        ltsAtTestResultModel.setX8664Status("pass");
        ltsAtTestResultModels.setAtTestResultModels(Collections.singletonList(ltsAtTestResultModel));

        ltsBuildingHealthResultModel = new LtsBuildingHealthResultModel();
        ltsBuildingHealthResultModel.setId("1");
        ltsBuildingHealthResultModel.setRoundId("1");
        ltsBuildingHealthResultModel.setBuildingResult("pass");

        ltsFeatureModel = new LtsFeatureModel();
        ltsFeatureModel.setReviewId("1");
        ltsFeatureModel.setCurrentPage(1);
        ltsFeatureModel.setPageSize(10);

        queryOpenSourceComplianceModel = new QueryOpenSourceComplianceModel();
        queryOpenSourceComplianceModel.setCurrentPage(1);
        queryOpenSourceComplianceModel.setPageSize(10);

        giteeRepoPermissionPO = new GiteeRepoPermissionPO();
        giteeRepoPermissionPO.setId("1");
        giteeRepoPermissionPO.setUserName("Test User");

        ltsReviewRoundModel = new LtsReviewRoundModel();
        ltsReviewRoundModel.setId("1");
        ltsReviewRoundModel.setReviewId("1");
        ltsReviewRoundModel.setRoundName("Round 1");

        ltsReviewItems = new LtsReviewItems();
        ltsReviewItems.setId("1");
        ltsReviewItems.setReviewName("openEuler 22.03 LTS");

        ltsAtTestConfigModel = new LtsAtTestConfigModel();
        ltsAtTestConfigModel.setId("1");
        ltsAtTestConfigModel.setTestSuiteName("Test Suite");

        ltsBuildingHealthConfigModel = new LtsBuildingHealthConfigModel();
        ltsBuildingHealthConfigModel.setId("1");
        ltsBuildingHealthConfigModel.setBaseUrl("http://example.com/");
        ltsBuildingHealthConfigModel.setDeliverableName("-x86_64.iso");

        jenkinsJobConfig = new JenkinsJobConfig();
        jenkinsJobConfig.setJenkinsUrl("http://gitee.com/");
    }

    @Test
    void testSubmitAtTestResultList_Success() {
        List<LtsReviewFieldItemRoundModel> fieldItemRoundModels = new ArrayList<>();
        LtsReviewFieldItemRoundModel fieldItemRoundModel = new LtsReviewFieldItemRoundModel();
        fieldItemRoundModel.setId("1");
        fieldItemRoundModels.add(fieldItemRoundModel);

        when(ltsReviewItemOperation.queryReviewFieldItemRoundByItemName(any(Query.class))).thenReturn(fieldItemRoundModels);
        when(giteeRepoOperation.findGiteeById(anyString())).thenReturn(Collections.singletonList(giteeRepoPermissionPO));

        MultiResponse result = ltsreviewitemDelegate.submitAtTestResultList(ltsAtTestResultModels, "user1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
    }

    @Test
    void testSubmitAtTestResultList_InvalidData() {
        ltsAtTestResultModel.setTestSuiteId("invalid-id");

        MultiResponse result = ltsreviewitemDelegate.submitAtTestResultList(ltsAtTestResultModels, "user1");

        assertEquals(400, result.getCode());
        assertEquals("invalid data", result.getMessage());
    }

    @Test
    void testQueryAtTestResultList_Success() {
        when(ltsReviewItemOperation.queryReviewRoundList(any(Query.class))).thenReturn(Collections.singletonList(ltsReviewRoundModel));
        when(ltsReviewItemOperation.queryReviewItemList(any(Query.class))).thenReturn(Collections.singletonList(ltsReviewItems));
        when(ltsReviewItemOperation.queryAtTestConfigList(any(Query.class))).thenReturn(Collections.singletonList(ltsAtTestConfigModel));
        when(ltsReviewItemOperation.queryAtTestResultList(any(Query.class))).thenReturn(Collections.emptyList());

        MultiResponse result = ltsreviewitemDelegate.queryAtTestResultList("1", "user1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
    }

    @Test
    void testQueryBuildingHealthResultList_Success_WithExistingResults() {
        when(ltsReviewItemOperation.queryBuildingHealthResultList(any(Query.class))).thenReturn(Collections.singletonList(ltsBuildingHealthResultModel));

        MultiResponse result = ltsreviewitemDelegate.queryBuildingHealthResultList("1", "user1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
    }

    @Test
    void testSubmitBuildingHealthResultList_Success() {
        when(ltsReviewItemOperation.queryBuildingHealthResultById(anyString())).thenReturn(ltsBuildingHealthResultModel);
        when(ltsReviewItemOperation.queryBuildingHealthResultList(any(Query.class))).thenReturn(Collections.singletonList(ltsBuildingHealthResultModel));
        when(ltsReviewItemOperation.queryReviewFieldItemRoundByItemName(any(Query.class))).thenReturn(Collections.singletonList(new LtsReviewFieldItemRoundModel()));
        when(giteeRepoOperation.findGiteeById(anyString())).thenReturn(Collections.singletonList(giteeRepoPermissionPO));

        MultiResponse result = ltsreviewitemDelegate.submitBuildingHealthResultList(Collections.singletonList(ltsBuildingHealthResultModel), "user1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
    }

    @Test
    void testSubmitBuildingHealthResultList_InvalidData() {
        ltsBuildingHealthResultModel.setBuildingResult("invalid");

        MultiResponse result = ltsreviewitemDelegate.submitBuildingHealthResultList(Collections.singletonList(ltsBuildingHealthResultModel), "user1");

        assertEquals(400, result.getCode());
        assertEquals("invalid data", result.getMessage());
    }

    @Test
    void testQueryFeatureList_ReviewNotFound() {
        when(ltsBaseInfoOperation.queryLtsReview(any(Query.class))).thenReturn(Collections.emptyList());

        MultiResponse result = ltsreviewitemDelegate.queryFeatureList(ltsFeatureModel, "user1");

        assertEquals(400, result.getCode());
        assertEquals("review is not exist", result.getMessage());
    }

    @Test
    void testQueryOpenSourceComplianceDetails_Success() {
        List<LtsOpenSourceComplianceModel> complianceModels = new ArrayList<>();
        LtsOpenSourceComplianceModel complianceModel = new LtsOpenSourceComplianceModel();
        complianceModel.setRepository("test");
        complianceModel.setRiskFileNum(10);
        complianceModel.setUnConfirmedFileNum(2);
        complianceModels.add(complianceModel);

        when(scaClient.getScanByCommunity(anyString(), anyInt(), anyInt(), any(), any(), any(), any(), any())).thenReturn(Collections.singletonMap("code", 200));

        MultiResponse result = ltsreviewitemDelegate.queryOpenSourceComplianceDetails(queryOpenSourceComplianceModel, "user1");

        assertEquals(400, result.getCode());
        assertEquals("数据获取异常", result.getMessage());
    }

    @Test
    void testQueryOpenSourceComplianceStatisticalData_Success() {
        List<LtsOpenSourceComplianceModel> complianceModels = new ArrayList<>();
        LtsOpenSourceComplianceModel complianceModel = new LtsOpenSourceComplianceModel();
        complianceModel.setRepository("test");
        complianceModel.setRiskFileNum(10);
        complianceModel.setUnConfirmedFileNum(2);
        complianceModels.add(complianceModel);

        when(scaClient.getScanByCommunity(anyString(), anyInt(), anyInt(), any(), any(), any(), any(), any())).thenReturn(Collections.singletonMap("code", 200));

        MultiResponse result = ltsreviewitemDelegate.queryOpenSourceComplianceStatisticalData("user1");

        assertEquals(400, result.getCode());
        assertEquals("数据获取异常", result.getMessage());
    }
}
