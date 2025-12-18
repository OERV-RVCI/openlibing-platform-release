/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2012-2020. All rights reserved.
 */

package com.openlibing.platformrelease.business.entity.base;

import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=false)
@TableName("release_software_build_data")
public class ReleaseSoftwareBuildDataEntity {
    /**
     * 主键Id
     */
    private Integer id;

    /**
     * 评审单ID
     */
    private Integer reviewId;

    /**
     * 软件包名
     */
    private String fileName;

    /**
     * 软件包地址名
     */
    private String filePath;

    /**
     * sha256的值
     */
    private String sha256Sum;

    /**
     * 仓库地址
     */
    private String repoUrl;

    /**
     * 仓库分支
     */
    private String repoBranch;

    /**
     * commit Id
     */
    private String commitId;

    /**
     * 构建时间
     */
    private String buildTime;
}
