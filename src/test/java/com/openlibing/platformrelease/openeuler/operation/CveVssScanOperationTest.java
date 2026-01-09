/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.operation;

import com.openlibing.platformrelease.openeuler.entity.vo.CveScanVo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

public class CveVssScanOperationTest {

    @Mock
    private MongoTemplate mongoTemplate;

    private CveVssScanOperation cveVssScanOperation;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        cveVssScanOperation = new CveVssScanOperation();
        setPrivateField(cveVssScanOperation, "mongoTemplate", mongoTemplate);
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
    void testSaveTaskScan_ReleaseCase() {
        CveScanVo cveScanVo = new CveScanVo();
        cveScanVo.setId("test-id");
        boolean isVuln = true;
        when(mongoTemplate.insert(cveScanVo, CveVssScanOperation.CVE_RELEASE_SCAN)).thenReturn(cveScanVo);

        CveScanVo result = cveVssScanOperation.saveTaskScan(cveScanVo, isVuln);

        assertEquals(cveScanVo, result);
        verify(mongoTemplate, times(1)).insert(cveScanVo, CveVssScanOperation.CVE_RELEASE_SCAN);
    }

    @Test
    void testSaveTaskScan_NormalCase() {
        CveScanVo cveScanVo = new CveScanVo();
        cveScanVo.setId("test-id");
        boolean isVuln = false;
        when(mongoTemplate.insert(cveScanVo, CveVssScanOperation.CVE_SCAN_INFO)).thenReturn(cveScanVo);

        CveScanVo result = cveVssScanOperation.saveTaskScan(cveScanVo, isVuln);

        assertEquals(cveScanVo, result);
        verify(mongoTemplate, times(1)).insert(cveScanVo, CveVssScanOperation.CVE_SCAN_INFO);
    }

    @Test
    void testQueryCveScanTask_ReleaseCase() {
        String id = "test-id";
        boolean isRelease = true;
        CveScanVo expectedVo = new CveScanVo();
        expectedVo.setId(id);
        when(mongoTemplate.findById(id, CveScanVo.class, CveVssScanOperation.CVE_RELEASE_SCAN)).thenReturn(expectedVo);

        CveScanVo result = cveVssScanOperation.queryCveScanTask(id, isRelease);

        assertEquals(expectedVo, result);
        verify(mongoTemplate, times(1)).findById(id, CveScanVo.class, CveVssScanOperation.CVE_RELEASE_SCAN);
    }

    @Test
    void testQueryCveScanTask_NormalCase() {
        String id = "test-id";
        boolean isRelease = false;
        CveScanVo expectedVo = new CveScanVo();
        expectedVo.setId(id);
        when(mongoTemplate.findById(id, CveScanVo.class, CveVssScanOperation.CVE_SCAN_INFO)).thenReturn(expectedVo);

        CveScanVo result = cveVssScanOperation.queryCveScanTask(id, isRelease);

        assertEquals(expectedVo, result);
        verify(mongoTemplate, times(1)).findById(id, CveScanVo.class, CveVssScanOperation.CVE_SCAN_INFO);
    }

    @Test
    void testQueryCveScanTask_NotFound() {
        String id = "test-id";
        boolean isRelease = false;
        when(mongoTemplate.findById(id, CveScanVo.class, CveVssScanOperation.CVE_SCAN_INFO)).thenReturn(null);

        CveScanVo result = cveVssScanOperation.queryCveScanTask(id, isRelease);

        assertNull(result);
        verify(mongoTemplate, times(1)).findById(id, CveScanVo.class, CveVssScanOperation.CVE_SCAN_INFO);
    }
}
