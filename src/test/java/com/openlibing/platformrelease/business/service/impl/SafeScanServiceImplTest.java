/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewEntity;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewVirusScanEntity;
import com.openlibing.platformrelease.business.enums.ExecuteStatusEnum;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewVirusScanDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseSoftwareBuildDataDao;
import com.openlibing.platformrelease.business.service.ReleaseSoftwareBuildDataService;
import com.openlibing.platformrelease.business.vo.base.ReleaseReviewVirusScanVo;
import com.openlibing.platformrelease.common.utils.ExecCmdUtil;
import com.openlibing.platformrelease.common.utils.LinuxCommandInjectCheck;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SafeScanServiceImplTest {

    @InjectMocks
    private SafeScanServiceImpl safeScanService;

    @Mock
    private ReleaseReviewDao releaseReviewDao;

    @Mock
    private ReleaseReviewVirusScanDao releaseReviewVirusScanDao;

    @Mock
    private ReleaseSoftwareBuildDataDao releaseSoftwareBuildDataDao;

    @Mock
    private ReleaseSoftwareBuildDataService releaseSoftwareBuildDataService;

    @Mock
    private ReleaseRepoTagHandleServiceImpl releaseRepoTagHandleService;

    private ReleaseReviewEntity reviewEntity;
    private ReleaseReviewEntity reviewEntityOld;
    private List<ReleaseReviewVirusScanVo> virusScanVoList;

    @BeforeEach
    void setUp() {
        reviewEntity = new ReleaseReviewEntity();
        reviewEntity.setId(1);
        reviewEntity.setProjectId("project1");
        reviewEntity.setProductName("product");
        reviewEntity.setProductVersion("1.0");
        reviewEntity.setSoftwareDownloadType(1);
        reviewEntity.setVirusScanStatus(ExecuteStatusEnum.SUCCESS.getCode());
        reviewEntity.setReleaseMethod("2");

        reviewEntityOld = new ReleaseReviewEntity();
        reviewEntityOld.setId(1);
        reviewEntityOld.setProjectId("project1");

        ReleaseReviewVirusScanVo virusScanVo = new ReleaseReviewVirusScanVo();
        virusScanVo.setId(1);
        virusScanVo.setFileName("test.jar");
        virusScanVo.setFilePath("/path/to/test.jar");
        virusScanVoList = Collections.singletonList(virusScanVo);
    }

    @Test
    void testVirusScanReviewNotFound() {
        when(releaseReviewDao.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        DataResult<Integer> result = safeScanService.virusScan("user1", "project1", 1, reviewEntityOld, true);

        assertFalse(result.ok());
        assertEquals("发布评审单不存在", result.getMsg());
    }

    @Test
    void testVirusScanAlreadyExecuting() {
        reviewEntity.setVirusScanStatus(ExecuteStatusEnum.EXECUTING.getCode());
        when(releaseReviewDao.selectOne(any(LambdaQueryWrapper.class))).thenReturn(reviewEntity);

        DataResult<Integer> result = safeScanService.virusScan("user1", "project1", 1, reviewEntityOld, true);

        assertFalse(result.ok());
        assertEquals("病毒扫描正在执行中", result.getMsg());
    }

    @Test
    void testCleanUpTempFilesSuccess() {
        try (MockedStatic<LinuxCommandInjectCheck> mockedLinuxCheck = Mockito.mockStatic(LinuxCommandInjectCheck.class);
             MockedStatic<ExecCmdUtil> mockedExecCmd = Mockito.mockStatic(ExecCmdUtil.class)) {
            mockedLinuxCheck.when(() -> LinuxCommandInjectCheck.checkCommand(anyString())).thenReturn(true);
            mockedExecCmd.when(() -> ExecCmdUtil.executeCmd(anyString())).thenReturn("success");

            safeScanService.cleanUpTempFiles("/path/to/clean");

            mockedExecCmd.verify(() -> ExecCmdUtil.executeCmd("rm -rf /path/to/clean"));
        }
    }

    @Test
    void testCleanUpTempFilesCommandCheckFailed() {
        try (MockedStatic<LinuxCommandInjectCheck> mockedLinuxCheck = Mockito.mockStatic(LinuxCommandInjectCheck.class)) {
            mockedLinuxCheck.when(() -> LinuxCommandInjectCheck.checkCommand(anyString())).thenReturn(false);

            assertDoesNotThrow(() -> {
                safeScanService.cleanUpTempFiles("/path/to/clean");
            });
        }
    }

    @Test
    void testSaveSoftwarePackageListSameFiles() {
        LinkedHashSet<ReleaseReviewVirusScanVo> softwarePackageSet = new LinkedHashSet<>();
        ReleaseReviewVirusScanVo virusScanVo = new ReleaseReviewVirusScanVo();
        virusScanVo.setFilePath("/path/to/test.jar");
        softwarePackageSet.add(virusScanVo);

        List<ReleaseReviewVirusScanEntity> existingRecords = new ArrayList<>();
        ReleaseReviewVirusScanEntity existingRecord = new ReleaseReviewVirusScanEntity();
        existingRecord.setFilePath("/path/to/test.jar");
        existingRecords.add(existingRecord);

        when(releaseReviewVirusScanDao.selectList(any(LambdaQueryWrapper.class))).thenReturn(existingRecords);
        reviewEntityOld.setVirusScanStatus(ExecuteStatusEnum.SUCCESS.getCode());

        safeScanService.saveSoftwarePackageList(softwarePackageSet, reviewEntity, reviewEntityOld);

        verify(releaseReviewVirusScanDao, never()).delete(any(LambdaQueryWrapper.class));
    }

}