/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.operation;

import com.mongodb.client.result.UpdateResult;
import com.openlibing.platformrelease.openeuler.entity.model.*;
import com.openlibing.platformrelease.openeuler.enums.PublishReviewCollectionName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

class PublishReviewOperationTest {

    private PublishReviewOperation publishReviewOperation;

    @Mock
    private MongoTemplate mongoTemplate;

    @Mock
    private UpdateResult updateResult;

    @Mock
    private AggregationResults<Map> aggregationResults;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        publishReviewOperation = new PublishReviewOperation();
        setPrivateField(publishReviewOperation, "mongoTemplate", mongoTemplate);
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
    void testAddField() {
        ReviewFieldWriteModel fieldModel = new ReviewFieldWriteModel();
        fieldModel.setFieldName("test-field");

        when(mongoTemplate.save(eq(fieldModel), eq(PublishReviewCollectionName.REVIEW_FIELDS)))
                .thenReturn(fieldModel);

        ReviewFieldWriteModel result = publishReviewOperation.addField(fieldModel);

        assertNotNull(result);
        assertEquals("test-field", result.getFieldName());
        verify(mongoTemplate, times(1)).save(eq(fieldModel), eq(PublishReviewCollectionName.REVIEW_FIELDS));
    }

    @Test
    void testAddField_NullModel() {
        ReviewFieldWriteModel result = publishReviewOperation.addField(null);

        assertNull(result);
        verify(mongoTemplate, times(0)).save(any(ReviewFieldWriteModel.class), eq(PublishReviewCollectionName.REVIEW_FIELDS));
    }

    @Test
    void testSaveReviewInfo() {
        ReviewInfoModel reviewInfo = new ReviewInfoModel();
        reviewInfo.setId("test-review-id");

        when(mongoTemplate.save(eq(reviewInfo), eq(PublishReviewCollectionName.REVIEW_ITEMS)))
                .thenReturn(reviewInfo);

        ReviewInfoModel result = publishReviewOperation.saveReviewInfo(reviewInfo);

        assertNotNull(result);
        assertEquals("test-review-id", result.getId());
        verify(mongoTemplate, times(1)).save(eq(reviewInfo), eq(PublishReviewCollectionName.REVIEW_ITEMS));
    }

    @Test
    void testSaveReviewFieldInReviewItem() {
        ReviewFieldInReviewItemModel item = new ReviewFieldInReviewItemModel();
        item.setId("test-item-id");

        when(mongoTemplate.save(eq(item), eq(PublishReviewCollectionName.REVIEW_FIELD_ITEMS_IN_REVIEW)))
                .thenReturn(item);

        ReviewFieldInReviewItemModel result = publishReviewOperation.saveReviewFieldInReviewItem(item);

        assertNotNull(result);
        assertEquals("test-item-id", result.getId());
        verify(mongoTemplate, times(1)).save(eq(item), eq(PublishReviewCollectionName.REVIEW_FIELD_ITEMS_IN_REVIEW));
    }

    @Test
    void testModifyField() {
        ReviewFieldWriteModel fieldModel = new ReviewFieldWriteModel();
        fieldModel.setId("test-field-id");
        fieldModel.setFieldName("updated-field-name");

        publishReviewOperation.modifyField(fieldModel);

        verify(mongoTemplate, times(1)).updateFirst(any(Query.class), any(Update.class), eq(PublishReviewCollectionName.REVIEW_FIELDS));
    }

    @Test
    void testDeleteField() {
        String fieldId = "test-field-id";

        when(mongoTemplate.updateMulti(any(Query.class), any(Update.class), eq(PublishReviewCollectionName.REVIEW_FIELD_ITEMS)))
                .thenReturn(updateResult);
        when(updateResult.getUpsertedId()).thenReturn(null);

        publishReviewOperation.deleteField(fieldId);

        verify(mongoTemplate, times(1)).updateMulti(any(Query.class), any(Update.class), eq(PublishReviewCollectionName.REVIEW_FIELD_ITEMS));
        verify(mongoTemplate, times(1)).updateFirst(any(Query.class), any(Update.class), eq(PublishReviewCollectionName.REVIEW_FIELDS));
    }

