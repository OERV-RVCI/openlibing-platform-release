package com.openlibing.platformrelease.business.mapper.config;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.openlibing.platformrelease.business.entity.config.ReleaseFieldItemsLinkEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 评审领域评审项评审模板关联表
 *
 * @author lzl
 * @since 1.0.0 2025-05-22
 */
@Mapper
public interface ReleaseFieldItemsLinkDao extends BaseMapper<ReleaseFieldItemsLinkEntity> {
	
}