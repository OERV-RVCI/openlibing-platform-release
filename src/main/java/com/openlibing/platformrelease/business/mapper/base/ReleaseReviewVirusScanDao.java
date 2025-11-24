package com.openlibing.platformrelease.business.mapper.base;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewEntity;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewVirusScanEntity;
import com.openlibing.platformrelease.business.vo.base.ReleaseReviewVirusScanVo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 发布评审病毒扫描详情表
 *
 * @author lzl
 * @since 1.0.0 2025-03-18
 */
@Mapper
public interface ReleaseReviewVirusScanDao extends BaseMapper<ReleaseReviewVirusScanEntity> {
    /**
     * 获取软件列表
     * @param reviewId
     * @return
     */
    List<ReleaseReviewVirusScanVo> querySoftwareListByReviewId(Integer reviewId);
	
}