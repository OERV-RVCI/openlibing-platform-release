/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import com.openlibing.common.security.security.SecurityUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;

class SecurityManagerUtilTest {

    @BeforeEach
    void setUp() throws IllegalAccessException, NoSuchFieldException {
        // 设置静态字段staticPart1以便测试
        Field staticPart1 = SecurityManagerUtil.class.getDeclaredField("staticPart1");
        staticPart1.setAccessible(true);
        staticPart1.set(null, "test-key");
    }

    @Test
    void testEncryptWithNullInput() {
        String result = SecurityManagerUtil.encrypt(null);
        assertNull(result);
    }

    @Test
    void testEncryptWithValidInput() {
        try (MockedStatic<SecurityUtil> mockedSecurityUtil = Mockito.mockStatic(SecurityUtil.class)) {
            // 模拟SecurityUtil.encrypt方法
            String input = "test-data";
            String expected = "encrypted-data";
            mockedSecurityUtil.when(() -> SecurityUtil.encrypt(input, "test-key")).thenReturn(expected);

            String result = SecurityManagerUtil.encrypt(input);
            assertEquals(expected, result);
            mockedSecurityUtil.verify(() -> SecurityUtil.encrypt(input, "test-key"));
        }
    }

    @Test
    void testEncryptWithException() {
        try (MockedStatic<SecurityUtil> mockedSecurityUtil = Mockito.mockStatic(SecurityUtil.class)) {
            // 模拟SecurityUtil.encrypt方法抛出异常
            String input = "test-data";
            mockedSecurityUtil.when(() -> SecurityUtil.encrypt(input, "test-key")).thenThrow(new RuntimeException("Encryption error"));

            String result = SecurityManagerUtil.encrypt(input);
            assertNull(result);
        }
    }

    @Test
    void testDecryptWithNullInput() {
        String result = SecurityManagerUtil.decrypt(null);
        assertNull(result);
    }

    @Test
    void testDecryptWithValidInput() {
        try (MockedStatic<SecurityUtil> mockedSecurityUtil = Mockito.mockStatic(SecurityUtil.class)) {
            // 模拟SecurityUtil.decrypt方法
            String input = "encrypted-data";
            String expected = "test-data";
            mockedSecurityUtil.when(() -> SecurityUtil.decrypt(input, "test-key")).thenReturn(expected);

            String result = SecurityManagerUtil.decrypt(input);
            assertEquals(expected, result);
            mockedSecurityUtil.verify(() -> SecurityUtil.decrypt(input, "test-key"));
        }
    }

    @Test
    void testDecryptWithException() {
        try (MockedStatic<SecurityUtil> mockedSecurityUtil = Mockito.mockStatic(SecurityUtil.class)) {
            // 模拟SecurityUtil.decrypt方法抛出异常
            String input = "encrypted-data";
            mockedSecurityUtil.when(() -> SecurityUtil.decrypt(input, "test-key")).thenThrow(new RuntimeException("Decryption error"));

            String result = SecurityManagerUtil.decrypt(input);
            assertNull(result);
        }
    }
}