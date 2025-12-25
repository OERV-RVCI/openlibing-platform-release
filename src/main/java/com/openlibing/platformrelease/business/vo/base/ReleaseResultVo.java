/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2020-2020. All rights reserved.
 */

package com.openlibing.platformrelease.business.vo.base;

import lombok.Data;

import java.io.Serializable;

@Data
public class ReleaseResultVo implements Serializable {
    private Integer reviewId;

    private String releaseMethod;

    private Integer releaseStatus;

    private String releaseStatusName;

    private String softwareReleaseUrl;

    private String releaseFailedMessage;
}
