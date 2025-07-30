package com.openlibing.platformrelease.common.config.thread;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * Description: 可视化线程池配置，提供执行信息日志记录功能
 *
 * @author lzl
 * @since 2025-07-24 15:36
 */
@Slf4j
public class VisibleThreadPoolTaskExecutor extends ThreadPoolTaskExecutor {

    /**
     * 记录线程池状态信息
     * @param method 调用的方法名
     */
    private void logThreadPoolStatus(String method) {
        ThreadPoolExecutor threadPoolExecutor = getThreadPoolExecutor();

        if (threadPoolExecutor == null) {
            return;
        }

        log.info("Thread Pool: {}, Execution Method: {}, Task Count [{}], Completed Tasks [{}], Active Threads [{}], Queue Size [{}]",
                this.getThreadNamePrefix(),
                method,
                threadPoolExecutor.getTaskCount(),
                threadPoolExecutor.getCompletedTaskCount(),
                threadPoolExecutor.getActiveCount(),
                threadPoolExecutor.getQueue().size());
    }

    @Override
    public void execute(Runnable task) {
        logThreadPoolStatus("execute");
        super.execute(task);
    }

    @Override
    public void execute(Runnable task, long startTimeout) {
        logThreadPoolStatus("execute");
        super.execute(task, startTimeout);
    }

    @Override
    public Future<?> submit(Runnable task) {
        logThreadPoolStatus("submit");
        return super.submit(task);
    }

    @Override
    public <T> Future<T> submit(Callable<T> task) {
        logThreadPoolStatus("submit");
        return super.submit(task);
    }
}