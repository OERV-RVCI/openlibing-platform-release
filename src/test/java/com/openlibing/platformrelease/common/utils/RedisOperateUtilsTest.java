/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.Set;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RedisOperateUtilsTest {

    @Mock
    private RedisTemplate redisTemplate;

    @Mock
    private ValueOperations valueOperations;

    @Mock
    private Set<String> mockKeys;

    private RedisOperateUtils redisOperateUtils;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        redisOperateUtils = new RedisOperateUtils();
        // 使用反射设置redisTemplate
        try {
            java.lang.reflect.Field field = RedisOperateUtils.class.getDeclaredField("redisTemplate");
            field.setAccessible(true);
            field.set(redisOperateUtils, redisTemplate);
        } catch (Exception e) {
            e.printStackTrace();
        }
        // 模拟opsForValue方法
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        // 模拟keys方法
        when(redisTemplate.keys(anyString())).thenReturn(mockKeys);
    }

    @Test
    void testHasKeyWithSuccess() {
        String key = "testKey";
        when(redisTemplate.hasKey(key)).thenReturn(true);

        boolean result = redisOperateUtils.hasKey(key);
        assertTrue(result);
        verify(redisTemplate, times(1)).hasKey(key);
    }

    @Test
    void testHasKeyWithRedisConnectionFailureException() {
        String key = "testKey";
        when(redisTemplate.hasKey(key)).thenThrow(new RedisConnectionFailureException("Connection failed"));

        boolean result = redisOperateUtils.hasKey(key);
        assertFalse(result);
        verify(redisTemplate, times(1)).hasKey(key);
    }

    @Test
    void testGetWithSuccess() {
        Object key = "testKey";
        Object expectedValue = "testValue";
        when(valueOperations.get(key)).thenReturn(expectedValue);

        Object result = redisOperateUtils.get(key);
        assertEquals(expectedValue, result);
        verify(valueOperations, times(1)).get(key);
    }

    @Test
    void testGetWithRedisConnectionFailureException() {
        Object key = "testKey";
        when(valueOperations.get(key)).thenThrow(new RedisConnectionFailureException("Connection failed"));

        Object result = redisOperateUtils.get(key);
        assertNull(result);
        verify(valueOperations, times(1)).get(key);
    }

    @Test
    void testSet() {
        String key = "testKey";
        Object value = "testValue";

        redisOperateUtils.set(key, value);
        verify(valueOperations, times(1)).set(key, value.toString());
    }

    @Test
    void testGetListWithStringValue() {
        String key = "testKey";
        String expectedValue = "testValue";
        when(valueOperations.get(key)).thenReturn(expectedValue);

        String result = redisOperateUtils.getList(key);
        assertEquals(expectedValue, result);
        verify(valueOperations, times(2)).get(key);
    }

    @Test
    void testGetListWithNonStringValue() {
        String key = "testKey";
        Integer nonStringValue = 123;
        when(valueOperations.get(key)).thenReturn(nonStringValue);

        String result = redisOperateUtils.getList(key);
        assertEquals("", result);
        verify(valueOperations, times(1)).get(key);
    }

    @Test
    void testSetList() {
        String key = "testKey";
        String value = "testValue";

        redisOperateUtils.setList(key, value);
        verify(valueOperations, times(1)).set(key, value);
    }

    @Test
    void testSetWithTime() {
        String key = "testKey";
        Object value = "testValue";
        long time = 60;
        TimeUnit timeUnit = TimeUnit.SECONDS;

        redisOperateUtils.set(key, value, time, timeUnit);
        verify(valueOperations, times(1)).set(key, value, time, timeUnit);
    }

    @Test
    void testDel() {
        String key = "testKey";

        redisOperateUtils.del(key);
        verify(redisTemplate, times(1)).keys(key);
        verify(redisTemplate, times(1)).delete(mockKeys);
    }

    @Test
    void testGetAllKeys() {
        String key = "testKey";

        Set<String> result = redisOperateUtils.getAllKeys(key);
        assertEquals(mockKeys, result);
        verify(redisTemplate, times(1)).keys(key + "*");
    }
}
