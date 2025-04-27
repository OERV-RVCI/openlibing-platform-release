package com.openlibing.platformrelease.business.entity.config;

import com.baomidou.mybatisplus.annotation.TableName;
import com.openlibing.platformrelease.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 发布模板仓库关联表
 *
 * @author lzl
 * @since 1.0.0 2025-03-18
 */
@Data
@EqualsAndHashCode(callSuper=false)
@TableName("release_template_repo")
public class ReleaseTemplateRepoEntity extends BaseEntity {

    /**
     * 项目ID
     */
    private String projectId;
    /**
     * 模板ID
     */
    private Integer templateId;
    /**
     * 仓库ID
     */
    private Integer repoId;
}