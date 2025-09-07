package com.openlibing.platformrelease.common.config;

import com.netflix.appinfo.ApplicationInfoManager;
import com.netflix.appinfo.InstanceInfo;
import com.netflix.discovery.DiscoveryManager;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class EurekaGraceful {
    private static final Logger logger = LoggerFactory.getLogger(EurekaGraceful.class);

//    @PreDestroy
//    public void shutdown() {
//        DiscoveryManager.getInstance().shutdownComponent(); // 同步发送 DELETE
//        logger.info("Eureka instance unregistered immediately---------------------------");
//    }


    @PreDestroy
    public void shutdown() throws InterruptedException {
        // 设置为 DOWN 状态，让其他服务停止访问
        ApplicationInfoManager.getInstance().setInstanceStatus(InstanceInfo.InstanceStatus.DOWN);
        logger.info("Eureka instance unregistered immediately---------------------------");
        Thread.sleep(10000); // 等待请求处理完毕
    }
}