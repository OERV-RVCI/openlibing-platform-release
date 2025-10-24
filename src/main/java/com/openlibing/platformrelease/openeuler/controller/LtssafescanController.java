package com.openlibing.platformrelease.openeuler.controller;

import com.openlibing.common.aspect.logapi.LogApi;
import com.openlibing.platformrelease.openeuler.delegate.LtssafescanDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewRoundScanModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static com.openlibing.platformrelease.common.constants.OpenEulerLogOperationAndModule.*;

@RestController
@RequestMapping("/publish/ltsSafeScan")
public class LtssafescanController {

    @Autowired
    private LtssafescanDelegate userLtssafescanDelegate;

    /**
     * lts发布评审-新增安全扫描
     *
     * @param ltsReviewRoundScanModel 安全扫描
     * @param userId 用户id
     * @return MultiResponse
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_LTS_SAFE_SCAN, operation =
            ADD_LTS_SAFE_SCAN)
    @RequestMapping(value = "/addRoundScan", method = RequestMethod.POST)
    public MultiResponse addRoundScan(@RequestBody @Validated LtsReviewRoundScanModel ltsReviewRoundScanModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtssafescanDelegate.addRoundScan(ltsReviewRoundScanModel, userId);
    }

    /**
     * lts发布评审-删除轮次扫描
     *
     * @param roundId 轮次id
     * @param userId 用户ID
     * @return MultiResponse
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_LTS_SAFE_SCAN, operation =
            DELETE_LTS_SAFE_SCAN)
    @RequestMapping(value = "/deleteRoundScan", method = RequestMethod.POST)
    public MultiResponse deleteRoundScan( @RequestParam(value = "roundId", required = true) String roundId, @RequestParam(value = "userId", required = true) String userId){

        return userLtssafescanDelegate.deleteRoundScan(roundId, userId);
    }

    /**
     * lts发布评审-查询扫描详情
     * @param roundId 轮次id
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/queryRoundScanDetails", method = RequestMethod.POST)
    public MultiResponse queryRoundScanDetails( @RequestParam(value = "roundId", required = true) String roundId, @RequestParam(value = "userId", required = true) String userId){

        return userLtssafescanDelegate.queryRoundScanDetails(roundId, userId);
    }

    /**
     * lts发布评审-手动执行扫描任务
     *
     * @param userId 用户ID
     * @param scanTaskId 扫描任务ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/executeScanTask", method = RequestMethod.POST)
    public MultiResponse executeScanTask( @RequestParam(value = "userId", required = true) String userId, @RequestParam(value = "scanTaskId", required = false) String scanTaskId){

        return userLtssafescanDelegate.executeScanTask(userId, scanTaskId);
    }

}