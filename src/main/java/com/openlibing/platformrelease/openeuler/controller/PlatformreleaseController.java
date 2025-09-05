package com.openlibing.platformrelease.openeuler.controller;

import com.openlibing.platformrelease.openeuler.delegate.PlatformreleaseDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.CommentAndHistoryModel;
import com.openlibing.platformrelease.openeuler.entity.model.ExecuteTagModel;
import com.openlibing.platformrelease.openeuler.entity.model.JenkinsParamQuery;
import com.openlibing.platformrelease.openeuler.entity.model.TransferTestEmailModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/publish/platformRelease")
public class PlatformreleaseController {

    @Autowired
    private PlatformreleaseDelegate userPlatformreleaseDelegate;

    @RequestMapping(value = "/collectBugfix",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse collectBugfix( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.collectBugfix(reviewId, userId);
    }


    @RequestMapping(value = "/confirmCveNotice",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse confirmCveNotice( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId){

        return userPlatformreleaseDelegate.confirmCveNotice(reviewId, userId);
    }


    @RequestMapping(value = "/executeFileArchive",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse executeFileArchive( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.executeFileArchive(reviewId, userId);
    }


    @RequestMapping(value = "/executeSbom",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse executeSbom( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.executeSbom(reviewId, userId);
    }


    @RequestMapping(value = "/executeSbomResult",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse executeSbomResult( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.executeSbomResult(reviewId, userId);
    }


    @RequestMapping(value = "/executeTag",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse executeTag(@RequestBody ExecuteTagModel executeTagModel, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.executeTag(executeTagModel, userId);
    }


    @RequestMapping(value = "/fileArchive",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse fileArchive( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.fileArchive(reviewId, userId);
    }


    @RequestMapping(value = "/generateBugfixNotice",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse generateBugfixNotice( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.generateBugfixNotice(reviewId, userId);
    }


    @RequestMapping(value = "/generateIssueByPr",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse generateIssueByPr( @RequestParam(value = "prUrl", required = true) String prUrl){

        return userPlatformreleaseDelegate.generateIssueByPr(prUrl);
    }


    @RequestMapping(value = "/generateNotice",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse generateNotice( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.generateNotice(reviewId, userId);
    }


    @RequestMapping(value = "/getReleaseEmail",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.GET)
    public MultiResponse getReleaseEmail( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId){

        return userPlatformreleaseDelegate.getReleaseEmail(reviewId, userId);
    }


    @RequestMapping(value = "/getTransferTestEmail",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.GET)
    public MultiResponse getTransferTestEmail( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId){

        return userPlatformreleaseDelegate.getTransferTestEmail(reviewId, userId);
    }


    @RequestMapping(value = "/publicityIssueAddress",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse publicityIssueAddress( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.publicityIssueAddress(reviewId, userId);
    }


    @RequestMapping(value = "/publishArchive",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse publishArchive( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.publishArchive(reviewId, userId);
    }


    @RequestMapping(value = "/publishArchiveResult",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse publishArchiveResult( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.publishArchiveResult(reviewId, userId);
    }


    @RequestMapping(value = "/releaseNotice",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse releaseNotice( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.releaseNotice(reviewId, userId);
    }


    @RequestMapping(value = "/releaseToolsSoftware",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse releaseToolsSoftware(@RequestBody JenkinsParamQuery jenkinsParamQuery, @RequestParam(value = "userId", required = true) String userId){

        return userPlatformreleaseDelegate.releaseToolsSoftware(jenkinsParamQuery, userId);
    }


    @RequestMapping(value = "/sendReleaseEmail",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse sendReleaseEmail(@RequestBody TransferTestEmailModel transferTestEmailModel, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.sendReleaseEmail(transferTestEmailModel, userId);
    }


    @RequestMapping(value = "/sendTransferTestEmail",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse sendTransferTestEmail( @RequestBody TransferTestEmailModel transferTestEmailModel, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.sendTransferTestEmail(transferTestEmailModel, userId);
    }


    @RequestMapping(value = "/startModule",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse startModule( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.startModule(reviewId, userId);
    }


    @RequestMapping(value = "/updateNoticeStatus",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse updateNoticeStatus( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.updateNoticeStatus(reviewId, userId);
    }


    @RequestMapping(value = "/updateReviewComment",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse updateReviewComment(@RequestBody CommentAndHistoryModel reviewCommentModel, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.updateReviewComment(reviewCommentModel, userId);
    }


    @RequestMapping(value = "/updateSourceCode",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse updateSourceCode( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId){

        return userPlatformreleaseDelegate.updateSourceCode(reviewId, userId);
    }


    @RequestMapping(value = "/verifySignature",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse verifySignature( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.verifySignature(reviewId, userId);
    }


    @RequestMapping(value = "/verifySignatureResult",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse verifySignatureResult( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId, @RequestParam(value = "status", required = false) String status){

        return userPlatformreleaseDelegate.verifySignatureResult(reviewId, userId, status);
    }

}
