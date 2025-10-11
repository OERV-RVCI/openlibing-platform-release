package com.openlibing.platformrelease.common.utils;


/**
 * crlf 校验
 */
public class LogInjection {
    /**
     * 不可信参数打印前转义
     */
    public static String commonEncodeForLog(String logString){
        if(logString == null){
            return null;
        }
        return logString.replace("\n","\\n")
                .replace("\r","\\r")
                .replace("\f","\\f")
                .replace("\b","\\b");
    }
}
