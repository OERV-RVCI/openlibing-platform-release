/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CSVInjectionTest {

    // 测试正常数据 - 不包含特殊开头字符
    @Test
    void testTransDataNormal() {
        String data = "normal data";
        String result = CSVInjection.transData(data);
        assertEquals(data, result);
    }

    // 测试特殊开头字符 - 单个等号开头
    @Test
    void testTransDataWithEqualsPrefix() {
        String data = "=injection";
        String result = CSVInjection.transData(data);
        assertEquals("injection", result);
    }

    // 测试特殊开头字符 - 单个加号开头
    @Test
    void testTransDataWithPlusPrefix() {
        String data = "+injection";
        String result = CSVInjection.transData(data);
        assertEquals("injection", result);
    }

    // 测试特殊开头字符 - 单个减号开头
    @Test
    void testTransDataWithMinusPrefix() {
        String data = "-injection";
        String result = CSVInjection.transData(data);
        assertEquals("injection", result);
    }

    // 测试特殊开头字符 - 单个&符号开头
    @Test
    void testTransDataWithAmpersandPrefix() {
        String data = "&injection";
        String result = CSVInjection.transData(data);
        assertEquals("injection", result);
    }

    // 测试特殊开头字符 - 单个反斜杠开头
    @Test
    void testTransDataWithBackslashPrefix() {
        String data = "\\injection";
        String result = CSVInjection.transData(data);
        assertEquals("injection", result);
    }

    // 测试特殊开头字符 - 单个@符号开头
    @Test
    void testTransDataWithAtPrefix() {
        String data = "@injection";
        String result = CSVInjection.transData(data);
        assertEquals("injection", result);
    }

    // 测试特殊开头字符 - 单个双引号开头
    @Test
    void testTransDataWithQuotePrefix() {
        String data = "\"injection";
        String result = CSVInjection.transData(data);
        assertEquals("injection", result);
    }

    // 测试特殊开头字符 - 多个特殊字符开头
    @Test
    void testTransDataWithMultipleSpecialPrefixes() {
        String data = "==+\\-@\"injection";
        String result = CSVInjection.transData(data);
        assertEquals("injection", result);
    }

    // 测试空输入 - null数据
    @Test
    void testTransDataNull() {
        String result = CSVInjection.transData(null);
        assertNull(result);
    }

    // 测试空字符串输入
    @Test
    void testTransDataEmpty() {
        String data = "";
        String result = CSVInjection.transData(data);
        assertEquals(data, result);
    }

    // 测试只有特殊字符的输入
    @Test
    void testTransDataOnlySpecialChars() {
        String data = "======";
        String result = CSVInjection.transData(data);
        assertEquals("", result);
    }
}