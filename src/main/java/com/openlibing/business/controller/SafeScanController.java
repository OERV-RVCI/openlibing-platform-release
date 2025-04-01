package com.openlibing.business.controller;


import com.openlibing.business.service.SafeScanService;
import com.openlibing.common.domain.DataResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Description: 安全扫描
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
@RestController
@RequestMapping("/safeScan")
public class SafeScanController {

    @Autowired
    private SafeScanService safeScanService;

    /**
     * 病毒扫描
     *
     * @param userId
     * @param projectId
     * @param reviewId
     * @return
     */
    @PostMapping("/virusScan")
    public DataResult virusScan(@RequestParam(value = "userId") String userId,
                                @RequestParam(value = "projectId") String projectId,
                                @RequestParam(value = "reviewId") Integer reviewId) {
        return safeScanService.virusScan(userId, projectId, reviewId);
    }

}
