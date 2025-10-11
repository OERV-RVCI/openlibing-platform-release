package com.openlibing.platformrelease.openeuler.controller;

import com.openlibing.platformrelease.openeuler.delegate.PlatformboardDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.PlatformBoardQueryModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/publish/platformBoard")
public class PlatformboardController {

    @Autowired
    private PlatformboardDelegate platformboardDelegate;

    /**
     * 发布视图-发布情况概览
     *
     * @param queryModel 查询参数
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/queryPlatformCveOrBugfixSumList", method = RequestMethod.POST)
    public MultiResponse queryPlatformCveOrBugfixSumList(@RequestBody @Validated PlatformBoardQueryModel queryModel, @RequestParam(value = "userId", required = true) String userId){

        return platformboardDelegate.queryPlatformCveOrBugfixSumList(queryModel, userId);
    }

    /**
     * 发布视图-高危漏洞修复概览
     *
     * @param queryModel 查询参数
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/queryBugFixesList", method = RequestMethod.POST)
    public MultiResponse queryBugFixesList(@RequestBody @Validated PlatformBoardQueryModel queryModel, @RequestParam(value = "userId", required = true) String userId){

        return platformboardDelegate.queryBugFixesList(queryModel, userId);
    }

    /**
     * 发布视图-缺陷修复各sig占比
     *
     * @param queryModel 查询参数
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/querySigProportionList", method = RequestMethod.POST)
    public MultiResponse querySigProportionList( @RequestBody @Validated PlatformBoardQueryModel queryModel, @RequestParam(value = "userId", required = true) String userId){

        return platformboardDelegate.querySigProportionList(queryModel, userId);
    }

}
