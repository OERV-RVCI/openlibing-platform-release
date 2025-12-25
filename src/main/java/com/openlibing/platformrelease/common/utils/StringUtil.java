/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2025. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import java.nio.charset.StandardCharsets;

public class StringUtil {
    /**
     * 对超大字符串按照utf-8的编码方式进行字节截断，防止外部输入内容过大导致数据库insert日志表失败
     *
     * @param rawStr 原始字符串
     * @param maxByteLength 最大字节长度
     * @return 截断后的字符串
     */
    public static String truncateByBytesOfUTF8(String rawStr, int maxByteLength) {
        String raw = rawStr;
        if (!org.springframework.util.StringUtils.hasText(raw)) {
            return "";
        }
        byte[] bytes = raw.getBytes(StandardCharsets.UTF_8);
        if (bytes.length <= maxByteLength) {
            return raw;
        }
        if (raw.length() > maxByteLength) {
            // 提前判断长度进行截断，保证二分查找迭代次数不超过log2maxByteLength
            raw = raw.substring(0, maxByteLength);
        }

        // 二分查找最大可接受字节长度
        int start = 0;
        int end = raw.length();
        while (start < end) {
            int mid = (start + end + 1) / 2;
            String substring = raw.substring(0, mid);
            int byteLength = substring.getBytes(StandardCharsets.UTF_8).length;

            if (byteLength <= maxByteLength) {
                // 小于最大字节长度，start进行右移
                start = mid;
            } else {
                // 大于最大长度，end进行左移
                end = mid - 1;
            }
        }
        return raw.substring(0, start);
    }
}
