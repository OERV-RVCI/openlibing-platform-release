/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.operation;

import com.openlibing.platformrelease.openeuler.entity.model.ResponsibilityModel;
import com.openlibing.platformrelease.openeuler.entity.model.ReviewHistoryModel;
import com.openlibing.platformrelease.openeuler.entity.model.TransferTestEmailAddressModel;
import com.openlibing.platformrelease.openeuler.entity.model.TransferTestEmailHistoryModel;
import com.openlibing.platformrelease.openeuler.enums.PublishReviewCollectionName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.mongodb.core.MongoTemplate;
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

class PlatformReleaseOperationTest {

    private PlatformReleaseOperation platformReleaseOperation;

    @Mock
    private MongoTemplate mongoTemplate;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        platformReleaseOperation = new PlatformReleaseOperation();
        setPrivateField(platformReleaseOperation, "mongoTemplate", mongoTemplate);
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
    void testQueryResponsibilityByWarehouse() {
        String warehouseName = "test-warehouse";

        ResponsibilityModel responsibilityModel = new ResponsibilityModel();
        responsibilityModel.setResponsibilityName("test-responsibility");

        when(mongoTemplate.findOne(any(Query.class), eq(ResponsibilityModel.class), eq(PublishReviewCollectionName.RELEASE_RESPONSIBILITY)))
                .thenReturn(responsibilityModel);

        String result = platformReleaseOperation.queryResponsibilityByWarehouse(warehouseName);

        assertNotNull(result);
        assertEquals("test-responsibility", result);
        verify(mongoTemplate, times(1)).findOne(any(Query.class), eq(ResponsibilityModel.class), eq(PublishReviewCollectionName.RELEASE_RESPONSIBILITY));
    }

    @Test
    void testQueryResponsibilityByWarehouse_NotFound() {
        String warehouseName = "non-existent-warehouse";

        when(mongoTemplate.findOne(any(Query.class), eq(ResponsibilityModel.class), eq(PublishReviewCollectionName.RELEASE_RESPONSIBILITY)))
                .thenReturn(null);

        String result = platformReleaseOperation.queryResponsibilityByWarehouse(warehouseName);

        assertNull(result);
        verify(mongoTemplate, times(1)).findOne(any(Query.class), eq(ResponsibilityModel.class), eq(PublishReviewCollectionName.RELEASE_RESPONSIBILITY));
    }

    @Test
    void testQuerySourceCodeBySoftware() {
        String software = "test-software";

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("sourceCode", "test-source-code");

        when(mongoTemplate.findOne(any(Query.class), eq(Map.class), eq(PublishReviewCollectionName.SOFTWARE_RELATION)))
                .thenReturn(resultMap);

        String result = platformReleaseOperation.querySourceCodeBySoftware(software);

        assertNotNull(result);
        assertEquals("test-source-code", result);
        verify(mongoTemplate, times(1)).findOne(any(Query.class), eq(Map.class), eq(PublishReviewCollectionName.SOFTWARE_RELATION));
    }

    @Test
    void testQuerySourceCodeBySoftware_NotFound() {
        String software = "non-existent-software";

        when(mongoTemplate.findOne(any(Query.class), eq(Map.class), eq(PublishReviewCollectionName.SOFTWARE_RELATION)))
                .thenReturn(null);

        String result = platformReleaseOperation.querySourceCodeBySoftware(software);

        assertNull(result);
        verify(mongoTemplate, times(1)).findOne(any(Query.class), eq(Map.class), eq(PublishReviewCollectionName.SOFTWARE_RELATION));
    }

