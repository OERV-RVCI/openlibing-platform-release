/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.operation;

import com.openlibing.platformrelease.openeuler.entity.model.lts.*;
import com.openlibing.platformrelease.openeuler.enums.LtsReviewCollectionName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class LtsReviewItemOperationTest {

    private LtsReviewItemOperation ltsReviewItemOperation;

    @Mock
    private MongoTemplate mongoTemplate;

    @Mock
    private BulkOperations bulkOperations;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        ltsReviewItemOperation = new LtsReviewItemOperation();
        // 通过反射设置私有属性
        setPrivateField(ltsReviewItemOperation, "mongoTemplate", mongoTemplate);
    }

    @Test
    void testQueryAtTestConfigList_Success() {
        Query query = new Query();
        List<LtsAtTestConfigModel> expectedList = new ArrayList<>();
        when(mongoTemplate.find(query, LtsAtTestConfigModel.class, LtsReviewCollectionName.LTS_AT_TEST_CONFIG)).thenReturn(expectedList);

        List<LtsAtTestConfigModel> result = ltsReviewItemOperation.queryAtTestConfigList(query);

        assertEquals(expectedList, result);
        verify(mongoTemplate, times(1)).find(query, LtsAtTestConfigModel.class, LtsReviewCollectionName.LTS_AT_TEST_CONFIG);
    }

    @Test
    void testQueryAtTestResultList_Success() {
        Query query = new Query();
        List<LtsAtTestResultModel> expectedList = new ArrayList<>();
        when(mongoTemplate.find(query, LtsAtTestResultModel.class, LtsReviewCollectionName.LTS_AT_TEST_RESULT)).thenReturn(expectedList);

        List<LtsAtTestResultModel> result = ltsReviewItemOperation.queryAtTestResultList(query);

        assertEquals(expectedList, result);
        verify(mongoTemplate, times(1)).find(query, LtsAtTestResultModel.class, LtsReviewCollectionName.LTS_AT_TEST_RESULT);
    }

    @Test
    void testSavaOrUpdateAtTestResult_Success() {
        Query query = new Query();
        Update update = new Update();

        ltsReviewItemOperation.savaOrUpdateAtTestResult(query, update);

        verify(mongoTemplate, times(1)).upsert(query, update, LtsReviewCollectionName.LTS_AT_TEST_RESULT);
    }

    @Test
    void testAddLtsBuildingHealthResultList_Success() {
        List<LtsBuildingHealthResultModel> models = new ArrayList<>();
        LtsBuildingHealthResultModel model = new LtsBuildingHealthResultModel();
        models.add(model);

        when(mongoTemplate.insert(models, LtsReviewCollectionName.LTS_BUILDING_RESULT)).thenReturn(models);

        List<LtsBuildingHealthResultModel> result = ltsReviewItemOperation.addLtsBuildingHealthResultList(models);

        assertEquals(models, result);
        verify(mongoTemplate, times(1)).insert(models, LtsReviewCollectionName.LTS_BUILDING_RESULT);
    }

    @Test
    void testQueryBuildingHealthResultById_Success() {
        String id = "test-id";
        LtsBuildingHealthResultModel expected = new LtsBuildingHealthResultModel();
        expected.setId(id);
        when(mongoTemplate.findById(id, LtsBuildingHealthResultModel.class, LtsReviewCollectionName.LTS_BUILDING_RESULT)).thenReturn(expected);

        LtsBuildingHealthResultModel result = ltsReviewItemOperation.queryBuildingHealthResultById(id);

        assertEquals(expected, result);
        verify(mongoTemplate, times(1)).findById(id, LtsBuildingHealthResultModel.class, LtsReviewCollectionName.LTS_BUILDING_RESULT);
    }

    @Test
    void testQueryBuildingHealthResultById_NotFound() {
        String id = "test-id";
        when(mongoTemplate.findById(id, LtsBuildingHealthResultModel.class, LtsReviewCollectionName.LTS_BUILDING_RESULT)).thenReturn(null);

        LtsBuildingHealthResultModel result = ltsReviewItemOperation.queryBuildingHealthResultById(id);

        assertNull(result);
        verify(mongoTemplate, times(1)).findById(id, LtsBuildingHealthResultModel.class, LtsReviewCollectionName.LTS_BUILDING_RESULT);
    }

    @Test
    void testAddItemHistory_Success() {
        LtsReviewItemHistoryModel model = new LtsReviewItemHistoryModel();
        model.setId("test-id");
        when(mongoTemplate.save(model, LtsReviewCollectionName.LTS_REVIEW_ITEM_HISTORY)).thenReturn(model);

        LtsReviewItemHistoryModel result = ltsReviewItemOperation.addItemHistory(model);

        assertEquals(model, result);
        verify(mongoTemplate, times(1)).save(model, LtsReviewCollectionName.LTS_REVIEW_ITEM_HISTORY);
    }

    @Test
    void testQueryReviewFieldItemRoundByItemName_Success() {
        Query query = new Query();
        List<LtsReviewFieldItemRoundModel> expectedList = new ArrayList<>();
        when(mongoTemplate.find(query, LtsReviewFieldItemRoundModel.class, LtsReviewCollectionName.LTS_REVIEW_FIELD_ITEM_ROUND)).thenReturn(expectedList);

        List<LtsReviewFieldItemRoundModel> result = ltsReviewItemOperation.queryReviewFieldItemRoundByItemName(query);

        assertEquals(expectedList, result);
        verify(mongoTemplate, times(1)).find(query, LtsReviewFieldItemRoundModel.class, LtsReviewCollectionName.LTS_REVIEW_FIELD_ITEM_ROUND);
    }

    @Test
    void testQueryReviewRoundList_Success() {
        Query query = new Query();
        List<LtsReviewRoundModel> expectedList = new ArrayList<>();
        when(mongoTemplate.find(query, LtsReviewRoundModel.class, LtsReviewCollectionName.LTS_REVIEW_ROUND)).thenReturn(expectedList);

        List<LtsReviewRoundModel> result = ltsReviewItemOperation.queryReviewRoundList(query);

        assertEquals(expectedList, result);
        verify(mongoTemplate, times(1)).find(query, LtsReviewRoundModel.class, LtsReviewCollectionName.LTS_REVIEW_ROUND);
    }

    @Test
    void testQueryReviewItemList_Success() {
        Query query = new Query();
        List<LtsReviewItems> expectedList = new ArrayList<>();
        when(mongoTemplate.find(query, LtsReviewItems.class, LtsReviewCollectionName.LTS_REVIEW_ITEMS)).thenReturn(expectedList);

        List<LtsReviewItems> result = ltsReviewItemOperation.queryReviewItemList(query);

        assertEquals(expectedList, result);
        verify(mongoTemplate, times(1)).find(query, LtsReviewItems.class, LtsReviewCollectionName.LTS_REVIEW_ITEMS);
    }

    /**
     * 通过反射设置私有属性
     */
    private void setPrivateField(Object object, String fieldName, Object value) {
        try {
            Field field = object.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(object, value);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}