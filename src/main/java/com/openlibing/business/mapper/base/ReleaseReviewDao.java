package com.openlibing.business.mapper.base;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.openlibing.business.entity.base.ReleaseReviewEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 发布评审单表
 *
 * @author lzl
 * @since 1.0.0 2025-03-18
 */
@Mapper
public interface ReleaseReviewDao extends BaseMapper<ReleaseReviewEntity> {
	
}