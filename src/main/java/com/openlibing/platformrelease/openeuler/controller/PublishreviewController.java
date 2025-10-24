package com.openlibing.platformrelease.openeuler.controller;

import com.openlibing.common.aspect.logapi.LogApi;
import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import com.openlibing.platformrelease.openeuler.delegate.PublishreviewDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static com.openlibing.platformrelease.common.constants.OpenEulerLogOperationAndModule.*;

@RestController
@RequestMapping("/publish/review")
public class PublishreviewController {

    @Autowired
    private PublishreviewDelegate userPublishreviewDelegate;

    /**
     * 评审领域-查询
     *
     * @param projectId 项目id
     * @return 评审领域
     */
    @RequestMapping(value = "/getPublishReviewField/{projectId}", method = RequestMethod.GET)
    public MultiResponse getPublishReviewField( @PathVariable("projectId") String projectId, @RequestParam(value = "userId", required = false) String userId){

        return userPublishreviewDelegate.getPublishReviewField(projectId);
    }

    /**
     * 评审领域-新增
     *
     * @param fieldModel 评审领域
     * @return ID
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_PUBLISH_REVIEW, operation =
            ADD_REVIEW_FIELD)
    @RequestMapping(value = "/addPublishReviewField", method = RequestMethod.POST)
    public MultiResponse addPublishReviewField( @RequestBody @Validated(CommonGroups.addData.class) ReviewFieldWriteModel fieldModel, @RequestParam(value = "userId", required = false) String userId){

        return userPublishreviewDelegate.addPublishReviewField(fieldModel);
    }

    /**
     * 评审领域-修改
     * @param fieldModel 评审领域
     * @return ID
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_PUBLISH_REVIEW, operation =
            UPDATE_REVIEW_FIELD)
    @RequestMapping(value = "/modifyPublishReviewField", method = RequestMethod.POST)
    public MultiResponse modifyPublishReviewField( @RequestBody @Validated(CommonGroups.updateData.class) ReviewFieldWriteModel fieldModel, @RequestParam(value = "userId", required = false) String userId){

        return userPublishreviewDelegate.modifyPublishReviewField(fieldModel);
    }

    /**
     * 评审领域-删除
     *
     * @param fieldId 领域id
     * @return ID
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_PUBLISH_REVIEW, operation =
            DELETE_REVIEW_FIELD)
    @RequestMapping(value = "/deletePublishReviewField/{fieldId}", method = RequestMethod.GET)
    public MultiResponse deletePublishReviewField( @PathVariable("fieldId") String fieldId, @RequestParam(value = "userId", required = false) String userId){

        return userPublishreviewDelegate.deletePublishReviewField(fieldId);
    }

    /**
     * 评审项-查询
     *
     * @param queryInfo 查询条件
     * @return 评审项
     */
    @RequestMapping(value = "/getPublishReviewFieldItems", method = RequestMethod.POST)
    public MultiResponse getPublishReviewFieldItems( @RequestBody @Validated(CommonGroups.queryData.class) ReviewFieldItemWriteModel queryInfo, @RequestParam(value = "userId", required = false) String userId){

        return userPublishreviewDelegate.getPublishReviewFieldItems(queryInfo);
    }

    /**
     * 评审项-新增
     *
     * @param itemModel 评审项
     * @return ID
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_PUBLISH_REVIEW, operation =
            ADD_REVIEW_FIELD_ITEM)
    @RequestMapping(value = "/addPublishReviewFieldItem", method = RequestMethod.POST)
    public MultiResponse addPublishReviewFieldItem( @RequestBody @Validated(CommonGroups.addData.class) ReviewFieldItemWriteModel itemModel, @RequestParam(value = "userId", required = false) String userId){

        return userPublishreviewDelegate.addPublishReviewFieldItem(itemModel);
    }

    /**
     * 评审项-修改
     *
     * @param itemModel 评审项
     * @return ID
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_PUBLISH_REVIEW, operation =
            UPDATE_REVIEW_FIELD_ITEM)
    @RequestMapping(value = "/modifyPublishReviewFieldItem", method = RequestMethod.POST)
    public MultiResponse modifyPublishReviewFieldItem( @RequestBody @Validated(CommonGroups.updateData.class) ReviewFieldItemWriteModel itemModel, @RequestParam(value = "userId", required = false) String userId){

        return userPublishreviewDelegate.modifyPublishReviewFieldItem(itemModel);
    }

    /**
     * 评审项-删除
     *
     * @param fieldItemId 评审项id
     * @return ID
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_PUBLISH_REVIEW, operation =
            DELETE_REVIEW_FIELD_ITEM)
    @RequestMapping(value = "/deleteFieldItem", method = RequestMethod.POST)
    public MultiResponse deleteFieldItem( @RequestParam(value = "fieldItemId", required = true) String fieldItemId, @RequestParam(value = "userId", required = false) String userId){

        return userPublishreviewDelegate.deleteFieldItem(fieldItemId);
    }

    /**
     * update软件发布-列表
     *
     * @param userId 用户ID
     * @param reviewItemModel 列表参数
     * @return 列表
     */
    @RequestMapping(value = "/getReviews", method = RequestMethod.POST)
    public MultiResponse getReviews( @RequestParam(value = "userId", required = true) String userId, @RequestBody @Validated(CommonGroups.queryData.class) ReviewInfoModel reviewItemModel){

        return userPublishreviewDelegate.getReviews(userId, reviewItemModel);
    }

