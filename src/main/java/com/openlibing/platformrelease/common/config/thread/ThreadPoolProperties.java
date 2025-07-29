package com.openlibing.platformrelease.common.config.thread;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Description: 线程池参数
 *
 * @author lzl
 * @since 2025-07-24 15:36
 */
@Component
@Data
@ConfigurationProperties(prefix = "thread.pool")
public class ThreadPoolProperties {
    // 核心线程数量
    private Integer corePoolSize;
    // 最大线程数量
    private Integer maxPoolSize;
    // 队列长度
    private Integer queueCapacity;
    // 存活时间
    private Integer keepAliveSeconds;
    // 线程名称前缀
    private String prefixName;
}
