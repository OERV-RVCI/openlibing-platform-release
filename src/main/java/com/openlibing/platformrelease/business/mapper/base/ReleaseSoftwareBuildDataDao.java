/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2012-2020. All rights reserved.
 */

package com.openlibing.platformrelease.business.mapper.base;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.openlibing.platformrelease.business.entity.base.ReleaseSoftwareBuildDataEntity;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 构建json文件信息
 *
 * @since 2025-12-16
 */
@Mapper
public interface ReleaseSoftwareBuildDataDao extends BaseMapper<ReleaseSoftwareBuildDataEntity> {
    /**
     * 根据评审单ID查询构建信息
     *
     * @param reviewId 评审单ID
     * @return List<ReleaseSoftwareBuildDataEntity>
     */
    List<ReleaseSoftwareBuildDataEntity> queryByReviewId(@Param("reviewId") Integer reviewId);

    /**
     * 根据评审单ID查询总条数
     *
     * @param reviewId 评审单ID
     * @return 总条数
     */
    long countByReviewId(@Param("reviewId") Integer reviewId);

    /**
     * 批量新增
     *
     * @param entities 构建信息
     * @return 新增条数
     */
    long insertBatch(@Param("entities") List<ReleaseSoftwareBuildDataEntity> entities);

    /**
     * 根据评审单id删除解析的构建信息
     *
     * @param reviewId 评审单ID
     * @return 影响的行数
     */
    long deleteByReviewId(@Param("reviewId") Integer reviewId);
}
