package com.openlibing.platformrelease.business.entity.base;

import com.baomidou.mybatisplus.annotation.TableName;
import com.openlibing.platformrelease.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 评审单评审领域表
 *
 * @author lzl
 * @since 1.0.0 2025-05-27
 */
@Data
@EqualsAndHashCode(callSuper=false)
@TableName("release_field_review")
public class ReleaseFieldReviewEntity extends BaseEntity {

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
}