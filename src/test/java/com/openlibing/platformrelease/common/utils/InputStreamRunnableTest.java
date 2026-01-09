/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

class InputStreamRunnableTest {

    // 测试正常情况下的构造函数和run方法
    @Test
    void testRunWithValidInputStream() {
        // 准备测试数据
        String testData = "Line 1\nLine 2\nLine 3";
        InputStream inputStream = new ByteArrayInputStream(testData.getBytes());

        // 创建InputStreamRunnable实例
        InputStreamRunnable runnable = new InputStreamRunnable(inputStream, "test");

        // 执行run方法
        runnable.run();

        // 测试通过，没有抛出异常
    }

    // 测试空输入流的情况
    @Test
    void testRunWithEmptyInputStream() {
        // 准备空输入流
        InputStream inputStream = new ByteArrayInputStream(new byte[0]);

        // 创建InputStreamRunnable实例
        InputStreamRunnable runnable = new InputStreamRunnable(inputStream, "test");

        // 执行run方法
        runnable.run();

        // 测试通过，没有抛出异常
    }
}