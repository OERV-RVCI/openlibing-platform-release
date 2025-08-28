package com.openlibing.platformrelease.business.controller;

import com.openlibing.common.aspect.logapi.LogApi;
import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.platformrelease.business.dto.decison.ReleaseDecisionDTO;
import com.openlibing.platformrelease.business.service.ReleaseDecisionService;
import com.openlibing.platformrelease.common.aop.permissions.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static com.openlibing.platformrelease.common.constants.LogOperationAndModule.*;

/**
 * @Title: ReleaseDecisionController
 * @Package: com.openlibing.releaseplatform.business.controller
 * @Description:
 * @Author: lidebin
 * @Date: 2025/3/26 15:20
 * @Version: 1.0
 */

@RestController
@RequestMapping("/decision")
public class ReleaseDecisionController {

    @Autowired
    private ReleaseDecisionService releaseDecisionService;

    @RequiresPermissions
    @LogApi(tableName = LOG_PLATFORM_RELEASE, operationModule = OPERATION_MODULE_RELEASE_REVIEW, operation =
            UPDATE_RELEASE_DECISION_REVIEW)
    @PostMapping("/releaseDecision")
    public DataResult<Integer> releaseDecision(@RequestParam(value = "userId")  String userId,
                                      @RequestParam(value = "projectId")  String projectId,
                                      @RequestBody @Validated ReleaseDecisionDTO dto) {
        return releaseDecisionService.releaseDecision(userId, projectId, dto);
    }

    @RequiresPermissions
    @PostMapping("/reRunRelsesePipeline")
    public DataResult<Void> reRunRelsesePipeLine(@RequestParam(value = "userId")  String userId,
                                           @RequestParam(value = "projectId")  String projectId,
                                           @RequestParam (value = "reviewId")  String reviewId) {
        return releaseDecisionService.reRunRelsesePipeline(userId, projectId, reviewId);
    }

}
