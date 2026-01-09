/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.impl;

import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewRoundScanAddressModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewRoundScanModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewScanTaskModel;
import com.openlibing.platformrelease.openeuler.enums.LtsScanStatusType;
import com.openlibing.platformrelease.openeuler.enums.YesOrNoEnum;
import com.openlibing.platformrelease.openeuler.operation.CveReleaseScanOperation;
import com.openlibing.platformrelease.openeuler.operation.LtsSafeScanOperation;
import com.openlibing.platformrelease.openeuler.taskhandler.LtsRoundScanTask;

import okhttp3.Response;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class LtssafescanDelegateImplTest {

    @InjectMocks
    private LtssafescanDelegateImpl ltssafescanDelegate;

    @Mock
    private LtsSafeScanOperation ltsSafeScanOperation;

    @Mock
    private LtsRoundScanTask ltsRoundScanTask;

    @Mock
    private VssDelegateImpl vssDelegate;

    @Mock
    private CveReleaseScanOperation cveReleaseScanOperation;

    @Mock
    private Response okHttpResponse;

    @Mock
    private Response httpRequestResponse;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        // 设置私有字段
        setPrivateField(ltssafescanDelegate, "VSS_SCAN_TASK_URL", "http://example.com/vss");
        setPrivateField(ltssafescanDelegate, "ltsScanAddress", "[{\"basePath\":\"base\",\"arch\":\"x86_64\"}]");
    }

    // 反射设置私有字段
    private void setPrivateField(Object obj, String fieldName, Object value) throws Exception {
        Field field = obj.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(obj, value);
    }

    @Test
    void testAddRoundScan_InvalidParams() {
        LtsReviewRoundScanModel model = new LtsReviewRoundScanModel();
        model.setReviewId("");
        model.setRoundId("1");
        model.setScanUrl("http://example.com");

        MultiResponse result = ltssafescanDelegate.addRoundScan(model, "1");

        assertEquals(400, result.getCode());
        assertEquals("评审单ID不能为空", result.getMessage());
    }

    @Test
    void testAddRoundScan_RoundExists() {
        LtsReviewRoundScanModel model = new LtsReviewRoundScanModel();
        model.setReviewId("1");
        model.setRoundId("1");
        model.setScanUrl("http://example.com");
        model.setHaveBinaryVulnerabilityScan(YesOrNoEnum.YES.getCode());

        when(ltsSafeScanOperation.queryLtsReviewRoundScanDetails(anyString())).thenReturn(model);

        MultiResponse result = ltssafescanDelegate.addRoundScan(model, "1");

        assertEquals(400, result.getCode());
        assertEquals("该轮次扫描任务已存在", result.getMessage());
    }

    @Test
    void testSaveScanAddress() {
        LtsReviewRoundScanModel scanModel = new LtsReviewRoundScanModel();
        scanModel.setReviewId("1");
        scanModel.setRoundId("1");
        scanModel.setId("1");

        Map<String, String> addressMap = new HashMap<>();
        addressMap.put("test", "http://example.com");

        List<LtsReviewRoundScanAddressModel> expectedList = new ArrayList<>();
        when(ltsSafeScanOperation.addLtsReviewRoundScanAddress(anyList())).thenReturn(expectedList);

        List<LtsReviewRoundScanAddressModel> result = ltssafescanDelegate.saveScanAddress(scanModel, addressMap);

        assertEquals(expectedList, result);
    }

    @Test
    void testConvertToKiBSize() throws Exception {
        double result1 = ltssafescanDelegate.convertToKiBSize("1 GiB");
        assertEquals(1048576.0, result1);

        double result2 = ltssafescanDelegate.convertToKiBSize("1 MiB");
        assertEquals(1024.0, result2);

        double result3 = ltssafescanDelegate.convertToKiBSize("1 KiB");
        assertEquals(1.0, result3);

        double result4 = ltssafescanDelegate.convertToKiBSize("1024 B");
        assertEquals(1.0, result4);
    }

    @Test
    void testVerifyLtsReviewScanRound_Valid() {
        LtsReviewRoundScanModel model = new LtsReviewRoundScanModel();
        model.setReviewId("1");
        model.setRoundId("1");
        model.setScanUrl("http://example.com");
        model.setHaveBinaryVulnerabilityScan(YesOrNoEnum.YES.getCode());

        when(ltsSafeScanOperation.queryLtsReviewRoundScanDetails(anyString())).thenReturn(null);

        MultiResponse result = ltssafescanDelegate.verifyLtsReviewScanRound(model, "1");

        assertEquals(null, result);
    }

    @Test
    void testDeleteRoundScan() {
        String roundId = "1";

        doNothing().when(ltsSafeScanOperation).deleteLtsReviewRoundScanByRoundId(anyString());
        doNothing().when(ltsSafeScanOperation).deleteLtsReviewRoundScanAddressByRoundId(anyString());
        doNothing().when(ltsSafeScanOperation).removeLtsReviewScanSoftwareByRoundId(anyString());
        doNothing().when(ltsSafeScanOperation).removeLtsReviewScanTaskByRoundId(anyString());

        MultiResponse result = ltssafescanDelegate.deleteRoundScan(roundId, "1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
    }

    @Test
    void testQueryRoundScanDetails() {
        String roundId = "1";

        LtsReviewRoundScanModel scanRoundModel = new LtsReviewRoundScanModel();
        scanRoundModel.setId("1");
        scanRoundModel.setReviewId("1");
        scanRoundModel.setRoundId("1");

        List<LtsReviewRoundScanAddressModel> addressModelList = new ArrayList<>();
        List<LtsReviewScanTaskModel> taskModelList = new ArrayList<>();

        when(ltsSafeScanOperation.queryLtsReviewRoundScanDetails(anyString())).thenReturn(scanRoundModel);
        when(ltsSafeScanOperation.queryLtsReviewRoundScanAddressList(anyString())).thenReturn(addressModelList);
        when(ltsSafeScanOperation.queryLtsReviewScanTaskList(anyString())).thenReturn(taskModelList);

        MultiResponse result = ltssafescanDelegate.queryRoundScanDetails(roundId, "1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
    }

    @Test
    void testGetRoundScanDetails() {
        String roundId = "1";

        LtsReviewRoundScanModel scanRoundModel = new LtsReviewRoundScanModel();
        scanRoundModel.setId("1");
        scanRoundModel.setReviewId("1");
        scanRoundModel.setRoundId("1");

        List<LtsReviewRoundScanAddressModel> addressModelList = new ArrayList<>();
        List<LtsReviewScanTaskModel> taskModelList = new ArrayList<>();

        when(ltsSafeScanOperation.queryLtsReviewRoundScanDetails(anyString())).thenReturn(scanRoundModel);
        when(ltsSafeScanOperation.queryLtsReviewRoundScanAddressList(anyString())).thenReturn(addressModelList);
        when(ltsSafeScanOperation.queryLtsReviewScanTaskList(anyString())).thenReturn(taskModelList);

        MultiResponse result = ltssafescanDelegate.getRoundScanDetails(roundId, true);

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
    }

    @Test
    void testUpdateTaskScanStatus() {
        LtsReviewScanTaskModel taskModel = new LtsReviewScanTaskModel();
        taskModel.setBinaryVulnerabilityScan(LtsScanStatusType.EXECUTE_SUCCESS);
        taskModel.setVirusScan(LtsScanStatusType.EXECUTE_SUCCESS);
        taskModel.setVerifySignature(LtsScanStatusType.EXECUTE_SUCCESS);
        taskModel.setSbomStatus(LtsScanStatusType.EXECUTE_SUCCESS);

        when(ltsSafeScanOperation.queryScanTaskModelById(anyString())).thenReturn(taskModel);

        ltssafescanDelegate.updateTaskScanStatus("1");

        // 验证操作是否被调用
        verify(ltsSafeScanOperation, atLeastOnce()).updateTaskFieldById(anyString(), anyString(), anyString());
    }

    @Test
    void testUpdateRoundScanStatus() {
        LtsReviewScanTaskModel taskModel = new LtsReviewScanTaskModel();
        taskModel.setScanStatus(LtsScanStatusType.EXECUTE_SUCCESS);

        List<LtsReviewScanTaskModel> taskList = Arrays.asList(taskModel);

        when(ltsSafeScanOperation.queryScanTaskListByRoundScanId(anyString())).thenReturn(taskList);

        ltssafescanDelegate.updateRoundScanStatus("1");

        // 验证操作是否被调用
        verify(ltsSafeScanOperation, atLeastOnce()).updateRoundScanById(anyString(), anyString(), anyString());
    }

    @Test
    void testExecuteScanTask() {
        String userId = "1";
        String scanTaskId = "task1";

        MultiResponse result = ltssafescanDelegate.executeScanTask(userId, scanTaskId);

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
    }

    // 模拟 MediaType 类
    static class MediaType {
        public static MediaType parse(String type) {
            return new MediaType();
        }
    }
}
