package com.openlibing.business.controller;


import com.openlibing.business.service.ReleaseConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Description: 发布配置
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
@RestController
@RequestMapping("/release/config")
public class ReleaseConfigController {

    @Autowired
    private ReleaseConfigService releaseConfigService;


}
