/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2025. All rights reserved.
 */

package com.openlibing.platformrelease.business.mapper.config;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.openlibing.platformrelease.business.entity.config.ReleaseCentralRepoInfoEntity;
import com.openlibing.platformrelease.business.vo.config.ReleaseCentralRepoInfoVo;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @Title: ReleaseCentralRepoInfoDao
 * @Package: com.openlibing.platformrelease.business.mapper.config
 * @Description:
 * @Author: lidebin
 * @Date: 2025/12/26 15:50
 * @Version: 1.0
 */

@Mapper
public interface ReleaseCentralRepoInfoDao  extends BaseMapper<ReleaseCentralRepoInfoEntity> {

    List<ReleaseCentralRepoInfoVo> queryReleaseCentralRepoInfoListByProjectId(String projectId);

}
