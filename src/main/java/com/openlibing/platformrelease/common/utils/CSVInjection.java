package com.openlibing.platformrelease.common.utils;

import java.util.regex.Pattern;

/**
 * CSV
 */
public class CSVInjection {

    private static final String regex = "^[=+\\-&\\\\@\"].*$";

    /**
     * 提取特殊开头的字符
     * @param data 单元格数据
     * @return 校验后的数据
     */
    public static String transData(String data){
        if(data == null ){
            return null;
        }
        if(Pattern.matches(regex,data)){
            return transData(data.substring(1));
        }
        return data;
    }
}
