package com.openlibing.platformrelease.business.dto.config;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 发布分组表
 *
 * @author lzl
 * @since 1.0.0 2025-03-18
 */
@Data
public class ReleaseGroupDTO implements Serializable {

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

	// 项目ID
	private Integer projectId;

	// 项目名称
	private String groupName;

	// 上级ID（顶层为0）
	private Integer parentId;

}