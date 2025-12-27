package com.openlibing.platformrelease.business.mapper.config;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.openlibing.platformrelease.business.entity.config.ReleaseCentralRepoInfoEntity;
import com.openlibing.platformrelease.business.entity.config.ReleaseFieldItemsEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 发布评审项表
 *
 * @author lzl
 * @since 1.0.0 2025-05-22
 */
@Mapper
public interface ReleaseFieldItemsDao extends BaseMapper<ReleaseFieldItemsEntity> {
	
}