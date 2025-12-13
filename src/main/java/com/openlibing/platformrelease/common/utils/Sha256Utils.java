/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2025. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * SHA-256 完整性校验工具类
 * 提供对文件和字符串的SHA-256哈希值生成和验证功能
 */
public class Sha256Utils {
    
    /**
     * SHA-256算法名称
     */
    private static final String SHA_256_ALGORITHM = "SHA-256";
    
    /**
     * 十六进制字符数组
     */
    private static final char[] HEX_CHARS = {
        '0', '1', '2', '3', '4', '5', '6', '7',
        '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'
    };
    
    /**
     * 生成文件的SHA-256哈希值
     * 
     * @param file 输入文件
     * @return SHA-256哈希值（十六进制字符串）
     * @throws NoSuchAlgorithmException 如果SHA-256算法不可用
     * @throws IOException 如果读取文件时发生错误
     */
    public static String generateFileSha256(File file) throws NoSuchAlgorithmException, IOException {
        if (file == null || !file.exists() || !file.isFile()) {
            throw new IllegalArgumentException("文件不存在或不是有效的文件");
        }
        
        MessageDigest digest = MessageDigest.getInstance(SHA_256_ALGORITHM);
        
        try (InputStream is = new FileInputStream(file)) {
            byte[] buffer = new byte[8192]; // 8KB缓冲区
            int read;
            while ((read = is.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
        }
        
        byte[] hashBytes = digest.digest();
        return bytesToHex(hashBytes);
    }
    
    /**
     * 生成文件的SHA-256哈希值
     * 
     * @param filePath 文件路径
     * @return SHA-256哈希值（十六进制字符串）
     * @throws NoSuchAlgorithmException 如果SHA-256算法不可用
     * @throws IOException 如果读取文件时发生错误
     */
    public static String generateFileSha256(String filePath) throws NoSuchAlgorithmException, IOException {
        return generateFileSha256(new File(filePath));
    }
    
    /**
     * 验证文件的SHA-256哈希值
     * 
     * @param file 输入文件
     * @param expectedSha256 期望的SHA-256哈希值（十六进制字符串）
     * @return 如果哈希值匹配则返回true，否则返回false
     * @throws NoSuchAlgorithmException 如果SHA-256算法不可用
     * @throws IOException 如果读取文件时发生错误
     */
    public static boolean verifyFileSha256(File file, String expectedSha256)
        throws NoSuchAlgorithmException, IOException {
        if (expectedSha256 == null) {
            throw new IllegalArgumentException("期望的哈希值不能为空");
        }
        
        String actualSha256 = generateFileSha256(file);
        return actualSha256.equalsIgnoreCase(expectedSha256);
    }
    
    /**
     * 验证文件的SHA-256哈希值
     * 
     * @param filePath 文件路径
     * @param expectedSha256 期望的SHA-256哈希值（十六进制字符串）
     * @return 如果哈希值匹配则返回true，否则返回false
     * @throws NoSuchAlgorithmException 如果SHA-256算法不可用
     * @throws IOException 如果读取文件时发生错误
     */
    public static boolean verifyFileSha256(String filePath, String expectedSha256)
        throws NoSuchAlgorithmException, IOException {
        return verifyFileSha256(new File(filePath), expectedSha256);
    }
    
    /**
     * 将字节数组转换为十六进制字符串
     * 
     * @param bytes 字节数组
     * @return 十六进制字符串
     */
    private static String bytesToHex(byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        
        char[] hexChars = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int value = bytes[i] & 0xFF;
            hexChars[i * 2] = HEX_CHARS[value >>> 4];
            hexChars[i * 2 + 1] = HEX_CHARS[value & 0x0F];
        }
        return new String(hexChars);
    }
}