package com.openlibing.platformrelease.business.entity.config;

import com.baomidou.mybatisplus.annotation.TableName;
import com.openlibing.platformrelease.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 发布评审项表
 *
 * @author lzl
 * @since 1.0.0 2025-05-22
 */
@Data
@EqualsAndHashCode(callSuper=false)
@TableName("release_field_items")
public class ReleaseFieldItemsEntity extends BaseEntity {

    /**
     * 项目ID
     */
	private Integer projectId;
    /**
     * 评审领域ID
     */
	private Integer fieldId;
    /**
     * 评审项内容
     */
	private String itemContent;
}