package com.openlibing.platformrelease.openeuler.controller;

import com.openlibing.platformrelease.openeuler.delegate.OpeneulerjenkinsDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.BatchModifyCveOrBugfixOperationsModel;
import com.openlibing.platformrelease.openeuler.entity.model.JenkinsParamQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/publish/jenkins")
public class OpeneulerjenkinsController {

    @Autowired
    private OpeneulerjenkinsDelegate userOpeneulerjenkinsDelegate;

    /**
     * update发布流程-定时查询cve列表
     *
     * @param reviewId 评审单id
     * @return MultiResponse
     */
    @RequestMapping(value = "/scheduledQueryCveList", method = RequestMethod.POST)
    public MultiResponse scheduledQueryCveList( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId){

        return userOpeneulerjenkinsDelegate.scheduledQueryCveList(reviewId);
    }

    /**
     * update发布流程-查询待发布的软件包列表
     *
     * @param reviewId 评审单ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/querySoftwareList", method = RequestMethod.GET)
    public MultiResponse querySoftwareList( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId){

        return userOpeneulerjenkinsDelegate.querySoftwareList(reviewId);
    }

    /**
     * update发布流程-手动添加cve/bugfix
     *
     * @param userId 用户id
     * @param operateType 操作类型
     * @param reviewId  评审单id
     * @param issuePr issuePr
     * @param issueId issueId
     * @return MultiResponse
     */
    @RequestMapping(value = "/addCveOrBugfix", method = RequestMethod.POST)
    public MultiResponse addCveOrBugfix( @RequestParam(value = "userId", required = true) String userId, @RequestParam(value = "operateType", required = true) String operateType, @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "issuePr", required = true) String issuePr, @RequestParam(value = "issueId", required = true) String issueId){

        return userOpeneulerjenkinsDelegate.addCveOrBugfix(userId, operateType, reviewId, issuePr, issueId);
    }

    /**
     * update发布流程-批量接受/拒绝issue
     *
     * @param queryInfo 查询参数
     * @param userId 用户id
     * @return MultiResponse
     */
    @RequestMapping(value = "/batchModifyCveOrBugfixOperations", method = RequestMethod.POST)
    public MultiResponse batchModifyCveOrBugfixOperations(@RequestBody @Validated BatchModifyCveOrBugfixOperationsModel queryInfo, @RequestParam(value = "userId", required = true) String userId){

        return userOpeneulerjenkinsDelegate.batchModifyCveOrBugfixOperations(queryInfo, userId);
    }

    /**
     * update发布流程-需求基线
     *
     * @param reviewId 评审单ID
     * @param userId 用户id
     * @return MultiResponse
     */
    @RequestMapping(value = "/checkBaseline", method = RequestMethod.POST)
    public MultiResponse checkBaseline( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId){

        return userOpeneulerjenkinsDelegate.checkBaseline(reviewId, userId);
    }

    /**
     * update发布流程-版本检查
     *
     * @param jenkinsParamQuery 查询参数
     * @param userId 用户id
     * @return MultiResponse
     */
    @RequestMapping(value = "/checkVersions", method = RequestMethod.POST)
    public MultiResponse checkVersions(@RequestBody JenkinsParamQuery jenkinsParamQuery, @RequestParam(value = "userId", required = true) String userId){

        return userOpeneulerjenkinsDelegate.checkVersions(jenkinsParamQuery, userId);
    }

    /**
     * update发布流程-定时查询版本检查
     *
     * @param reviewId 评审单ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/scheduledQueryCheckVersionsResult", method = RequestMethod.POST)
    public MultiResponse scheduledQueryCheckVersionsResult( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId){

        return userOpeneulerjenkinsDelegate.scheduledQueryCheckVersionsResult(reviewId);
    }

    /**
     * update发布流程-手动修改版本状态
     *
     * @param issueUrl issueUrl
     * @param reviewId 评审单ID
     * @param status 状态
     * @param userId 用户id
     * @return MultiResponse
     */
    @RequestMapping(value = "/updateVersionStatus", method = RequestMethod.POST)
    public MultiResponse updateVersionStatus(@RequestParam(value = "issueUrl", required = true) String issueUrl,
        @RequestParam(value = "reviewId", required = true) String reviewId,
        @RequestParam(value = "status", required = true) String status,
        @RequestParam(value = "userId", required = true) String userId) {

        return userOpeneulerjenkinsDelegate.updateVersionStatus(issueUrl, reviewId, status, userId);
    }

    /**
     * update发布流程-导入测试repo
     *
     * @param jenkinsParamQuery 查询参数
     * @param userId 用户id
     * @return MultiResponse
     */
    @RequestMapping(value = "/operateTestingRepo", method = RequestMethod.POST)
    public MultiResponse operateTestingRepo( @RequestBody JenkinsParamQuery jenkinsParamQuery, @RequestParam(value = "userId", required = true) String userId){

        return userOpeneulerjenkinsDelegate.operateTestingRepo(jenkinsParamQuery, userId);
    }

    /**
     * update发布流程-定时查询导入测试repo
     *
     * @param reviewId 评审单ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/scheduledTestRepoResult", method = RequestMethod.POST)
    public MultiResponse scheduledTestRepoResult( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId){

        return userOpeneulerjenkinsDelegate.scheduledTestRepoResult(reviewId);
    }

    /**
     * update发布流程-病毒扫描
     *
     * @param reviewId 评审单ID
     * @param userId 用户id
     * @return MultiResponse
     */
    @RequestMapping(value = "/executeVirusScanning", method = RequestMethod.POST)
    public MultiResponse executeVirusScanning( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId){

        return userOpeneulerjenkinsDelegate.executeVirusScanning(reviewId, userId);
    }

    /**
     * update发布流程-定时查询病毒扫描
     *
     * @param reviewId 评审单ID
     * @param userId 用户id
     * @return MultiResponse
     */
    @RequestMapping(value = "/queryVirusScanningResult", method = RequestMethod.POST)
    public MultiResponse queryVirusScanningResult( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId){

        return userOpeneulerjenkinsDelegate.queryVirusScanningResult(reviewId, userId);
    }

    /**
     * update发布流程-查询病毒扫描详情
     *
     * @param reviewId 评审单ID
     * @param type 类型
     * @return MultiResponse
     */
    @RequestMapping(value = "/queryVirusScanDetails", method = RequestMethod.POST)
    public MultiResponse queryVirusScanDetails( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "type", required = true) String type, @RequestParam(value = "userId", required = true) String userId){

        return userOpeneulerjenkinsDelegate.queryVirusScanDetails(reviewId, type);
    }

    /**
     * update发布流程-漏洞二进制扫描
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @param userName 用户名
     * @return MultiResponse
     */
    @RequestMapping(value = "/binaryVulnerabilityScanning", method = RequestMethod.POST)
    public MultiResponse binaryVulnerabilityScanning( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId, @RequestParam(value = "userName", required = true) String userName){

        return userOpeneulerjenkinsDelegate.binaryVulnerabilityScanning(reviewId, userId, userName);
    }

    /**
     * update发布流程-查询漏洞二进制扫描
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/queryBinaryVulnerabilityScanResult", method = RequestMethod.POST)
    public MultiResponse queryBinaryVulnerabilityScanResult( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId){

        return userOpeneulerjenkinsDelegate.queryBinaryVulnerabilityScanResult(reviewId, userId);
    }

}
