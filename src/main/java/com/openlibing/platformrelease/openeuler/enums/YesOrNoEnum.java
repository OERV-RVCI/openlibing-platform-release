package com.openlibing.platformrelease.openeuler.enums;

/**
 * @Describe
 **/
public enum YesOrNoEnum {
    YES("1", "是"),
    NO("0", "否");

    YesOrNoEnum(String code, String value) {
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
