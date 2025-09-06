package com.openlibing.platformrelease.openeuler.controller;

import com.openlibing.platformrelease.openeuler.delegate.OpeneulerjenkinsDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.BatchModifyCveOrBugfixOperationsModel;
import com.openlibing.platformrelease.openeuler.entity.model.CallbackResultModel;
import com.openlibing.platformrelease.openeuler.entity.model.JenkinsParamQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/publish/jenkins")
public class OpeneulerjenkinsController {

    @Autowired
    private OpeneulerjenkinsDelegate userOpeneulerjenkinsDelegate;

    @RequestMapping(value = "/addCveOrBugfix", method = RequestMethod.POST)
    public MultiResponse addCveOrBugfix( @RequestParam(value = "userId", required = true) String userId, @RequestParam(value = "operateType", required = true) String operateType, @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "issuePr", required = true) String issuePr, @RequestParam(value = "issueId", required = true) String issueId){

        return userOpeneulerjenkinsDelegate.addCveOrBugfix(userId, operateType, reviewId, issuePr, issueId);
    }


    @RequestMapping(value = "/batchModifyCveOrBugfixOperations", method = RequestMethod.POST)
    public MultiResponse batchModifyCveOrBugfixOperations(@RequestBody BatchModifyCveOrBugfixOperationsModel queryInfo, @RequestParam(value = "userId", required = true) String userId){

        return userOpeneulerjenkinsDelegate.batchModifyCveOrBugfixOperations(queryInfo, userId);
    }


    @RequestMapping(value = "/binaryVulnerabilityScanning", method = RequestMethod.POST)
    public MultiResponse binaryVulnerabilityScanning( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId, @RequestParam(value = "userName", required = true) String userName){

        return userOpeneulerjenkinsDelegate.binaryVulnerabilityScanning(reviewId, userId, userName);
    }


    @RequestMapping(value = "/checkBaseline", method = RequestMethod.POST)
    public MultiResponse checkBaseline( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId){

        return userOpeneulerjenkinsDelegate.checkBaseline(reviewId, userId);
    }


    @RequestMapping(value = "/checkVersions", method = RequestMethod.POST)
    public MultiResponse checkVersions(@RequestBody JenkinsParamQuery jenkinsParamQuery, @RequestParam(value = "userId", required = true) String userId){

        return userOpeneulerjenkinsDelegate.checkVersions(jenkinsParamQuery, userId);
    }


    @RequestMapping(value = "/executeVirusScanning", method = RequestMethod.POST)
    public MultiResponse executeVirusScanning( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId){

        return userOpeneulerjenkinsDelegate.executeVirusScanning(reviewId, userId);
    }


    @RequestMapping(value = "/operateTestingRepo", method = RequestMethod.POST)
    public MultiResponse operateTestingRepo( @RequestBody JenkinsParamQuery jenkinsParamQuery, @RequestParam(value = "userId", required = true) String userId){

        return userOpeneulerjenkinsDelegate.operateTestingRepo(jenkinsParamQuery, userId);
    }


    @RequestMapping(value = "/queryBinaryVulnerabilityScanResult", method = RequestMethod.POST)
    public MultiResponse queryBinaryVulnerabilityScanResult( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId){

        return userOpeneulerjenkinsDelegate.queryBinaryVulnerabilityScanResult(reviewId, userId);
    }


    @RequestMapping(value = "/querySoftwareList", method = RequestMethod.GET)
    public MultiResponse querySoftwareList( @RequestParam(value = "reviewId", required = true) String reviewId){

        return userOpeneulerjenkinsDelegate.querySoftwareList(reviewId);
    }


    @RequestMapping(value = "/queryVirusScanDetails", method = RequestMethod.POST)
    public MultiResponse queryVirusScanDetails( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "type", required = true) String type){

        return userOpeneulerjenkinsDelegate.queryVirusScanDetails(reviewId, type);
    }


    @RequestMapping(value = "/queryVirusScanningResult", method = RequestMethod.POST)
    public MultiResponse queryVirusScanningResult( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId){

        return userOpeneulerjenkinsDelegate.queryVirusScanningResult(reviewId, userId);
    }


    @RequestMapping(value = "/saveJenkinsCallbackResult", method = RequestMethod.POST)
    public MultiResponse saveJenkinsCallbackResult( @RequestBody CallbackResultModel callbackResultModel){

        return userOpeneulerjenkinsDelegate.saveJenkinsCallbackResult(callbackResultModel);
    }


    @RequestMapping(value = "/scheduledQueryCheckVersionsResult", method = RequestMethod.POST)
    public MultiResponse scheduledQueryCheckVersionsResult( @RequestParam(value = "reviewId", required = true) String reviewId){

        return userOpeneulerjenkinsDelegate.scheduledQueryCheckVersionsResult(reviewId);
    }


    @RequestMapping(value = "/scheduledQueryCveList", method = RequestMethod.POST)
    public MultiResponse scheduledQueryCveList( @RequestParam(value = "reviewId", required = true) String reviewId){

        return userOpeneulerjenkinsDelegate.scheduledQueryCveList(reviewId);
    }


    @RequestMapping(value = "/scheduledTestRepoResult", method = RequestMethod.POST)
    public MultiResponse scheduledTestRepoResult( @RequestParam(value = "reviewId", required = true) String reviewId){

        return userOpeneulerjenkinsDelegate.scheduledTestRepoResult(reviewId);
    }


    @RequestMapping(value = "/updateVersionStatus", method = RequestMethod.POST)
    public MultiResponse updateVersionStatus( @RequestParam(value = "issueId", required = true) String issueId, @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "status", required = true) String status, @RequestParam(value = "userId", required = true) String userId, @RequestParam(value = "operateType", required = true) String operateType){

        return userOpeneulerjenkinsDelegate.updateVersionStatus(issueId, reviewId, status, userId, operateType);
    }

}
