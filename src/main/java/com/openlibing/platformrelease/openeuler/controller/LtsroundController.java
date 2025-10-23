package com.openlibing.platformrelease.openeuler.controller;

import com.openlibing.common.aspect.logapi.LogApi;
import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import com.openlibing.platformrelease.openeuler.delegate.LtsroundDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.LtsTransferTestEmailModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.ApprovalInfoModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewRoundModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.ProblemSolveListHeaderModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.QueryProblemSolveModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static com.openlibing.platformrelease.common.constants.OpenEulerLogOperationAndModule.*;

@RestController
@RequestMapping("/publish/ltsRound")
public class LtsroundController {

    @Autowired
    private LtsroundDelegate userLtsroundDelegate;

    /**
     * lts发布评审-查询轮次名称
     *
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/queryRoundName", method = RequestMethod.POST)
    public MultiResponse queryRoundName( @RequestParam(value = "userId", required = true) String userId){

        return userLtsroundDelegate.queryRoundName(userId);
    }

    /**
     * lts发布评审-查询轮次评审领域
     *
     * @param userId 用户ID
     * @param roundId 轮次ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/queryRoundField", method = RequestMethod.POST)
    public MultiResponse queryReviewField( @RequestParam(value = "userId", required = true) String userId, @RequestParam(value = "roundId", required = false) String roundId){

        return userLtsroundDelegate.queryReviewField(userId, roundId);
    }

    /**
     * lts发布评审-添加轮次
     *
     * @param ltsReviewRoundModel  轮次信息
     * @param userId 用户ID
     * @return MultiResponse
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_LTS_ROUND, operation =
            ADD_LTS_ROUND)
    @RequestMapping(value = "/addRound", method = RequestMethod.POST)
    public MultiResponse addRound(@RequestBody @Validated(CommonGroups.addData.class) LtsReviewRoundModel ltsReviewRoundModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsroundDelegate.addRound(ltsReviewRoundModel, userId);
    }

    /**
     * lts发布评审-修改轮次
     *
     * @param ltsReviewRoundModel 轮次信息
     * @param userId 用户ID
     * @return MultiResponse
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_LTS_ROUND, operation =
            UPDATE_LTS_ROUND)
    @RequestMapping(value = "/updateRound", method = RequestMethod.POST)
    public MultiResponse updateRound( @RequestBody @Validated(CommonGroups.updateData.class) LtsReviewRoundModel ltsReviewRoundModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsroundDelegate.updateRound(ltsReviewRoundModel, userId);
    }

    /**
     * lts发布评审-删除轮次
     *
     * @param roundId 轮次ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_LTS_ROUND, operation =
            DELETE_LTS_ROUND)
    @RequestMapping(value = "/deleteRound", method = RequestMethod.POST)
    public MultiResponse deleteRound( @RequestParam(value = "roundId", required = true) String roundId, @RequestParam(value = "userId", required = true) String userId){

        return userLtsroundDelegate.deleteRound(roundId, userId);
    }

    /**
     * lts发布评审-查询轮次列表
     *
     * @param reviewId 评审ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/queryRoundList", method = RequestMethod.POST)
    public MultiResponse queryRoundList( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId){

        return userLtsroundDelegate.queryRoundList(reviewId, userId);
    }

    /**
     * lts发布评审-查询轮次详情
     *
     * @param roundId 轮次ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/queryRoundDetail", method = RequestMethod.POST)
    public MultiResponse queryRoundDetail( @RequestParam(value = "roundId", required = true) String roundId, @RequestParam(value = "userId", required = true) String userId){

        return userLtsroundDelegate.queryRoundDetail(roundId, userId);
    }

    /**
     * lts发布评审-查询版本问题解决率统计
     *
     * @param roundId 轮次ID
     * @param userId 用户ID
     * @param domain 领域
     * @return MultiResponse
     */
    @RequestMapping(value = "/queryProblemSolveSum", method = RequestMethod.POST)
    public MultiResponse queryProblemSolveSum( @RequestParam(value = "roundId", required = true) String roundId, @RequestParam(value = "userId", required = true) String userId, @RequestParam(value = "domain", required = false) String domain){

        return userLtsroundDelegate.queryProblemSolveSum(roundId, userId, domain);
    }

    /**
     * lts发布评审-查询版本问题解决率列表头
     *
     * @param queryModel 查询条件
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/queryProblemSolveListHeader", method = RequestMethod.POST)
    public MultiResponse queryProblemSolveListHeader(@RequestBody ProblemSolveListHeaderModel queryModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsroundDelegate.queryProblemSolveListHeader(queryModel, userId);
    }

    /**
     * lts发布评审-查询版本问题解决率列表
     *
     * @param queryInfo 查询条件
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/queryProblemSolveList", method = RequestMethod.POST)
    public MultiResponse queryProblemSolveList(@RequestBody QueryProblemSolveModel queryInfo, @RequestParam(value = "userId", required = true) String userId){

        return userLtsroundDelegate.queryProblemSolveList(queryInfo, userId);
    }

    /**
     *
     * lts发布评审-查询里程碑列表
     *
     * @param queryInfo 查询条件
     * @param userId  用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/queryRoundMilestoneList", method = RequestMethod.POST)
    public MultiResponse queryRoundMilestoneList( @RequestBody @Validated QueryProblemSolveModel queryInfo, @RequestParam(value = "userId", required = true) String userId){

        return userLtsroundDelegate.queryRoundMilestoneList(queryInfo, userId);
    }

    /**
     * lts发布评审-评审转测领域评审项
     *
     * @param approvalInfo 审批信息
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/approvalReviewFieldItem", method = RequestMethod.POST)
    public MultiResponse approvalReviewFieldItem(@RequestBody @Validated ApprovalInfoModel approvalInfo, @RequestParam(value = "userId", required = true) String userId){

        return userLtsroundDelegate.approvalReviewFieldItem(approvalInfo, userId);
    }

    /**
     * lts发布评审-评审决策轮次
     *
     * @param approvalInfo 审批信息
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/approvalReviewRound", method = RequestMethod.POST)
    public MultiResponse approvalReviewRound( @RequestBody @Validated ApprovalInfoModel approvalInfo, @RequestParam(value = "userId", required = true) String userId){

        return userLtsroundDelegate.approvalReviewRound(approvalInfo, userId);
    }

    /**
     * lts发布评审-获取lts转测邮件内容
     *
     * @param roundId 轮次ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/getLtsTransferTestEmail", method = RequestMethod.GET)
    public MultiResponse getLtsTransferTestEmail( @RequestParam(value = "roundId", required = true) String roundId, @RequestParam(value = "userId", required = true) String userId){

        return userLtsroundDelegate.getLtsTransferTestEmail(roundId, userId);
    }

    /**
     * lts发布评审-发送lts转测邮件
     *
     * @param ltsTransferTestEmailModel lts转测邮件信息
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/sendLtsTransferTestEmail", method = RequestMethod.POST)
    public MultiResponse sendLtsTransferTestEmail(@RequestBody @Validated LtsTransferTestEmailModel ltsTransferTestEmailModel, @RequestParam(value = "userId", required = false) String userId){

        return userLtsroundDelegate.sendLtsTransferTestEmail(ltsTransferTestEmailModel, userId);
    }

}
