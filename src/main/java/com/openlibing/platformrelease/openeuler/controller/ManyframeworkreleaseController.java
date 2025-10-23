package com.openlibing.platformrelease.openeuler.controller;

import com.openlibing.common.aspect.logapi.LogApi;
import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import com.openlibing.platformrelease.openeuler.delegate.ManyframeworkreleaseDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static com.openlibing.platformrelease.common.constants.OpenEulerLogOperationAndModule.*;

@RestController
@RequestMapping("/publish/manyframeworkrelease")
public class ManyframeworkreleaseController {

    @Autowired
    private ManyframeworkreleaseDelegate userManyframeworkreleaseDelegate;

    /**
     * 多架构发布-新建评审单
     *
     * @param manyFrameworkReviewsVoModel 评审单信息
     * @param userId 用户ID
     * @return MultiResponse
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_MANY_FRAMEWORK, operation =
            ADD_MANY_FRAMEWORK)
    @RequestMapping(value = "/addManyFrameworkReviews", method = RequestMethod.POST)
    public MultiResponse addManyFrameworkReviews(@RequestBody @Validated(CommonGroups.addData.class) ManyFrameworkReviewsVoModel manyFrameworkReviewsVoModel, @RequestParam(value = "userId", required = true) String userId){

        return userManyframeworkreleaseDelegate.addManyFrameworkReviews(manyFrameworkReviewsVoModel, userId);
    }

    /**
     * 多架构发布-修改评审单
     *
     * @param manyFrameworkReviewsVoModel 评审单信息
     * @param userId 用户ID
     * @return MultiResponse
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_MANY_FRAMEWORK, operation =
            UPDATE_MANY_FRAMEWORK)
    @RequestMapping(value = "/updateManyFrameworkReviews", method = RequestMethod.POST)
    public MultiResponse updateManyFrameworkReviews( @RequestBody @Validated(CommonGroups.updateData.class) ManyFrameworkReviewsVoModel manyFrameworkReviewsVoModel, @RequestParam(value = "userId", required = true) String userId){

        return userManyframeworkreleaseDelegate.updateManyFrameworkReviews(manyFrameworkReviewsVoModel, userId);
    }

    /**
     * 多架构发布-删除评审单
     *
     * @param ids 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_MANY_FRAMEWORK, operation =
            DELETE_MANY_FRAMEWORK)
    @RequestMapping(value = "/deleteManyFrameworkReviews", method = RequestMethod.POST)
    public MultiResponse deleteManyFrameworkReviews( @RequestParam(value = "ids", required = true) String ids, @RequestParam(value = "userId", required = true) String userId){

        return userManyframeworkreleaseDelegate.deleteManyFrameworkReviews(ids, userId);
    }

    /**
     * 多架构发布-查询评审单列表
     *
     * @param queryModel 查询参数
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/queryManyFrameworkReviewsList", method = RequestMethod.POST)
    public MultiResponse queryManyFrameworkReviewsList(@RequestBody @Validated ManyFrameworkReviewsQueryModel queryModel, @RequestParam(value = "userId", required = true) String userId){

        return userManyframeworkreleaseDelegate.queryManyFrameworkReviewsList(queryModel, userId);
    }

    /**
     * 多架构发布-查询评审单详情
     *
     * @param id 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/queryManyFrameworkReviewsDetail", method = RequestMethod.POST)
    public MultiResponse queryManyFrameworkReviewsDetail( @RequestParam(value = "id", required = true) String id, @RequestParam(value = "userId", required = true) String userId){

        return userManyframeworkreleaseDelegate.queryManyFrameworkReviewsDetail(id, userId);
    }

    /**
     * 多架构发布-保存CVE和Bugfix
     *
     * @param saveCveAndBugfixModel 保存CVE和Bugfix的参数
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/saveCveAndBugfix", method = RequestMethod.POST)
    public MultiResponse saveCveAndBugfix( @RequestBody SaveCveAndBugfixModel saveCveAndBugfixModel, @RequestParam(value = "userId", required = true) String userId){

        return userManyframeworkreleaseDelegate.saveCveAndBugfix(saveCveAndBugfixModel, userId);
    }

    /**
     * 多架构发布-查询cve&bugfix表头
     *
     * @param queryModel 查询参数
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/queryCveAndBugfixHeader", method = RequestMethod.POST)
    public MultiResponse queryCveAndBugfixHeader(@RequestBody @Validated ManyFrameworkCveAndBugfixHeaderModel queryModel, @RequestParam(value = "userId", required = true) String userId){

        return userManyframeworkreleaseDelegate.queryCveAndBugfixHeader(queryModel, userId);
    }

    /**
     * 多架构发布-查询cve&bugfix列表
     *
     * @param manyFrameworkCveAndBugfixModel 查询参数
     * @return MultiResponse
     */
    @RequestMapping(value = "/queryCveAndBugfix", method = RequestMethod.POST)
    public MultiResponse queryCveAndBugfix( @RequestBody @Validated ManyFrameworkCveAndBugfixModel manyFrameworkCveAndBugfixModel, @RequestParam(value = "userId", required = true) String userId){

        return userManyframeworkreleaseDelegate.queryCveAndBugfix(manyFrameworkCveAndBugfixModel, userId);
    }

    /**
     * 多架构发布-导入测试repo
     *
     * @param manyFrameworkJenkinsQuery 参数
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/operateTestingRepo", method = RequestMethod.POST)
    public MultiResponse operateTestingRepo(@RequestBody @Validated ManyFrameworkJenkinsQuery manyFrameworkJenkinsQuery, @RequestParam(value = "userId", required = true) String userId){

        return userManyframeworkreleaseDelegate.operateTestingRepo(manyFrameworkJenkinsQuery, userId);
    }

    /**
     * 多架构发布-更新转测源码包
     *
     * @param manyFrameworkReviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/updateSourceCode", method = RequestMethod.POST)
    public MultiResponse updateSourceCode( @RequestParam(value = "manyFrameworkReviewId", required = true) String manyFrameworkReviewId, @RequestParam(value = "userId", required = true) String userId){

        return userManyframeworkreleaseDelegate.updateSourceCode(manyFrameworkReviewId, userId);
    }

    /**
     * 多架构发布-发布决策
     *
     * @param releaseDecisionQuery 参数
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/releaseDecision", method = RequestMethod.POST)
    public MultiResponse releaseDecision( @RequestBody @Validated ReleaseDecisionQuery releaseDecisionQuery, @RequestParam(value = "userId", required = true) String userId){

        return userManyframeworkreleaseDelegate.releaseDecision(releaseDecisionQuery, userId);
    }

    /**
     * 多架构发布-发布软件包
     *
     * @param manyFrameworkReviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/releaseSoftware", method = RequestMethod.POST)
    public MultiResponse releaseSoftware( @RequestParam(value = "manyFrameworkReviewId", required = true) String manyFrameworkReviewId, @RequestParam(value = "userId", required = true) String userId){

        return userManyframeworkreleaseDelegate.releaseSoftware(manyFrameworkReviewId, userId);
    }

    /**
     * 多架构发布-发布公告
     *
     * @param manyFrameworkReviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/releaseSafeNotice", method = RequestMethod.POST)
    public MultiResponse releaseSafeNotice( @RequestParam(value = "manyFrameworkReviewId", required = true) String manyFrameworkReviewId, @RequestParam(value = "userId", required = true) String userId){

        return userManyframeworkreleaseDelegate.releaseSafeNotice(manyFrameworkReviewId, userId);
    }

}
