package com.openlibing.platformrelease.openeuler.enums;

/**
 * @Describe
 **/
public enum LtsApprovalStatusEnum {
    PENDING("0", "待审批"),
    PASS("1", "已通过"),
    REJECT("2", "已驳回");

    LtsApprovalStatusEnum(String code, String value) {
        this.code = code;
        this.value = value;
    }

    private String code;
    private String value;

    public String getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }
}
