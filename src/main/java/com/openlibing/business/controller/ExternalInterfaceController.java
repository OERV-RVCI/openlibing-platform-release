package com.openlibing.business.controller;


import com.openlibing.business.service.ExternalInterfaceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Description: 外部接口
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
@RestController
@RequestMapping("/externalInterface")
public class ExternalInterfaceController {

    @Autowired
    private ExternalInterfaceService externalInterfaceService;

}
