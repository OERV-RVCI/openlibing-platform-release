package com.openlibing.platformrelease.business.service;

import com.openlibing.common.pojo.response.DataResult;

/**
 * Description: 软件包构建json文件解析
 *
 * @since 2025-12-08 15:36
 */
public interface ReleaseSoftwareBuildDataService {
    /**
     * 刷新当前评审单的构建数据
     *
     * @param reviewId 评审单ID
     * @return DataResult
     */
    DataResult<Void> refreshReleaseSoftwareBuildData(Integer reviewId);
}
