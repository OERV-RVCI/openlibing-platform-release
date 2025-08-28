package com.openlibing.platformrelease.business.service;

import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.platformrelease.business.dto.decison.ReleaseDecisionDTO;

/**
 * @Title: ReleaseDecisionService
 * @Package: com.openlibing.releaseplatform.business.service.impl
 * @Description:
 * @Author: lidebin
 * @Date: 2025/3/26 15:34
 * @Version: 1.0
 */

public interface ReleaseDecisionService {

    DataResult<Integer> releaseDecision(String userId, String projectId, ReleaseDecisionDTO dto);

    DataResult<Void> reRunRelsesePipeline(String userId, String projectId, String reviewId);

}