    @Test
    void testQueryEmailAddressByType() {
        String emailType = "recipient";
        String emailSource = "test-source";

        List<TransferTestEmailAddressModel> emailList = new ArrayList<>();
        TransferTestEmailAddressModel email1 = new TransferTestEmailAddressModel();
        email1.setEmailAddress("test1@example.com");
        emailList.add(email1);
        TransferTestEmailAddressModel email2 = new TransferTestEmailAddressModel();
        email2.setEmailAddress("test2@example.com");
        emailList.add(email2);

        when(mongoTemplate.find(any(Query.class), eq(TransferTestEmailAddressModel.class), eq(PublishReviewCollectionName.RELEASE_TRANSFER_TEST_EMAIL_ADDRESS)))
                .thenReturn(emailList);

        List<String> result = platformReleaseOperation.queryEmailAddressByType(emailType, emailSource);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains("test1@example.com"));
        assertTrue(result.contains("test2@example.com"));
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(TransferTestEmailAddressModel.class), eq(PublishReviewCollectionName.RELEASE_TRANSFER_TEST_EMAIL_ADDRESS));
    }

    @Test
    void testQueryEmailAddressByType_EmptyResult() {
        String emailType = "recipient";
        String emailSource = "test-source";

        when(mongoTemplate.find(any(Query.class), eq(TransferTestEmailAddressModel.class), eq(PublishReviewCollectionName.RELEASE_TRANSFER_TEST_EMAIL_ADDRESS)))
                .thenReturn(new ArrayList<>());

        List<String> result = platformReleaseOperation.queryEmailAddressByType(emailType, emailSource);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(TransferTestEmailAddressModel.class), eq(PublishReviewCollectionName.RELEASE_TRANSFER_TEST_EMAIL_ADDRESS));
    }

    @Test
    void testInsertEmailAddress() {
        List<String> emailAddressList = Arrays.asList("test1@example.com", "test2@example.com");
        String emailType = "recipient";
        String emailSource = "test-source";

        platformReleaseOperation.insertEmailAddress(emailAddressList, emailType, emailSource);

        verify(mongoTemplate, times(1)).remove(any(Query.class), eq(PublishReviewCollectionName.RELEASE_TRANSFER_TEST_EMAIL_ADDRESS));
        verify(mongoTemplate, times(1)).insert(any(List.class), eq(PublishReviewCollectionName.RELEASE_TRANSFER_TEST_EMAIL_ADDRESS));
    }

    @Test
    void testInsertEmailAddress_EmptyList() {
        List<String> emailAddressList = new ArrayList<>();
        String emailType = "recipient";
        String emailSource = "test-source";

        platformReleaseOperation.insertEmailAddress(emailAddressList, emailType, emailSource);

        verify(mongoTemplate, times(0)).remove(any(Query.class), eq(PublishReviewCollectionName.RELEASE_TRANSFER_TEST_EMAIL_ADDRESS));
        verify(mongoTemplate, times(0)).insert(any(List.class), eq(PublishReviewCollectionName.RELEASE_TRANSFER_TEST_EMAIL_ADDRESS));
    }

    @Test
    void testRemoveEmailAddress() {
        String emailType = "recipient";
        String emailSource = "test-source";

        platformReleaseOperation.removeEmailAddress(emailType, emailSource);

        verify(mongoTemplate, times(1)).remove(any(Query.class), eq(PublishReviewCollectionName.RELEASE_TRANSFER_TEST_EMAIL_ADDRESS));
    }

    @Test
    void testInsertTransferTestEmailHistory() {
        TransferTestEmailHistoryModel model = new TransferTestEmailHistoryModel();
        model.setId("test-id");

        platformReleaseOperation.insertTransferTestEmailHistory(model);

        verify(mongoTemplate, times(1)).insert(eq(model), eq(PublishReviewCollectionName.RELEASE_TRANSFER_TEST_EMAIL_HISTORY));
    }

    @Test
    void testInsertTransferTestEmailHistory_NullModel() {
        platformReleaseOperation.insertTransferTestEmailHistory(null);

        verify(mongoTemplate, times(0)).insert(any(TransferTestEmailHistoryModel.class), eq(PublishReviewCollectionName.RELEASE_TRANSFER_TEST_EMAIL_HISTORY));
    }

    @Test
    void testUpdateSourceCode() {
        String id = "test-id";
        String sourceCodeTestName = "test-source-code-test-name";

        platformReleaseOperation.updateSourceCode(id, sourceCodeTestName);

        verify(mongoTemplate, times(1)).updateMulti(any(Query.class), any(Update.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }

    @Test
    void testQueryReleaseOperateTime() {
        String reviewId = "test-review-id";

        ReviewHistoryModel historyModel = new ReviewHistoryModel();
        historyModel.setOperateTime("2024-01-01 12:00:00");

        when(mongoTemplate.findOne(any(Query.class), eq(ReviewHistoryModel.class), eq(PublishReviewCollectionName.REVIEW_HISTORY)))
                .thenReturn(historyModel);

        String result = platformReleaseOperation.queryReleaseOperateTime(reviewId);

        assertNotNull(result);
        assertEquals("2024-01-01 12:00:00", result);
        verify(mongoTemplate, times(1)).findOne(any(Query.class), eq(ReviewHistoryModel.class), eq(PublishReviewCollectionName.REVIEW_HISTORY));
    }

    @Test
    void testQueryReleaseOperateTime_NotFound() {
        String reviewId = "test-review-id";

        when(mongoTemplate.findOne(any(Query.class), eq(ReviewHistoryModel.class), eq(PublishReviewCollectionName.REVIEW_HISTORY)))
                .thenReturn(null);

        String result = platformReleaseOperation.queryReleaseOperateTime(reviewId);

        assertNull(result);
        verify(mongoTemplate, times(1)).findOne(any(Query.class), eq(ReviewHistoryModel.class), eq(PublishReviewCollectionName.REVIEW_HISTORY));
    }

    @Test
    void testDeleteRepoInfo() {
        List<String> idList = Arrays.asList("id-1", "id-2", "id-3");

        platformReleaseOperation.deleteRepoInfo(idList);

        verify(mongoTemplate, times(1)).updateMulti(any(Query.class), any(Update.class), eq(PublishReviewCollectionName.TESTING_REPO_INFO));
    }
}
