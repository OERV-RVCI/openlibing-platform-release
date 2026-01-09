/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import com.openlibing.platformrelease.openeuler.entity.bo.AccountInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import lombok.SneakyThrows;

import java.lang.reflect.Field;

class OrganizationUtilTest {

    @BeforeEach
    void setUp() throws NoSuchFieldException, IllegalAccessException {
        // 在测试前重置静态变量，确保测试的独立性
        Field staticAccountInfo = OrganizationUtil.class.getDeclaredField("staticAccountInfo");
        staticAccountInfo.setAccessible(true);
        staticAccountInfo.set(null, null);
    }

    @Test
    void testGetAccountInfoWithValidJson() throws NoSuchFieldException, IllegalAccessException {
        // 设置有效的JSON字符串
        String validJson = "{\"gitee.access_token\":\"test_token\",\"gitee.owner\":\"test_owner\",\"gitee.password\":\"test_password\"}";
        Field staticAccountInfo = OrganizationUtil.class.getDeclaredField("staticAccountInfo");
        staticAccountInfo.setAccessible(true);
        staticAccountInfo.set(null, validJson);

        AccountInfo result = OrganizationUtil.getAccountInfo();

        assertNotNull(result);
        assertEquals("test_token", result.getGiteeAccesstToken());
        assertEquals("test_owner", result.getGiteeOwner());
        assertEquals("test_password", result.getGiteePassword());
    }

    @Test
    void testGetAccountInfoWithEmptyJson() throws NoSuchFieldException, IllegalAccessException {
        // 设置空的JSON字符串
        String emptyJson = "{}";
        Field staticAccountInfo = OrganizationUtil.class.getDeclaredField("staticAccountInfo");
        staticAccountInfo.setAccessible(true);
        staticAccountInfo.set(null, emptyJson);

        AccountInfo result = OrganizationUtil.getAccountInfo();

        assertNotNull(result);
        assertNull(result.getGiteeAccesstToken());
        assertNull(result.getGiteeOwner());
        assertNull(result.getGiteePassword());
    }

    @SneakyThrows
    @Test
    void testGetAccountInfoWithNullJson() throws NoSuchFieldException {
        // 设置null的JSON字符串
        Field staticAccountInfo = OrganizationUtil.class.getDeclaredField("staticAccountInfo");
        staticAccountInfo.setAccessible(true);
        staticAccountInfo.set(null, null);
        AccountInfo accountInfo = OrganizationUtil.getAccountInfo();
        assertNull(accountInfo.getGiteeAccesstToken());
        assertNull(accountInfo.getGiteeOwner());
        assertNull(accountInfo.getGiteePassword());
    }

    @Test
    void testGetAccountInfoWithPartialJson() throws NoSuchFieldException, IllegalAccessException {
        // 设置部分字段的JSON字符串
        String partialJson = "{\"gitee.access_token\":\"test_token\",\"gitee.owner\":\"test_owner\"}";
        Field staticAccountInfo = OrganizationUtil.class.getDeclaredField("staticAccountInfo");
        staticAccountInfo.setAccessible(true);
        staticAccountInfo.set(null, partialJson);

        AccountInfo result = OrganizationUtil.getAccountInfo();

        assertNotNull(result);
        assertEquals("test_token", result.getGiteeAccesstToken());
        assertEquals("test_owner", result.getGiteeOwner());
        assertNull(result.getGiteePassword());
    }

    @Test
    void testGetAccountInfoWithInvalidJson() throws NoSuchFieldException, IllegalAccessException {
        // 设置无效的JSON字符串
        String invalidJson = "invalid_json_format";
        Field staticAccountInfo = OrganizationUtil.class.getDeclaredField("staticAccountInfo");
        staticAccountInfo.setAccessible(true);
        staticAccountInfo.set(null, invalidJson);

        assertThrows(Exception.class, () -> {
            OrganizationUtil.getAccountInfo();
        });
    }

    @Test
    void testGetAccountInfoWithMissingFields() throws NoSuchFieldException, IllegalAccessException {
        // 设置缺少所有必要字段的JSON字符串
        String missingFieldsJson = "{\"other_field\":\"value\"}";
        Field staticAccountInfo = OrganizationUtil.class.getDeclaredField("staticAccountInfo");
        staticAccountInfo.setAccessible(true);
        staticAccountInfo.set(null, missingFieldsJson);

        AccountInfo result = OrganizationUtil.getAccountInfo();

        assertNotNull(result);
        assertNull(result.getGiteeAccesstToken());
        assertNull(result.getGiteeOwner());
        assertNull(result.getGiteePassword());
    }
}