    @Test
    void testGetFieldByProjectId() {
        String projectId = "test-project-id";

        List<ReviewFieldWriteModel> expectedFields = new ArrayList<>();
        ReviewFieldWriteModel field1 = new ReviewFieldWriteModel();
        field1.setFieldName("field1");
        expectedFields.add(field1);

        when(mongoTemplate.find(any(Query.class), eq(ReviewFieldWriteModel.class), eq(PublishReviewCollectionName.REVIEW_FIELDS)))
                .thenReturn(expectedFields);

        List<ReviewFieldWriteModel> result = publishReviewOperation.getFieldByProjectId(projectId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("field1", result.get(0).getFieldName());
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(ReviewFieldWriteModel.class), eq(PublishReviewCollectionName.REVIEW_FIELDS));
    }

    @Test
    void testGetFieldByFieldId() {
        String fieldId = "test-field-id";

        ReviewFieldWriteModel expectedField = new ReviewFieldWriteModel();
        expectedField.setFieldName("test-field");

        when(mongoTemplate.findOne(any(Query.class), eq(ReviewFieldWriteModel.class), eq(PublishReviewCollectionName.REVIEW_FIELDS)))
                .thenReturn(expectedField);

        ReviewFieldWriteModel result = publishReviewOperation.getFieldByFieldId(fieldId);

        assertNotNull(result);
        assertEquals("test-field", result.getFieldName());
        verify(mongoTemplate, times(1)).findOne(any(Query.class), eq(ReviewFieldWriteModel.class), eq(PublishReviewCollectionName.REVIEW_FIELDS));
    }

    @Test
    void testQueryReviewFieldsByProjectId() {
        String projectId = "test-project-id";

        List<ReviewFieldWriteModel> expectedFields = new ArrayList<>();
        ReviewFieldWriteModel field1 = new ReviewFieldWriteModel();
        field1.setFieldName("field1");
        expectedFields.add(field1);

        when(mongoTemplate.find(any(Query.class), eq(ReviewFieldWriteModel.class), eq(PublishReviewCollectionName.REVIEW_FIELDS)))
                .thenReturn(expectedFields);

        List<ReviewFieldWriteModel> result = publishReviewOperation.queryReviewFieldsByProjectId(projectId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("field1", result.get(0).getFieldName());
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(ReviewFieldWriteModel.class), eq(PublishReviewCollectionName.REVIEW_FIELDS));
    }

    @Test
    void testQueryReviewFieldItemsByQuery() {
        Query query = new Query();
        query.addCriteria(Criteria.where("fieldId").is("test-field-id"));

        List<ReviewFieldItemWriteModel> expectedItems = new ArrayList<>();
        ReviewFieldItemWriteModel item1 = new ReviewFieldItemWriteModel();
        item1.setContent("item1");
        expectedItems.add(item1);

        when(mongoTemplate.find(eq(query), eq(ReviewFieldItemWriteModel.class), eq(PublishReviewCollectionName.REVIEW_FIELD_ITEMS)))
                .thenReturn(expectedItems);

        List<ReviewFieldItemWriteModel> result = publishReviewOperation.queryReviewFieldItems(query);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("item1", result.get(0).getContent());
        verify(mongoTemplate, times(1)).find(eq(query), eq(ReviewFieldItemWriteModel.class), eq(PublishReviewCollectionName.REVIEW_FIELD_ITEMS));
    }

    @Test
    void testQueryReviewFieldItemId() {
        String id = "test-item-id";

        ReviewFieldItemWriteModel expectedItem = new ReviewFieldItemWriteModel();
        expectedItem.setContent("test-item");

        when(mongoTemplate.findOne(any(Query.class), eq(ReviewFieldItemWriteModel.class), eq(PublishReviewCollectionName.REVIEW_FIELD_ITEMS)))
                .thenReturn(expectedItem);

        ReviewFieldItemWriteModel result = publishReviewOperation.queryReviewFieldItemId(id);

        assertNotNull(result);
        assertEquals("test-item", result.getContent());
        verify(mongoTemplate, times(1)).findOne(any(Query.class), eq(ReviewFieldItemWriteModel.class), eq(PublishReviewCollectionName.REVIEW_FIELD_ITEMS));
    }

