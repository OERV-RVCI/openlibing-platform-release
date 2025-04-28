package com.openlibing.platformrelease.business.vo.base;

import lombok.Data;

import java.io.Serializable;


/**
 * 仓库Vo
 *
 * @author lzl
 * @since 1.0.0 2025-03-18
 */
@Data
public class RepoVo implements Serializable {

	// 仓库ID
	private Integer repoId;

	// 仓库名称
	private String repoName;

	// 仓库链接
	private String repoUrl;

	// 项目ID
	private String projectId;

}