package com.openlibing.platformrelease.common.utils;

public class RegexUtils {

    /**
     * 转义正则表达式
     *
     * @param input 外部输入
     * @return 转义字符串
     */
    public static String escapeRegExp(String input) {
        if (input == null) {
            return "";
        }
        return input.replaceAll("[.*+?^${}()|\\[\\]\\\\]", "\\\\$0");
    }
}
