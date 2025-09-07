package com.openlibing.platformrelease.common.config;

import com.netflix.discovery.DiscoveryManager;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class EurekaGraceful {
    private static final Logger logger = LoggerFactory.getLogger(EurekaGraceful.class);

    @PreDestroy
    public void shutdown() {
        DiscoveryManager.getInstance().shutdownComponent(); // 同步发送 DELETE
        logger.info("Eureka instance unregistered immediately---------------------------");
    }
}
