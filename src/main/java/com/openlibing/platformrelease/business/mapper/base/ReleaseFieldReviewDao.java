package com.openlibing.platformrelease.business.mapper.base;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.openlibing.platformrelease.business.entity.base.ReleaseFieldReviewEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 评审单评审领域表
 *
 * @author lzl
 * @since 1.0.0 2025-05-27
 */
@Mapper
public interface ReleaseFieldReviewDao extends BaseMapper<ReleaseFieldReviewEntity> {
	
}