    @Test
    void testAddFieldItem() {
        ReviewFieldItemWriteModel itemModel = new ReviewFieldItemWriteModel();
        itemModel.setContent("test-item");

        when(mongoTemplate.save(eq(itemModel), eq(PublishReviewCollectionName.REVIEW_FIELD_ITEMS)))
                .thenReturn(itemModel);

        ReviewFieldItemWriteModel result = publishReviewOperation.addFieldItem(itemModel);

        assertNotNull(result);
        assertEquals("test-item", result.getContent());
        verify(mongoTemplate, times(1)).save(eq(itemModel), eq(PublishReviewCollectionName.REVIEW_FIELD_ITEMS));
    }

    @Test
    void testAddFieldItem_NullModel() {
        ReviewFieldItemWriteModel result = publishReviewOperation.addFieldItem(null);

        assertNull(result);
        verify(mongoTemplate, times(0)).save(any(ReviewFieldItemWriteModel.class), eq(PublishReviewCollectionName.REVIEW_FIELD_ITEMS));
    }

    @Test
    void testModifyFieldItem() {
        ReviewFieldItemWriteModel itemModel = new ReviewFieldItemWriteModel();
        itemModel.setId("test-item-id");
        itemModel.setContent("updated-content");

        publishReviewOperation.modifyFieldItem(itemModel);

        verify(mongoTemplate, times(1)).updateFirst(any(Query.class), any(Update.class), eq(PublishReviewCollectionName.REVIEW_FIELD_ITEMS));
    }

    @Test
    void testDeleteFieldItemByFieldItemId() {
        String fieldItemId = "test-item-id1,test-item-id2";

        publishReviewOperation.deleteFieldItemByFieldItemId(fieldItemId);

        verify(mongoTemplate, times(1)).updateMulti(any(Query.class), any(Update.class), eq(PublishReviewCollectionName.REVIEW_FIELD_ITEMS));
    }

    @Test
    void testDeleteFieldItemByFieldId() {
        String fieldId = "test-field-id";

        when(mongoTemplate.updateMulti(any(Query.class), any(Update.class), eq(PublishReviewCollectionName.REVIEW_FIELD_ITEMS)))
                .thenReturn(updateResult);
        when(updateResult.getUpsertedId()).thenReturn(null);

        publishReviewOperation.deleteFieldItemByFieldId(fieldId);

        verify(mongoTemplate, times(1)).updateMulti(any(Query.class), any(Update.class), eq(PublishReviewCollectionName.REVIEW_FIELD_ITEMS));
    }

    @Test
    void testQueryReviewIdsByCreatorId() {
        String currentId = "test-user-id";

        List<ReviewInfoModel> expectedReviews = new ArrayList<>();
        ReviewInfoModel review1 = new ReviewInfoModel();
        review1.setId("review1");
        expectedReviews.add(review1);

        when(mongoTemplate.find(any(Query.class), eq(ReviewInfoModel.class), eq(PublishReviewCollectionName.REVIEW_ITEMS)))
                .thenReturn(expectedReviews);

        List<String> result = publishReviewOperation.queryReviewIdsByCreatorId(currentId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("review1", result.get(0));
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(ReviewInfoModel.class), eq(PublishReviewCollectionName.REVIEW_ITEMS));
    }

    @Test
    void testQueryReviewIdsByReviewer() {
        String currentId = "test-user-id";

        List<ReviewFieldInReviewItemModel> expectedItems = new ArrayList<>();
        ReviewFieldInReviewItemModel item1 = new ReviewFieldInReviewItemModel();
        item1.setReviewId("review1");
        expectedItems.add(item1);

        when(mongoTemplate.find(any(Query.class), eq(ReviewFieldInReviewItemModel.class), eq(PublishReviewCollectionName.REVIEW_FIELD_ITEMS_IN_REVIEW)))
                .thenReturn(expectedItems);

        List<String> result = publishReviewOperation.queryReviewIdsByReviewer(currentId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("review1", result.get(0));
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(ReviewFieldInReviewItemModel.class), eq(PublishReviewCollectionName.REVIEW_FIELD_ITEMS_IN_REVIEW));
    }

