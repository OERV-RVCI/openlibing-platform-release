package com.openlibing.platformrelease.openeuler.controller;

import com.openlibing.platformrelease.openeuler.delegate.LtsconfigDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsIssueOwnerModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewItemHistoryModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.QueryLtsIssueOwnerModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/publish/ltsConfig")
public class LtsconfigController {

    @Autowired
    private LtsconfigDelegate userLtsconfigDelegate;

    @RequestMapping(value = "/addLtsIssueOwner",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse addLtsIssueOwner(@RequestBody LtsIssueOwnerModel ltsIssueOwnerModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsconfigDelegate.addLtsIssueOwner(ltsIssueOwnerModel, userId);
    }


    @RequestMapping(value = "/deleteIssueOwnerInfoById",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse deleteIssueOwnerInfoById( @RequestParam(value = "id", required = true) String id, @RequestParam(value = "userId", required = true) String userId){

        return userLtsconfigDelegate.deleteIssueOwnerInfoById(id, userId);
    }


    @RequestMapping(value = "/getLtsIssueOwnerList",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse getLtsIssueOwnerList(@RequestBody QueryLtsIssueOwnerModel queryLtsIssueOwnerModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsconfigDelegate.getLtsIssueOwnerList(queryLtsIssueOwnerModel, userId);
    }


    @RequestMapping(value = "/manualSyncIssueOwnerList",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse manualSyncIssueOwnerList(){

        return userLtsconfigDelegate.manualSyncIssueOwnerList();
    }


    @RequestMapping(value = "/modifyLtsIssueOwner",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse modifyLtsIssueOwner( @RequestBody LtsIssueOwnerModel ltsIssueOwnerModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsconfigDelegate.modifyLtsIssueOwner(ltsIssueOwnerModel, userId);
    }


    @RequestMapping(value = "/queryLtsReviewItemHistory",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse queryLtsReviewItemHistory(@RequestBody LtsReviewItemHistoryModel ltsReviewItemHistoryModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsconfigDelegate.queryLtsReviewItemHistory(ltsReviewItemHistoryModel, userId);
    }


    @RequestMapping(value = "/scheduledSyncIssueOwnerList",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse scheduledSyncIssueOwnerList(){

        return userLtsconfigDelegate.scheduledSyncIssueOwnerList();
    }

}
