package com.openlibing.platformrelease.openeuler.controller;

import com.openlibing.common.aspect.logapi.LogApi;
import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import com.openlibing.platformrelease.openeuler.delegate.LtsbaseinfoDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.lts.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static com.openlibing.platformrelease.common.constants.OpenEulerLogOperationAndModule.*;

@RestController
@RequestMapping("/publish/ltsBaseInfo")
public class LtsbaseinfoController {

    @Autowired
    private LtsbaseinfoDelegate userLtsbaseinfoDelegate;

    /**
     * lts软件发布-查询评审列表
     *
     * @param userId       当前用户id
     * @param ltsQueryInfo 查询参数实体
     * @return new MultiResponse
     */
    @RequestMapping(value = "/getLtsReviewList", method = RequestMethod.POST)
    public MultiResponse getLtsReviewList( @RequestParam(value = "userId", required = true) String userId, @RequestBody @Validated(CommonGroups.queryData.class) LtsReviewItems ltsQueryInfo){

        return userLtsbaseinfoDelegate.getLtsReviewList(userId, ltsQueryInfo);
    }

    /**
     * lts软件发布-查询评审详情
     *
     * @param reviewId 评审单id
     * @return MultiResponse
     */
    @RequestMapping(value = "/getLtsReviewByReviewId", method = RequestMethod.POST)
    public MultiResponse getLtsReviewByReviewId( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.getLtsReviewByReviewId(reviewId, userId);
    }

    /**
     * lts软件发布-新增评审
     *
     * @param ltsReviewItems 评审单信息
     * @param userId         当前用户id
     * @return new MultiResponse
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_LTS_BASE_INFO, operation =
            ADD_LTS_REVIEW)
    @RequestMapping(value = "/addLtsReview", method = RequestMethod.POST)
    public MultiResponse addLtsReview(@RequestBody @Validated(CommonGroups.addData.class) LtsReviewItems ltsReviewItems, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.addLtsReview(ltsReviewItems, userId);
    }

    /**
     * lts软件发布-修改评审
     *
     * @param ltsReviewItems 编辑后的评审单信息
     * @param userId         用户ID
     * @return 是否修改成功信息
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_LTS_BASE_INFO, operation =
            UPDATE_LTS_REVIEW)
    @RequestMapping(value = "/modifyLtsReview", method = RequestMethod.POST)
    public MultiResponse modifyLtsReview( @RequestBody @Validated(CommonGroups.updateData.class) LtsReviewItems ltsReviewItems, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.modifyLtsReview(ltsReviewItems, userId);
    }

    /**
     * lts软件发布-删除评审
     *
     * @param reviewId 评审单id
     * @return MultiResponse
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_LTS_BASE_INFO, operation =
            DELETE_LTS_REVIEW)
    @RequestMapping(value = "/deleteLtsReviewByReviewId", method = RequestMethod.POST)
    public MultiResponse deleteLtsReviewByReviewId( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.deleteLtsReviewByReviewId(reviewId, userId);
    }

    /**
     * lts发布设置-查询sig组
     *
     * @param userId 用户id
     * @return sig信息
     */
    @RequestMapping(value = "/getLtsReviewSigs", method = RequestMethod.POST)
    public MultiResponse getLtsReviewSigs( @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.getLtsReviewSigs(userId);
    }

    /**
     * lts发布设置-新增sig组
     *
     * @param ltsReviewSigModel SIG组信息
     * @param userId            用户ID
     * @return MultiResponse 新增成功信息
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_LTS_BASE_INFO, operation =
            ADD_LTS_REVIEW_SIG)
    @RequestMapping(value = "/addLtsReviewSig", method = RequestMethod.POST)
    public MultiResponse addLtsReviewSig(@RequestBody @Validated(CommonGroups.addData.class) LtsReviewSigModel ltsReviewSigModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.addLtsReviewSig(ltsReviewSigModel, userId);
    }

    /**
     * lts发布设置-修改sig组
     *
     * @param ltsReviewSigModel SIG组信息
     * @param userId            用户ID
     * @return MultiResponse 修改成功信息
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_LTS_BASE_INFO, operation =
            UPDATE_LTS_REVIEW_SIG)
    @RequestMapping(value = "/modifyLtsReviewSig", method = RequestMethod.POST)
    public MultiResponse modifyLtsReviewSig( @RequestBody @Validated(CommonGroups.updateData.class) LtsReviewSigModel ltsReviewSigModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.modifyLtsReviewSig(ltsReviewSigModel, userId);
    }

    /**
     * lts发布设置-删除sig组
     *
     * @param sigId  sig组id
     * @param userId 用户id
     * @return 是否删除成功
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_LTS_BASE_INFO, operation =
            DELETE_LTS_REVIEW_SIG)
    @RequestMapping(value = "/deleteLtsReviewSigById", method = RequestMethod.POST)
    public MultiResponse deleteLtsReviewSigById( @RequestParam(value = "sigId", required = true) String sigId, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.deleteLtsReviewSigById(sigId, userId);
    }

    /**
     * lts发布设置-查询sig组成员
     *
     * @param ltsReviewSigMemberModel sig成员查询信息
     * @param userId                  用户Id
     * @return 成员信息列表
     */
    @RequestMapping(value = "/getLtsReviewSigMembers", method = RequestMethod.POST)
    public MultiResponse getLtsReviewSigMembers( @RequestBody @Validated(CommonGroups.queryData.class) LtsReviewSigMemberModel ltsReviewSigMemberModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.getLtsReviewSigMembers(ltsReviewSigMemberModel, userId);
    }

