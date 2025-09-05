package com.openlibing.platformrelease.openeuler.controller;

import com.openlibing.platformrelease.openeuler.delegate.PublishreviewDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/publish/review")
public class PublishreviewController {

    @Autowired
    private PublishreviewDelegate userPublishreviewDelegate;

    @RequestMapping(value = "/addPublishReviewField",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.PUT)
    public MultiResponse addPublishReviewField( @RequestBody ReviewFieldWriteModel fieldModel){

        return userPublishreviewDelegate.addPublishReviewField(fieldModel);
    }


    @RequestMapping(value = "/addPublishReviewFieldItem",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse addPublishReviewFieldItem( @RequestBody ReviewFieldItemWriteModel itemModel){

        return userPublishreviewDelegate.addPublishReviewFieldItem(itemModel);
    }


    @RequestMapping(value = "/addReview",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse addReview(@RequestBody ReviewItemModel reviewItemModel, @RequestParam(value = "userId", required = true) String userId){

        return userPublishreviewDelegate.addReview(reviewItemModel, userId);
    }


    @RequestMapping(value = "/arbitrateReview",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse arbitrateReview( @RequestParam(value = "userId", required = true) String userId, @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "arbitrationOpinion", required = true) String arbitrationOpinion){

        return userPublishreviewDelegate.arbitrateReview(userId, reviewId, arbitrationOpinion);
    }


    @RequestMapping(value = "/deleteFieldItem",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse deleteFieldItem( @RequestParam(value = "fieldItemId", required = true) String fieldItemId){

        return userPublishreviewDelegate.deleteFieldItem(fieldItemId);
    }


    @RequestMapping(value = "/deletePublishReviewField/{fieldId}",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.DELETE)
    public MultiResponse deletePublishReviewField( @PathVariable("fieldId") String fieldId){

        return userPublishreviewDelegate.deletePublishReviewField(fieldId);
    }


    @RequestMapping(value = "/deleteReviewByReviewId",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse deleteReviewByReviewId( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "projectId", required = true) String projectId, @RequestParam(value = "userId", required = true) String userId){

        return userPublishreviewDelegate.deleteReviewByReviewId(reviewId, projectId, userId);
    }


    @RequestMapping(value = "/getFieldItemByVersionTypeAndProjectId",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse getFieldItemByVersionTypeAndProjectId( @RequestParam(value = "versionType", required = true) String versionType, @RequestParam(value = "projectId", required = true) String projectId){

        return userPublishreviewDelegate.getFieldItemByVersionTypeAndProjectId(versionType, projectId);
    }


    @RequestMapping(value = "/getPublishFiles/{projectId}",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse getPublishFiles(@RequestBody FileFromRepoModel fileFromRepoModel, @PathVariable("projectId") String projectId){

        return userPublishreviewDelegate.getPublishFiles(fileFromRepoModel, projectId);
    }


    @RequestMapping(value = "/getPublishReviewField/{projectId}",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.GET)
    public MultiResponse getPublishReviewField( @PathVariable("projectId") String projectId){

        return userPublishreviewDelegate.getPublishReviewField(projectId);
    }


    @RequestMapping(value = "/getPublishReviewFieldItems",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse getPublishReviewFieldItems( @RequestBody ReviewFieldItemWriteModel queryInfo){

        return userPublishreviewDelegate.getPublishReviewFieldItems(queryInfo);
    }


    @RequestMapping(value = "/getReviewByReviewId",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse getReviewByReviewId( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId){

        return userPublishreviewDelegate.getReviewByReviewId(reviewId, userId);
    }


    @RequestMapping(value = "/getReviewExperts",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse getReviewExperts( @RequestParam(value = "projectName", required = true) String projectName){

        return userPublishreviewDelegate.getReviewExperts(projectName);
    }


    @RequestMapping(value = "/getReviews",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse getReviews( @RequestParam(value = "userId", required = true) String userId, @RequestBody ReviewInfoModel reviewItemModel){

        return userPublishreviewDelegate.getReviews(userId, reviewItemModel);
    }


    @RequestMapping(value = "/getToPublishFiles",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse getToPublishFiles( @RequestBody ReviewItemModel reviewItemModel){

        return userPublishreviewDelegate.getToPublishFiles(reviewItemModel);
    }


    @RequestMapping(value = "/issuanceReview",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse issuanceReview( @RequestParam(value = "userId", required = true) String userId, @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "status", required = true) String status){

        return userPublishreviewDelegate.issuanceReview(userId, reviewId, status);
    }


    @RequestMapping(value = "/modifyPublishReviewField",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse modifyPublishReviewField( @RequestBody ReviewFieldWriteModel fieldModel){

        return userPublishreviewDelegate.modifyPublishReviewField(fieldModel);
    }


    @RequestMapping(value = "/modifyPublishReviewFieldItem",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse modifyPublishReviewFieldItem( @RequestBody ReviewFieldItemWriteModel itemModel){

        return userPublishreviewDelegate.modifyPublishReviewFieldItem(itemModel);
    }


    @RequestMapping(value = "/modifyReview",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse modifyReview( @RequestBody ReviewItemModel reviewItemModel, @RequestParam(value = "userId", required = false) String userId){

        return userPublishreviewDelegate.modifyReview(reviewItemModel, userId);
    }


    @RequestMapping(value = "/queryCveAndBugfix",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse queryCveAndBugfix( @RequestBody CveAndBugfixModel cveAndBugfixModel){

        return userPublishreviewDelegate.queryCveAndBugfix(cveAndBugfixModel);
    }


    @RequestMapping(value = "/queryCveAndBugfixHeader",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse queryCveAndBugfixHeader( @RequestBody CveAndBugfixListHeaderModel queryModel, @RequestParam(value = "userId", required = true) String userId){

        return userPublishreviewDelegate.queryCveAndBugfixHeader(queryModel, userId);
    }


    @RequestMapping(value = "/queryPublishReviewCount",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse queryPublishReviewCount( @RequestParam(value = "userId", required = true) String userId){

        return userPublishreviewDelegate.queryPublishReviewCount(userId);
    }


    @RequestMapping(value = "/queryReviewHistory",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.GET)
    public MultiResponse queryReviewHistory( @RequestParam(value = "reviewId", required = true) String reviewId){

        return userPublishreviewDelegate.queryReviewHistory(reviewId);
    }


    @RequestMapping(value = "/queryRoleInformation",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse queryRoleInformation( @RequestParam(value = "userId", required = true) String userId, @RequestParam(value = "projectName", required = true) String projectName){

        return userPublishreviewDelegate.queryRoleInformation(userId, projectName);
    }


    @RequestMapping(value = "/synchronous/reviewTask/toWorkingPlatform",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse toWorkingPlatform( @RequestParam(value = "userId", required = true) String userId, @RequestBody ReviewTaskToWorkingPlatformModel reviewTaskToWorkingPlatformModel){

        return userPublishreviewDelegate.toWorkingPlatform(userId, reviewTaskToWorkingPlatformModel);
    }


    @RequestMapping(value = "/updateReviewFieldInReview",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse updateReviewFieldInReview( @RequestBody ReviewItemModel reviewItem){

        return userPublishreviewDelegate.updateReviewFieldInReview(reviewItem);
    }

}
