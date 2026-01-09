/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RegexUtilsTest {

    @Test
    void testEscapeRegExpWithNullInput() {
        // 测试null输入
        String result = RegexUtils.escapeRegExp(null);
        assertEquals("", result);
    }

    @Test
    void testEscapeRegExpWithEmptyString() {
        // 测试空字符串
        String result = RegexUtils.escapeRegExp("");
        assertEquals("", result);
    }

    @Test
    void testEscapeRegExpWithNormalString() {
        // 测试不包含正则表达式特殊字符的普通字符串
        String input = "hello world";
        String result = RegexUtils.escapeRegExp(input);
        assertEquals(input, result);
    }

    @Test
    void testEscapeRegExpWithSingleSpecialChar() {
        // 测试包含单个正则表达式特殊字符的字符串
        String input = "a.b";
        String result = RegexUtils.escapeRegExp(input);
        assertEquals("a\\.b", result);
    }

    @Test
    void testEscapeRegExpWithMultipleSpecialChars() {
        // 测试包含多个不同正则表达式特殊字符的字符串
        String input = "a.b+c*";
        String result = RegexUtils.escapeRegExp(input);
        assertEquals("a\\.b\\+c\\*", result);
    }

    @Test
    void testEscapeRegExpWithAllSpecialChars() {
        // 测试包含所有正则表达式特殊字符的字符串
        String input = ".*+?^${}()|[]\\";
        String result = RegexUtils.escapeRegExp(input);
        assertEquals("\\.\\*\\+\\?\\^\\$\\{\\}\\(\\)\\|\\[\\]\\\\", result);
    }

    @Test
    void testEscapeRegExpWithComplexString() {
        // 测试包含正则表达式特殊字符和普通字符的复杂字符串
        String input = "Hello .*+?^${}()|[]\\ world";
        String result = RegexUtils.escapeRegExp(input);
        assertEquals("Hello \\.\\*\\+\\?\\^\\$\\{\\}\\(\\)\\|\\[\\]\\\\ world", result);
    }
}
