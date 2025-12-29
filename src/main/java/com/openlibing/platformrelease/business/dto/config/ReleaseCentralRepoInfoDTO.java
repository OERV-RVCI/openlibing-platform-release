/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2025. All rights reserved.
 */

package com.openlibing.platformrelease.business.dto.config;

import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * @Title: ReleaseCentralRepoInfoDTO
 * @Package: com.openlibing.platformrelease.business.dto.config
 * @Description:
 * @Author: lidebin
 * @Date: 2025/12/26 15:40
 * @Version: 1.0
 */

@Data
public class ReleaseCentralRepoInfoDTO implements Serializable {

    /**
     * 主键ID
     */
    @NotNull(message = "ID不能为空", groups = {CommonGroups.updateData.class})
    private Integer id;

    /**
     * 项目ID
     */
    private String projectId;

    /**
     * 仓库类型(1-PYPI仓库，2-RUN仓库)
     */
    @NotNull(message = "仓库类型不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
    private Integer repoType;

    /**
     * 仓库名称
     */
    @NotNull(message = "仓库名称不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
    private String repoName;

    /**
     * 仓库地址
     */
    @NotBlank(message = "仓库链接不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
    private String repoUrl;

    /**
     * 仓库用户名
     */
    @NotBlank(message = "仓库用户名称不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
    private String userName;

    /**
     * 仓库密码
     */
    @NotBlank(message = "仓库密码不能为空", groups = {CommonGroups.addData.class})
    private String password;

}
