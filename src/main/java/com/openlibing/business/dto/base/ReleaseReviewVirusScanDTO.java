package com.openlibing.business.dto.base;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 发布评审病毒扫描详情表
 *
 * @author lzl
 * @since 1.0.0 2025-03-18
 */
@Data
public class ReleaseReviewVirusScanDTO implements Serializable {

	// 主键ID
	private Integer id;

	// 创建人ID
	private String creatorId;

	// 创建人名称
	private String creatorName;

	// 更新人ID
	private String updaterId;

	// 更新人名称
	private String updaterName;

	// 创建时间
	private LocalDateTime createTime;

	// 更新时间
	private LocalDateTime updateTime;

	// 模板ID
	private Integer templateId;

	// 仓库ID
	private Integer repoId;

}