/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.redis.core.*;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.dao.QueryTimeoutException;

import java.util.*;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RedisCacheManagerTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    @Mock
    private ListOperations<String, Object> listOperations;

    @Mock
    private HashOperations<String, Object, Object> hashOperations;

    @Mock
    private ZSetOperations<String, Object> zSetOperations;

    @Mock
    private BoundHashOperations<String, Object, Object> boundHashOperations;

    @InjectMocks
    private RedisCacheManager redisCacheManager;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // 模拟各种操作对象
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(redisTemplate.opsForList()).thenReturn(listOperations);
        when(redisTemplate.opsForHash()).thenReturn(hashOperations);
        when(redisTemplate.opsForZSet()).thenReturn(zSetOperations);
        when(redisTemplate.boundHashOps(anyString())).thenReturn(boundHashOperations);
        when(zSetOperations.getOperations()).thenReturn(redisTemplate);
    }

    // 测试保存对象
    @Test
    void testSaveObject() {
        String key = "testKey";
        Object value = "testValue";

        redisCacheManager.saveObject(key, value);

        verify(valueOperations).set(key, value, 1, TimeUnit.HOURS);
    }

    // 测试自定义过期时间保存对象
    @Test
    void testSaveObjectWithCustomDuration() {
        String key = "testKey";
        Object value = "testValue";
        Integer duration = 30;
        TimeUnit unit = TimeUnit.MINUTES;

        redisCacheManager.saveObject(key, value, duration, unit);

        verify(valueOperations).set(key, value, duration, unit);
    }

    // 测试设置令牌桶过期时间
    @Test
    void testSetTokenBucketExpirationTime() {
        String key = "tokenBucketKey";

        redisCacheManager.setTokenBucketExpirationTime(key);

        verify(redisTemplate).expire(key, 10, TimeUnit.SECONDS);
    }

    // 测试保存令牌桶
    @Test
    void testSaveTokenBucket() {
        String key = "tokenBucketKey";
        long time = System.currentTimeMillis();

        redisCacheManager.saveTokenBucket(key, time);

        verify(zSetOperations).add(key, "tokenBucket" + time, time);
    }

    // 测试删除无效令牌
    @Test
    void testDeleteTokenBucket() {
        String key = "tokenBucketKey";
        long time = System.currentTimeMillis();

        redisCacheManager.deleteTokenBucket(key, time);

        verify(zSetOperations).removeRangeByScore(key, 0, time);
    }

    // 测试计算令牌桶数量
    @Test
    void testRangeTokenBucket() {
        String key = "tokenBucketKey";
        long expectedCount = 5;

        when(zSetOperations.zCard(key)).thenReturn(expectedCount);

        long actualCount = redisCacheManager.rangeTokenBucket(key);

        assertEquals(expectedCount, actualCount);
        verify(zSetOperations).zCard(key);
    }

    // 测试获取对象
    @Test
    void testGetObject() {
        String key = "testKey";
        Object expectedValue = "testValue";

        when(valueOperations.get(key)).thenReturn(expectedValue);

        Object actualValue = redisCacheManager.getObject(key);

        assertEquals(expectedValue, actualValue);
        verify(valueOperations).get(key);
    }

    // 测试删除键
    @Test
    void testDelete() {
        String key = "testKey";

        redisCacheManager.delete(key);

        verify(redisTemplate).delete(key);
    }

    // 测试保存List
    @Test
    void testSaveList() {
        String key = "testListKey";
        List<String> values = Arrays.asList("value1", "value2", "value3");

        redisCacheManager.saveList(key, values);

        verify(listOperations).leftPushAll(key, values);
    }

    // 测试获取List - 当返回值是List时
    @Test
    void testGetListWhenReturnList() {
        String key = "testListKey";
        List<String> expectedList = Arrays.asList("value1", "value2", "value3");

        when(listOperations.leftPop(key)).thenReturn(expectedList);

        List<?> actualList = redisCacheManager.getList(key);

        assertEquals(expectedList, actualList);
        verify(listOperations).leftPop(key);
    }

    // 测试获取List - 当返回值不是List时
    @Test
    void testGetListWhenReturnNonList() {
        String key = "testListKey";
        Object nonListValue = "nonListValue";

        when(listOperations.leftPop(key)).thenReturn(nonListValue);

        List<?> actualList = redisCacheManager.getList(key);

        assertNotNull(actualList);
        assertTrue(actualList.isEmpty());
        verify(listOperations).leftPop(key);
    }

    // 测试保存Map
    @Test
    void testSaveMap() {
        String key = "testMapKey";
        Map<String, String> values = new HashMap<>();
        values.put("key1", "value1");
        values.put("key2", "value2");

        redisCacheManager.saveMap(key, values);

        verify(hashOperations).putAll(key, values);
    }


    // 测试获取Map中的值
    @Test
    void testGetMapValue() {
        String key = "testMapKey";
        String hashKey = "key1";
        Object expectedValue = "value1";

        when(hashOperations.get(key, hashKey)).thenReturn(expectedValue);

        Object actualValue = redisCacheManager.getMapValue(key, hashKey);

        assertEquals(expectedValue, actualValue);
        verify(hashOperations).get(key, hashKey);
    }

    // 测试删除Map中的值
    @Test
    void testDeleteMapValue() {
        String key = "testMapKey";
        Object[] hashKeys = {"key1", "key2"};
        Long expectedResult = 2L;

        when(hashOperations.delete(key, hashKeys)).thenReturn(expectedResult);

        Object actualResult = redisCacheManager.deleteMapValue(key, hashKeys);

        assertEquals(expectedResult, actualResult);
        verify(hashOperations).delete(key, hashKeys);
    }

    // 测试保存Map中的单个值
    @Test
    void testSaveMapValue() {
        String key = "testMapKey";
        Object hashKey = "key1";
        Object value = "value1";

        redisCacheManager.saveMapValue(key, hashKey, value);

        verify(hashOperations).put(key, hashKey, value);
    }

    // 测试保存带超时时间的Map
    @Test
    void testSaveMapWithTimeout() {
        String key = "testMapKey";
        Map<String, String> values = new HashMap<>();
        values.put("key1", "value1");
        long timeout = 60;
        TimeUnit unit = TimeUnit.SECONDS;

        redisCacheManager.saveMapWithTimeout(key, values, timeout, unit);

        verify(boundHashOperations).putAll(values);
        verify(boundHashOperations).expire(timeout, unit);
    }

    // 测试获取带超时时间的Map中的值
    @Test
    void testGetBoundMapValue() {
        String key = "testMapKey";
        String hashKey = "key1";
        Object expectedValue = "value1";

        when(boundHashOperations.get(hashKey)).thenReturn(expectedValue);

        Object actualValue = redisCacheManager.getBoundMapValue(key, hashKey);

        assertEquals(expectedValue, actualValue);
        verify(boundHashOperations).get(hashKey);
    }

    // 测试保存带超时时间的对象
    @Test
    void testSaveObjectWithTimeout() {
        String key = "testKey";
        Object value = "testValue";
        long timeout = 30;
        TimeUnit unit = TimeUnit.MINUTES;

        redisCacheManager.saveObjectWithTimeout(key, value, timeout, unit);

        verify(valueOperations).set(key, value, timeout, unit);
    }

    // 测试键是否存在
    @Test
    void testExists() {
        String key = "testKey";
        boolean expectedExists = true;

        when(redisTemplate.hasKey(key)).thenReturn(expectedExists);

        boolean actualExists = redisCacheManager.exists(key);

        assertEquals(expectedExists, actualExists);
        verify(redisTemplate).hasKey(key);
    }

    // 测试保存带默认超时时间的对象
    @Test
    void testSaveObjectWithDefaultTimeout() {
        String key = "testKey";
        Object value = "testValue";

        redisCacheManager.saveObjectWithDefaultTimeout(key, value);

        verify(valueOperations).set(key, value, 5, TimeUnit.MINUTES);
    }

    // 测试批量删除操作
    @Test
    void testDeleteByPrex() {
        String pattern = "test:*";
        Set<String> keys = new HashSet<>(Arrays.asList("test:1", "test:2", "test:3"));

        when(redisTemplate.keys(pattern)).thenReturn(keys);

        redisCacheManager.deleteByPrex(pattern);

        verify(redisTemplate).keys(pattern);
        for (String key : keys) {
            verify(redisTemplate).delete(key);
        }
    }

    // 测试批量删除操作 - 当没有匹配的键时
    @Test
    void testDeleteByPrexWithNoKeys() {
        String pattern = "test:*";

        when(redisTemplate.keys(pattern)).thenReturn(null);

        redisCacheManager.deleteByPrex(pattern);

        verify(redisTemplate).keys(pattern);
        verify(redisTemplate, never()).delete(anyString());
    }

    // 测试更新过期时间
    @Test
    void testUpdateExpireTime() {
        String key = "testKey";
        int time = 60;

        redisCacheManager.updateExpireTime(key, time);

        verify(redisTemplate).expire(key, time, TimeUnit.SECONDS);
    }

    // 测试获取过期时间
    @Test
    void testGetExpireTime() {
        String key = "testKey";
        long expectedExpireTime = 30;

        when(redisTemplate.getExpire(key, TimeUnit.SECONDS)).thenReturn(expectedExpireTime);

        long actualExpireTime = redisCacheManager.getExpireTime(key);

        assertEquals(expectedExpireTime, actualExpireTime);
        verify(redisTemplate).getExpire(key, TimeUnit.SECONDS);
    }

    // 测试条件保存对象
    @Test
    void testSaveObjectIfAbsent() {
        String key = "testKey";
        String value = "testValue";
        int timeout = 60;
        TimeUnit unit = TimeUnit.SECONDS;
        boolean expectedResult = true;

        when(valueOperations.setIfAbsent(key, value, timeout, unit)).thenReturn(expectedResult);

        boolean actualResult = redisCacheManager.saveObjectIfAbsent(key, value, timeout, unit);

        assertEquals(expectedResult, actualResult);
        verify(valueOperations).setIfAbsent(key, value, timeout, unit);
    }

    // 测试键是否存在 - 正常情况
    @Test
    void testHasKey() {
        String key = "testKey";
        boolean expectedExists = true;

        when(redisTemplate.hasKey(key)).thenReturn(expectedExists);

        boolean actualExists = redisCacheManager.hasKey(key);

        assertEquals(expectedExists, actualExists);
        verify(redisTemplate).hasKey(key);
    }

    // 测试键是否存在 - Redis连接失败时
    @Test
    void testHasKeyWithRedisConnectionFailure() {
        String key = "testKey";

        when(redisTemplate.hasKey(key)).thenThrow(new RedisConnectionFailureException("Connection failed"));

        boolean actualExists = redisCacheManager.hasKey(key);

        assertFalse(actualExists);
        verify(redisTemplate).hasKey(key);
    }

    // 测试键是否存在 - 查询超时���
    @Test
    void testHasKeyWithQueryTimeout() {
        String key = "testKey";

        when(redisTemplate.hasKey(key)).thenThrow(new QueryTimeoutException("Query timeout"));

        boolean actualExists = redisCacheManager.hasKey(key);

        assertFalse(actualExists);
        verify(redisTemplate).hasKey(key);
    }
}