    /**
     *  update软件发布-详情
     *
     * @param reviewId 评审单id
     * @param userId 用户ID
     * @return 详情
     */
    @RequestMapping(value = "/getReviewByReviewId", method = RequestMethod.POST)
    public MultiResponse getReviewByReviewId( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId){

        return userPublishreviewDelegate.getReviewByReviewId(reviewId, userId);
    }

    /**
     * update软件发布-新增
     *
     * @param reviewItemModel 评审单详细信息
     * @param userId 用户ID
     * @return 评审单
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_PUBLISH_REVIEW, operation =
            ADD_REVIEW)
    @RequestMapping(value = "/addReview", method = RequestMethod.POST)
    public MultiResponse addReview(@RequestBody @Validated(CommonGroups.addData.class) ReviewItemModel reviewItemModel, @RequestParam(value = "userId", required = true) String userId){

        return userPublishreviewDelegate.addReview(reviewItemModel, userId);
    }

    /**
     * update软件发布-修改
     *
     * @param reviewItemModel 评审单详细信息
     * @param userId 用户ID
     * @return 评审单
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_PUBLISH_REVIEW, operation =
            UPDATE_REVIEW)
    @RequestMapping(value = "/modifyReview", method = RequestMethod.POST)
    public MultiResponse modifyReview( @RequestBody @Validated(CommonGroups.addData.class) ReviewItemModel reviewItemModel, @RequestParam(value = "userId", required = false) String userId){

        return userPublishreviewDelegate.modifyReview(reviewItemModel, userId);
    }

    /**
     * update软件发布-删除
     *
     * @param reviewId 评审单id
     * @param projectId 项目id
     * @param userId 用户ID
     * @return 评审单
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_PUBLISH_REVIEW, operation =
            DELETE_REVIEW)
    @RequestMapping(value = "/deleteReviewByReviewId", method = RequestMethod.POST)
    public MultiResponse deleteReviewByReviewId( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "projectId", required = true) String projectId, @RequestParam(value = "userId", required = true) String userId){

        return userPublishreviewDelegate.deleteReviewByReviewId(reviewId, projectId, userId);
    }

    /**
     * update软件发布-查询发布领域、评审项
     *
     * @param versionType 版本类型
     * @param projectId 项目id
     * @return 发布领域、评审项
     */
    @RequestMapping(value = "/getFieldItemByVersionTypeAndProjectId", method = RequestMethod.POST)
    public MultiResponse getFieldItemByVersionTypeAndProjectId( @RequestParam(value = "versionType", required = true) String versionType, @RequestParam(value = "projectId", required = true) String projectId, @RequestParam(value = "userId", required = false) String userId){

        return userPublishreviewDelegate.getFieldItemByVersionTypeAndProjectId(versionType, projectId);
    }

    /**
     * update软件发布-同步评审项
     * 根据 评审配置 添加 新增的评审领域、评审项到评审单中
     *
     * @param reviewItem 评审单
     * @return 评审领域、评审项
     */
    @RequestMapping(value = "/updateReviewFieldInReview", method = RequestMethod.POST)
    public MultiResponse updateReviewFieldInReview( @RequestBody ReviewItemModel reviewItem, @RequestParam(value = "userId", required = false) String userId){

        return userPublishreviewDelegate.updateReviewFieldInReview(reviewItem);
    }

    /**
     * update软件发布-查询版本号
     *
     * @param fileFromRepoModel 参数
     * @param projectId 项目ID
     * @return 版本号
     */
    @RequestMapping(value = "/getPublishFiles/{projectId}", method = RequestMethod.POST)
    public MultiResponse getPublishFiles(@RequestBody FileFromRepoModel fileFromRepoModel, @PathVariable("projectId") String projectId, @RequestParam(value = "userId", required = false) String userId){

        return userPublishreviewDelegate.getPublishFiles(fileFromRepoModel, projectId);
    }