    @Test
    void testQueryReviewIdsByMainReviewer() {
        String currentId = "test-user-id";

        List<ReviewInfoModel> expectedReviews = new ArrayList<>();
        ReviewInfoModel review1 = new ReviewInfoModel();
        review1.setId("review1");
        expectedReviews.add(review1);

        when(mongoTemplate.find(any(Query.class), eq(ReviewInfoModel.class), eq(PublishReviewCollectionName.REVIEW_ITEMS)))
                .thenReturn(expectedReviews);

        List<String> result = publishReviewOperation.queryReviewIdsByMainReviewer(currentId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("review1", result.get(0));
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(ReviewInfoModel.class), eq(PublishReviewCollectionName.REVIEW_ITEMS));
    }

    @Test
    void testBatchDeletionReviewByReviewId() {
        List<String> reviewIds = Arrays.asList("review1", "review2");

        publishReviewOperation.batchDeletionReviewByReviewId(reviewIds);

        verify(mongoTemplate, times(1)).updateMulti(any(Query.class), any(Update.class), eq(PublishReviewCollectionName.REVIEW_ITEMS));
    }

    @Test
    void testQueryReviewInfoByReviewId() {
        String reviewId = "test-review-id";

        ReviewInfoModel expectedReview = new ReviewInfoModel();
        expectedReview.setId("test-review-id");

        when(mongoTemplate.findOne(any(Query.class), eq(ReviewInfoModel.class), eq(PublishReviewCollectionName.REVIEW_ITEMS)))
                .thenReturn(expectedReview);

        ReviewInfoModel result = publishReviewOperation.queryReviewInfoByReviewId(reviewId);

        assertNotNull(result);
        assertEquals("test-review-id", result.getId());
        verify(mongoTemplate, times(1)).findOne(any(Query.class), eq(ReviewInfoModel.class), eq(PublishReviewCollectionName.REVIEW_ITEMS));
    }

