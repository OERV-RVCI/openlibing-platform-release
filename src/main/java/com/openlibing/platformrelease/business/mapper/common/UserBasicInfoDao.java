/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2012-2020. All rights reserved.
 */

package com.openlibing.platformrelease.business.mapper.common;

import com.openlibing.common.pojo.entity.OpenLiBingUserInfoEntity;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户基础信息
 *
 * @since 2025-12-16
 */
@Mapper
public interface UserBasicInfoDao {
    /**
     * 获取用户信息，批量
     *
     * @param userIds 用户id集
     * @return 对象列表
     */
    List<OpenLiBingUserInfoEntity> queryByIds(@Param("userIds") List<String> userIds);

    /**
     * 获取用户信息，单个
     * @param userId 用户id
     * @return 对象列表
     */
    OpenLiBingUserInfoEntity queryById(@Param("userId") String userId);
}
