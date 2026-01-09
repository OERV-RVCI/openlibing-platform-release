/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2012-2020. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class StringUtilTest {

    @Test
    void testTruncateByBytesOfUTF8WithNullInput() {
        // 测试null输入
        assertEquals("", StringUtil.truncateByBytesOfUTF8(null, 10));
    }

    @Test
    void testTruncateByBytesOfUTF8WithEmptyString() {
        // 测试空字符串
        assertEquals("", StringUtil.truncateByBytesOfUTF8("", 10));
    }

    @Test
    void testTruncateByBytesOfUTF8WithWhitespace() {
        // 测试空白字符串
        assertEquals("", StringUtil.truncateByBytesOfUTF8("   ", 10));
    }

    @Test
    void testTruncateByBytesOfUTF8WithByteLengthLessThanMax() {
        // 测试字符串字节长度小于最大字节长度
        String testStr = "test";
        int maxByteLength = 10;
        
        String result = StringUtil.truncateByBytesOfUTF8(testStr, maxByteLength);
        assertEquals(testStr, result);
        assertEquals(testStr.getBytes(StandardCharsets.UTF_8).length, result.getBytes(StandardCharsets.UTF_8).length);
    }

    @Test
    void testTruncateByBytesOfUTF8WithByteLengthEqualToMax() {
        // 测试字符串字节长度等于最大字节长度
        String testStr = "test";
        int maxByteLength = testStr.getBytes(StandardCharsets.UTF_8).length;
        
        String result = StringUtil.truncateByBytesOfUTF8(testStr, maxByteLength);
        assertEquals(testStr, result);
    }

    @Test
    void testTruncateByBytesOfUTF8WithSingleByteCharacters() {
        // 测试单字节字符截断
        String testStr = "abcdefghijklmnopqrstuvwxyz";
        int maxByteLength = 10;
        
        String result = StringUtil.truncateByBytesOfUTF8(testStr, maxByteLength);
        assertEquals("abcdefghij", result);
        assertEquals(maxByteLength, result.getBytes(StandardCharsets.UTF_8).length);
    }

    @Test
    void testTruncateByBytesOfUTF8WithMultiByteCharacters() {
        // 测试多字节字符（中文）截断
        String testStr = "测试字符串test";
        int maxByteLength = 10;
        
        String result = StringUtil.truncateByBytesOfUTF8(testStr, maxByteLength);
        
        // 验证结果字节长度不超过最大字节长度
        assertTrue(result.getBytes(StandardCharsets.UTF_8).length <= maxByteLength);
        
        // 验证结果是原字符串的前缀
        assertTrue(testStr.startsWith(result));
        
        // 验证不能再添加任何字符而不超过最大字节长度
        assertFalse(testStr.substring(0, result.length() + 1).getBytes(StandardCharsets.UTF_8).length <= maxByteLength);
    }

    @Test
    void testTruncateByBytesOfUTF8WithMixedCharacters() {
        // 测试混合字符截断
        String testStr = "Hello世界123测试";
        int maxByteLength = 15;
        
        String result = StringUtil.truncateByBytesOfUTF8(testStr, maxByteLength);
        
        // 验证结果字节长度不超过最大字节长度
        assertTrue(result.getBytes(StandardCharsets.UTF_8).length <= maxByteLength);
        
        // 验证结果是原字符串的前缀
        assertTrue(testStr.startsWith(result));
    }

    @Test
    void testTruncateByBytesOfUTF8WithMaxByteLengthZero() {
        // 测试最大字节长度为0
        String testStr = "test";
        String result = StringUtil.truncateByBytesOfUTF8(testStr, 0);
        assertEquals("", result);
    }

    @Test
    void testTruncateByBytesOfUTF8WithExactTruncation() {
        // 测试精确截断
        String testStr = "测试测试";
        int byteLength = testStr.getBytes(StandardCharsets.UTF_8).length;
        
        // 测试刚好截断到一个中文字符
        String result = StringUtil.truncateByBytesOfUTF8(testStr, byteLength / 2);
        assertEquals("测试", result);
        assertEquals(byteLength / 2, result.getBytes(StandardCharsets.UTF_8).length);
    }

    @Test
    void testTruncateByBytesOfUTF8WithLongString() {
        // 测试超长字符串
        StringBuilder longStr = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            longStr.append("测试");
        }
        
        int maxByteLength = 100;
        String result = StringUtil.truncateByBytesOfUTF8(longStr.toString(), maxByteLength);
        
        // 验证结果字节长度不超过最大字节长度
        assertTrue(result.getBytes(StandardCharsets.UTF_8).length <= maxByteLength);
        
        // 验证结果是原字符串的前缀
        assertTrue(longStr.toString().startsWith(result));
    }
}
