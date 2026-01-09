/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.operation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class LoggingOperationTest {

    @Mock
    private MongoTemplate mongoTemplate;

    @InjectMocks
    private LoggingOperation loggingOperation;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // 使用反射设置私有字段
        setPrivateField(loggingOperation, "mongoTemplate", mongoTemplate);
    }

    private void setPrivateField(Object obj, String fieldName, Object value) {
        try {
            Field field = obj.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(obj, value);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    void testInsert_Success() {
        Map<String, Object> logResult = new HashMap<>();
        logResult.put("message", "test log");
        String tableName = "test_logs";
        
        when(mongoTemplate.save(eq(logResult), eq(tableName))).thenReturn(logResult);
        
        boolean result = loggingOperation.insert(logResult, tableName);
        
        assertTrue(result);
        verify(mongoTemplate, times(1)).save(eq(logResult), eq(tableName));
    }

    @Test
    void testInsert_EmptyResult() {
        Map<String, Object> logResult = new HashMap<>();
        String tableName = "test_logs";
        
        when(mongoTemplate.save(eq(logResult), eq(tableName))).thenReturn(new HashMap<>());
        
        boolean result = loggingOperation.insert(logResult, tableName);
        
        assertFalse(result);
        verify(mongoTemplate, times(1)).save(eq(logResult), eq(tableName));
    }
}
