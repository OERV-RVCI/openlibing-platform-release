/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2025. All rights reserved.
 */

package com.openlibing.platformrelease.business.enums;

public enum ReleaseStatus {
    SAVE("save", "新建", -1),        // 新建
    IN_REVIEW("submit", "评审中", 0),   // 正在评审中
    IN_SIGNED("signed", "发布签发中", 1),    // 所有评审人已评审通过，正在签发中
    RELEASE_FAILED("release_failed", "发布失败", 2),     // 发布失败
    RELEASE_SUCCESS("release_success", "发布成功", 3),     // 发布成功
    ;

    public String value;
    public String zhValue;
    public int code;

    ReleaseStatus(String value, String zhValue, int code) {
        this.value = value;
        this.zhValue = zhValue;
        this.code = code;
    }

    public static ReleaseStatus getStatus(String value) {
        for (ReleaseStatus releaseStatus : ReleaseStatus.values()) {
            if (releaseStatus.value.equals(value)) {
                return releaseStatus;
            }
        }
        // 默认返回草稿状态
        return ReleaseStatus.SAVE;
    }

    public static ReleaseStatus getStatusByCode(int code) {
        for (ReleaseStatus releaseStatus : ReleaseStatus.values()) {
            if (releaseStatus.code == code) {
                return releaseStatus;
            }
        }
        // 默认返回草稿状态
        return ReleaseStatus.SAVE;
    }
}
