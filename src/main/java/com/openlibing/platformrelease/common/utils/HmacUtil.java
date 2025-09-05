package com.openlibing.platformrelease.common.utils;

import com.openlibing.platformrelease.common.exception.CryptoException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;


public class HmacUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(HmacUtil.class);

    public static String getBase64HmacSHA256(String key, String message) throws CryptoException {
        byte[] hash = getBytesHmacSHA256(key, message);
        return Base64.getEncoder().encodeToString(hash);
    }

    public static byte[] getBytesHmacSHA256(String key, String message) throws CryptoException {
        if (key == null || message == null) {
            throw new CryptoException("key or message is null when using HmacSHA256 algorithm");
        }
        try {
            Mac hmac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            hmac.init(secretKey);
            return hmac.doFinal(message.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException | InvalidKeyException | IllegalArgumentException e) {
            LOGGER.error("HmacSHA256 algorithm error，message: {}", e.getMessage());
            throw new CryptoException("HmacSHA256 algorithm error");
        }
    }

    // 使用SHA-256算法对字符串进行哈希运算
    public static String sha256Hash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            // 将字节数组转换为十六进制字符串
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            return null;
        }
    }
}