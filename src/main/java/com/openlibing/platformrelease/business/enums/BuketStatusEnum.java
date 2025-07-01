package com.openlibing.platformrelease.business.enums;

/**
 * @Describe
 **/
public enum BuketStatusEnum {
    YES("1", "是"),
    NO("0", "否");

    BuketStatusEnum(String code, String value) {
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
