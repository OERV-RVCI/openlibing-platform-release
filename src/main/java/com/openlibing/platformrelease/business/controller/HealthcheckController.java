package com.openlibing.platformrelease.business.controller;

import com.openlibing.platformrelease.business.service.impl.ObsInfoServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @since 2025/8/20
 */
@RestController
public class HealthcheckController {
    private static final Logger LOGGER = LoggerFactory.getLogger(HealthcheckController.class);
    @GetMapping("/health-check")
    public String healthcheck() {
        LOGGER.info("------------------health-check-----------------");
        return "ok";
    }
}

