package com.openlibing.platformrelease.business.enums;

public enum ReleaseStatus {
    DRAFT("draft", -1),        // 新建
    IN_REVIEW("review", 0),   // 正在评审中
    IN_SIGNED("signed", 1),    // 所有评审人已评审通过，正在签发中
    RELEASE_SUCCESS("release_success", 2),     // 已签发
    RELEASE_FAILED("release_failed", 3)     // 已签发
    ;

    public String value;
    public int code;

    ReleaseStatus(String value, int code) {
        this.value = value;
        this.code = code;
    }

    public static ReleaseStatus getStatus(String value) {
        for (ReleaseStatus releaseStatus : ReleaseStatus.values()) {
            if (releaseStatus.value.equals(value)) {
                return releaseStatus;
            }
        }
        // 默认返回草稿状态
        return ReleaseStatus.DRAFT;
    }
}
