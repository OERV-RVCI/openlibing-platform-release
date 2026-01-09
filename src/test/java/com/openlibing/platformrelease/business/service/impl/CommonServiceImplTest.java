/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.business.service.impl;

import com.openlibing.platformrelease.common.utils.SecurityManagerUtil;
import com.openlibing.platformrelease.openeuler.entity.bo.EmailBO;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.lang.reflect.Field;

class CommonServiceImplTest {

    @Test
    void testGetEmailAccount() {
        try (MockedStatic<SecurityManagerUtil> mockedSecurityManagerUtil = Mockito.mockStatic(SecurityManagerUtil.class)) {
            CommonServiceImpl commonService = new CommonServiceImpl();
            setPrivateField(commonService, "host", "smtp.example.com");
            setPrivateField(commonService, "senderAddress", "sender@example.com");
            setPrivateField(commonService, "senderAccount", "sender");
            setPrivateField(commonService, "senderPassword", "encryptedPassword");
            
            String decryptedPassword = "decryptedPassword";
            mockedSecurityManagerUtil.when(() -> SecurityManagerUtil.decrypt("encryptedPassword")).thenReturn(decryptedPassword);
            
            EmailBO result = commonService.getEmailAccount();
            
            assertNotNull(result);
            assertEquals("smtp.example.com", result.getHost());
            assertEquals("sender@example.com", result.getSenderAddress());
            assertEquals("sender", result.getSenderAccount());
            assertEquals(decryptedPassword, result.getSenderPassword());
        }
    }

    // 工具方法：使用反射设置私有变量
    private void setPrivateField(Object obj, String fieldName, Object value) {
        Field field = null;
        try {
            field = obj.getClass().getDeclaredField(fieldName);
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e);
        }
        field.setAccessible(true);
        try {
            field.set(obj, value);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

}