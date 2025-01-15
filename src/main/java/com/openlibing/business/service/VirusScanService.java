package com.openlibing.business.service;

import com.openlibing.common.domain.DataResult;

/**
 * Description: 病毒扫描
 *
 * @author lzl
 * @since 2025-01-05 15:36
 */
public interface VirusScanService {

    DataResult test(String userId);
}
