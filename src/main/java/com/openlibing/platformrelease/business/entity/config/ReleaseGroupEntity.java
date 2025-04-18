package com.openlibing.platformrelease.business.entity.config;

import com.baomidou.mybatisplus.annotation.TableName;
import com.openlibing.platformrelease.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 发布分组表
 *
 * @author lzl
 * @since 1.0.0 2025-03-18
 */
@Data
@EqualsAndHashCode(callSuper=false)
@TableName("release_group")
public class ReleaseGroupEntity extends BaseEntity {

    /**
     * 项目ID
     */
    private String projectId;
    /**
     * 分组名称
     */
    private String groupName;
    /**
     * 上级ID（顶层为0）
     */
    private Integer parentId;
    /**
     * 排序号
     */
    private Integer sortOrder;
}