    /**
     * update软件发布-查询历史
     *
     * @param reviewId 评审单id
     * @return 历史
     */
    @RequestMapping(value = "/queryReviewHistory", method = RequestMethod.GET)
    public MultiResponse queryReviewHistory( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = false) String userId){

        return userPublishreviewDelegate.queryReviewHistory(reviewId);
    }

    /**
     * update软件发布-查询CVE和Bugfix表头
     *
     * @param queryModel 查询参数
     * @param userId    用户ID
     * @return CVE和Bugfix表头
     */
    @RequestMapping(value = "/queryCveAndBugfixHeader", method = RequestMethod.POST)
    public MultiResponse queryCveAndBugfixHeader( @RequestBody CveAndBugfixListHeaderModel queryModel, @RequestParam(value = "userId", required = true) String userId){

        return userPublishreviewDelegate.queryCveAndBugfixHeader(queryModel, userId);
    }

    /**
     * update软件发布-查询CVE和Bugfix列表
     *
     * @param cveAndBugfixModel 查询参数
     * @return CVE和Bugfix列表
     */
    @RequestMapping(value = "/queryCveAndBugfix", method = RequestMethod.POST)
    public MultiResponse queryCveAndBugfix( @RequestBody CveAndBugfixModel cveAndBugfixModel, @RequestParam(value = "userId", required = false) String userId){

        return userPublishreviewDelegate.queryCveAndBugfix(cveAndBugfixModel);
    }

    /**
     * update发布流程-仲裁评审单
     *
     * @param userId 用户ID
     * @param reviewId 评审单id
     * @param arbitrationOpinion 内容
     * @return MultiResponse
     */
    @RequestMapping(value = "/arbitrateReview", method = RequestMethod.POST)
    public MultiResponse arbitrateReview( @RequestParam(value = "userId", required = true) String userId, @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "arbitrationOpinion", required = true) String arbitrationOpinion){

        return userPublishreviewDelegate.arbitrateReview(userId, reviewId, arbitrationOpinion);
    }

    /**
     * update发布流程-签发评审单
     *
     * @param userId 用户ID
     * @param reviewId 评审单id
     * @param status 状态
     * @return  MultiResponse
     */
    @RequestMapping(value = "/issuanceReview", method = RequestMethod.POST)
    public MultiResponse issuanceReview( @RequestParam(value = "userId", required = true) String userId, @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "status", required = true) String status){

        return userPublishreviewDelegate.issuanceReview(userId, reviewId, status);
    }

    /**
     * 工作台统计发布评审数
     *
     * @param userId 用户ID
     * @return 发布评审数
     */
    @RequestMapping(value = "/queryPublishReviewCount", method = RequestMethod.POST)
    public MultiResponse queryPublishReviewCount( @RequestParam(value = "userId", required = true) String userId){

        return userPublishreviewDelegate.queryPublishReviewCount(userId);
    }

    /**
     * 工作台查询发布评审
     *
     * @param userId 用户ID
     * @param reviewTaskToWorkingPlatformModel  同步工作台参数
     * @return MultiResponse
     */
    @RequestMapping(value = "/synchronous/reviewTask/toWorkingPlatform", method = RequestMethod.POST)
    public MultiResponse toWorkingPlatform( @RequestParam(value = "userId", required = true) String userId, @RequestBody ReviewTaskToWorkingPlatformModel reviewTaskToWorkingPlatformModel){

        return userPublishreviewDelegate.toWorkingPlatform(userId, reviewTaskToWorkingPlatformModel);
    }

    /**
     * 查询评审专家
     *
     * @param projectName 社区名
     * @return 评审专家
     */
    @RequestMapping(value = "/getReviewExperts", method = RequestMethod.POST)
    public MultiResponse getReviewExperts( @RequestParam(value = "projectName", required = true) String projectName, @RequestParam(value = "userId", required = false) String userId){

        return userPublishreviewDelegate.getReviewExperts(projectName);
    }

    /**
     * 查询当前用户角色信息
     *
     * @param userId 用户ID
     * @param projectName 社区名
     * @return 角色信息
     */
    @RequestMapping(value = "/queryRoleInformation", method = RequestMethod.POST)
    public MultiResponse queryRoleInformation( @RequestParam(value = "userId", required = true) String userId, @RequestParam(value = "projectName", required = true) String projectName){

        return userPublishreviewDelegate.queryRoleInformation(userId, projectName);
    }

}
