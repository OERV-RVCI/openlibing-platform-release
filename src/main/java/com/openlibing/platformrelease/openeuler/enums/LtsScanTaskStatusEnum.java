package com.openlibing.platformrelease.openeuler.enums;

/**
 * @Describe
 **/
public enum LtsScanTaskStatusEnum {
    ZERO(0, "待执行"),
    ONE(1, "执行中"),
    TWO(2, "执行成功"),
    THREE(3, "执行失败");

    LtsScanTaskStatusEnum(Integer code, String value) {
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
