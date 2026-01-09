/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.operation;

import com.openlibing.platformrelease.openeuler.entity.model.ReviewInfoModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.*;
import com.openlibing.platformrelease.openeuler.enums.LtsReviewCollectionName;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class LtsBaseInfoOperationTest {

    @Mock
    private MongoTemplate mongoTemplate;

    @InjectMocks
    private LtsBaseInfoOperation ltsBaseInfoOperation;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // 使用反射设置私有字段
        setPrivateField(ltsBaseInfoOperation, "mongoTemplate", mongoTemplate);
    }

    private void setPrivateField(Object obj, String fieldName, Object value) {
        try {
            Field field = obj.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(obj, value);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    void testQueryLtsReview() {
        Query query = new Query();
        List<LtsReviewItems> expectedList = new ArrayList<>();
        when(mongoTemplate.find(eq(query), eq(LtsReviewItems.class), eq(LtsReviewCollectionName.LTS_REVIEW_ITEMS))).thenReturn(expectedList);
        
        List<LtsReviewItems> result = ltsBaseInfoOperation.queryLtsReview(query);
        
        assertNotNull(result);
        verify(mongoTemplate, times(1)).find(eq(query), eq(LtsReviewItems.class), eq(LtsReviewCollectionName.LTS_REVIEW_ITEMS));
    }

    @Test
    void testSaveLtsReviewItem() {
        LtsReviewItems ltsReviewItems = new LtsReviewItems();
        ltsReviewItems.setId("123");
        
        when(mongoTemplate.save(eq(ltsReviewItems), eq(LtsReviewCollectionName.LTS_REVIEW_ITEMS))).thenReturn(ltsReviewItems);
        
        String result = ltsBaseInfoOperation.saveLtsReviewItem(ltsReviewItems);
        
        assertNotNull(result);
        assertEquals("123", result);
        verify(mongoTemplate, times(1)).save(eq(ltsReviewItems), eq(LtsReviewCollectionName.LTS_REVIEW_ITEMS));
    }

    @Test
    void testQueryLtsReviewItemByReviewId() {
        String reviewId = "123";
        LtsReviewItems expectedItems = new LtsReviewItems();
        expectedItems.setId(reviewId);
        
        when(mongoTemplate.findOne(any(Query.class), eq(LtsReviewItems.class), eq(LtsReviewCollectionName.LTS_REVIEW_ITEMS))).thenReturn(expectedItems);
        
        LtsReviewItems result = ltsBaseInfoOperation.queryLtsReviewItemByReviewId(reviewId);
        
        assertNotNull(result);
        assertEquals(reviewId, result.getId());
        verify(mongoTemplate, times(1)).findOne(any(Query.class), eq(LtsReviewItems.class), eq(LtsReviewCollectionName.LTS_REVIEW_ITEMS));
    }

    @Test
    void testQueryLtsReviewTotalNum() {
        Query query = new Query();
        long expectedCount = 10;
        
        when(mongoTemplate.count(eq(query), eq(LtsReviewCollectionName.LTS_REVIEW_ITEMS))).thenReturn(expectedCount);
        
        long result = ltsBaseInfoOperation.queryLtsReviewTotalNum(query);
        
        assertEquals(expectedCount, result);
        verify(mongoTemplate, times(1)).count(eq(query), eq(LtsReviewCollectionName.LTS_REVIEW_ITEMS));
    }

    @Test
    void testQueryLtsReviewInfos() {
        Query query = new Query();
        List<LtsReviewItems> expectedList = new ArrayList<>();
        when(mongoTemplate.find(eq(query), eq(LtsReviewItems.class), eq(LtsReviewCollectionName.LTS_REVIEW_ITEMS))).thenReturn(expectedList);
        
        List<LtsReviewItems> result = ltsBaseInfoOperation.queryLtsReviewInfos(query);
        
        assertNotNull(result);
        verify(mongoTemplate, times(1)).find(eq(query), eq(LtsReviewItems.class), eq(LtsReviewCollectionName.LTS_REVIEW_ITEMS));
    }

    @Test
    void testQueryReviewIdsByCreatorId() {
        String currentId = "123";
        List<ReviewInfoModel> reviewList = new ArrayList<>();
        ReviewInfoModel review = new ReviewInfoModel();
        review.setId("review-1");
        reviewList.add(review);
        
        when(mongoTemplate.find(any(Query.class), eq(ReviewInfoModel.class), eq(LtsReviewCollectionName.LTS_REVIEW_ITEMS))).thenReturn(reviewList);
        
        List<String> result = ltsBaseInfoOperation.queryReviewIdsByCreatorId(currentId);
        
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("review-1", result.get(0));
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(ReviewInfoModel.class), eq(LtsReviewCollectionName.LTS_REVIEW_ITEMS));
    }

    @Test
    void testQueryReviewIdsByDecisionMaker() {
        String currentId = "123";
        List<ReviewInfoModel> reviewList = new ArrayList<>();
        ReviewInfoModel review = new ReviewInfoModel();
        review.setId("review-1");
        reviewList.add(review);
        
        when(mongoTemplate.find(any(Query.class), eq(ReviewInfoModel.class), eq(LtsReviewCollectionName.LTS_REVIEW_ITEMS))).thenReturn(reviewList);
        
        List<String> result = ltsBaseInfoOperation.queryReviewIdsByDecisionMaker(currentId);
        
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("review-1", result.get(0));
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(ReviewInfoModel.class), eq(LtsReviewCollectionName.LTS_REVIEW_ITEMS));
    }

    @Test
    void testQueryLtsReviewSig() {
        Query query = new Query();
        List<LtsReviewSigModel> expectedList = new ArrayList<>();
        when(mongoTemplate.find(eq(query), eq(LtsReviewSigModel.class), eq(LtsReviewCollectionName.LTS_REVIEW_SIG))).thenReturn(expectedList);
        
        List<LtsReviewSigModel> result = ltsBaseInfoOperation.queryLtsReviewSig(query);
        
        assertNotNull(result);
        verify(mongoTemplate, times(1)).find(eq(query), eq(LtsReviewSigModel.class), eq(LtsReviewCollectionName.LTS_REVIEW_SIG));
    }

    @Test
    void testSaveLtsReviewSig() {
        LtsReviewSigModel ltsReviewSigModel = new LtsReviewSigModel();
        ltsReviewSigModel.setId("123");
        
        when(mongoTemplate.save(eq(ltsReviewSigModel), eq(LtsReviewCollectionName.LTS_REVIEW_SIG))).thenReturn(ltsReviewSigModel);
        
        String result = ltsBaseInfoOperation.saveLtsReviewSig(ltsReviewSigModel);
        
        assertNotNull(result);
        assertEquals("123", result);
        verify(mongoTemplate, times(1)).save(eq(ltsReviewSigModel), eq(LtsReviewCollectionName.LTS_REVIEW_SIG));
    }

    @Test
    void testQueryLtsReviewSigById() {
        String sigId = "123";
        LtsReviewSigModel expectedModel = new LtsReviewSigModel();
        expectedModel.setId(sigId);
        
        when(mongoTemplate.findOne(any(Query.class), eq(LtsReviewSigModel.class), eq(LtsReviewCollectionName.LTS_REVIEW_SIG))).thenReturn(expectedModel);
        
        LtsReviewSigModel result = ltsBaseInfoOperation.queryLtsReviewSigById(sigId);
        
        assertNotNull(result);
        assertEquals(sigId, result.getId());
        verify(mongoTemplate, times(1)).findOne(any(Query.class), eq(LtsReviewSigModel.class), eq(LtsReviewCollectionName.LTS_REVIEW_SIG));
    }

    @Test
    void testQueryLtsReviewSigMember() {
        Query query = new Query();
        List<LtsReviewSigMemberModel> expectedList = new ArrayList<>();
        when(mongoTemplate.find(eq(query), eq(LtsReviewSigMemberModel.class), eq(LtsReviewCollectionName.LTS_REVIEW_SIG_MEMBER))).thenReturn(expectedList);
        
        List<LtsReviewSigMemberModel> result = ltsBaseInfoOperation.queryLtsReviewSigMember(query);
        
        assertNotNull(result);
        verify(mongoTemplate, times(1)).find(eq(query), eq(LtsReviewSigMemberModel.class), eq(LtsReviewCollectionName.LTS_REVIEW_SIG_MEMBER));
    }

    @Test
    void testSaveLtsReviewSigMember() {
        LtsReviewSigMemberModel ltsReviewSigMemberModel = new LtsReviewSigMemberModel();
        ltsReviewSigMemberModel.setId("123");
        
        when(mongoTemplate.save(eq(ltsReviewSigMemberModel), eq(LtsReviewCollectionName.LTS_REVIEW_SIG_MEMBER))).thenReturn(ltsReviewSigMemberModel);
        
        String result = ltsBaseInfoOperation.saveLtsReviewSigMember(ltsReviewSigMemberModel);
        
        assertNotNull(result);
        assertEquals("123", result);
        verify(mongoTemplate, times(1)).save(eq(ltsReviewSigMemberModel), eq(LtsReviewCollectionName.LTS_REVIEW_SIG_MEMBER));
    }

    @Test
    void testQueryLtsReviewSigMemberTotalNum() {
        Query query = new Query();
        long expectedCount = 5;
        
        when(mongoTemplate.count(eq(query), eq(LtsReviewCollectionName.LTS_REVIEW_SIG_MEMBER))).thenReturn(expectedCount);
        
        long result = ltsBaseInfoOperation.queryLtsReviewSigMemberTotalNum(query);
        
        assertEquals(expectedCount, result);
        verify(mongoTemplate, times(1)).count(eq(query), eq(LtsReviewCollectionName.LTS_REVIEW_SIG_MEMBER));
    }

    @Test
    void testQueryLtsReviewSigMemberById() {
        String sigMemberId = "123";
        LtsReviewSigMemberModel expectedModel = new LtsReviewSigMemberModel();
        expectedModel.setId(sigMemberId);
        
        when(mongoTemplate.findOne(any(Query.class), eq(LtsReviewSigMemberModel.class), eq(LtsReviewCollectionName.LTS_REVIEW_SIG_MEMBER))).thenReturn(expectedModel);
        
        LtsReviewSigMemberModel result = ltsBaseInfoOperation.queryLtsReviewSigMemberById(sigMemberId);
        
        assertNotNull(result);
        assertEquals(sigMemberId, result.getId());
        verify(mongoTemplate, times(1)).findOne(any(Query.class), eq(LtsReviewSigMemberModel.class), eq(LtsReviewCollectionName.LTS_REVIEW_SIG_MEMBER));
    }

    @Test
    void testQueryLtsReviewField() {
        Query query = new Query();
        List<LtsReviewFieldModel> expectedList = new ArrayList<>();
        when(mongoTemplate.find(eq(query), eq(LtsReviewFieldModel.class), eq(LtsReviewCollectionName.LTS_REVIEW_FIELD))).thenReturn(expectedList);
        
        List<LtsReviewFieldModel> result = ltsBaseInfoOperation.queryLtsReviewField(query);
        
        assertNotNull(result);
        verify(mongoTemplate, times(1)).find(eq(query), eq(LtsReviewFieldModel.class), eq(LtsReviewCollectionName.LTS_REVIEW_FIELD));
    }

    @Test
    void testQueryLtsReviewFieldItemTotalNum() {
        Query query = new Query();
        long expectedCount = 8;
        
        when(mongoTemplate.count(eq(query), eq(LtsReviewCollectionName.LTS_REVIEW_FIELD_ITEM))).thenReturn(expectedCount);
        
        long result = ltsBaseInfoOperation.queryLtsReviewFieldItemTotalNum(query);
        
        assertEquals(expectedCount, result);
        verify(mongoTemplate, times(1)).count(eq(query), eq(LtsReviewCollectionName.LTS_REVIEW_FIELD_ITEM));
    }

    @Test
    void testQueryLtsReviewFieldItem() {
        Query query = new Query();
        List<LtsReviewFieldItemModel> expectedList = new ArrayList<>();
        when(mongoTemplate.find(eq(query), eq(LtsReviewFieldItemModel.class), eq(LtsReviewCollectionName.LTS_REVIEW_FIELD_ITEM))).thenReturn(expectedList);
        
        List<LtsReviewFieldItemModel> result = ltsBaseInfoOperation.queryLtsReviewFieldItem(query);
        
        assertNotNull(result);
        verify(mongoTemplate, times(1)).find(eq(query), eq(LtsReviewFieldItemModel.class), eq(LtsReviewCollectionName.LTS_REVIEW_FIELD_ITEM));
    }

    @Test
    void testQueryLtsReviewFieldItemById() {
        String id = "123";
        LtsReviewFieldItemModel expectedModel = new LtsReviewFieldItemModel();
        expectedModel.setId(id);
        
        when(mongoTemplate.findOne(any(Query.class), eq(LtsReviewFieldItemModel.class), eq(LtsReviewCollectionName.LTS_REVIEW_FIELD_ITEM))).thenReturn(expectedModel);
        
        LtsReviewFieldItemModel result = ltsBaseInfoOperation.queryLtsReviewFieldItemById(id);
        
        assertNotNull(result);
        assertEquals(id, result.getId());
        verify(mongoTemplate, times(1)).findOne(any(Query.class), eq(LtsReviewFieldItemModel.class), eq(LtsReviewCollectionName.LTS_REVIEW_FIELD_ITEM));
    }

    @Test
    void testQuerySigByReviewId() {
        String reviewId = "123";
        List<LtsReviewFieldItemRoundModel> expectedList = new ArrayList<>();
        when(mongoTemplate.find(any(Query.class), eq(LtsReviewFieldItemRoundModel.class), eq(LtsReviewCollectionName.LTS_REVIEW_FIELD_ITEM_ROUND))).thenReturn(expectedList);
        
        List<LtsReviewFieldItemRoundModel> result = ltsBaseInfoOperation.querySigByReviewId(reviewId);
        
        assertNotNull(result);
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(LtsReviewFieldItemRoundModel.class), eq(LtsReviewCollectionName.LTS_REVIEW_FIELD_ITEM_ROUND));
    }

    @Test
    void testQueryLtsReviewVersion() {
        Query query = new Query();
        List<LtsReviewVersionModel> expectedList = new ArrayList<>();
        when(mongoTemplate.find(eq(query), eq(LtsReviewVersionModel.class), eq(LtsReviewCollectionName.LTS_REVIEW_VERSION))).thenReturn(expectedList);
        
        List<LtsReviewVersionModel> result = ltsBaseInfoOperation.queryLtsReviewVersion(query);
        
        assertNotNull(result);
        verify(mongoTemplate, times(1)).find(eq(query), eq(LtsReviewVersionModel.class), eq(LtsReviewCollectionName.LTS_REVIEW_VERSION));
    }

    @Test
    void testQueryLtsReviewVersionById() {
        String versionId = "123";
        LtsReviewVersionModel expectedModel = new LtsReviewVersionModel();
        expectedModel.setId(versionId);
        
        when(mongoTemplate.findOne(any(Query.class), eq(LtsReviewVersionModel.class), eq(LtsReviewCollectionName.LTS_REVIEW_VERSION))).thenReturn(expectedModel);
        
        LtsReviewVersionModel result = ltsBaseInfoOperation.queryLtsReviewVersionById(versionId);
        
        assertNotNull(result);
        assertEquals(versionId, result.getId());
        verify(mongoTemplate, times(1)).findOne(any(Query.class), eq(LtsReviewVersionModel.class), eq(LtsReviewCollectionName.LTS_REVIEW_VERSION));
    }

    @Test
    void testSaveLtsReviewRevision() {
        LtsReviewVersionModel ltsReviewVersionModel = new LtsReviewVersionModel();
        ltsReviewVersionModel.setId("123");
        
        when(mongoTemplate.save(eq(ltsReviewVersionModel), eq(LtsReviewCollectionName.LTS_REVIEW_VERSION))).thenReturn(ltsReviewVersionModel);
        
        String result = ltsBaseInfoOperation.saveLtsReviewRevision(ltsReviewVersionModel);
        
        assertNotNull(result);
        assertEquals("123", result);
        verify(mongoTemplate, times(1)).save(eq(ltsReviewVersionModel), eq(LtsReviewCollectionName.LTS_REVIEW_VERSION));
    }

    @Test
    void testQueryLtsReviewVersionTotalNum() {
        Query query = new Query();
        long expectedCount = 15;
        
        when(mongoTemplate.count(eq(query), eq(LtsReviewCollectionName.LTS_REVIEW_VERSION))).thenReturn(expectedCount);
        
        long result = ltsBaseInfoOperation.queryLtsReviewVersionTotalNum(query);
        
        assertEquals(expectedCount, result);
        verify(mongoTemplate, times(1)).count(eq(query), eq(LtsReviewCollectionName.LTS_REVIEW_VERSION));
    }
}
