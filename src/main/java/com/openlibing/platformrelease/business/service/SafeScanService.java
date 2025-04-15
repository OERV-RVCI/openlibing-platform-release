package com.openlibing.platformrelease.business.service;


import com.openlibing.common.pojo.response.DataResult;

/**
 * Description: 安全扫描
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
public interface SafeScanService {

    DataResult<Integer> virusScan(String userId, String projectId, Integer reviewId);
}
