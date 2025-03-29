package com.openlibing.business.controller;

import com.openlibing.business.dto.decison.ReleaseDecisionDTO;
import com.openlibing.business.service.ReleaseDecisionService;
import com.openlibing.common.domain.DataResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @Title: ReleaseDecisionController
 * @Package: com.openlibing.business.controller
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

    @PostMapping("/releaseDecision")
    public DataResult releaseDecision(@RequestParam(value = "userId")  String userId,
                                      @RequestParam(value = "projectId")  String projectId,
                                      @RequestBody @Validated ReleaseDecisionDTO dto) {
        return releaseDecisionService.releaseDecision(userId, projectId, dto);
    }

    @PostMapping("/reRunRelsesePipeline")
    public DataResult reRunRelsesePipeLine(@RequestParam(value = "userId")  String userId,
                                           @RequestParam(value = "projectId")  String projectId,
                                           @RequestParam (value = "reviewId")  String reviewId) {
        return releaseDecisionService.reRunRelsesePipeline(userId, projectId, reviewId);
    }

}
