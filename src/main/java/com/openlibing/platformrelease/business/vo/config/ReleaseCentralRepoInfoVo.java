/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2025. All rights reserved.
 */

package com.openlibing.platformrelease.business.vo.config;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @Title: ReleaseCentralRepoInfoVo
 * @Package: com.openlibing.platformrelease.business.vo.config
 * @Description:
 * @Author: lidebin
 * @Date: 2025/12/26 15:32
 * @Version: 1.0
 */

@Data
public class ReleaseCentralRepoInfoVo implements Serializable {

     /**
     * 主键ID
     */
    private Integer id;

    /**
     * 项目ID
     */
    private String projectId;

    /**
     * 仓库类型(1-PYPI仓库，2-RUN仓库，3-)
     */
    private Integer repoType;

     /**
     * 仓库名称
     */
     private String repoName;

    /**
     * 仓库地址
     */
    private String repoUrl;

    /**
     * 仓库用户名
     */
    private String userName;

    /**
     * 仓库密码
     */
    private String password;


    /**
     * 删除标识（0：未删除，1：已删除）
     */
    private Integer delFlag;
    /**
     * 创建人ID
     */
    private String creatorId;
    /**
     * 创建人名称
     */
    private String creatorName;
    /**
     * 更新人ID
     */
    private String updaterId;
    /**
     * 更新人名称
     */
    private String updaterName;
    /**
     * 创建时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    /**
     * 更新时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

}
