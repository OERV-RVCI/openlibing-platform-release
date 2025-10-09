package com.openlibing.platformrelease.openeuler.enums;

/**
 * 安全扫描状态
 */
public final class LtsScanStatusType {

    public static final String NOT_EXECUTE = "not_execute";
    public static final String CAN_EXECUTE = "can_execute";
    public static final String EXECUTING = "executing";
    public static final String EXECUTE_SUCCESS = "execute_success";
    public static final String EXECUTE_FAILED = "execute_failed";

    private LtsScanStatusType() {
        throw new IllegalStateException("enums class");
    }
}
