/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LogInjectionTest {

    // 测试正常字符串 - 应该保持不变
    @Test
    void testCommonEncodeForLogNormalString() {
        String logString = "Normal log message";
        String result = LogInjection.commonEncodeForLog(logString);
        assertEquals(logString, result);
    }

    // 测试包含换行符(\n)的字符串 - 应该被转义为\\n
    @Test
    void testCommonEncodeForLogWithNewline() {
        String logString = "Line 1\nLine 2";
        String expected = "Line 1\\nLine 2";
        String result = LogInjection.commonEncodeForLog(logString);
        assertEquals(expected, result);
    }

    // 测试包含回车符(\r)的字符串 - 应该被转义为\\r
    @Test
    void testCommonEncodeForLogWithCarriageReturn() {
        String logString = "Line 1\rLine 2";
        String expected = "Line 1\\rLine 2";
        String result = LogInjection.commonEncodeForLog(logString);
        assertEquals(expected, result);
    }

    // 测试包含换页符(\f)的字符串 - 应该被转义为\\f
    @Test
    void testCommonEncodeForLogWithFormFeed() {
        String logString = "Line 1\fLine 2";
        String expected = "Line 1\\fLine 2";
        String result = LogInjection.commonEncodeForLog(logString);
        assertEquals(expected, result);
    }

    // 测试包含退格符(\b)的字符串 - 应该被转义为\\b
    @Test
    void testCommonEncodeForLogWithBackspace() {
        String logString = "Line 1\bLine 2";
        String expected = "Line 1\\bLine 2";
        String result = LogInjection.commonEncodeForLog(logString);
        assertEquals(expected, result);
    }

    // 测试包含多种特殊字符的字符串 - 所有特殊字符都应该被转义
    @Test
    void testCommonEncodeForLogWithMultipleSpecialChars() {
        String logString = "Line 1\nLine 2\rLine 3\fLine 4\bLine 5";
        String expected = "Line 1\\nLine 2\\rLine 3\\fLine 4\\bLine 5";
        String result = LogInjection.commonEncodeForLog(logString);
        assertEquals(expected, result);
    }

    // 测试null输入 - 应该返回null
    @Test
    void testCommonEncodeForLogNull() {
        String result = LogInjection.commonEncodeForLog(null);
        assertNull(result);
    }

    // 测试空字符串输入 - 应该返回空字符串
    @Test
    void testCommonEncodeForLogEmpty() {
        String logString = "";
        String result = LogInjection.commonEncodeForLog(logString);
        assertEquals(logString, result);
    }
}