    @Test
    void testQueryReviewInfoByReviewIdList() {
        List<String> reviewIdList = Arrays.asList("review1", "review2");

        List<ReviewInfoModel> expectedReviews = new ArrayList<>();
        ReviewInfoModel review1 = new ReviewInfoModel();
        review1.setId("review1");
        expectedReviews.add(review1);

        when(mongoTemplate.find(any(Query.class), eq(ReviewInfoModel.class), eq(PublishReviewCollectionName.REVIEW_ITEMS)))
                .thenReturn(expectedReviews);

        List<ReviewInfoModel> result = publishReviewOperation.queryReviewInfoByReviewIdList(reviewIdList);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("review1", result.get(0).getId());
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(ReviewInfoModel.class), eq(PublishReviewCollectionName.REVIEW_ITEMS));
    }

    @Test
    void testQueryReviewFieldItems() {
        String reviewId = "test-review-id";

        List<ReviewFieldInReviewItemModel> expectedItems = new ArrayList<>();
        ReviewFieldInReviewItemModel item1 = new ReviewFieldInReviewItemModel();
        item1.setReviewId("test-review-id");
        expectedItems.add(item1);

        when(mongoTemplate.find(any(Query.class), eq(ReviewFieldInReviewItemModel.class), eq(PublishReviewCollectionName.REVIEW_FIELD_ITEMS_IN_REVIEW)))
                .thenReturn(expectedItems);

        List<ReviewFieldInReviewItemModel> result = publishReviewOperation.queryReviewFieldItems(reviewId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("test-review-id", result.get(0).getReviewId());
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(ReviewFieldInReviewItemModel.class), eq(PublishReviewCollectionName.REVIEW_FIELD_ITEMS_IN_REVIEW));
    }

    @Test
    void testGetPublishResultDetailByReviewId() {
        String reviewId = "test-review-id";

        Map<String, Object> expectedDetail = new HashMap<>();
        expectedDetail.put("publishResultDetail", "test-detail");

        when(mongoTemplate.findOne(any(Query.class), eq(Map.class), eq(PublishReviewCollectionName.REVIEW_ITEMS)))
                .thenReturn(expectedDetail);

        Map<String, Object> result = publishReviewOperation.getPublishResultDetailByReviewId(reviewId);

        assertNotNull(result);
        assertEquals("test-detail", result.get("publishResultDetail"));
        verify(mongoTemplate, times(1)).findOne(any(Query.class), eq(Map.class), eq(PublishReviewCollectionName.REVIEW_ITEMS));
    }

    @Test
    void testGetReviews() {
        Criteria criteria = new Criteria();
        criteria.and("projectId").is("test-project");

        List<ReviewInfoModel> expectedReviews = new ArrayList<>();
        ReviewInfoModel review1 = new ReviewInfoModel();
        review1.setId("review1");
        expectedReviews.add(review1);

        when(mongoTemplate.find(any(Query.class), eq(ReviewInfoModel.class), eq(PublishReviewCollectionName.REVIEW_ITEMS)))
                .thenReturn(expectedReviews);

        List<ReviewInfoModel> result = publishReviewOperation.getReviews(criteria);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("review1", result.get(0).getId());
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(ReviewInfoModel.class), eq(PublishReviewCollectionName.REVIEW_ITEMS));
    }

    @Test
    void testGetReviewHistory() {
        String reviewId = "test-review-id";

        List<ReviewHistoryModel> expectedHistory = new ArrayList<>();
        ReviewHistoryModel history1 = new ReviewHistoryModel();
        history1.setReviewId("test-review-id");
        expectedHistory.add(history1);

        when(mongoTemplate.find(any(Query.class), eq(ReviewHistoryModel.class), eq(PublishReviewCollectionName.REVIEW_HISTORY)))
                .thenReturn(expectedHistory);

        List<ReviewHistoryModel> result = publishReviewOperation.getReviewHistory(reviewId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("test-review-id", result.get(0).getReviewId());
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(ReviewHistoryModel.class), eq(PublishReviewCollectionName.REVIEW_HISTORY));
    }

    @Test
    void testSaveReviewHistory() {
        ReviewHistoryModel reviewHistory = new ReviewHistoryModel();
        reviewHistory.setReviewId("test-review-id");

        publishReviewOperation.saveReviewHistory(reviewHistory);

        verify(mongoTemplate, times(1)).save(eq(reviewHistory), eq(PublishReviewCollectionName.REVIEW_HISTORY));
    }

    @Test
    void testDeletedReviewHistory() {
        List<String> reviewIds = Arrays.asList("review1", "review2");

        publishReviewOperation.deletedReviewHistory(reviewIds);

        verify(mongoTemplate, times(1)).remove(any(Query.class), eq(PublishReviewCollectionName.REVIEW_HISTORY));
    }

    @Test
    void testDeletedReviewFieldItemInReview() {
        List<String> reviewIds = Arrays.asList("review1", "review2");

        publishReviewOperation.deletedReviewFieldItemInReview(reviewIds);

        verify(mongoTemplate, times(1)).remove(any(Query.class), eq(PublishReviewCollectionName.REVIEW_FIELD_ITEMS_IN_REVIEW));
    }

    @Test
    void testUpdateReviewInfo() {
        Query queryCheck = new Query();
        Update update = new Update();

        publishReviewOperation.updateReviewInfo(queryCheck, update);

        verify(mongoTemplate, times(1)).updateFirst(eq(queryCheck), eq(update), eq(PublishReviewCollectionName.REVIEW_ITEMS));
    }

    @Test
    void testQueryReviewTotalNum() {
        Query query = new Query();

        when(mongoTemplate.count(eq(query), eq(PublishReviewCollectionName.REVIEW_ITEMS)))
                .thenReturn(5L);

        long result = publishReviewOperation.queryReviewTotalNum(query);

        assertEquals(5L, result);
        verify(mongoTemplate, times(1)).count(eq(query), eq(PublishReviewCollectionName.REVIEW_ITEMS));
    }

    @Test
    void testQueryReviewInfos() {
        Query query = new Query();

        List<ReviewInfoModel> expectedReviews = new ArrayList<>();
        ReviewInfoModel review1 = new ReviewInfoModel();
        review1.setId("review1");
        expectedReviews.add(review1);

        when(mongoTemplate.find(eq(query), eq(ReviewInfoModel.class), eq(PublishReviewCollectionName.REVIEW_ITEMS)))
                .thenReturn(expectedReviews);

        List<ReviewInfoModel> result = publishReviewOperation.queryReviewInfos(query);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("review1", result.get(0).getId());
        verify(mongoTemplate, times(1)).find(eq(query), eq(ReviewInfoModel.class), eq(PublishReviewCollectionName.REVIEW_ITEMS));
    }

    @Test
    void testQueryReviewFieldInReviewItems() {
        String reviewId = "test-review-id";
        String itemId = "test-item-id";

        ReviewFieldInReviewItemModel expectedItem = new ReviewFieldInReviewItemModel();
        expectedItem.setReviewId("test-review-id");

        when(mongoTemplate.findOne(any(Query.class), eq(ReviewFieldInReviewItemModel.class), eq(PublishReviewCollectionName.REVIEW_FIELD_ITEMS_IN_REVIEW)))
                .thenReturn(expectedItem);

        ReviewFieldInReviewItemModel result = publishReviewOperation.queryReviewFieldInReviewItems(reviewId, itemId);

        assertNotNull(result);
        assertEquals("test-review-id", result.getReviewId());
        verify(mongoTemplate, times(1)).findOne(any(Query.class), eq(ReviewFieldInReviewItemModel.class), eq(PublishReviewCollectionName.REVIEW_FIELD_ITEMS_IN_REVIEW));
    }

    @Test
    void testQueryReviewIdsByDecisionMaker() {
        String currentId = "test-user-id";

        List<ReviewInfoModel> expectedReviews = new ArrayList<>();
        ReviewInfoModel review1 = new ReviewInfoModel();
        review1.setId("review1");
        expectedReviews.add(review1);

        when(mongoTemplate.find(any(Query.class), eq(ReviewInfoModel.class), eq(PublishReviewCollectionName.REVIEW_ITEMS)))
                .thenReturn(expectedReviews);

        List<String> result = publishReviewOperation.queryReviewIdsByDecisionMaker(currentId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("review1", result.get(0));
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(ReviewInfoModel.class), eq(PublishReviewCollectionName.REVIEW_ITEMS));
    }

    @Test
    void testSaveReviewComment() {
        ReviewCommentModel reviewCommentModel = new ReviewCommentModel();
        reviewCommentModel.setReviewId("test-review-id");

        publishReviewOperation.saveReviewComment(reviewCommentModel);

        verify(mongoTemplate, times(1)).save(eq(reviewCommentModel), eq(PublishReviewCollectionName.REVIEW_COMMENT));
    }

    @Test
    void testDeleteReviewComment() {
        String reviewId = "test-review-id";
        ReviewCommentModel reviewComment = new ReviewCommentModel();
        reviewComment.setFieldItemId("test-item-id");
        reviewComment.setUserId("test-user-id");

        publishReviewOperation.deleteReviewComment(reviewId, reviewComment);

        verify(mongoTemplate, times(1)).remove(any(Query.class), eq(PublishReviewCollectionName.REVIEW_COMMENT));
    }

    @Test
    void testUpdateReviewComment() {
        String reviewId = "test-review-id";
        ReviewCommentModel reviewComment = new ReviewCommentModel();
        reviewComment.setFieldItemId("test-item-id");
        reviewComment.setUserId("test-user-id");
        reviewComment.setComment("updated-comment");

        publishReviewOperation.updateReviewComment(reviewId, reviewComment);

        verify(mongoTemplate, times(1)).updateFirst(any(Query.class), any(Update.class), eq(PublishReviewCollectionName.REVIEW_COMMENT));
    }

    @Test
    void testQueryReviewCommentByReviewId() {
        String reviewId = "test-review-id";

        List<ReviewCommentModel> expectedComments = new ArrayList<>();
        ReviewCommentModel comment1 = new ReviewCommentModel();
        comment1.setReviewId("test-review-id");
        expectedComments.add(comment1);

        when(mongoTemplate.find(any(Query.class), eq(ReviewCommentModel.class), eq(PublishReviewCollectionName.REVIEW_COMMENT)))
                .thenReturn(expectedComments);

        List<ReviewCommentModel> result = publishReviewOperation.queryReviewCommentByReviewId(reviewId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("test-review-id", result.get(0).getReviewId());
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(ReviewCommentModel.class), eq(PublishReviewCollectionName.REVIEW_COMMENT));
    }

    @Test
    void testQueryReviewCommentByFieldItemId() {
        String reviewId = "test-review-id";
        String fieldItemId = "test-item-id";

        List<ReviewCommentModel> expectedComments = new ArrayList<>();
        ReviewCommentModel comment1 = new ReviewCommentModel();
        comment1.setReviewId("test-review-id");
        expectedComments.add(comment1);

        when(mongoTemplate.find(any(Query.class), eq(ReviewCommentModel.class), eq(PublishReviewCollectionName.REVIEW_COMMENT)))
                .thenReturn(expectedComments);

        List<ReviewCommentModel> result = publishReviewOperation.queryReviewCommentByFieldItemId(reviewId, fieldItemId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("test-review-id", result.get(0).getReviewId());
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(ReviewCommentModel.class), eq(PublishReviewCollectionName.REVIEW_COMMENT));
    }

    @Test
    void testUpdateReviewHistoryStatus() {
        String reviewId = "test-review-id";
        String uuid = "test-uuid";
        String status = "completed";

        publishReviewOperation.updateReviewHistoryStatus(reviewId, uuid, status);

        verify(mongoTemplate, times(1)).updateFirst(any(Query.class), any(Update.class), eq(PublishReviewCollectionName.REVIEW_HISTORY));
    }

    @Test
    void testQueryCveAndBugfixHeaderCount() {
        Query query = new Query();

        when(mongoTemplate.count(eq(query), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES)))
                .thenReturn(10L);

        long result = publishReviewOperation.queryCveAndBugfixHeaderCount(query);

        assertEquals(10L, result);
        verify(mongoTemplate, times(1)).count(eq(query), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }

    @Test
    void testQueryCveAndBugfixHeader() {
        Query query = new Query();

        List<CveAndBugfixModel> expectedModels = new ArrayList<>();
        CveAndBugfixModel model1 = new CveAndBugfixModel();
        model1.setId("test-id");
        expectedModels.add(model1);

        when(mongoTemplate.find(eq(query), eq(CveAndBugfixModel.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES)))
                .thenReturn(expectedModels);

        List<CveAndBugfixModel> result = publishReviewOperation.queryCveAndBugfixHeader(query);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("test-id", result.get(0).getId());
        verify(mongoTemplate, times(1)).find(eq(query), eq(CveAndBugfixModel.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }

    @Test
    void testQueryCveAndBugfixHeaderFieldCount() {
        Criteria criteria = new Criteria();
        String field = "sourceType";

        List<Map> distinctSourceTypes = new ArrayList<>();
        Map<String, Object> type1 = new HashMap<>();
        type1.put("sourceType", "type1");
        distinctSourceTypes.add(type1);

        when(mongoTemplate.aggregate(any(Aggregation.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES), eq(Map.class)))
                .thenReturn(aggregationResults);
        when(aggregationResults.getMappedResults()).thenReturn(distinctSourceTypes);

        long result = publishReviewOperation.queryCveAndBugfixHeaderFieldCount(criteria, field);

        assertEquals(1L, result);
        verify(mongoTemplate, times(1)).aggregate(any(Aggregation.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES), eq(Map.class));
    }

    @Test
    void testQueryCveAndBugfixFieldHeader() {
        Query query = new Query();
        String field = "sourceType";

        List<String> expectedFields = Arrays.asList("type1", "type2");

        when(mongoTemplate.findDistinct(eq(query), eq(field), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES), eq(String.class)))
                .thenReturn(expectedFields);

        List<String> result = publishReviewOperation.queryCveAndBugfixFieldHeader(query, field);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains("type1"));
        assertTrue(result.contains("type2"));
        verify(mongoTemplate, times(1)).findDistinct(eq(query), eq(field), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES), eq(String.class));
    }

    @Test
    void testSaveArbitrationOpinion() {
        String reviewId = "test-review-id";
        String arbitrationOpinion = "test-opinion";

        publishReviewOperation.saveArbitrationOpinion(reviewId, arbitrationOpinion);

        verify(mongoTemplate, times(1)).updateFirst(any(Query.class), any(Update.class), eq(PublishReviewCollectionName.REVIEW_ITEMS));
    }
}
