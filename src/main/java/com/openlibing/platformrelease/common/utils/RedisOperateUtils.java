package com.openlibing.platformrelease.common.utils;

import lombok.SneakyThrows;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * redis操作工具类
 *
 * @author chentao
 * @since 2021-3-2
 */
@Component
public class RedisOperateUtils {
    private static final Logger LOGGER = LoggerFactory.getLogger(RedisOperateUtils.class);

    @Autowired
    private RedisTemplate redisTemplate;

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

    /**
     * 根据key获取value
     *
     * @param key 键
     * @return object 值
     */
    public Object get(Object key) {
        Object object = null;
        try {
            object = redisTemplate.opsForValue().get(key);
        } catch (RedisConnectionFailureException | QueryTimeoutException exception) {
            LOGGER.error(exception.getMessage(), exception);
        }
        return object;
    }

    /**
     * 保存数据
     *
     * @param key   键
     * @param value 值
     */
    @SneakyThrows
    public void set(String key, Object value) {
        redisTemplate.opsForValue().set(key, value.toString());
    }


    /**
     * 取出一个字符串
     *
     * @param key 关键词
     * @return getList
     */
    public String getList(String key) {
        String value = "";
        if (redisTemplate.opsForValue().get(key) instanceof String) {
            value = (String) redisTemplate.opsForValue().get(key);
        }
        return value;
    }

    /**
     * 存储一个字符串
     *
     * @param key   关键字
     * @param value 集合
     */
    @SneakyThrows
    public void setList(String key, String value) {
        redisTemplate.opsForValue().set(key, value);
    }

    /**
     * 保存数据一定的时间
     *
     * @param key      键
     * @param value    值
     * @param time     时间
     * @param timeUnit 时间单位
     */
    @SneakyThrows
    public void set(String key, Object value, long time, TimeUnit timeUnit) {
        redisTemplate.opsForValue().set(key, value, time, timeUnit);
    }

    /**
     * 删除指定的数据
     *
     * @param key 键
     */
    @SneakyThrows
    public void del(String key) {
        redisTemplate.delete(redisTemplate.keys(key));
    }

    /**
     * 模糊匹配查
     *
     * @param key 模糊的key值
     * @return
     */
    public Set<String> getAllKeys(String key) {
        return redisTemplate.keys(key + "*");
    }
}
