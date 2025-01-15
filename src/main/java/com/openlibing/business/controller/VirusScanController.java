package com.openlibing.business.controller;


import com.openlibing.business.service.VirusScanService;
import com.openlibing.common.domain.DataResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * Description: 病毒扫描
 *
 * @author lzl
 * @since 2025-01-05 15:36
 */
@RestController
@RequestMapping("/platform-release/virusScan")
public class VirusScanController {

    @Autowired
    private VirusScanService virusScanService;

    /**
     * 测试
     * @param userId
     * @return
     */
    @PostMapping("/test")
    public DataResult test(@RequestParam(value = "userId") String userId) {
        return virusScanService.test(userId);
    }
}
