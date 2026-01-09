/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.operation;

import com.openlibing.platformrelease.openeuler.entity.model.CveAndBugfixModel;
import com.openlibing.platformrelease.openeuler.entity.model.ReviewInfoModel;
import com.openlibing.platformrelease.openeuler.entity.vo.platformboard.BugFixesVo;
import com.openlibing.platformrelease.openeuler.enums.PublishReviewCollectionName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

class PlatformBoardOperationTest {

    private PlatformBoardOperation platformBoardOperation;

    @Mock
    private MongoTemplate mongoTemplate;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        platformBoardOperation = new PlatformBoardOperation();
        setPrivateField(platformBoardOperation, "mongoTemplate", mongoTemplate);
    }

    private void setPrivateField(Object object, String fieldName, Object value) {
        try {
            Field field = object.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(object, value);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    void testQueryReviewLst() {
        String createTimeStart = "2024-01-01";
        String createTimeEnd = "2024-01-31";

        List<ReviewInfoModel> expectedReviews = new ArrayList<>();
        ReviewInfoModel review1 = new ReviewInfoModel();
        review1.setId("review-1");
        review1.setProjectId("openeuler");
        expectedReviews.add(review1);

        when(mongoTemplate.find(any(Query.class), eq(ReviewInfoModel.class), eq(PublishReviewCollectionName.REVIEW_ITEMS)))
                .thenReturn(expectedReviews);

        List<ReviewInfoModel> result = platformBoardOperation.queryReviewLst(createTimeStart, createTimeEnd);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("review-1", result.get(0).getId());
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(ReviewInfoModel.class), eq(PublishReviewCollectionName.REVIEW_ITEMS));
    }

    @Test
    void testQueryAllCveOrBugfixSumTotals() {
        List<String> reviewIds = Arrays.asList("review-1", "review-2");
        String type = "cve";

        List<CveAndBugfixModel> cveList = new ArrayList<>();
        CveAndBugfixModel cve1 = new CveAndBugfixModel();
        cve1.setReviewId("review-1");
        cveList.add(cve1);
        CveAndBugfixModel cve2 = new CveAndBugfixModel();
        cve2.setReviewId("review-1");
        cveList.add(cve2);
        CveAndBugfixModel cve3 = new CveAndBugfixModel();
        cve3.setReviewId("review-2");
        cveList.add(cve3);

        when(mongoTemplate.find(any(Query.class), eq(CveAndBugfixModel.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES)))
                .thenReturn(cveList);

        Map<String, Long> result = platformBoardOperation.queryAllCveOrBugfixSumTotals(reviewIds, type);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(2L, result.get("review-1"));
        assertEquals(1L, result.get("review-2"));
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(CveAndBugfixModel.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }

    @Test
    void testQueryAllCveOrBugfixSumTotals_EmptyResult() {
        List<String> reviewIds = Arrays.asList("review-1", "review-2");
        String type = "cve";

        when(mongoTemplate.find(any(Query.class), eq(CveAndBugfixModel.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES)))
                .thenReturn(new ArrayList<>());

        Map<String, Long> result = platformBoardOperation.queryAllCveOrBugfixSumTotals(reviewIds, type);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(CveAndBugfixModel.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }

    @Test
    void testQueryCveList() {
        Query query = new Query();
        query.addCriteria(Criteria.where("type").is("cve"));

        List<BugFixesVo> expectedCves = new ArrayList<>();
        BugFixesVo cve1 = new BugFixesVo();
        cve1.setIssueTitle("cve-1");
        expectedCves.add(cve1);

        when(mongoTemplate.find(eq(query), eq(BugFixesVo.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES)))
                .thenReturn(expectedCves);

        List<BugFixesVo> result = platformBoardOperation.queryCveList(query);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("cve-1", result.get(0).getIssueTitle());
        verify(mongoTemplate, times(1)).find(eq(query), eq(BugFixesVo.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }

    @Test
    void testQueryAllCveAndBugfixSigNameSet() {
        List<String> reviewIds = Arrays.asList("review-1", "review-2");

        List<CveAndBugfixModel> bugfixList = new ArrayList<>();
        CveAndBugfixModel bugfix1 = new CveAndBugfixModel();
        bugfix1.setSigName("sig1");
        bugfixList.add(bugfix1);
        CveAndBugfixModel bugfix2 = new CveAndBugfixModel();
        bugfix2.setSigName("sig2");
        bugfixList.add(bugfix2);
        CveAndBugfixModel bugfix3 = new CveAndBugfixModel();
        bugfix3.setSigName("sig1");
        bugfixList.add(bugfix3);

        when(mongoTemplate.find(any(Query.class), eq(CveAndBugfixModel.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES)))
                .thenReturn(bugfixList);

        Set<String> result = platformBoardOperation.queryAllCveAndBugfixSigNameSet(reviewIds);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains("sig1"));
        assertTrue(result.contains("sig2"));
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(CveAndBugfixModel.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }

    @Test
    void testQueryAllCveAndBugfixSigNameSum() {
        List<String> reviewIds = Arrays.asList("review-1", "review-2");
        Set<String> sigNameSet = new HashSet<>(Arrays.asList("sig1", "sig2"));
        Map<String, String> reviewIdToVersionMap = new HashMap<>();
        reviewIdToVersionMap.put("review-1", "23.09");
        reviewIdToVersionMap.put("review-2", "22.03");

        List<CveAndBugfixModel> bugfixList = new ArrayList<>();
        CveAndBugfixModel bugfix1 = new CveAndBugfixModel();
        bugfix1.setSigName("sig1");
        bugfix1.setReviewId("review-1");
        bugfixList.add(bugfix1);
        CveAndBugfixModel bugfix2 = new CveAndBugfixModel();
        bugfix2.setSigName("sig1");
        bugfix2.setReviewId("review-1");
        bugfixList.add(bugfix2);
        CveAndBugfixModel bugfix3 = new CveAndBugfixModel();
        bugfix3.setSigName("sig2");
        bugfix3.setReviewId("review-2");
        bugfixList.add(bugfix3);

        when(mongoTemplate.find(any(Query.class), eq(CveAndBugfixModel.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES)))
                .thenReturn(bugfixList);

        Map<String, Map<String, Long>> result = platformBoardOperation.queryAllCveAndBugfixSigNameSum(reviewIds, sigNameSet, reviewIdToVersionMap);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.containsKey("sig1"));
        assertTrue(result.containsKey("sig2"));
        assertEquals(2L, result.get("sig1").get("23.09"));
        assertEquals(1L, result.get("sig2").get("22.03"));
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(CveAndBugfixModel.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }

    @Test
    void testQueryAllCveAndBugfixSigNameSum_EmptyMapping() {
        List<String> reviewIds = Arrays.asList("review-1", "review-2");
        Set<String> sigNameSet = new HashSet<>(Arrays.asList("sig1", "sig2"));
        Map<String, String> reviewIdToVersionMap = new HashMap<>(); // 空映射

        List<CveAndBugfixModel> bugfixList = new ArrayList<>();
        CveAndBugfixModel bugfix1 = new CveAndBugfixModel();
        bugfix1.setSigName("sig1");
        bugfix1.setReviewId("review-1");
        bugfixList.add(bugfix1);

        when(mongoTemplate.find(any(Query.class), eq(CveAndBugfixModel.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES)))
                .thenReturn(bugfixList);

        Map<String, Map<String, Long>> result = platformBoardOperation.queryAllCveAndBugfixSigNameSum(reviewIds, sigNameSet, reviewIdToVersionMap);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(CveAndBugfixModel.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }
}
