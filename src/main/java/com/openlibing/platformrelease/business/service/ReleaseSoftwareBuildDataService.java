/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2012-2020. All rights reserved.
 */

package com.openlibing.platformrelease.business.service;

import com.openlibing.platformrelease.business.entity.base.ReleaseReviewEntity;
import com.openlibing.platformrelease.business.vo.base.ReleaseReviewVirusScanVo;

import java.util.List;

/**
 * Description: 软件包构建json文件解析
 *
 * @since 2025-12-08 15:36
 */
public interface ReleaseSoftwareBuildDataService {

    /**
     * 刷新当前评审单的构建数据
     *
     * @param reviewEntity
     * @param list
     */
    void refreshReleaseSoftwareBuildData(ReleaseReviewEntity reviewEntity, List<ReleaseReviewVirusScanVo> list);
}
