package com.openlibing.business.entity.base;

import com.baomidou.mybatisplus.annotation.TableName;
import com.openlibing.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 发布评审病毒扫描详情表
 *
 * @author lzl
 * @since 1.0.0 2025-03-18
 */
@Data
@EqualsAndHashCode(callSuper=false)
@TableName("release_review_virus_scan")
public class ReleaseReviewVirusScanEntity extends BaseEntity {

    /**
     * 模板ID
     */
	private Integer templateId;
    /**
     * 仓库ID
     */
	private Integer repoId;
}