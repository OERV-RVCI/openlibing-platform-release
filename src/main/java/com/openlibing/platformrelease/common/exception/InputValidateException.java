package com.openlibing.platformrelease.common.exception;

/**
 * 入参校验异常类
 *
 * @since: 2023/6/12 16:24
 */
public class InputValidateException extends RuntimeException {
    /**
     * 抛出入参校验异常
     *
     * @param message 异常信息
     */
    public InputValidateException(String message) {
        super(message);
    }
}
