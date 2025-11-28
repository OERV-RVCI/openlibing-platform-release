package com.openlibing.platformrelease.business.entity.base;

import com.baomidou.mybatisplus.annotation.TableName;
import com.openlibing.platformrelease.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 评审单评审项表
 *
 * @author lzl
 * @since 1.0.0 2025-05-27
 */
@Data
@EqualsAndHashCode(callSuper=false)
@TableName("release_field_items_review")
public class ReleaseFieldItemsReviewEntity extends BaseEntity {

    /**
     * 项目ID
     */
	private String projectId;
    /**
     * 评审领域ID
     */
	private Integer fieldId;
    /**
     * 评审单ID
     */
	private Integer reviewId;

    private Integer itemId;
    /**
     * 评审项内容
     */
	private String itemContent;
    /**
     * 评审项状态（0：评审中，1：通过，2：驳回）
     */
	private Integer itemStatus;
    /**
     * 评审项意见
     */
	private String itemComment;
    /**
     * 评审人ID
     */
	private String reviewerId;
    /**
     * 评审人名称
     */
	private String reviewerName;
}