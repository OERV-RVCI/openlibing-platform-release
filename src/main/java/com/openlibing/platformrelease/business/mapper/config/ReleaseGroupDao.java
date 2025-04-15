package com.openlibing.platformrelease.business.mapper.config;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.openlibing.platformrelease.business.entity.config.ReleaseGroupEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 发布分组表
 *
 * @author lzl
 * @since 1.0.0 2025-03-18
 */
@Mapper
public interface ReleaseGroupDao extends BaseMapper<ReleaseGroupEntity> {
	
}