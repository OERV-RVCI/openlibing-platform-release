package com.openlibing.platformrelease.common.aop.ratelimiter;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

/**
 * @author lzl
 * @version 1.0.0
 * @ClassName RequestLimiterAspect.java
 */
@Aspect
@Component
public class RequestLimiterAspect {

    private static final String PREFIX_REQUEST_COUNTS = "request_counts:";
    private static final MultiResponse TOO_MANY_REQUESTS_RESPONSE = new MultiResponse()
            .code(400)
            .message("请求次数过于频繁，请稍后再试");

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Value("${platform.release.email.count}")
    private String releaseEmailCount;

    @Pointcut("@annotation(com.openlibing.platformrelease.common.aop.ratelimiter.RequestLimiter)")
    public void requestLimit() {
    }

    @Around("requestLimit()")
    public Object limitRequests(ProceedingJoinPoint point) throws Throwable {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        RequestLimiter rateLimiter = AnnotationUtils.findAnnotation(method, RequestLimiter.class);

        if (rateLimiter == null || rateLimiter.limit() <= 0) {
            return point.proceed();
        }

        String methodName = method.getName();
        String cacheKey = PREFIX_REQUEST_COUNTS + "_" + methodName;

        int[] limits = getRateLimit(rateLimiter);
        int timeRange = limits[0];
        int limit = limits[1];

        // 使用 Redis 原子自增，来代替锁
        Long currentCount = stringRedisTemplate.opsForValue().increment(cacheKey);

        if (currentCount == null) {
            // 如果 Redis 中还没有该 key，初始化为 1，并设置过期时间
            currentCount = 1L;
            stringRedisTemplate.opsForValue().set(cacheKey, currentCount.toString());
            stringRedisTemplate.expire(cacheKey, timeRange, TimeUnit.MINUTES);
        }

        if (currentCount > limit) {
            // 超过限流限制，返回限流响应
            return TOO_MANY_REQUESTS_RESPONSE;
        }

        return point.proceed();
    }

    private int[] getRateLimit(RequestLimiter rateLimiter) {
        // 默认使用注解的值作为限流阈值
        int timeRange = rateLimiter.timeRange();
        int limit = rateLimiter.limit();

        // 如果配置了配置项，则使用配置项的值作为限流阈值
        String timeRangeKey = rateLimiter.timeRangeKey();
        String limitKey = rateLimiter.limitKey();

        if (StringUtils.isNotBlank(timeRangeKey) && StringUtils.isNotBlank(limitKey)) {
            JSONObject jsonObject = JSON.parseObject(releaseEmailCount);

            String timeRangeString = jsonObject.getString(timeRangeKey);
            if (StringUtils.isNotBlank(timeRangeString)) {
                timeRange = Integer.parseInt(timeRangeString);
            }

            String limitString = jsonObject.getString(limitKey);
            if (StringUtils.isNotBlank(limitString)) {
                limit = Integer.parseInt(limitString);
            }
        }
        return new int[]{timeRange, limit};
    }
}