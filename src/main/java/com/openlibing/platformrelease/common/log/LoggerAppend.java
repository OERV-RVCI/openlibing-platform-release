/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2020-2020. All rights reserved.
 *
 */

package com.openlibing.platformrelease.common.log;

import com.openlibing.platformrelease.common.constants.GlobalConstant;
import org.apache.commons.lang3.ArrayUtils;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Map;

/**
 * LoggerAppend
 *
 * @since 2020-03-12
 */
public class LoggerAppend {
    private StringBuilder builder = new StringBuilder(512);

    /**
     * create
     *
     * @param request request
     * @param type type
     * @return LoggerAppend
     */
    public static LoggerAppend create(HttpServletRequest request, LoggerType type) {
        LoggerAppend append = LoggerAppend.create().append(GlobalConstant.PREFIX, type.getName());
        append.append(GlobalConstant.requestURI, request.getRequestURI());
        Map<String, String[]> params = request.getParameterMap();
        for (Map.Entry<String, String[]> entry : params.entrySet()) {
            String[] values = entry.getValue();
            if (ArrayUtils.isEmpty(values)) {
                append.append(entry.getKey(), null);
            } else if (values.length == 1) {
                append.append(entry.getKey(), values[0]);
            } else {
                append.append(entry.getKey(), Arrays.toString(values));
            }
        }
        return append;
    }

    /**
     * create
     *
     * @return LoggerAppend
     */
    public static LoggerAppend create() {
        return new LoggerAppend();
    }

    /**
     * append
     *
     * @param key key
     * @param value value
     * @return LoggerAppend
     */
    public LoggerAppend append(String key, long value) {
        return this.append(key, String.valueOf(value));
    }

    /**
     * append
     *
     * @param key key
     * @param value value
     * @return LoggerAppend
     */
    public LoggerAppend append(String key, String value) {
        builder.append(key).append(GlobalConstant.SPLIT).append(value);
        builder.append(GlobalConstant.SEPARATOR);
        return this;
    }

    @Override
    public String toString() {
        return builder.toString();
    }
}
