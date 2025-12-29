package com.openlibing.platformrelease.business.enums;


/**
 * 软件包下载类型
 */
public enum SoftwareDownloadTypeEnum {

    ONE(1,"华为云OBS"),
    TWO(2,"社区源码TAG");

    SoftwareDownloadTypeEnum(Integer code, String name) {
        this.code = code;
        this.name=name;
    }

    private Integer code;
    private String name;

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
