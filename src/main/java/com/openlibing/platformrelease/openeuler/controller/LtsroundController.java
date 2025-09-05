package com.openlibing.platformrelease.openeuler.controller;

import com.openlibing.platformrelease.openeuler.delegate.LtsroundDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.LtsTransferTestEmailModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.ApprovalInfoModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewRoundModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.ProblemSolveListHeaderModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.QueryProblemSolveModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/publish/ltsRound")
public class LtsroundController {

    @Autowired
    private LtsroundDelegate userLtsroundDelegate;

    @RequestMapping(value = "/addRound",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse addRound(@RequestBody LtsReviewRoundModel ltsReviewRoundModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsroundDelegate.addRound(ltsReviewRoundModel, userId);
    }


    @RequestMapping(value = "/approvalReviewFieldItem",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse approvalReviewFieldItem(@RequestBody ApprovalInfoModel approvalInfo, @RequestParam(value = "userId", required = true) String userId){

        return userLtsroundDelegate.approvalReviewFieldItem(approvalInfo, userId);
    }


    @RequestMapping(value = "/approvalReviewRound",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse approvalReviewRound( @RequestBody ApprovalInfoModel approvalInfo, @RequestParam(value = "userId", required = true) String userId){

        return userLtsroundDelegate.approvalReviewRound(approvalInfo, userId);
    }


    @RequestMapping(value = "/deleteRound",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse deleteRound( @RequestParam(value = "roundId", required = true) String roundId, @RequestParam(value = "userId", required = true) String userId){

        return userLtsroundDelegate.deleteRound(roundId, userId);
    }


    @RequestMapping(value = "/getLtsTransferTestEmail",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.GET)
    public MultiResponse getLtsTransferTestEmail( @RequestParam(value = "roundId", required = true) String roundId, @RequestParam(value = "userId", required = true) String userId){

        return userLtsroundDelegate.getLtsTransferTestEmail(roundId, userId);
    }


    @RequestMapping(value = "/queryProblemSolveList",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse queryProblemSolveList(@RequestBody QueryProblemSolveModel queryInfo, @RequestParam(value = "userId", required = true) String userId){

        return userLtsroundDelegate.queryProblemSolveList(queryInfo, userId);
    }


    @RequestMapping(value = "/queryProblemSolveListHeader",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse queryProblemSolveListHeader(@RequestBody ProblemSolveListHeaderModel queryModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsroundDelegate.queryProblemSolveListHeader(queryModel, userId);
    }


    @RequestMapping(value = "/queryProblemSolveSum",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse queryProblemSolveSum( @RequestParam(value = "roundId", required = true) String roundId, @RequestParam(value = "userId", required = true) String userId, @RequestParam(value = "domain", required = false) String domain){

        return userLtsroundDelegate.queryProblemSolveSum(roundId, userId, domain);
    }


    @RequestMapping(value = "/queryRoundField",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse queryReviewField( @RequestParam(value = "userId", required = true) String userId, @RequestParam(value = "roundId", required = false) String roundId){

        return userLtsroundDelegate.queryReviewField(userId, roundId);
    }


    @RequestMapping(value = "/queryRoundDetail",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse queryRoundDetail( @RequestParam(value = "roundId", required = true) String roundId, @RequestParam(value = "userId", required = true) String userId){

        return userLtsroundDelegate.queryRoundDetail(roundId, userId);
    }


    @RequestMapping(value = "/queryRoundList",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse queryRoundList( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId){

        return userLtsroundDelegate.queryRoundList(reviewId, userId);
    }


    @RequestMapping(value = "/queryRoundMilestoneList",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse queryRoundMilestoneList( @RequestBody QueryProblemSolveModel queryInfo, @RequestParam(value = "userId", required = true) String userId){

        return userLtsroundDelegate.queryRoundMilestoneList(queryInfo, userId);
    }


    @RequestMapping(value = "/queryRoundName",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse queryRoundName( @RequestParam(value = "userId", required = true) String userId){

        return userLtsroundDelegate.queryRoundName(userId);
    }


    @RequestMapping(value = "/sendLtsTransferTestEmail",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse sendLtsTransferTestEmail(@RequestBody LtsTransferTestEmailModel ltsTransferTestEmailModel, @RequestParam(value = "userId", required = false) String userId){

        return userLtsroundDelegate.sendLtsTransferTestEmail(ltsTransferTestEmailModel, userId);
    }


    @RequestMapping(value = "/updateRound",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse updateRound( @RequestBody LtsReviewRoundModel ltsReviewRoundModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsroundDelegate.updateRound(ltsReviewRoundModel, userId);
    }

}
