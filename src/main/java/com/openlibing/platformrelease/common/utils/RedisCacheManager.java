/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2020-2020. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.BoundHashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * The RedisCacheManager
 *
 * @version [ITALM V100R001C00, 2020-01-09]
 * @since 2020-01-09
 */
@Component
public class RedisCacheManager {
    private static final Logger LOGGER = LoggerFactory.getLogger(RedisCacheManager.class);

    private static final int FIVE = 5;

    /**
     * 带泛型装配时不能使用@Autowired，否则会报错误
     */
    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 保存对象至缓存中
     *
     * @param key   缓存关键字
     * @param value 对象
     */
    public void saveObject(String key, Object value) {
        redisTemplate.opsForValue().set(key, value, 1, TimeUnit.HOURS);
    }

    /**
     * 保存对象至缓存中(自定义过期时间)
     *
     * @param key   缓存关键字
     * @param value 对象
     */
    public void saveObject(String key, Object value,Integer duration,TimeUnit unit) {
        redisTemplate.opsForValue().set(key, value, duration, unit);
    }

    /**
     * 设置令牌的过期时间
     *
     * @param key key 键
     */
    public void setTokenBucketExpirationTime(String key) {
        redisTemplate.opsForZSet().getOperations().expire(key, 10, TimeUnit.SECONDS);
    }
    /**
     * 存入令牌桶
     *
     * @param key key 键
     */
    public void saveTokenBucket(String key, long time) {
        redisTemplate.opsForZSet().add(key, "tokenBucket" + time, time);
    }
    /**
     * 删除无效令牌
     *
     * @param key key 键
     * @param time 时间
     */
    public void deleteTokenBucket(String key, long time) {
        redisTemplate.opsForZSet().removeRangeByScore(key, 0, time);
    }

    /**
     * 计算令牌桶数量
     *
     * @param key key 键
     */
    public long rangeTokenBucket(String key) {
        return redisTemplate.opsForZSet().zCard(key);
    }

    /**
     * 获取保存在缓存中的对象
     *
     * @param key 缓存关键字
     * @return 缓存的对象
     */
    public Object getObject(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    /**
     * 删除缓存的值
     *
     * @param key 缓存关键字
     */
    public void delete(String key) {
        redisTemplate.delete(key);
    }

    /**
     * 保存List至缓存中
     *
     * @param key    缓存关键字
     * @param values 缓存list
     */
    public void saveList(String key, List<?> values) {
        redisTemplate.opsForList().leftPushAll(key, values);
    }

    /**
     * 获取保存在缓存中的List
     *
     * @param key 缓存关键字
     * @return 缓存的List
     */
    public List<?> getList(String key) {
        Object obj = redisTemplate.opsForList().leftPop(key);
        if ((obj instanceof List)) {
            return (List<?>) obj;
        }
        return new ArrayList<>(0);
    }

    /**
     * 保存Map至缓存中
     *
     * @param key    缓存关键字
     * @param values 缓存list
     */
    public void saveMap(String key, Map<?, ?> values) {

        redisTemplate.opsForHash().putAll(key, values);
    }

    /**
     * 获取保存在缓存中的Map
     *
     * @param key 缓存关键字
     * @return 缓存的Map
     */
    public Map<?, ?> getMap(String key) {
        return redisTemplate.opsForHash().entries(key);
    }

    /**
     * 获取保存在缓存中的值
     *
     * @param key     缓存关键字
     * @param hashKey 对应的Map关键字
     * @return 值对象
     */
    public Object getMapValue(String key, String hashKey) {
        return redisTemplate.opsForHash().get(key, hashKey);
    }

    /**
     * 删除保存在缓存中的值
     *
     * @param key      缓存关键字
     * @param hashKeys 对应的Map关键字
     * @return 值对象
     */
    public Object deleteMapValue(String key, Object... hashKeys) {
        return redisTemplate.opsForHash().delete(key, hashKeys);
    }

    /**
     * 保存值
     *
     * @param key     缓存关键字
     * @param hashKey 对应的Map关键字
     * @param value   value
     */
    public void saveMapValue(String key, Object hashKey, Object value) {
        redisTemplate.opsForHash().put(key, hashKey, value);
    }

    /**
     * 保存Map，具有超时时间
     *
     * @param key     缓存关键字
     * @param values  缓存的值
     * @param timeout 超时时间
     * @param unit    间时间单位
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void saveMapWithTimeout(String key, Map<?, ?> values, long timeout, TimeUnit unit) {
        BoundHashOperations operation = redisTemplate.boundHashOps(key);
        operation.putAll(values);
        /*
         * 设置超时时间必须放在放置值之后
         */
        operation.expire(timeout, unit);
    }

    /**
     * 获取保存在缓存中的设置有超时时间的值
     *
     * @param key     缓存关键字
     * @param hashKey 对应的Map关键字
     * @return 值对象
     */
    public Object getBoundMapValue(String key, String hashKey) {
        return redisTemplate.boundHashOps(key).get(hashKey);
    }

    /**
     * 保存对象至缓存中带过期时间
     *
     * @param key     缓存关键字
     * @param value   对象
     * @param timeout time out
     * @param unit    unit
     */
    public void saveObjectWithTimeout(String key, Object value, long timeout, TimeUnit unit) {
        redisTemplate.opsForValue().set(key, value, timeout, unit);
    }

    /**
     * 判断key是否存在缓存
     *
     * @param key 缓存关键字
     * @return boolean
     */
    public boolean exists(String key) {
        return redisTemplate.hasKey(key);
    }

    /**
     * 保存对象至缓存中带过期时间
     *
     * @param key   缓存关键字
     * @param value 对象
     */
    public void saveObjectWithDefaultTimeout(String key, Object value) {
        redisTemplate.opsForValue().set(key, value, FIVE, TimeUnit.MINUTES);
    }

    /**
     * deleteByPrex
     *
     * @param pattern pattern
     */
    public void deleteByPrex(String pattern) {
        Set<String> keys = redisTemplate.keys(pattern);
        if ((keys != null) && (keys.size() > 0)) {
            for (String key : keys) {
                redisTemplate.delete(key);
            }
        }
    }

    /**
     * updateExpireTime
     *
     * @param key  key
     * @param time time
     */
    public void updateExpireTime(String key, int time) {
        redisTemplate.expire(key, time, TimeUnit.SECONDS);
    }

    /**
     * getExpireTime
     *
     * @param key key
     * @return long key有效时间，单位:秒
     */
    public long getExpireTime(String key) {
        return redisTemplate.getExpire(key, TimeUnit.SECONDS);
    }

    /**
     * saveObjectIfAbsent
     *
     * @param key     key
     * @param value   value
     * @param timeout timeout
     * @param unit    unit
     * @return isAbsent
     */
    public boolean saveObjectIfAbsent(String key, String value, int timeout, TimeUnit unit) {
        return redisTemplate.opsForValue().setIfAbsent(key, value, timeout, unit);
    }
    /**
     * 判断key是否存在redis中
     *
     * @param key 键
     * @return boolean 是否存在
     */
    public boolean hasKey(String key) {
        boolean isResult = false;
        try {
            isResult = redisTemplate.hasKey(key);
        } catch (RedisConnectionFailureException | QueryTimeoutException exception) {
            LOGGER.error(exception.getMessage(), exception);
        }
        return isResult;
    }
}
