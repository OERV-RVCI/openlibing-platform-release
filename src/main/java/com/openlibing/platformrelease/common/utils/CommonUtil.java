/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2025. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import com.openlibing.platformrelease.openeuler.enums.SundryConstantName;

import org.apache.commons.lang3.StringUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CommonUtil {
    /**
     * 邮箱匿名处理
     *
     * @param userEmail 邮箱信息
     * @return 匿名后的邮箱信息
     */
    public static String anonymousEmail(String userEmail) {
        // 检查邮箱格式是否有效
        if (StringUtils.isBlank(userEmail) || !userEmail.contains("@")) {
            return userEmail; // 如果不符合邮箱格式，直接返回原始邮箱
        }
        // 分割邮箱为用户名和域名部分
        String[] parts = userEmail.split("@");
        String username = parts[0];
        String domain = parts[1];
        // 对用户名进行匿名化处理，保留前4个字符，其余部分用 '*' 替代
        String anonymizedUsername =
                username.length() > 4
                        ? username.substring(0, 4) + "****"
                        : username.substring(0, 1) + "****";
        // 返回匿名化后的邮箱
        return anonymizedUsername + "@" + domain;
    }

    /**
     * 匿名化字符串中的所有邮箱
     *
     * @param text 包含邮箱的文本
     * @return 匿名化后的文本
     */
    public static String anonymousEmailsInText(String text) {
        // 检查是否包含 @ 符号，避免不必要的正则匹配
        if (StringUtils.isBlank(text) || !text.contains("@")) {
            return text;
        }

        // 使用正则表达式匹配邮箱格式
        Pattern pattern = SundryConstantName.MANY_EMAIL_REGEX;
        Matcher matcher = pattern.matcher(text);

        // 检查是否有邮箱匹配，如果没有则直接返回原文本
        if (!matcher.find()) {
            return text;
        }
        matcher.reset(); // 重置matcher以便进行替换操作

        StringBuilder result = new StringBuilder();
        while (matcher.find()) {
            String matchedEmail = matcher.group();
            String anonymizedEmail = anonymousEmail(matchedEmail);
            matcher.appendReplacement(result, anonymizedEmail);
        }
        matcher.appendTail(result);

        return result.toString();
    }
}
