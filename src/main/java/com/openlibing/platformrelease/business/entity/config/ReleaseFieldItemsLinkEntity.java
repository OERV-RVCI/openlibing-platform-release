package com.openlibing.platformrelease.business.entity.config;

import com.baomidou.mybatisplus.annotation.TableName;
import com.openlibing.platformrelease.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 评审领域评审项评审模板关联表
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
	private Integer projectId;
    /**
     * 模板ID
     */
	private Integer templateId;
    /**
     * 数据类型（1：评审领域，2：评审项）
     */
	private Integer dataType;
    /**
     * 数据ID
     */
	private Integer dataId;
}