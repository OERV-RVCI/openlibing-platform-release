/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2020-2020. All rights reserved.
 */

package com.openlibing.platformrelease.business.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * The HealthCheckController
 *
 * @version [ITALM V100R001C00, 2020-03-26]
 * @since 2020-03-26
 */
@RestController
public class HealthCheckController {
    /**
     * healthCheck
     *
     * @return String
     */
    @GetMapping(value = "/health-check")
    public String healthCheck() {
        return "Spring-boot started.";
    }
}
