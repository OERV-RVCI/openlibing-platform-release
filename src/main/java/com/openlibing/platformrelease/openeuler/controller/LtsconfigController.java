package com.openlibing.platformrelease.openeuler.controller;

import com.openlibing.common.aspect.logapi.LogApi;
import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import com.openlibing.platformrelease.openeuler.delegate.LtsconfigDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsIssueOwnerModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewItemHistoryModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.QueryLtsIssueOwnerModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static com.openlibing.platformrelease.common.constants.OpenEulerLogOperationAndModule.*;

@RestController
@RequestMapping("/publish/ltsConfig")
public class LtsconfigController {

    @Autowired
    private LtsconfigDelegate userLtsconfigDelegate;

    /**
     * lts发布设置-查询issue责任人
     *
     * @param queryLtsIssueOwnerModel 查询参数
     * @param userId                  操作用户id
     * @return MultiResponse
     */
    @RequestMapping(value = "/getLtsIssueOwnerList", method = RequestMethod.POST)
    public MultiResponse getLtsIssueOwnerList(@RequestBody @Validated QueryLtsIssueOwnerModel queryLtsIssueOwnerModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsconfigDelegate.getLtsIssueOwnerList(queryLtsIssueOwnerModel, userId);
    }

    /**
     * lts发布设置-添加issue责任人
     *
     * @param ltsIssueOwnerModel issue责任人信息
     * @param userId             操作用户id
     * @return 响应实体对象
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_LTS_CONFIG, operation =
            ADD_LTS_ISSUE_OWNER)
    @RequestMapping(value = "/addLtsIssueOwner", method = RequestMethod.POST)
    public MultiResponse addLtsIssueOwner(@RequestBody @Validated(CommonGroups.addData.class) LtsIssueOwnerModel ltsIssueOwnerModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsconfigDelegate.addLtsIssueOwner(ltsIssueOwnerModel, userId);
    }

    /**
     * lts发布设置-修改issue责任人
     *
     * @param ltsIssueOwnerModel issue责任人信息
     * @param userId             操作用户id
     * @return MultiResponse
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_LTS_CONFIG, operation =
            UPDATE_LTS_ISSUE_OWNER)
    @RequestMapping(value = "/modifyLtsIssueOwner", method = RequestMethod.POST)
    public MultiResponse modifyLtsIssueOwner( @RequestBody @Validated(CommonGroups.updateData.class) LtsIssueOwnerModel ltsIssueOwnerModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsconfigDelegate.modifyLtsIssueOwner(ltsIssueOwnerModel, userId);
    }

    /**
     * lts发布设置-删除issue责任人
     *
     * @param id     issue责任人id
     * @param userId 操作用户id
     * @return MultiResponse
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_LTS_CONFIG, operation =
            DELETE_LTS_ISSUE_OWNER)
    @RequestMapping(value = "/deleteIssueOwnerInfoById", method = RequestMethod.POST)
    public MultiResponse deleteIssueOwnerInfoById( @RequestParam(value = "id", required = true) String id, @RequestParam(value = "userId", required = true) String userId){

        return userLtsconfigDelegate.deleteIssueOwnerInfoById(id, userId);
    }

    /**
     * lts发布设置-查询评审项操作历史
     *
     * @param ltsReviewItemHistoryModel 操作历史信息
     * @param userId                    操作用户id
     * @return MultiResponse
     */
    @RequestMapping(value = "/queryLtsReviewItemHistory", method = RequestMethod.POST)
    public MultiResponse queryLtsReviewItemHistory(@RequestBody LtsReviewItemHistoryModel ltsReviewItemHistoryModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsconfigDelegate.queryLtsReviewItemHistory(ltsReviewItemHistoryModel, userId);
    }

    /**
     * lts发布设置-手动同步issue责任人
     *
     * @return 响应实体对象
     */
    @RequestMapping(value = "/manualSyncIssueOwnerList", method = RequestMethod.POST)
    public MultiResponse manualSyncIssueOwnerList(@RequestParam(value = "userId", required = true) String userId){

        return userLtsconfigDelegate.manualSyncIssueOwnerList();
    }
}
