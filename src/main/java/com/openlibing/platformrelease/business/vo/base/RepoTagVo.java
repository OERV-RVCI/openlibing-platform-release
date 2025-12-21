/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2012-2020. All rights reserved.
 */

package com.openlibing.platformrelease.business.vo.base;

import lombok.Data;

import java.io.Serializable;

/**
 * @Title: RepoTagEntity
 * @Package: com.openlibing.platformrelease.business.entity
 * @Description:
 * @Author: lidebin
 * @Date: 2025/12/21 15:00
 * @Version: 1.0
 */

@Data
public class RepoTagVo implements Serializable {

    private String repoUrl;

    private String refs;
}
