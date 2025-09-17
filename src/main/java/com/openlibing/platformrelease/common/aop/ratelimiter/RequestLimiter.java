package com.openlibing.platformrelease.common.aop.ratelimiter;

import java.lang.annotation.*;

/**
 * @author lzl
 * @version 1.0.0
 * @ClassName RateLimiter.java
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequestLimiter {

    // 时间范围（分钟）
    int timeRange() default 1;

    // 限制次数
    int limit() default 3;

    // 配置项时间范围（分钟）
    String timeRangeKey() default "";

    // 配置项限制次数
    String limitKey() default "";

}
