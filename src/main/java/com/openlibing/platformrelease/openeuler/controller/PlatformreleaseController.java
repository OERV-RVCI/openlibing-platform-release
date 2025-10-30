package com.openlibing.platformrelease.openeuler.controller;

import com.openlibing.platformrelease.openeuler.delegate.PlatformreleaseDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.CommentAndHistoryModel;
import com.openlibing.platformrelease.openeuler.entity.model.ExecuteTagModel;
import com.openlibing.platformrelease.openeuler.entity.model.JenkinsParamQuery;
import com.openlibing.platformrelease.openeuler.entity.model.TransferTestEmailModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/publish/platformRelease")
public class PlatformreleaseController {

    @Autowired
    private PlatformreleaseDelegate userPlatformreleaseDelegate;

    /**
     * update发布流程-收集CVE
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/startModule", method = RequestMethod.POST)
    public MultiResponse startModule( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.startModule(reviewId, userId);
    }

    /**
     * update发布流程-收集Bugfix
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/collectBugfix", method = RequestMethod.POST)
    public MultiResponse collectBugfix( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.collectBugfix(reviewId, userId);
    }

    /**
     * update发布流程-通过PR生成Issue
     *
     * @param prUrl PR地址
     * @return issueID
     */
    @RequestMapping(value = "/generateIssueByPr", method = RequestMethod.POST)
    public MultiResponse generateIssueByPr( @RequestParam(value = "prUrl", required = true) String prUrl, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.generateIssueByPr(prUrl, userId);
    }

    /**
     * update发布流程-同步到公示链接
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/publicityIssueAddress", method = RequestMethod.POST)
    public MultiResponse publicityIssueAddress( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.publicityIssueAddress(reviewId, userId);
    }

    /**
     * update发布流程-获取转测邮件
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/getTransferTestEmail", method = RequestMethod.GET)
    public MultiResponse getTransferTestEmail( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId){

        return userPlatformreleaseDelegate.getTransferTestEmail(reviewId, userId);
    }

    /**
     * update发布流程-发送转测邮件
     *
     * @param transferTestEmailModel 邮件参数
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/sendTransferTestEmail", method = RequestMethod.POST)
    public MultiResponse sendTransferTestEmail(@RequestBody @Validated TransferTestEmailModel transferTestEmailModel, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.sendTransferTestEmail(transferTestEmailModel, userId);
    }

    /**
     * update发布流程-验签
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/verifySignature", method = RequestMethod.POST)
    public MultiResponse verifySignature( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.verifySignature(reviewId, userId);
    }

    /**
     * update发布流程-查询验签
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @param status 状态
     * @return MultiResponse
     */
    @RequestMapping(value = "/verifySignatureResult", method = RequestMethod.POST)
    public MultiResponse verifySignatureResult( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId, @RequestParam(value = "status", required = false) String status){

        return userPlatformreleaseDelegate.verifySignatureResult(reviewId, userId, status);
    }

    /**
     * update发布流程-sbom扫描
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/executeSbom", method = RequestMethod.POST)
    public MultiResponse executeSbom( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.executeSbom(reviewId, userId);
    }

    /**
     * update发布流程-查询sbom扫描
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/executeSbomResult", method = RequestMethod.POST)
    public MultiResponse executeSbomResult( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.executeSbomResult(reviewId, userId);
    }

    /**
     * update发布流程-评审
     *
     * @param reviewCommentModel 评审参数
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/updateReviewComment", method = RequestMethod.POST)
    public MultiResponse updateReviewComment(@RequestBody CommentAndHistoryModel reviewCommentModel, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.updateReviewComment(reviewCommentModel, userId);
    }

    /**
     * update发布流程-发布软件包
     *
     * @param jenkinsParamQuery 参数
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/releaseToolsSoftware", method = RequestMethod.POST)
    public MultiResponse releaseToolsSoftware(@RequestBody JenkinsParamQuery jenkinsParamQuery, @RequestParam(value = "userId", required = true) String userId){

        return userPlatformreleaseDelegate.releaseToolsSoftware(jenkinsParamQuery, userId);
    }

    /**
     * update发布流程-执行Tag
     *
     * @param executeTagModel 参数
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/executeTag", method = RequestMethod.POST)
    public MultiResponse executeTag(@RequestBody ExecuteTagModel executeTagModel, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.executeTag(executeTagModel, userId);
    }

    /**
     * update发布流程-生成CVE公告
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/generateNotice", method = RequestMethod.POST)
    public MultiResponse generateNotice( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.generateNotice(reviewId, userId);
    }

    /**
     * update发布流程-生成缺陷公告
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/generateBugfixNotice", method = RequestMethod.POST)
    public MultiResponse generateBugfixNotice( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.generateBugfixNotice(reviewId, userId);
    }

    /**
     * update发布流程-确认CVE公告
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/confirmCveNotice", method = RequestMethod.POST)
    public MultiResponse confirmCveNotice( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId){

        return userPlatformreleaseDelegate.confirmCveNotice(reviewId, userId);
    }

    /**
     * update发布流程-发布公告
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/releaseNotice", method = RequestMethod.POST)
    public MultiResponse releaseNotice( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.releaseNotice(reviewId, userId);
    }

    /**
     * update发布流程-CVRF转化CSAF
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/fileArchive", method = RequestMethod.POST)
    public MultiResponse fileArchive( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.fileArchive(reviewId, userId);
    }

    /**
     * update发布流程-文件归档
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/executeFileArchive", method = RequestMethod.POST)
    public MultiResponse executeFileArchive( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.executeFileArchive(reviewId, userId);
    }

    /**
     * update发布流程-发布归档
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/publishArchive", method = RequestMethod.POST)
    public MultiResponse publishArchive( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.publishArchive(reviewId, userId);
    }

    /**
     * update发布流程-查询发布归档
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/publishArchiveResult", method = RequestMethod.POST)
    public MultiResponse publishArchiveResult( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.publishArchiveResult(reviewId, userId);
    }

    /**
     * update发布流程-更新发布公告状态
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/updateNoticeStatus", method = RequestMethod.POST)
    public MultiResponse updateNoticeStatus( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.updateNoticeStatus(reviewId, userId);
    }

    /**
     * update发布流程-更新转测源码包
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/updateSourceCode", method = RequestMethod.POST)
    public MultiResponse updateSourceCode( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId){

        return userPlatformreleaseDelegate.updateSourceCode(reviewId, userId);
    }

    /**
     * update发布流程-获取发布邮件
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/getReleaseEmail", method = RequestMethod.GET)
    public MultiResponse getReleaseEmail( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId){

        return userPlatformreleaseDelegate.getReleaseEmail(reviewId, userId);
    }

    /**
     * update发布流程-发送发布邮件
     *
     * @param transferTestEmailModel 发送邮件参数
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/sendReleaseEmail", method = RequestMethod.POST)
    public MultiResponse sendReleaseEmail(@RequestBody  @Validated TransferTestEmailModel transferTestEmailModel, @RequestParam(value = "userId", required = false) String userId){

        return userPlatformreleaseDelegate.sendReleaseEmail(transferTestEmailModel, userId);
    }

}
