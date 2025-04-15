package com.openlibing.platformrelease.business.mapper.config;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.openlibing.platformrelease.business.entity.config.ReleaseTemplateRepoEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 发布模板仓库关联表
 *
 * @author lzl
 * @since 1.0.0 2025-03-18
 */
@Mapper
public interface ReleaseTemplateRepoDao extends BaseMapper<ReleaseTemplateRepoEntity> {
	
}