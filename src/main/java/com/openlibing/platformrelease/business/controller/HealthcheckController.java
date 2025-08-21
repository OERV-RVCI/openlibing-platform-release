package com.openlibing.platformrelease.business.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @since 2025/8/20
 */
@RestController
public class HealthcheckController {
    @GetMapping("/health-check")
    public String healthcheck() {
        return "ok";
    }
}

