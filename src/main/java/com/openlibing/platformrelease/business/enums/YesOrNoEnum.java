package com.openlibing.platformrelease.business.enums;

/**
 * @Describe
 **/
public enum YesOrNoEnum {
    YES(1, "是"),
    NO(0, "否");

    YesOrNoEnum(Integer code, String value) {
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
