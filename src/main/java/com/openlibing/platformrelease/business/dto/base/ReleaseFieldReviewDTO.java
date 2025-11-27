package com.openlibing.platformrelease.business.dto.base;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 评审单评审领域表
 *
 * @author lzl
 * @since 1.0.0 2025-05-27
 */
@Data
public class ReleaseFieldReviewDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    private Integer id;

    /**
     * 项目ID
     */
    private String projectId;

    /**
     * 评审单ID
     */
    private Integer reviewId;

    /**
     * 评审领域名称
     */
    private String fieldName;

    private List<ReleaseFieldItemsReviewDTO> releaseFieldItemsList;
}