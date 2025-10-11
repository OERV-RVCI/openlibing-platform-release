package com.openlibing.platformrelease.common.job;

import com.openlibing.platformrelease.openeuler.impl.LtsconfigDelegateImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.concurrent.TimeUnit;

/**
 * 定时任务同步issue责任人列表
 */
@Configuration
@EnableScheduling
@Slf4j
public class SyncIssueOwnerJobs {

    @Autowired
    private LtsconfigDelegateImpl ltsconfigDelegateImpl;

    @Autowired
    private StringRedisTemplate redisTemplate;

    private static final String LOCK_KEY = "sync_issue_owner_list_lock";
    private static final String LOCK_VALUE = "sync_issue_owner_list_lock_value";
    private static final long LOCK_TIMEOUT = 3600L; // 锁的超时时间（单位：秒）

    @Scheduled(cron = "0 0 3 * * ?")
    public void scheduledSyncIssueOwnerList() {
        // 尝试获取锁并执行任务，成功获取锁后执行任务
        Boolean success = redisTemplate.opsForValue().setIfAbsent(LOCK_KEY, LOCK_VALUE, LOCK_TIMEOUT, TimeUnit.SECONDS);
        if (success != null && success) {
            try {
                // 执行任务
                ltsconfigDelegateImpl.bothScheduledSyncIssueOwnerList();
            } catch (Exception e) {
                log.error("Error occurred during syncIssueOwnerList task", e);
            } finally {
                // 确保只有锁值一致时才删除锁
                if (LOCK_VALUE.equals(redisTemplate.opsForValue().get(LOCK_KEY))) {
                    redisTemplate.delete(LOCK_KEY);
                }
            }
        }
    }

}
