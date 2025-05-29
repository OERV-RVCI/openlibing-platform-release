package com.openlibing.platformrelease.business.entity.config;

import com.baomidou.mybatisplus.annotation.TableName;
import com.openlibing.platformrelease.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 发布领域表
 *
 * @author lzl
 * @since 1.0.0 2025-05-22
 */
@Data
@EqualsAndHashCode(callSuper=false)
@TableName("release_field")
public class ReleaseFieldEntity extends BaseEntity {

    /**
     * 项目ID
     */
	private String projectId;
    /**
     * 评审领域名称
     */
	private String fieldName;
}