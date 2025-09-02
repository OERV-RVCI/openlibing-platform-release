package com.openlibing.platformrelease.openeuler.enums;

/**
 * JenkinsJobExecStatus
 *
 * @author jrsgxtc
 * @since 2022/12/1
 */
public class JobStatus {
    /**
     * 执行成功
     */
    public static final String EXECUTE_SUCCESS = "execute_success";

    /**
     * 执行失败
     */
    public static final String EXECUTE_FAILED = "execute_failed";

    /**
     * 执行中
     */
    public static final String EXECUTING = "executing";

    /**
     * 可执行
     */
    public static final String CAN_EXECUTE = "can_execute";

    private JobStatus() {
        throw new IllegalStateException("enums class");
    }
}
