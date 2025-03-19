package com.openlibing.business.controller;


import com.openlibing.business.service.SafeScanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Description: 安全扫描
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
@RestController
@RequestMapping("/virusScan")
public class SafeScanController {

    @Autowired
    private SafeScanService virusScanService;

}
