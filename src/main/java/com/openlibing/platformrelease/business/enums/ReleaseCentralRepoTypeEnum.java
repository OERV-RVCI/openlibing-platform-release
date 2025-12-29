/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2025. All rights reserved.
 */

package com.openlibing.platformrelease.business.enums;

/**
 * @Title: ReleaseCentralRepoTypeEnum
 * @Package: com.openlibing.platformrelease.business.enums
 * @Description:
 * @Author: lidebin
 * @Date: 2025/12/26 15:15
 * @Version: 1.0
 */
public enum ReleaseCentralRepoTypeEnum {


    ONE(1,"PYPI仓库"),
    TWO(2,"RUN仓库");

    ReleaseCentralRepoTypeEnum(Integer code, String name) {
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
