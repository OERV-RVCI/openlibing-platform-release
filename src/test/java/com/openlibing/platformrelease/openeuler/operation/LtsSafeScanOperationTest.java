/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.operation;

import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewRoundScanAddressModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewRoundScanModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewScanSoftwareModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewScanTaskModel;
import com.openlibing.platformrelease.openeuler.entity.po.GiteeRepoPermissionPO;
import com.openlibing.platformrelease.openeuler.enums.LtsReviewCollectionName;
import com.openlibing.platformrelease.openeuler.enums.LtsScanStatusType;
import com.openlibing.platformrelease.openeuler.enums.YesOrNoEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LtsSafeScanOperationTest {

    @InjectMocks
    private LtsSafeScanOperation ltsSafeScanOperation;

    @Mock
    private MongoTemplate mongoTemplate;

    @Mock
    private GiteeRepoOperation giteeRepoOperation;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // 使用反射注入私有属性
        setPrivateField(ltsSafeScanOperation, "mongoTemplate", mongoTemplate);
        setPrivateField(ltsSafeScanOperation, "giteeRepoOperation", giteeRepoOperation);
    }

    // 反射设置私有属性的方法
    private void setPrivateField(Object object, String fieldName, Object value) {
        try {
            java.lang.reflect.Field field = object.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(object, value);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    void testAddLtsReviewRoundScanModel() {
        LtsReviewRoundScanModel scanModel = new LtsReviewRoundScanModel();
        scanModel.setCreatorId("user123");
        String userId = "user123";

        List<GiteeRepoPermissionPO> giteeInfos = new ArrayList<>();
        GiteeRepoPermissionPO giteeInfo = new GiteeRepoPermissionPO();
        giteeInfo.setUserName("Test User");
        giteeInfos.add(giteeInfo);

        when(giteeRepoOperation.findGiteeById(userId)).thenReturn(giteeInfos);
        when(mongoTemplate.save(scanModel, LtsReviewCollectionName.LTS_REVIEW_ROUND_SCAN)).thenReturn(scanModel);

        LtsReviewRoundScanModel result = ltsSafeScanOperation.addLtsReviewRoundScanModel(scanModel, userId);

        assertEquals(scanModel, result);
        assertEquals(YesOrNoEnum.NO.getCode(), scanModel.getDelFlag());
        assertEquals(LtsScanStatusType.EXECUTING, scanModel.getScanStatus());
        verify(giteeRepoOperation, times(1)).findGiteeById(userId);
        verify(mongoTemplate, times(1)).save(scanModel, LtsReviewCollectionName.LTS_REVIEW_ROUND_SCAN);
    }

    @Test
    void testAddLtsReviewRoundScanAddress() {
        List<LtsReviewRoundScanAddressModel> scanAddressModelList = new ArrayList<>();
        LtsReviewRoundScanAddressModel addressModel = new LtsReviewRoundScanAddressModel();
        scanAddressModelList.add(addressModel);

        when(mongoTemplate.insert(scanAddressModelList, LtsReviewCollectionName.LTS_REVIEW_ROUND_SCAN_ADDRESS))
                .thenReturn(scanAddressModelList);

        List<LtsReviewRoundScanAddressModel> result = ltsSafeScanOperation.addLtsReviewRoundScanAddress(scanAddressModelList);

        assertEquals(scanAddressModelList, result);
        verify(mongoTemplate, times(1)).insert(scanAddressModelList, LtsReviewCollectionName.LTS_REVIEW_ROUND_SCAN_ADDRESS);
    }

    @Test
    void testAddLtsReviewScanSoftware() {
        List<LtsReviewScanSoftwareModel> softwareModelList = new ArrayList<>();
        LtsReviewScanSoftwareModel softwareModel = new LtsReviewScanSoftwareModel();
        softwareModelList.add(softwareModel);

        when(mongoTemplate.insert(softwareModelList, LtsReviewCollectionName.LTS_REVIEW_SCAN_SOFTWARE))
                .thenReturn(softwareModelList);

        List<LtsReviewScanSoftwareModel> result = ltsSafeScanOperation.addLtsReviewScanSoftware(softwareModelList);

        assertEquals(softwareModelList, result);
        verify(mongoTemplate, times(1)).insert(softwareModelList, LtsReviewCollectionName.LTS_REVIEW_SCAN_SOFTWARE);
    }

    @Test
    void testAddLtsReviewScanTask() {
        LtsReviewScanTaskModel taskModel = new LtsReviewScanTaskModel();
        taskModel.setId("test-task-id");

        when(mongoTemplate.insert(taskModel, LtsReviewCollectionName.LTS_REVIEW_SCAN_TASK)).thenReturn(taskModel);

        String result = ltsSafeScanOperation.addLtsReviewScanTask(taskModel);

        assertEquals("test-task-id", result);
        verify(mongoTemplate, times(1)).insert(taskModel, LtsReviewCollectionName.LTS_REVIEW_SCAN_TASK);
    }

    @Test
    void testDeleteLtsReviewRoundScanByRoundId() {
        String roundId = "test-round-id";

        ltsSafeScanOperation.deleteLtsReviewRoundScanByRoundId(roundId);

        verify(mongoTemplate, times(1)).updateMulti(org.mockito.ArgumentMatchers.any(Query.class),
                org.mockito.ArgumentMatchers.any(Update.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_ROUND_SCAN));
    }

    @Test
    void testDeleteLtsReviewRoundScanAddressByRoundId() {
        String roundId = "test-round-id";

        ltsSafeScanOperation.deleteLtsReviewRoundScanAddressByRoundId(roundId);

        verify(mongoTemplate, times(1)).updateMulti(org.mockito.ArgumentMatchers.any(Query.class),
                org.mockito.ArgumentMatchers.any(Update.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_ROUND_SCAN_ADDRESS));
    }

    @Test
    void testRemoveLtsReviewScanSoftwareByRoundId() {
        String roundId = "test-round-id";

        ltsSafeScanOperation.removeLtsReviewScanSoftwareByRoundId(roundId);

        verify(mongoTemplate, times(1)).remove(org.mockito.ArgumentMatchers.any(Query.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_SCAN_SOFTWARE));
    }

    @Test
    void testRemoveLtsReviewScanTaskByRoundId() {
        String roundId = "test-round-id";

        ltsSafeScanOperation.removeLtsReviewScanTaskByRoundId(roundId);

        verify(mongoTemplate, times(1)).remove(org.mockito.ArgumentMatchers.any(Query.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_SCAN_TASK));
    }

    @Test
    void testQueryLtsReviewRoundScanDetails() {
        String roundId = "test-round-id";
        LtsReviewRoundScanModel expectedModel = new LtsReviewRoundScanModel();
        expectedModel.setRoundId(roundId);

        when(mongoTemplate.findOne(org.mockito.ArgumentMatchers.any(Query.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewRoundScanModel.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_ROUND_SCAN)))
                .thenReturn(expectedModel);

        LtsReviewRoundScanModel result = ltsSafeScanOperation.queryLtsReviewRoundScanDetails(roundId);

        assertEquals(expectedModel, result);
        verify(mongoTemplate, times(1)).findOne(org.mockito.ArgumentMatchers.any(Query.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewRoundScanModel.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_ROUND_SCAN));
    }

    @Test
    void testUpdateRoundScanById() {
        String scanTaskId = "test-task-id";
        String field = "scanStatus";
        String fieldValue = "COMPLETED";

        ltsSafeScanOperation.updateRoundScanById(scanTaskId, field, fieldValue);

        verify(mongoTemplate, times(1)).updateFirst(org.mockito.ArgumentMatchers.any(Query.class),
                org.mockito.ArgumentMatchers.any(Update.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_ROUND_SCAN));
    }

    @Test
    void testQueryLtsReviewRoundScanAddressList() {
        String roundId = "test-round-id";
        List<LtsReviewRoundScanAddressModel> expectedList = new ArrayList<>();
        LtsReviewRoundScanAddressModel addressModel = new LtsReviewRoundScanAddressModel();
        addressModel.setRoundId(roundId);
        expectedList.add(addressModel);

        when(mongoTemplate.find(org.mockito.ArgumentMatchers.any(Query.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewRoundScanAddressModel.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_ROUND_SCAN_ADDRESS)))
                .thenReturn(expectedList);

        List<LtsReviewRoundScanAddressModel> result = ltsSafeScanOperation.queryLtsReviewRoundScanAddressList(roundId);

        assertEquals(expectedList, result);
        verify(mongoTemplate, times(1)).find(org.mockito.ArgumentMatchers.any(Query.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewRoundScanAddressModel.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_ROUND_SCAN_ADDRESS));
    }

    @Test
    void testQueryLtsReviewScanTaskList() {
        String roundId = "test-round-id";
        List<LtsReviewScanTaskModel> expectedList = new ArrayList<>();
        LtsReviewScanTaskModel taskModel = new LtsReviewScanTaskModel();
        taskModel.setRoundId(roundId);
        expectedList.add(taskModel);

        when(mongoTemplate.find(org.mockito.ArgumentMatchers.any(Query.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewScanTaskModel.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_SCAN_TASK)))
                .thenReturn(expectedList);

        List<LtsReviewScanTaskModel> result = ltsSafeScanOperation.queryLtsReviewScanTaskList(roundId);

        assertEquals(expectedList, result);
        verify(mongoTemplate, times(1)).find(org.mockito.ArgumentMatchers.any(Query.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewScanTaskModel.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_SCAN_TASK));
    }

    @Test
    void testQueryScanTaskListByRoundScanId() {
        String roundScanId = "test-round-scan-id";
        List<LtsReviewScanTaskModel> expectedList = new ArrayList<>();
        LtsReviewScanTaskModel taskModel = new LtsReviewScanTaskModel();
        taskModel.setRoundScanId(roundScanId);
        expectedList.add(taskModel);

        when(mongoTemplate.find(org.mockito.ArgumentMatchers.any(Query.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewScanTaskModel.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_SCAN_TASK)))
                .thenReturn(expectedList);

        List<LtsReviewScanTaskModel> result = ltsSafeScanOperation.queryScanTaskListByRoundScanId(roundScanId);

        assertEquals(expectedList, result);
        verify(mongoTemplate, times(1)).find(org.mockito.ArgumentMatchers.any(Query.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewScanTaskModel.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_SCAN_TASK));
    }

    @Test
    void testQueryScanTaskModelById() {
        String taskId = "test-task-id";
        LtsReviewScanTaskModel expectedModel = new LtsReviewScanTaskModel();
        expectedModel.setId(taskId);

        when(mongoTemplate.findOne(org.mockito.ArgumentMatchers.any(Query.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewScanTaskModel.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_SCAN_TASK)))
                .thenReturn(expectedModel);

        LtsReviewScanTaskModel result = ltsSafeScanOperation.queryScanTaskModelById(taskId);

        assertEquals(expectedModel, result);
        verify(mongoTemplate, times(1)).findOne(org.mockito.ArgumentMatchers.any(Query.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewScanTaskModel.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_SCAN_TASK));
    }

    @Test
    void testUpdateTaskStatus() {
        String scanTaskId = "test-task-id";
        Integer taskStatus = 1;

        ltsSafeScanOperation.updateTaskStatus(scanTaskId, taskStatus);

        verify(mongoTemplate, times(1)).updateFirst(org.mockito.ArgumentMatchers.any(Query.class),
                org.mockito.ArgumentMatchers.any(Update.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_SCAN_TASK));
    }

    @Test
    void testUpdateTaskFieldById() {
        String scanTaskId = "test-task-id";
        String field = "taskName";
        String fieldValue = "Updated Task";

        ltsSafeScanOperation.updateTaskFieldById(scanTaskId, field, fieldValue);

        verify(mongoTemplate, times(1)).updateFirst(org.mockito.ArgumentMatchers.any(Query.class),
                org.mockito.ArgumentMatchers.any(Update.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_SCAN_TASK));
    }

    @Test
    void testUpdateTaskIntegerFieldById() {
        String scanTaskId = "test-task-id";
        String field = "progress";
        Integer fieldValue = 50;

        ltsSafeScanOperation.updateTaskIntegerFieldById(scanTaskId, field, fieldValue);

        verify(mongoTemplate, times(1)).updateFirst(org.mockito.ArgumentMatchers.any(Query.class),
                org.mockito.ArgumentMatchers.any(Update.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_SCAN_TASK));
    }

    @Test
    void testQuerySoftwareList() {
        String scanTaskId = "test-task-id";
        List<LtsReviewScanSoftwareModel> expectedList = new ArrayList<>();
        LtsReviewScanSoftwareModel softwareModel = new LtsReviewScanSoftwareModel();
        softwareModel.setScanTaskId(scanTaskId);
        expectedList.add(softwareModel);

        when(mongoTemplate.find(org.mockito.ArgumentMatchers.any(Query.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewScanSoftwareModel.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_SCAN_SOFTWARE)))
                .thenReturn(expectedList);

        List<LtsReviewScanSoftwareModel> result = ltsSafeScanOperation.querySoftwareList(scanTaskId);

        assertEquals(expectedList, result);
        verify(mongoTemplate, times(1)).find(org.mockito.ArgumentMatchers.any(Query.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewScanSoftwareModel.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_SCAN_SOFTWARE));
    }

    @Test
    void testQueryTaskById() {
        String id = "test-id";
        Map<String, Object> expectedMap = new java.util.HashMap<>();
        expectedMap.put("binaryVulnerabilityScanTaskId", id);

        when(mongoTemplate.findOne(org.mockito.ArgumentMatchers.any(Query.class),
                org.mockito.ArgumentMatchers.eq(Map.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_SCAN_TASK)))
                .thenReturn(expectedMap);

        Map result = ltsSafeScanOperation.queryTaskById(id);

        assertEquals(expectedMap, result);
        verify(mongoTemplate, times(1)).findOne(org.mockito.ArgumentMatchers.any(Query.class),
                org.mockito.ArgumentMatchers.eq(Map.class),
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_SCAN_TASK));
    }

    @Test
    void testQueryUpdateTaskById() {
        String id = "test-id";
        Map<String, Object> expectedMap = new java.util.HashMap<>();
        expectedMap.put("task_id", id);

        when(mongoTemplate.findOne(org.mockito.ArgumentMatchers.any(Query.class),
                org.mockito.ArgumentMatchers.eq(Map.class),
                org.mockito.ArgumentMatchers.eq(LtsSafeScanOperation.CVE_RELEASE_CHILD_SCAN)))
                .thenReturn(expectedMap);

        Map result = ltsSafeScanOperation.queryUpdateTaskById(id);

        assertEquals(expectedMap, result);
        verify(mongoTemplate, times(1)).findOne(org.mockito.ArgumentMatchers.any(Query.class),
                org.mockito.ArgumentMatchers.eq(Map.class),
                org.mockito.ArgumentMatchers.eq(LtsSafeScanOperation.CVE_RELEASE_CHILD_SCAN));
    }
}