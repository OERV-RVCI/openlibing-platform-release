package com.openlibing.platformrelease.openeuler.controller;

import com.openlibing.platformrelease.openeuler.delegate.PlatformboardDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.PlatformBoardQueryModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/publish/platformBoard")
public class PlatformboardController {

    @Autowired
    private PlatformboardDelegate platformboardDelegate;

    @RequestMapping(value = "/queryBugFixesList",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse queryBugFixesList(@RequestBody PlatformBoardQueryModel queryModel, @RequestParam(value = "userId", required = true) String userId){

        return platformboardDelegate.queryBugFixesList(queryModel, userId);
    }

    @RequestMapping(value = "/queryPlatformCveOrBugfixSumList",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse queryPlatformCveOrBugfixSumList( @RequestBody PlatformBoardQueryModel queryModel, @RequestParam(value = "userId", required = true) String userId){

        return platformboardDelegate.queryPlatformCveOrBugfixSumList(queryModel, userId);
    }

    @RequestMapping(value = "/querySigProportionList",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse querySigProportionList( @RequestBody PlatformBoardQueryModel queryModel, @RequestParam(value = "userId", required = true) String userId){

        return platformboardDelegate.querySigProportionList(queryModel, userId);
    }

}
