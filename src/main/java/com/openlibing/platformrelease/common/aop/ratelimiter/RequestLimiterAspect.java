package com.openlibing.platformrelease.common.aop.ratelimiter;

import com.openlibing.platformrelease.common.utils.RedisOperateUtils;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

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

    private static final Object LOCK_OBJECT = new Object();

    @Autowired
    private RedisOperateUtils redisOperateUtils;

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

        synchronized (LOCK_OBJECT) {
            String currentCountStr = (String) redisOperateUtils.get(cacheKey);
            int currentCount = StringUtils.hasText(currentCountStr) ? Integer.parseInt(currentCountStr) + 1 : 1;
            if (currentCount <= rateLimiter.limit()) {
                redisOperateUtils.set(cacheKey, String.valueOf(currentCount), rateLimiter.timeRange(), TimeUnit.MINUTES);
                return point.proceed();
            } else {
                return TOO_MANY_REQUESTS_RESPONSE;
            }
        }
    }
}
