/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2025. All rights reserved.
 */

package com.openlibing.platformrelease.business.entity.config;

import com.baomidou.mybatisplus.annotation.TableName;
import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import com.openlibing.platformrelease.common.domain.BaseEntity;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;



/**
 * @Title: ReleaseCentralRepoInfoEntity
 * @Package: com.openlibing.platformrelease.business.entity.config
 * @Description:
 * @Author: lidebin
 * @Date: 2025/12/26 15:07
 * @Version: 1.0
 */

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("release_central_repo_info")
public class ReleaseCentralRepoInfoEntity extends BaseEntity {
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

}
