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
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

public class CveReleaseScanOperationTest {

    @Mock
    private MongoTemplate mongoTemplate;

    private CveReleaseScanOperation cveReleaseScanOperation;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        cveReleaseScanOperation = new CveReleaseScanOperation();
        setPrivateField(cveReleaseScanOperation, "mongoTemplate", mongoTemplate);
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
    void testSaveChildTask_Success() {
        CveScanVo cveScanVo = new CveScanVo();
        cveScanVo.setId("test-id");
        when(mongoTemplate.save(cveScanVo, CveReleaseScanOperation.CVE_RELEASE_CHILD_SCAN)).thenReturn(cveScanVo);

        CveScanVo result = cveReleaseScanOperation.saveChildTask(cveScanVo);

        assertEquals(cveScanVo, result);
        verify(mongoTemplate, times(1)).save(cveScanVo, CveReleaseScanOperation.CVE_RELEASE_CHILD_SCAN);
    }

    @Test
    void testQueryChildTask_Success() {
        String id = "parent-id";
        List<CveScanVo> expectedList = new ArrayList<>();
        CveScanVo cveScanVo = new CveScanVo();
        cveScanVo.setId("child-id");
        expectedList.add(cveScanVo);
        when(mongoTemplate.find(new Query(Criteria.where("release_parent_id").is(id)), CveScanVo.class, CveReleaseScanOperation.CVE_RELEASE_CHILD_SCAN)).thenReturn(expectedList);

        List<CveScanVo> result = cveReleaseScanOperation.queryChildTask(id);

        assertEquals(expectedList, result);
        verify(mongoTemplate, times(1)).find(new Query(Criteria.where("release_parent_id").is(id)), CveScanVo.class, CveReleaseScanOperation.CVE_RELEASE_CHILD_SCAN);
    }

    @Test
    void testQueryChildTask_Empty() {
        String id = "parent-id";
        List<CveScanVo> expectedList = new ArrayList<>();
        when(mongoTemplate.find(new Query(Criteria.where("release_parent_id").is(id)), CveScanVo.class, CveReleaseScanOperation.CVE_RELEASE_CHILD_SCAN)).thenReturn(expectedList);

        List<CveScanVo> result = cveReleaseScanOperation.queryChildTask(id);

        assertEquals(expectedList, result);
        verify(mongoTemplate, times(1)).find(new Query(Criteria.where("release_parent_id").is(id)), CveScanVo.class, CveReleaseScanOperation.CVE_RELEASE_CHILD_SCAN);
    }

    @Test
    void testQueryChildTaskByTaskId_Success() {
        String id = "task-id";
        CveScanVo expectedVo = new CveScanVo();
        expectedVo.setId("test-id");
        when(mongoTemplate.findOne(new Query(Criteria.where("task_id").is(id)), CveScanVo.class, CveReleaseScanOperation.CVE_RELEASE_CHILD_SCAN)).thenReturn(expectedVo);

        CveScanVo result = cveReleaseScanOperation.queryChildTaskByTaskId(id);

        assertEquals(expectedVo, result);
        verify(mongoTemplate, times(1)).findOne(new Query(Criteria.where("task_id").is(id)), CveScanVo.class, CveReleaseScanOperation.CVE_RELEASE_CHILD_SCAN);
    }

    @Test
    void testQueryChildTaskByTaskId_NotFound() {
        String id = "task-id";
        when(mongoTemplate.findOne(new Query(Criteria.where("task_id").is(id)), CveScanVo.class, CveReleaseScanOperation.CVE_RELEASE_CHILD_SCAN)).thenReturn(null);

        CveScanVo result = cveReleaseScanOperation.queryChildTaskByTaskId(id);

        assertNull(result);
        verify(mongoTemplate, times(1)).findOne(new Query(Criteria.where("task_id").is(id)), CveScanVo.class, CveReleaseScanOperation.CVE_RELEASE_CHILD_SCAN);
    }

}
