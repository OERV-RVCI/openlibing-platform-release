package com.openlibing.business.service;

import com.openlibing.business.dto.base.ReleaseReviewDTO;
import com.openlibing.common.domain.DataResult;

/**
 * Description: 外部接口
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
public interface ExternalInterfaceService {

    DataResult addReleaseReview(ReleaseReviewDTO dto);
}
