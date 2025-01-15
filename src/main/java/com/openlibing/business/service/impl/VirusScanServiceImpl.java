package com.openlibing.business.service.impl;

import com.openlibing.business.service.VirusScanService;
import com.openlibing.common.domain.DataResult;
import org.springframework.stereotype.Service;

/**
 * Description: 病毒扫描
 *
 * @author lzl
 * @since 2025-01-05 15:36
 */
@Service
public class VirusScanServiceImpl implements VirusScanService {

    /**
     * 测试
     * @param userId
     * @return
     */
    @Override
    public DataResult test(String userId) {
        return DataResult.success("success");
    }
}
