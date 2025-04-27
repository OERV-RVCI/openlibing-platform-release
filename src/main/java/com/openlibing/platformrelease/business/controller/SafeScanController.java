package com.openlibing.platformrelease.business.controller;

import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.platformrelease.business.service.SafeScanService;
import com.openlibing.platformrelease.common.aop.permissions.RequiresPermissions;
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
    @RequiresPermissions
    @PostMapping("/virusScan")
    public DataResult<Integer> virusScan(@RequestParam(value = "userId") String userId,
                                @RequestParam(value = "projectId") String projectId,
                                @RequestParam(value = "reviewId") Integer reviewId) {
        return safeScanService.virusScan(userId, projectId, reviewId);
    }
}
