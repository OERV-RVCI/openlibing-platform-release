/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.impl;

import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.PlatformBoardQueryModel;
import com.openlibing.platformrelease.openeuler.entity.model.ReviewInfoModel;
import com.openlibing.platformrelease.openeuler.entity.vo.platformboard.BugFixesVo;
import com.openlibing.platformrelease.openeuler.operation.PlatformBoardOperation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.mongodb.core.query.Query;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyList;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.when;

public class PlatformboardDelegateImplTest {

    @InjectMocks
    private PlatformboardDelegateImpl platformboardDelegate;

    @Mock
    private PlatformBoardOperation platformBoardOperation;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
    }

    // 反射设置私有字段
    private void setPrivateField(Object obj, String fieldName, Object value) throws Exception {
        Field field = obj.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(obj, value);
    }

    @Test
    void testQueryPlatformCveOrBugfixSumList_InvalidQueryType() {
        PlatformBoardQueryModel queryModel = new PlatformBoardQueryModel();
        queryModel.setQueryType("invalid");
        queryModel.setCreateTimeStart("2023-01-01");
        queryModel.setCreateTimeEnd("2023-01-31");

        MultiResponse result = platformboardDelegate.queryPlatformCveOrBugfixSumList(queryModel, "1");

        assertEquals(400, result.getCode());
        assertEquals("Invalid query type", result.getMessage());
    }

    @Test
    void testQueryPlatformCveOrBugfixSumList_InvalidTimeRange() {
        PlatformBoardQueryModel queryModel = new PlatformBoardQueryModel();
        queryModel.setQueryType("cve");
        queryModel.setCreateTimeStart("2023-01-31");
        queryModel.setCreateTimeEnd("2023-01-01");

        MultiResponse result = platformboardDelegate.queryPlatformCveOrBugfixSumList(queryModel, "1");

        assertEquals(400, result.getCode());
        assertEquals("Invalid time range: start date should be before end date", result.getMessage());
    }

    @Test
    void testQueryPlatformCveOrBugfixSumList_EmptyReviewList() {
        PlatformBoardQueryModel queryModel = new PlatformBoardQueryModel();
        queryModel.setQueryType("cve");
        queryModel.setCreateTimeStart("2023-01-01");
        queryModel.setCreateTimeEnd("2023-01-31");

        when(platformBoardOperation.queryReviewLst(anyString(), anyString())).thenReturn(new ArrayList<>());

        MultiResponse result = platformboardDelegate.queryPlatformCveOrBugfixSumList(queryModel, "1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
    }

    @Test
    void testQueryPlatformCveOrBugfixSumList_Success() {
        PlatformBoardQueryModel queryModel = new PlatformBoardQueryModel();
        queryModel.setQueryType("cve");
        queryModel.setCreateTimeStart("2023-01-01");
        queryModel.setCreateTimeEnd("2023-01-31");

        ReviewInfoModel reviewInfoModel = new ReviewInfoModel();
        reviewInfoModel.setId("1");
        reviewInfoModel.setVersionNumSub("23.03");
        reviewInfoModel.setUpdateDateName("2023-01");

        List<ReviewInfoModel> reviewInfoModelList = Arrays.asList(reviewInfoModel);

        Map<String, Long> sumTotalMap = new HashMap<>();
        sumTotalMap.put("1", 5L);

        when(platformBoardOperation.queryReviewLst(anyString(), anyString())).thenReturn(reviewInfoModelList);
        when(platformBoardOperation.queryAllCveOrBugfixSumTotals(anyList(), anyString())).thenReturn(sumTotalMap);

        MultiResponse result = platformboardDelegate.queryPlatformCveOrBugfixSumList(queryModel, "1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
    }

    @Test
    void testQueryPlatformCveOrBugfixSumListResult() {
        String queryType = "cve";

        ReviewInfoModel reviewInfoModel = new ReviewInfoModel();
        reviewInfoModel.setId("1");
        reviewInfoModel.setVersionNumSub("23.03");
        reviewInfoModel.setUpdateDateName("2023-01");

        List<ReviewInfoModel> reviewInfoModelList = Arrays.asList(reviewInfoModel);

        Map<String, Long> sumTotalMap = new HashMap<>();
        sumTotalMap.put("1", 5L);

        when(platformBoardOperation.queryAllCveOrBugfixSumTotals(anyList(), anyString())).thenReturn(sumTotalMap);

        Map<String, Object> result = platformboardDelegate.queryPlatformCveOrBugfixSumListResult(queryType, reviewInfoModelList);

        assertEquals(1, ((List<?>) result.get("header")).size());
        assertEquals(1, ((List<?>) result.get("rows")).size());
    }

    @Test
    void testValidateTimeRange_NullTimeRange() {
        PlatformBoardQueryModel queryModel = new PlatformBoardQueryModel();

        MultiResponse result = platformboardDelegate.validateTimeRange(queryModel);

        assertEquals(400, result.getCode());
        assertEquals("Time range is required", result.getMessage());
    }

    @Test
    void testValidateTimeRange_InvalidDateFormat() {
        PlatformBoardQueryModel queryModel = new PlatformBoardQueryModel();
        queryModel.setCreateTimeStart("invalid");
        queryModel.setCreateTimeEnd("2023-01-31");

        MultiResponse result = platformboardDelegate.validateTimeRange(queryModel);

        assertEquals(400, result.getCode());
        assertEquals("Invalid date format", result.getMessage());
    }

    @Test
    void testValidateTimeRange_Valid() {
        PlatformBoardQueryModel queryModel = new PlatformBoardQueryModel();
        queryModel.setCreateTimeStart("2023-01-01");
        queryModel.setCreateTimeEnd("2023-01-31");

        MultiResponse result = platformboardDelegate.validateTimeRange(queryModel);

        assertEquals(null, result);
    }

    @Test
    void testQueryBugFixesList_EmptyReviewList() {
        PlatformBoardQueryModel queryModel = new PlatformBoardQueryModel();
        queryModel.setCreateTimeStart("2023-01-01");
        queryModel.setCreateTimeEnd("2023-01-31");

        when(platformBoardOperation.queryReviewLst(anyString(), anyString())).thenReturn(new ArrayList<>());

        MultiResponse result = platformboardDelegate.queryBugFixesList(queryModel, "1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
    }

    @Test
    void testQueryBugFixesList_Success() {
        PlatformBoardQueryModel queryModel = new PlatformBoardQueryModel();
        queryModel.setCreateTimeStart("2023-01-01");
        queryModel.setCreateTimeEnd("2023-01-31");
        queryModel.setCurrentPage(1);
        queryModel.setPageSize(10);

        ReviewInfoModel reviewInfoModel = new ReviewInfoModel();
        reviewInfoModel.setId("1");

        List<ReviewInfoModel> reviewInfoModelList = Arrays.asList(reviewInfoModel);

        BugFixesVo bugFixesVo = new BugFixesVo();
        bugFixesVo.setIssueTitle("CVE-2023-0001");
        bugFixesVo.setSoftware("test");
        bugFixesVo.setScoreNumber(8.0);

        List<BugFixesVo> bugFixesVoList = Arrays.asList(bugFixesVo);

        when(platformBoardOperation.queryReviewLst(anyString(), anyString())).thenReturn(reviewInfoModelList);
        when(platformBoardOperation.queryCveList(any(Query.class))).thenReturn(bugFixesVoList);

        MultiResponse result = platformboardDelegate.queryBugFixesList(queryModel, "1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
    }

    @Test
    void testGetResult() {
        List<String> testList = Arrays.asList("1", "2", "3", "4", "5");

        List<?> result = platformboardDelegate.getResult(testList, 1, 2);

        assertEquals(2, result.size());
        assertEquals("1", result.get(0));
        assertEquals("2", result.get(1));
    }

    @Test
    void testGetResult_EmptyList() {
        List<String> testList = new ArrayList<>();

        List<?> result = platformboardDelegate.getResult(testList, 1, 2);

        assertEquals(0, result.size());
    }

    @Test
    void testQuerySigProportionList_EmptyReviewList() {
        PlatformBoardQueryModel queryModel = new PlatformBoardQueryModel();
        queryModel.setCreateTimeStart("2023-01-01");
        queryModel.setCreateTimeEnd("2023-01-31");

        when(platformBoardOperation.queryReviewLst(anyString(), anyString())).thenReturn(new ArrayList<>());

        MultiResponse result = platformboardDelegate.querySigProportionList(queryModel, "1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
    }

    @Test
    void testQuerySigProportionList_EmptySigNameSet() {
        PlatformBoardQueryModel queryModel = new PlatformBoardQueryModel();
        queryModel.setCreateTimeStart("2023-01-01");
        queryModel.setCreateTimeEnd("2023-01-31");

        ReviewInfoModel reviewInfoModel = new ReviewInfoModel();
        reviewInfoModel.setId("1");

        List<ReviewInfoModel> reviewInfoModelList = Arrays.asList(reviewInfoModel);
        List<String> reviewIds = Arrays.asList("1");
        Set<String> sigNameSet = new HashSet<>();

        when(platformBoardOperation.queryReviewLst(anyString(), anyString())).thenReturn(reviewInfoModelList);
        when(platformBoardOperation.queryAllCveAndBugfixSigNameSet(anyList())).thenReturn(sigNameSet);

        MultiResponse result = platformboardDelegate.querySigProportionList(queryModel, "1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
    }

    @Test
    void testQuerySigProportionList_Success() {
        PlatformBoardQueryModel queryModel = new PlatformBoardQueryModel();
        queryModel.setCreateTimeStart("2023-01-01");
        queryModel.setCreateTimeEnd("2023-01-31");

        ReviewInfoModel reviewInfoModel = new ReviewInfoModel();
        reviewInfoModel.setId("1");
        reviewInfoModel.setVersionNumSub("23.03");

        List<ReviewInfoModel> reviewInfoModelList = Arrays.asList(reviewInfoModel);
        List<String> reviewIds = Arrays.asList("1");
        Set<String> sigNameSet = new HashSet<>(Arrays.asList("sig1"));

        Map<String, Map<String, Long>> sumMap = new HashMap<>();
        Map<String, Long> sig1Map = new HashMap<>();
        sig1Map.put("23.03", 5L);
        sumMap.put("sig1", sig1Map);

        when(platformBoardOperation.queryReviewLst(anyString(), anyString())).thenReturn(reviewInfoModelList);
        when(platformBoardOperation.queryAllCveAndBugfixSigNameSet(anyList())).thenReturn(sigNameSet);
        when(platformBoardOperation.queryAllCveAndBugfixSigNameSum(anyList(), anySet(), anyMap())).thenReturn(sumMap);

        MultiResponse result = platformboardDelegate.querySigProportionList(queryModel, "1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
    }

    @Test
    void testQuerySigProportionListResult() {
        ReviewInfoModel reviewInfoModel = new ReviewInfoModel();
        reviewInfoModel.setId("1");
        reviewInfoModel.setVersionNumSub("23.03");

        List<ReviewInfoModel> reviewInfoModelList = Arrays.asList(reviewInfoModel);
        List<String> reviewIds = Arrays.asList("1");
        Set<String> sigNameSet = new HashSet<>(Arrays.asList("sig1"));

        Map<String, Map<String, Long>> sumMap = new HashMap<>();
        Map<String, Long> sig1Map = new HashMap<>();
        sig1Map.put("23.03", 5L);
        sumMap.put("sig1", sig1Map);

        when(platformBoardOperation.queryAllCveAndBugfixSigNameSum(anyList(), anySet(), anyMap())).thenReturn(sumMap);

        Map<String, Object> result = platformboardDelegate.querySigProportionListResult(reviewInfoModelList, reviewIds, sigNameSet);

        assertEquals(2, ((List<?>) result.get("header")).size());
        assertEquals(1, ((List<?>) result.get("rows")).size());
    }
}
