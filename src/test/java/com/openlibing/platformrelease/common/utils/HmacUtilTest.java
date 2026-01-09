/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import com.openlibing.platformrelease.common.exception.CryptoException;
import org.junit.jupiter.api.Test;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class HmacUtilTest {

    @Test
    void testGetBytesHmacSHA256WithValidInputs() throws Exception {
        // 测试数据
        String key = "testKey123";
        String message = "testMessage123";
        
        // 手动计算期望结果以便验证
        Mac hmac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        hmac.init(secretKey);
        byte[] expectedHash = hmac.doFinal(message.getBytes(StandardCharsets.UTF_8));
        
        // 执行测试
        byte[] result = HmacUtil.getBytesHmacSHA256(key, message);
        
        // 验证结果
        assertNotNull(result);
        assertArrayEquals(expectedHash, result);
    }

    @Test
    void testGetBase64HmacSHA256WithValidInputs() throws Exception {
        // 测试数据
        String key = "testKey123";
        String message = "testMessage123";
        
        // 手动计算期望结果以便验证
        Mac hmac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        hmac.init(secretKey);
        byte[] hashBytes = hmac.doFinal(message.getBytes(StandardCharsets.UTF_8));
        String expectedBase64 = Base64.getEncoder().encodeToString(hashBytes);
        
        // 执行测试
        String result = HmacUtil.getBase64HmacSHA256(key, message);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(expectedBase64, result);
    }

    @Test
    void testGetBytesHmacSHA256WithNullKey() {
        // 测试数据
        String key = null;
        String message = "testMessage123";
        
        // 执行测试并验证异常
        CryptoException exception = assertThrows(CryptoException.class, () -> {
            HmacUtil.getBytesHmacSHA256(key, message);
        });
        
        // 验证异常消息
        assertEquals("key or message is null when using HmacSHA256 algorithm", exception.getMessage());
    }

    @Test
    void testGetBytesHmacSHA256WithNullMessage() {
        // 测试数据
        String key = "testKey123";
        String message = null;
        
        // 执行测试并验证异常
        CryptoException exception = assertThrows(CryptoException.class, () -> {
            HmacUtil.getBytesHmacSHA256(key, message);
        });
        
        // 验证异常消息
        assertEquals("key or message is null when using HmacSHA256 algorithm", exception.getMessage());
    }

    @Test
    void testGetBase64HmacSHA256WithNullKey() {
        // 测试数据
        String key = null;
        String message = "testMessage123";
        
        // 执行测试并验证异常
        CryptoException exception = assertThrows(CryptoException.class, () -> {
            HmacUtil.getBase64HmacSHA256(key, message);
        });
        
        // 验证异常消息
        assertEquals("key or message is null when using HmacSHA256 algorithm", exception.getMessage());
    }

    @Test
    void testGetBase64HmacSHA256WithNullMessage() {
        // 测试数据
        String key = "testKey123";
        String message = null;
        
        // 执行测试并验证异常
        CryptoException exception = assertThrows(CryptoException.class, () -> {
            HmacUtil.getBase64HmacSHA256(key, message);
        });
        
        // 验证异常消息
        assertEquals("key or message is null when using HmacSHA256 algorithm", exception.getMessage());
    }
}
