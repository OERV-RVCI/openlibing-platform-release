package com.openlibing.business.service;

import com.openlibing.common.domain.DataResult;

/**
 * Description: 安全扫描
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
public interface SafeScanService {

    DataResult virusScan(String userId, String projectId, Integer reviewId);
}
