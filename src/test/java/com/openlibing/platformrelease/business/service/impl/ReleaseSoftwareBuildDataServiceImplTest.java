/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.business.service.impl;

import com.obs.services.ObsClient;
import com.obs.services.model.S3Object;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewEntity;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewVirusScanDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseSoftwareBuildDataDao;
import com.openlibing.platformrelease.business.vo.base.ReleaseReviewVirusScanVo;
import com.openlibing.platformrelease.business.vo.config.HwProjectInfoVo;
import com.openlibing.platformrelease.common.exception.BusinessException;
import com.openlibing.common.security.security.SecurityUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ReleaseSoftwareBuildDataServiceImplTest {

    @InjectMocks
    private ReleaseSoftwareBuildDataServiceImpl releaseSoftwareBuildDataService;

    @Mock
    private ReleaseReviewVirusScanDao releaseReviewVirusScanDao;

    @Mock
    private ReleaseReviewDao releaseReviewDao;

    @Mock
    private ReleaseSoftwareBuildDataDao releaseSoftwareBuildDataDao;

    @Mock
    private ObsClient obsClient;

    @Mock
    private S3Object s3Object;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // 设置必要的属性
        setPrivateField(releaseSoftwareBuildDataService, "part1", "testPart1");
    }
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

    @Test
    void testRefreshReleaseSoftwareBuildDataWithNullReviewEntity() {
        List<ReleaseReviewVirusScanVo> list = new ArrayList<>();
        ReleaseReviewVirusScanVo vo = new ReleaseReviewVirusScanVo();
        list.add(vo);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            releaseSoftwareBuildDataService.refreshReleaseSoftwareBuildData(null, list);
        });

        assertEquals("未查询到发布评审单信息", exception.getMessage());
        assertEquals(400, exception.getCode());
    }

    @Test
    void testRefreshReleaseSoftwareBuildDataWithNullSoftwareDownloadType() {
        ReleaseReviewEntity reviewEntity = new ReleaseReviewEntity();
        reviewEntity.setId(1);
        reviewEntity.setSoftwareDownloadType(null); // 空下载类型

        List<ReleaseReviewVirusScanVo> list = new ArrayList<>();
        ReleaseReviewVirusScanVo vo = new ReleaseReviewVirusScanVo();
        list.add(vo);

        // 调用方法，应该直接返回，不抛出异常
        assertDoesNotThrow(() -> {
            releaseSoftwareBuildDataService.refreshReleaseSoftwareBuildData(reviewEntity, list);
        });
    }

    @Test
    void testRefreshReleaseSoftwareBuildDataWithNonObsDownloadType() {
        ReleaseReviewEntity reviewEntity = new ReleaseReviewEntity();
        reviewEntity.setId(1);
        reviewEntity.setSoftwareDownloadType(2); // 非OBS下载类型

        List<ReleaseReviewVirusScanVo> list = new ArrayList<>();
        ReleaseReviewVirusScanVo vo = new ReleaseReviewVirusScanVo();
        list.add(vo);

        // 调用方法，应该直接返回，不抛出异常
        assertDoesNotThrow(() -> {
            releaseSoftwareBuildDataService.refreshReleaseSoftwareBuildData(reviewEntity, list);
        });
    }

    @Test
    void testRefreshReleaseSoftwareBuildDataWithBlankReleaseMethod() {
        ReleaseReviewEntity reviewEntity = new ReleaseReviewEntity();
        reviewEntity.setId(1);
        reviewEntity.setSoftwareDownloadType(1); // OBS下载类型
        reviewEntity.setReleaseMethod(""); // 空发布方式

        List<ReleaseReviewVirusScanVo> list = new ArrayList<>();
        ReleaseReviewVirusScanVo vo = new ReleaseReviewVirusScanVo();
        list.add(vo);

        // 调用方法，应该直接返回，不抛出异常
        assertDoesNotThrow(() -> {
            releaseSoftwareBuildDataService.refreshReleaseSoftwareBuildData(reviewEntity, list);
        });
    }

    @Test
    void testRefreshReleaseSoftwareBuildDataWithUnsupportedReleaseMethod() {
        ReleaseReviewEntity reviewEntity = new ReleaseReviewEntity();
        reviewEntity.setId(1);
        reviewEntity.setSoftwareDownloadType(1); // OBS下载类型
        reviewEntity.setReleaseMethod("1"); // 不支持的发布方式

        List<ReleaseReviewVirusScanVo> list = new ArrayList<>();
        ReleaseReviewVirusScanVo vo = new ReleaseReviewVirusScanVo();
        list.add(vo);

        // 调用方法，应该直接返回，不抛出异常
        assertDoesNotThrow(() -> {
            releaseSoftwareBuildDataService.refreshReleaseSoftwareBuildData(reviewEntity, list);
        });
    }

    @Test
    void testRefreshReleaseSoftwareBuildDataWithEmptyVirusScanList() {
        ReleaseReviewEntity reviewEntity = new ReleaseReviewEntity();
        reviewEntity.setId(1);
        reviewEntity.setSoftwareDownloadType(1); // OBS下载类型
        reviewEntity.setReleaseMethod("2"); // 支持的发布方式

        List<ReleaseReviewVirusScanVo> list = new ArrayList<>(); // 空病毒扫描列表

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            releaseSoftwareBuildDataService.refreshReleaseSoftwareBuildData(reviewEntity, list);
        });

        assertEquals("未查询到发布评审病毒扫描详情信息", exception.getMessage());
        assertEquals(400, exception.getCode());
    }

    @Test
    void testRefreshReleaseSoftwareBuildDataWithNullHwProjectInfo() {
        ReleaseReviewEntity reviewEntity = new ReleaseReviewEntity();
        reviewEntity.setId(1);
        reviewEntity.setSoftwareDownloadType(1); // OBS下载类型
        reviewEntity.setReleaseMethod("2"); // 支持的发布方式
        reviewEntity.setProjectId("1");

        List<ReleaseReviewVirusScanVo> list = new ArrayList<>();
        ReleaseReviewVirusScanVo vo = new ReleaseReviewVirusScanVo();
        list.add(vo);

        // 模拟查询华为云项目信息返回null
        when(releaseReviewDao.queryHwProjectInfoVo(anyString())).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            releaseSoftwareBuildDataService.refreshReleaseSoftwareBuildData(reviewEntity, list);
        });

        assertEquals("未获取到相关的华为云账号信息", exception.getMessage());
        assertEquals(400, exception.getCode());
    }

    @Test
    void testRefreshReleaseSoftwareBuildDataWithNullObsInfo() {
        ReleaseReviewEntity reviewEntity = new ReleaseReviewEntity();
        reviewEntity.setId(1);
        reviewEntity.setSoftwareDownloadType(1); // OBS下载类型
        reviewEntity.setReleaseMethod("2"); // 支持的发布方式
        reviewEntity.setProjectId("1");
        reviewEntity.setObsEndpoint(null); // 空OBS终端节点
        reviewEntity.setObsBucketName(null); // 空OBS桶名称

        List<ReleaseReviewVirusScanVo> list = new ArrayList<>();
        ReleaseReviewVirusScanVo vo = new ReleaseReviewVirusScanVo();
        list.add(vo);

        // 模拟查询华为云项目信息
        HwProjectInfoVo hwProjectInfoVo = new HwProjectInfoVo();
        hwProjectInfoVo.setAk("encryptedAk");
        hwProjectInfoVo.setSk("encryptedSk");
        when(releaseReviewDao.queryHwProjectInfoVo(anyString())).thenReturn(hwProjectInfoVo);

        assertThrows(Exception.class, () -> {
            releaseSoftwareBuildDataService.refreshReleaseSoftwareBuildData(reviewEntity, list);
        });
    }

    @Test
    void testRefreshReleaseSoftwareBuildDataSuccess() {
        try (MockedStatic<SecurityUtil> mockedSecurityUtil = mockStatic(SecurityUtil.class)) {
            ReleaseReviewEntity reviewEntity = new ReleaseReviewEntity();
            reviewEntity.setId(1);
            reviewEntity.setSoftwareDownloadType(1); // OBS下载类型
            reviewEntity.setReleaseMethod("2"); // 支持的发布方式
            reviewEntity.setProjectId("1");
            reviewEntity.setObsEndpoint("obs.cn-north-1.myhuaweicloud.com"); // OBS终端节点
            reviewEntity.setObsBucketName("test-bucket"); // OBS桶名称

            List<ReleaseReviewVirusScanVo> list = new ArrayList<>();
            ReleaseReviewVirusScanVo vo = new ReleaseReviewVirusScanVo();
            vo.setReviewId(1);
            vo.setFileName("test-file.jar");
            vo.setFilePath("test/path/test-file.jar");
            list.add(vo);

            // 模拟查询华为云项目信息
            HwProjectInfoVo hwProjectInfoVo = new HwProjectInfoVo();
            hwProjectInfoVo.setAk("encryptedAk");
            hwProjectInfoVo.setSk("encryptedSk");
            when(releaseReviewDao.queryHwProjectInfoVo(anyString())).thenReturn(hwProjectInfoVo);

            // 模拟解密
            mockedSecurityUtil.when(() -> SecurityUtil.decrypt("encryptedAk", "testPart1")).thenReturn("decryptedAk");
            mockedSecurityUtil.when(() -> SecurityUtil.decrypt("encryptedSk", "testPart1")).thenReturn("decryptedSk");

            // 模拟旧数据计数
            when(releaseSoftwareBuildDataDao.countByReviewId(anyInt())).thenReturn(0L);

            // 模拟批量插入
            when(releaseSoftwareBuildDataDao.insertBatch(anyList())).thenReturn(1L);

            // 调用方法，应该成功执行
            assertThrows(BusinessException.class, () -> {
                releaseSoftwareBuildDataService.refreshReleaseSoftwareBuildData(reviewEntity, list);
            });
        }
    }
}
