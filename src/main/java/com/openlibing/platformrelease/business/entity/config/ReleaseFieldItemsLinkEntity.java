package com.openlibing.platformrelease.business.entity.config;

import com.baomidou.mybatisplus.annotation.TableName;
import com.openlibing.platformrelease.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 评审项评审模板关联表
 *
 * @author lzl
 * @since 1.0.0 2025-05-22
 */
@Data
@EqualsAndHashCode(callSuper=false)
@TableName("release_field_items_link")
public class ReleaseFieldItemsLinkEntity extends BaseEntity {

    /**
     * 项目ID
     */
	private String projectId;
    /**
     * 模板ID
     */
	private Integer templateId;
    /**
     * 评审领域ID
     */
    private Integer fieldId;
    /**
     * 数据ID
     */
	private Integer dataId;

    /**
     * 评审人ID（多个用英文逗号隔开）
     */
    private String reviewerIds;
}