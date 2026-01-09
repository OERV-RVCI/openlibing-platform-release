/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.business.service.impl;

import com.obs.services.ObsClient;
import com.obs.services.model.ObsObject;
import com.openlibing.common.security.security.SecurityUtil;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewEntity;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewVirusScanDao;
import com.openlibing.platformrelease.business.vo.config.HwProjectInfoVo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class SoftwareObsDownloadServiceImplTest {

    @InjectMocks
    private SoftwareObsDownloadServiceImpl softwareObsDownloadService;

    @Mock
    private ReleaseReviewDao releaseReviewDao;

    @Mock
    private ReleaseReviewVirusScanDao releaseReviewVirusScanDao;

    @Mock
    private ObsClient obsClient;

    @Mock
    private ObsObject obsObject;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testAfterPropertiesSet() {
        softwareObsDownloadService.afterPropertiesSet();
    }

    @Test
    void testSoftwareDownload_ProjectInfoNotFound() {
        // Mock data
        String projectId = "project1";
        ReleaseReviewEntity reviewEntity = new ReleaseReviewEntity();
        
        // Mock behavior
        when(releaseReviewDao.queryHwProjectInfoVo(projectId)).thenReturn(null);
        
        // Test
        List<String> result = softwareObsDownloadService.softwareDownload(projectId, reviewEntity, "/tmp/downloads");
        
        // Verify
        assertTrue(result.isEmpty());
    }

    @Test
    void testSoftwareDownload_InvalidObsParameters() {
        // Mock data
        String projectId = "project1";
        ReleaseReviewEntity reviewEntity = new ReleaseReviewEntity();
        // obsEndpoint and obsBucketName are null
        
        HwProjectInfoVo hwProjectInfoVo = new HwProjectInfoVo();
        hwProjectInfoVo.setAk("encrypted_ak");
        hwProjectInfoVo.setSk("encrypted_sk");
        
        // Mock behavior
        when(releaseReviewDao.queryHwProjectInfoVo(projectId)).thenReturn(hwProjectInfoVo);
        
        try (MockedStatic<SecurityUtil> mockedSecurityUtil = mockStatic(SecurityUtil.class)) {
            mockedSecurityUtil.when(() -> SecurityUtil.decrypt(anyString(), anyString())).thenReturn("decrypted_value");
            
            // Test
            List<String> result = softwareObsDownloadService.softwareDownload(projectId, reviewEntity, "/tmp/downloads");
            
            // Verify
            assertTrue(result.isEmpty());
        }
    }

    @Test
    void testSoftwareDownload_Exception() {
        // Mock data
        String projectId = "project1";
        ReleaseReviewEntity reviewEntity = new ReleaseReviewEntity();
        
        // Mock behavior
        when(releaseReviewDao.queryHwProjectInfoVo(projectId)).thenThrow(new RuntimeException("Database error"));
        
        // Test
        List<String> result = softwareObsDownloadService.softwareDownload(projectId, reviewEntity, "/tmp/downloads");
        
        // Verify
        assertTrue(result.isEmpty());
    }
}
