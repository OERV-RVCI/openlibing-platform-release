/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.operation;

import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsIssueOwnerModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewItemHistoryModel;
import com.openlibing.platformrelease.openeuler.enums.LtsReviewCollectionName;
import com.openlibing.platformrelease.openeuler.enums.YesOrNoEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class LtsConfigOperationTest {

    private LtsConfigOperation ltsConfigOperation;

    @Mock
    private MongoTemplate mongoTemplate;

    @Mock
    private BulkOperations bulkOperations;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        ltsConfigOperation = new LtsConfigOperation();
        // 通过反射设置私有属性
        setPrivateField(ltsConfigOperation, "mongoTemplate", mongoTemplate);
    }

    @Test
    void testSaveLtsIssueOwner_Success() {
        LtsIssueOwnerModel ltsIssueOwnerModel = new LtsIssueOwnerModel();
        ltsIssueOwnerModel.setId("test-id");
        when(mongoTemplate.save(ltsIssueOwnerModel, LtsReviewCollectionName.LTS_ISSUE_OWNER)).thenReturn(ltsIssueOwnerModel);

        String result = ltsConfigOperation.saveLtsIssueOwner(ltsIssueOwnerModel);

        assertEquals("test-id", result);
        verify(mongoTemplate, times(1)).save(ltsIssueOwnerModel, LtsReviewCollectionName.LTS_ISSUE_OWNER);
    }

    @Test
    void testQueryLtsIssueOwnerById_Success() {
        String id = "test-id";
        LtsIssueOwnerModel expected = new LtsIssueOwnerModel();
        expected.setId(id);
        Query query = Query.query(Criteria.where("_id").is(id));
        when(mongoTemplate.findOne(query, LtsIssueOwnerModel.class, LtsReviewCollectionName.LTS_ISSUE_OWNER)).thenReturn(expected);

        LtsIssueOwnerModel result = ltsConfigOperation.queryLtsIssueOwnerById(id);

        assertEquals(expected, result);
        verify(mongoTemplate, times(1)).findOne(query, LtsIssueOwnerModel.class, LtsReviewCollectionName.LTS_ISSUE_OWNER);
    }

    @Test
    void testQueryLtsIssueOwnerById_NotFound() {
        String id = "test-id";
        Query query = Query.query(Criteria.where("_id").is(id));
        when(mongoTemplate.findOne(query, LtsIssueOwnerModel.class, LtsReviewCollectionName.LTS_ISSUE_OWNER)).thenReturn(null);

        LtsIssueOwnerModel result = ltsConfigOperation.queryLtsIssueOwnerById(id);

        assertNull(result);
        verify(mongoTemplate, times(1)).findOne(query, LtsIssueOwnerModel.class, LtsReviewCollectionName.LTS_ISSUE_OWNER);
    }

    @Test
    void testBatchDeleteLtsIssueOwner_Success() {
        List<String> idList = new ArrayList<>();
        idList.add("test-id-1");
        idList.add("test-id-2");
        Query queryCheck = Query.query(Criteria.where("_id").in(idList));
        Update update = new Update();
        update.set("delFlag", YesOrNoEnum.YES.getCode());

        ltsConfigOperation.batchDeleteLtsIssueOwner(idList);

        verify(mongoTemplate, times(1)).updateMulti(queryCheck, update, LtsReviewCollectionName.LTS_ISSUE_OWNER);
    }

    @Test
    void testQueryLtsReviewItemHistory_Success() {
        Query query = new Query();
        List<LtsReviewItemHistoryModel> expectedList = new ArrayList<>();
        when(mongoTemplate.find(query, LtsReviewItemHistoryModel.class, LtsReviewCollectionName.LTS_REVIEW_ITEM_HISTORY)).thenReturn(expectedList);

        List<LtsReviewItemHistoryModel> result = ltsConfigOperation.queryLtsReviewItemHistory(query);

        assertEquals(expectedList, result);
        verify(mongoTemplate, times(1)).find(query, LtsReviewItemHistoryModel.class, LtsReviewCollectionName.LTS_REVIEW_ITEM_HISTORY);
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