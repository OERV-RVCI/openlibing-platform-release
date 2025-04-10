package com.openlibing.platformrelease.business.vo.config;

import lombok.Data;

import java.io.Serializable;
import java.util.List;


/**
 * 发布分组表
 *
 * @author lzl
 * @since 1.0.0 2025-03-18
 */
@Data
public class ReleaseGroupVo implements Serializable {

	// 主键ID
	private Integer id;

	// 项目ID
	private Integer projectId;

	// 项目名称
	private String groupName;

	// 上级ID（顶层为0）
	private Integer parentId;

	// 子集
	List<ReleaseGroupVo> child;

}