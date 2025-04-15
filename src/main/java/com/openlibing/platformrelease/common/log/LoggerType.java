/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2020-2020. All rights reserved.
 *
 */

package com.openlibing.platformrelease.common.log;

/**
 * LoggerType
 *
 * @since 2020-03-12
 */
public enum LoggerType {
    WEB_ACCESS("webAccess"),
    ERROR("error"),
    API("API"),
    REDIS("redis");

    private String name;

    LoggerType(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }
}
