package com.openlibing.platformrelease.business.enums;

/**
 * @Describe
 **/
public enum ExecuteStatusEnum {
    WAIT(0, "待执行"),
    EXECUTING(1, "执行中"),
    SUCCESS(2, "执行成功"),
    FAIL(3, "执行失败");

    ExecuteStatusEnum(Integer code, String value) {
        this.code = code;
        this.value = value;
    }

    private Integer code;
    private String value;

    public Integer getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }
}
