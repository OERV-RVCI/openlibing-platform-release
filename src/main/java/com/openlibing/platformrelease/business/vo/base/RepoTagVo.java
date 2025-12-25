/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2012-2020. All rights reserved.
 */

package com.openlibing.platformrelease.business.vo.base;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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
@AllArgsConstructor
@NoArgsConstructor
public class RepoTagVo implements Serializable {

    private String repoUrl;

    private String refs;

    private String tagName;

    private String tagMessage;
}
