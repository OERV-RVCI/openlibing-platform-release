/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2025. All rights reserved.
 */

package com.openlibing.platformrelease.business.entity.base;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=false)
@TableName("release_result")
public class ReleaseResultEntity {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    private Integer reviewId;

    private String releaseMethod;

    private Integer releaseStatus;

    private String softwareReleaseUrl;

    private String releaseFailedMessage;
}
