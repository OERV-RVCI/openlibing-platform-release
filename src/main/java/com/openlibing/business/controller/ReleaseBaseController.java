package com.openlibing.business.controller;


import com.openlibing.business.service.ReleaseBaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Description: 发布基础功能
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
@RestController
@RequestMapping("/base")
public class ReleaseBaseController {

    @Autowired
    private ReleaseBaseService releaseBaseService;

}
