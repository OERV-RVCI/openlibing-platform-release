package com.openlibing.platformrelease.openeuler.controller;

import com.openlibing.platformrelease.openeuler.delegate.LtssafescanDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewRoundScanModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/publish/ltsSafeScan")
public class LtssafescanController {

    @Autowired
    private LtssafescanDelegate userLtssafescanDelegate;

    @RequestMapping(value = "/addRoundScan",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse addRoundScan(@RequestBody LtsReviewRoundScanModel ltsReviewRoundScanModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtssafescanDelegate.addRoundScan(ltsReviewRoundScanModel, userId);
    }


    @RequestMapping(value = "/deleteRoundScan",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse deleteRoundScan( @RequestParam(value = "roundId", required = true) String roundId, @RequestParam(value = "userId", required = true) String userId){

        return userLtssafescanDelegate.deleteRoundScan(roundId, userId);
    }


    @RequestMapping(value = "/executeScanTask",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse executeScanTask( @RequestParam(value = "userId", required = true) String userId, @RequestParam(value = "scanTaskId", required = false) String scanTaskId){

        return userLtssafescanDelegate.executeScanTask(userId, scanTaskId);
    }


    @RequestMapping(value = "/queryRoundScanDetails",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse queryRoundScanDetails( @RequestParam(value = "roundId", required = true) String roundId, @RequestParam(value = "userId", required = true) String userId){

        return userLtssafescanDelegate.queryRoundScanDetails(roundId, userId);
    }

}