    /**
     * lts发布设置-新增sig组成员
     *
     * @param ltsReviewSigMemberModel sig组成员信息
     * @param userId                  用户Id
     * @return 新增成功信息
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_LTS_BASE_INFO, operation =
            ADD_LTS_REVIEW_SIG_MEMBER)
    @RequestMapping(value = "/addLtsReviewSigMember", method = RequestMethod.POST)
    public MultiResponse addLtsReviewSigMember(@RequestBody @Validated(CommonGroups.addData.class) LtsReviewSigMemberModel ltsReviewSigMemberModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.addLtsReviewSigMember(ltsReviewSigMemberModel, userId);
    }

    /**
     * lts发布设置-修改sig组成员
     *
     * @param ltsReviewSigMemberModel 成员信息
     * @param userId                  用户id
     * @return 是否修改成功消息
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_LTS_BASE_INFO, operation =
            UPDATE_LTS_REVIEW_SIG_MEMBER)
    @RequestMapping(value = "/modifyLtsReviewSigMember", method = RequestMethod.POST)
    public MultiResponse modifyLtsReviewSigMember( @RequestBody @Validated(CommonGroups.updateData.class) LtsReviewSigMemberModel ltsReviewSigModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.modifyLtsReviewSigMember(ltsReviewSigModel, userId);
    }

    /**
     * lts发布设置-删除sig组成员
     *
     * @param sigMemberId 成员id
     * @param userId      用户id
     * @return new MultiResponse() 是否删除成功信息
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_LTS_BASE_INFO, operation =
            DELETE_LTS_REVIEW_SIG_MEMBER)
    @RequestMapping(value = "/deleteLtsReviewSigMemberById", method = RequestMethod.POST)
    public MultiResponse deleteLtsReviewSigMemberById( @RequestParam(value = "sigMemberId", required = true) String sigMemberId, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.deleteLtsReviewSigMemberById(sigMemberId, userId);
    }

    /**
     * lts发布设置-查询版本号列表
     *
     * @param userId 用户id
     * @return 版本列表信息
     */
    @RequestMapping(value = "/getLtsReviewVersionList", method = RequestMethod.POST)
    public MultiResponse getLtsReviewVersionList( @RequestBody @Validated(CommonGroups.queryData.class) LtsReviewVersionModel ltsReviewVersionModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.getLtsReviewVersionList(ltsReviewVersionModel, userId);
    }

    /**
     * lts发布设置-查询所有版本号
     *
     * @param userId 用户id
     * @return 所有版本信息
     */
    @RequestMapping(value = "/getAllLtsReviewVersions", method = RequestMethod.POST)
    public MultiResponse getAllLtsReviewVersions( @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.getAllLtsReviewVersions(userId);
    }

    /**
     * lts发布设置-新增版本号
     *
     * @param ltsReviewVersionModel 版本评审实体
     * @param userId                用户id
     * @return 添加成功信息
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_LTS_BASE_INFO, operation =
            ADD_LTS_REVIEW_VERSION)
    @RequestMapping(value = "/addLtsReviewVersion", method = RequestMethod.POST)
    public MultiResponse addLtsReviewVersion(@RequestBody @Validated(CommonGroups.addData.class) LtsReviewVersionModel ltsReviewVersionModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.addLtsReviewVersion(ltsReviewVersionModel, userId);
    }

    /**
     * lts发布设置-修改版本号
     *
     * @param ltsReviewVersionModel 版本实体
     * @param userId                用户id
     * @return 修改成功信息
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_LTS_BASE_INFO, operation =
            UPDATE_LTS_REVIEW_VERSION)
    @RequestMapping(value = "/modifyLtsReviewVersion", method = RequestMethod.POST)
    public MultiResponse modifyLtsReviewVersion( @RequestBody @Validated(CommonGroups.updateData.class) LtsReviewVersionModel ltsReviewVersionModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.modifyLtsReviewVersion(ltsReviewVersionModel, userId);
    }

    /**
     * lts发布设置-删除版本号
     *
     * @param versionId 版本id
     * @param userId    用户id
     * @return 删除成功信息
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_LTS_BASE_INFO, operation =
            DELETE_LTS_REVIEW_VERSION)
    @RequestMapping(value = "/deleteLtsReviewVersionById", method = RequestMethod.POST)
    public MultiResponse deleteLtsReviewVersionById( @RequestParam(value = "versionId", required = true) String versionId, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.deleteLtsReviewVersionById(versionId, userId);
    }

    /**
     * lts发布设置-查询lts版本评审领域列表
     *
     * @param userId 用户id
     * @return 领域列表实体
     */
    @RequestMapping(value = "/getLtsReviewFields", method = RequestMethod.POST)
    public MultiResponse getLtsReviewFields( @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.getLtsReviewFields(userId);
    }

    /**
     * lts发布设置-查询评审项列表
     *
     * @param ltsReviewFieldItemModel 查询评审项实体
     * @param userId                  用户id
     * @return 领域评审项列表实体
     */
    @RequestMapping(value = "/getLtsReviewFieldItems", method = RequestMethod.POST)
    public MultiResponse getLtsReviewFieldItems(@RequestBody LtsReviewFieldItemModel ltsReviewFieldItemModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.getLtsReviewFieldItems(ltsReviewFieldItemModel, userId);
    }

    /**
     * lts发布设置-修改评审项
     *
     * @param ltsReviewFieldItemModel 修改信息
     * @param userId                  用户id
     * @return 修改成功信息
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_LTS_BASE_INFO, operation =
            UPDATE_LTS_REVIEW_FIELD_ITEM)
    @RequestMapping(value = "/modifyLtsReviewFieldItem", method = RequestMethod.POST)
    public MultiResponse modifyLtsReviewFieldItem( @RequestBody LtsReviewFieldItemModel ltsReviewFieldItemModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.modifyLtsReviewFieldItem(ltsReviewFieldItemModel, userId);
    }

}
