package com.openlibing.platformrelease.openeuler.controller;

import com.openlibing.platformrelease.openeuler.delegate.ManyframeworkreleaseDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/publish/manyframeworkrelease")
public class ManyframeworkreleaseController {

    @Autowired
    private ManyframeworkreleaseDelegate userManyframeworkreleaseDelegate;

    @RequestMapping(value = "/addManyFrameworkReviews",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse addManyFrameworkReviews(@RequestBody ManyFrameworkReviewsVoModel manyFrameworkReviewsVoModel, @RequestParam(value = "userId", required = true) String userId){

        return userManyframeworkreleaseDelegate.addManyFrameworkReviews(manyFrameworkReviewsVoModel, userId);
    }


    @RequestMapping(value = "/deleteManyFrameworkReviews",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse deleteManyFrameworkReviews( @RequestParam(value = "ids", required = true) String ids, @RequestParam(value = "userId", required = true) String userId){

        return userManyframeworkreleaseDelegate.deleteManyFrameworkReviews(ids, userId);
    }


    @RequestMapping(value = "/operateTestingRepo",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse operateTestingRepo(@RequestBody ManyFrameworkJenkinsQuery manyFrameworkJenkinsQuery, @RequestParam(value = "userId", required = true) String userId){

        return userManyframeworkreleaseDelegate.operateTestingRepo(manyFrameworkJenkinsQuery, userId);
    }


    @RequestMapping(value = "/queryCveAndBugfix",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse queryCveAndBugfix( @RequestBody ManyFrameworkCveAndBugfixModel manyFrameworkCveAndBugfixModel){

        return userManyframeworkreleaseDelegate.queryCveAndBugfix(manyFrameworkCveAndBugfixModel);
    }


    @RequestMapping(value = "/queryCveAndBugfixHeader",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse queryCveAndBugfixHeader(@RequestBody ManyFrameworkCveAndBugfixHeaderModel queryModel, @RequestParam(value = "userId", required = true) String userId){

        return userManyframeworkreleaseDelegate.queryCveAndBugfixHeader(queryModel, userId);
    }


    @RequestMapping(value = "/queryManyFrameworkReviewsDetail",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse queryManyFrameworkReviewsDetail( @RequestParam(value = "id", required = true) String id, @RequestParam(value = "userId", required = true) String userId){

        return userManyframeworkreleaseDelegate.queryManyFrameworkReviewsDetail(id, userId);
    }


    @RequestMapping(value = "/queryManyFrameworkReviewsList",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse queryManyFrameworkReviewsList(@RequestBody ManyFrameworkReviewsQueryModel queryModel, @RequestParam(value = "userId", required = true) String userId){

        return userManyframeworkreleaseDelegate.queryManyFrameworkReviewsList(queryModel, userId);
    }


    @RequestMapping(value = "/releaseDecision",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse releaseDecision( @RequestBody ReleaseDecisionQuery releaseDecisionQuery, @RequestParam(value = "userId", required = true) String userId){

        return userManyframeworkreleaseDelegate.releaseDecision(releaseDecisionQuery, userId);
    }


    @RequestMapping(value = "/releaseSafeNotice",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse releaseSafeNotice( @RequestParam(value = "manyFrameworkReviewId", required = true) String manyFrameworkReviewId, @RequestParam(value = "userId", required = true) String userId){

        return userManyframeworkreleaseDelegate.releaseSafeNotice(manyFrameworkReviewId, userId);
    }


    @RequestMapping(value = "/releaseSoftware",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse releaseSoftware( @RequestParam(value = "manyFrameworkReviewId", required = true) String manyFrameworkReviewId, @RequestParam(value = "userId", required = true) String userId){

        return userManyframeworkreleaseDelegate.releaseSoftware(manyFrameworkReviewId, userId);
    }


    @RequestMapping(value = "/saveCveAndBugfix",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse saveCveAndBugfix( @RequestBody SaveCveAndBugfixModel saveCveAndBugfixModel, @RequestParam(value = "userId", required = true) String userId){

        return userManyframeworkreleaseDelegate.saveCveAndBugfix(saveCveAndBugfixModel, userId);
    }


    @RequestMapping(value = "/updateManyFrameworkReviews",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse updateManyFrameworkReviews( @RequestBody ManyFrameworkReviewsVoModel manyFrameworkReviewsVoModel, @RequestParam(value = "userId", required = true) String userId){

        return userManyframeworkreleaseDelegate.updateManyFrameworkReviews(manyFrameworkReviewsVoModel, userId);
    }


    @RequestMapping(value = "/updateSourceCode",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse updateSourceCode( @RequestParam(value = "manyFrameworkReviewId", required = true) String manyFrameworkReviewId, @RequestParam(value = "userId", required = true) String userId){

        return userManyframeworkreleaseDelegate.updateSourceCode(manyFrameworkReviewId, userId);
    }

}
