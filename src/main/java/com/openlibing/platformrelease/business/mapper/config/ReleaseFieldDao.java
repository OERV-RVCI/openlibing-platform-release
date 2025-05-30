package com.openlibing.platformrelease.business.mapper.config;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.openlibing.platformrelease.business.entity.config.ReleaseFieldEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 发布领域表
 *
 * @author lzl
 * @since 1.0.0 2025-05-22
 */
@Mapper
public interface ReleaseFieldDao extends BaseMapper<ReleaseFieldEntity> {
	
}