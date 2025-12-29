/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2025. All rights reserved.
 */

package com.openlibing.platformrelease.business.enums;

public enum ReleaseMethod {
    PIPELINE("1"),        // 新建
    REPO_RELEASE("2"),   // 正在评审中
    REPO_PYPI("3")
    ;

    public final String code;

    ReleaseMethod(String code) {
        this.code = code;
    }
}
