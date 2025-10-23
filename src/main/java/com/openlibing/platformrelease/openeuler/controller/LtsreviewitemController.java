package com.openlibing.platformrelease.openeuler.controller;

import com.openlibing.common.aspect.logapi.LogApi;
import com.openlibing.platformrelease.openeuler.delegate.LtsreviewitemDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsAtTestResultModels;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsBuildingHealthResultModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsFeatureModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.QueryOpenSourceComplianceModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.openlibing.platformrelease.common.constants.OpenEulerLogOperationAndModule.*;

@RestController
@RequestMapping("/publish/ltsReviewItem")
public class LtsreviewitemController {

    @Autowired
    private LtsreviewitemDelegate userLtsreviewitemDelegate;

    /**
     * lts发布评审-提交AT测试结果
     *
     * @param ltsAtTestResultModels AT测试结果
     * @param userId                用户id
     * @return 提交结果成功信息
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_LTS_REVIEW_ITEM, operation =
            UPDATE_LTS_AT_TEST_RESULT)
    @RequestMapping(value = "/submitAtTestResultList", method = RequestMethod.POST)
    public MultiResponse submitAtTestResultList(@RequestBody @Validated LtsAtTestResultModels ltsAtTestResultModels, @RequestParam(value = "userId", required = true) String userId){

        return userLtsreviewitemDelegate.submitAtTestResultList(ltsAtTestResultModels, userId);
    }

    /**
     * lts发布评审-查询AT测试结果列表
     *
     * @param roundId 轮次id
     * @param userId  用户Id
     * @return at测试结果列表
     */
    @RequestMapping(value = "/queryAtTestResultList", method = RequestMethod.POST)
    public MultiResponse queryAtTestResultList( @RequestParam(value = "roundId", required = true) String roundId, @RequestParam(value = "userId", required = true) String userId){

        return userLtsreviewitemDelegate.queryAtTestResultList(roundId, userId);
    }

    /**
     * lts发布评审-查询构建健康度列表
     *
     * @param roundId 轮次名称
     * @param userId  用户Id
     * @return 构建健康度列表
     */
    @RequestMapping(value = "/queryBuildingHealthResultList", method = RequestMethod.POST)
    public MultiResponse queryBuildingHealthResultList( @RequestParam(value = "roundId", required = true) String roundId, @RequestParam(value = "userId", required = true) String userId){

        return userLtsreviewitemDelegate.queryBuildingHealthResultList(roundId, userId);
    }

    /**
     * lts发布评审-提交构建健康度结果
     *
     * @param ltsBuildingHealthResultModels 构建健康度结果列表
     * @param userId                        用户id
     * @return 提交结果
     */
    @RequestMapping(value = "/submitBuildingHealthResultList", method = RequestMethod.POST)
    public MultiResponse submitBuildingHealthResultList(@RequestBody List<LtsBuildingHealthResultModel> ltsBuildingHealthResultModels, @RequestParam(value = "userId", required = true) String userId){

        return userLtsreviewitemDelegate.submitBuildingHealthResultList(ltsBuildingHealthResultModels, userId);
    }

    /**
     * lts发布评审-版本新增需求清单
     *
     * @param ltsFeatureModel 需求对象列表
     * @param userId          用户id
     * @return 版本新增需求清单
     */
    @RequestMapping(value = "/queryFeatureList", method = RequestMethod.POST)
    public MultiResponse queryFeatureList(@RequestBody LtsFeatureModel ltsFeatureModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsreviewitemDelegate.queryFeatureList(ltsFeatureModel, userId);
    }

    /**
     * lts发布评审-查询开源合规详情
     *
     * @param queryOpenSourceComplianceModel 查询参数
     * @param userId                         用户id
     * @return 结果
     */
    @RequestMapping(value = "/queryOpenSourceComplianceDetails", method = RequestMethod.POST)
    public MultiResponse queryOpenSourceComplianceDetails(@RequestBody @Validated QueryOpenSourceComplianceModel queryOpenSourceComplianceModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsreviewitemDelegate.queryOpenSourceComplianceDetails(queryOpenSourceComplianceModel, userId);
    }

    /**
     * lts发布评审-查询开源合规统计数据
     *
     * @param userId 用户id
     * @return 结果
     */
    @RequestMapping(value = "/queryOpenSourceComplianceStatisticalData", method = RequestMethod.POST)
    public MultiResponse queryOpenSourceComplianceStatisticalData(@RequestParam(value = "userId", required = true) String userId){

        return userLtsreviewitemDelegate.queryOpenSourceComplianceStatisticalData(userId);
    }

}
