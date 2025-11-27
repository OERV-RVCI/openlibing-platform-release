package com.openlibing.platformrelease.common.job;

import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.platformrelease.business.service.ObsInfoService;
import jakarta.annotation.Resource;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.concurrent.TimeUnit;

/**
 * 定时任务
 *
 * @since: 2024/12/27 10:29
 */
@Configuration
@EnableScheduling
public class PlatformWorkJobs {
    private static final Logger LOGGER = LoggerFactory.getLogger(PlatformWorkJobs.class);

    @Autowired
    RedissonClient redissonClient;

    @Resource
    ObsInfoService obsInfoService;

    /**
     * 定时任务执行：同步ubmc成员(每天凌晨两点执行)
     *
     * @return DataResult
     */
    @Scheduled(cron = "0 */10 * * * ?")
// 每天1:00:00执行:ml-citation{ref="3,8" data="citationList"}
    public DataResult<Void> syncProjectOBSBukets() {
        LOGGER.info("--- sync projectOBSBukets info ---");
        // 获取分布式锁
        RLock lock = redissonClient.getLock("SYNC_PROJECT_OBS_BUKET");
        try {
            // 尝试加锁,如果 1 秒钟内没有成功获取锁，方法会返回 false，表示获取锁失败.
            // 当前线程在成功获取到锁后，锁会在 120 秒后自动释放。如果没有显式释放锁，Redisson 会在 120 秒后强制释放锁
            // 返回值表示是否加锁成功
            boolean isLocked = lock.tryLock(1, 120, TimeUnit.SECONDS);
            if (isLocked) {
                try {
                    LOGGER.info("--- sync projectOBSBukets info ---");
                    // 临界区代码，只有获得锁的线程才能执行这里的代码
                    obsInfoService.syncProjectOBSBukets();
                    //业务代码耗时为毫秒级，线程休眠三秒，防止另一进程也同时执行
                    Thread.sleep(3000);
                } finally {
                    // 释放锁（无论是否发生异常，都要确保锁被释放）
                    lock.unlock();
                    LOGGER.info("--- sync projectOBSBukets Lock released ---");
                }
            } else {
                // 处理锁获取失败的情况
                LOGGER.info("Unable to acquire projectOBSBukets user lock, another instance is holding it.");
            }
        } catch (InterruptedException e) {
            LOGGER.info("Lock acquisition interrupted:{} ", e.getMessage());
        }
        return DataResult.success();
    }
}
