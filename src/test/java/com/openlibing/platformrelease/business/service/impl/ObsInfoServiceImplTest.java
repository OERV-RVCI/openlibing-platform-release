/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.business.service.impl;

import com.obs.services.ObsClient;
import com.obs.services.model.*;
import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.platformrelease.business.entity.ObsInfo;
import com.openlibing.platformrelease.business.mapper.obs.HwProjectInfoMapper;
import com.openlibing.platformrelease.business.mapper.obs.ObsInfoMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class ObsInfoServiceImplTest {

    @InjectMocks
    private ObsInfoServiceImpl obsInfoService;

    @Mock
    private ObsInfoMapper obsInfoMapper;

    @Mock
    private HwProjectInfoMapper hwProjectInfoMapper;

    @Mock
    private ObsClient obsClient;

    // 工具方法：使用反射设置私有变量
    private void setPrivateField(Object obj, String fieldName, Object value) {
        Field field = null;
        try {
            field = obj.getClass().getDeclaredField(fieldName);
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e);
        }
        field.setAccessible(true);
        try {
            field.set(obj, value);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // 设置必要的属性
        setPrivateField(obsInfoService, "obsEndPoint", "obs.cn-north-1.myhuaweicloud.com");
        setPrivateField(obsInfoService, "downloadUrl", "https://{0}.{1}.obs.myhuaweicloud.com/{2}");
        setPrivateField(obsInfoService, "obsHuawei", "https://console.huaweicloud.com/obs/{0}/bucket/{1}/object?prefix={2}/&region={3}");
        setPrivateField(obsInfoService, "part1", "part1");
    }

    @Test
    void testUpdateSuccess() {
        ObsInfo obsInfo = new ObsInfo();
        obsInfo.setBucketName("test-bucket");
        obsInfo.setProjectId(1);

        when(obsInfoMapper.checkBucketPermissionOPT(anyString(), anyInt())).thenReturn(1);
        when(obsInfoMapper.update(any(ObsInfo.class))).thenReturn(1);

        DataResult result = obsInfoService.update(obsInfo, "testUser", "1");

        assertTrue(result.ok());
        assertEquals("buket update success", result.getMsg());
        verify(obsInfoMapper, times(1)).checkBucketPermissionOPT("1", 1);
        verify(obsInfoMapper, times(1)).update(obsInfo);
    }

    @Test
    void testUpdateNoPermission() {
        ObsInfo obsInfo = new ObsInfo();
        obsInfo.setBucketName("test-bucket");
        obsInfo.setProjectId(1);

        when(obsInfoMapper.checkBucketPermissionOPT(anyString(), anyInt())).thenReturn(0);

        DataResult result = obsInfoService.update(obsInfo, "testUser", "1");

        assertFalse(result.ok());
        assertEquals("no permission", result.getMsg());
        verify(obsInfoMapper, times(1)).checkBucketPermissionOPT("1", 1);
        verify(obsInfoMapper, times(0)).update(obsInfo);
    }

    @Test
    void testUpdateFailure() {
        ObsInfo obsInfo = new ObsInfo();
        obsInfo.setBucketName("test-bucket");
        obsInfo.setProjectId(1);

        when(obsInfoMapper.checkBucketPermissionOPT(anyString(), anyInt())).thenReturn(1);
        when(obsInfoMapper.update(any(ObsInfo.class))).thenReturn(0);

        DataResult result = obsInfoService.update(obsInfo, "testUser", "1");

        assertFalse(result.ok());
        assertEquals("buket update error", result.getMsg());
        verify(obsInfoMapper, times(1)).checkBucketPermissionOPT("1", 1);
        verify(obsInfoMapper, times(1)).update(obsInfo);
    }


    @Test
    void testDownloadFileNoPermission() {
        when(obsInfoMapper.checkBucketPermission(anyString(), anyInt())).thenReturn(0);

        DataResult result = obsInfoService.downloadFile("test-object", "test-bucket", 1, "1");

        assertFalse(result.ok());
        assertEquals("no permission", result.getMsg());
        verify(obsInfoMapper, times(1)).checkBucketPermission("1", 1);
    }

    @Test
    void testQueryBuketSuccess() {
        ObsInfo obsInfo = new ObsInfo();
        obsInfo.setProjectId(1);
        obsInfo.setPageNum(1);
        obsInfo.setPageSize(10);

        when(obsInfoMapper.checkBucketPermission(anyString(), anyInt())).thenReturn(1);

        List<ObsInfo> obsInfos = new ArrayList<>();
        ObsInfo testObsInfo = new ObsInfo();
        testObsInfo.setBucketName("test-bucket");
        obsInfos.add(testObsInfo);
        when(obsInfoMapper.queryAllByLimit(any(ObsInfo.class))).thenReturn(obsInfos);
        when(obsInfoMapper.count(any(ObsInfo.class))).thenReturn(1L);

        DataResult result = obsInfoService.queryBuket(obsInfo, "1");

        assertTrue(result.ok());
        assertNotNull(result.getData());
        Map<String, Object> data = (Map<String, Object>) result.getData();
        assertEquals(1L, data.get("count"));
        assertEquals(1, ((List<?>) data.get("data")).size());
        verify(obsInfoMapper, times(1)).checkBucketPermission("1", 1);
    }

    @Test
    void testQueryBuketNoPermission() {
        ObsInfo obsInfo = new ObsInfo();
        obsInfo.setProjectId(1);

        when(obsInfoMapper.checkBucketPermission(anyString(), anyInt())).thenReturn(0);

        DataResult result = obsInfoService.queryBuket(obsInfo, "1");

        assertFalse(result.ok());
        assertEquals("no permission", result.getMsg());
        verify(obsInfoMapper, times(1)).checkBucketPermission("1", 1);
    }

}
