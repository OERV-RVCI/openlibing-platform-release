package com.openlibing.platformrelease.business.service;

import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.platformrelease.business.dto.base.ReleaseReviewDTO;

/**
 * Description: 外部接口
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
public interface ExternalInterfaceService {

    DataResult<Integer> addReleaseReview(ReleaseReviewDTO dto);

    DataResult<Integer> retryAutoReview(ReleaseReviewDTO dto);
}
