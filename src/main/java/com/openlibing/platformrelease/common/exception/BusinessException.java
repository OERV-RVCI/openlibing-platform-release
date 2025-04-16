package com.openlibing.platformrelease.common.exception;

import lombok.Getter;
import lombok.Setter;

/**
 * 自定义异常信息
 */
@Getter
@Setter
public class BusinessException extends Exception{
    private String errorMessage;
    private int code;
    /**
     * 异常信息
     *
     * @param errorMessage 错误信息
     * @param code 返回码
     */
    public BusinessException(String errorMessage, int code) {
        super(errorMessage);
        this.errorMessage = errorMessage;
        this.code = code;
    }
}
