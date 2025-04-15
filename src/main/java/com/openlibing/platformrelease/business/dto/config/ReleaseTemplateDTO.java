package com.openlibing.platformrelease.business.dto.config;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 发布模板表
 *
 * @author lzl
 * @since 1.0.0 2025-03-18
 */
@Data
public class ReleaseTemplateDTO implements Serializable {
    private static final long serialVersionUID = 1L;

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

	// 分组ID
	private Integer groupId;

	// 模板名称
	private String templateName;

	// 发布决策人ID
	private String decisionUserId;

	// 发布决策人名称
	private String decisionUserName;

	// 是否执行病毒扫描（0：否，1：是）
	private Integer haveVirusScan;

	// 是否执行多人评审（0：否，1：是）
	private Integer haveReview;

	// 软件包下载途径（1：华为云OBS）
	private Integer softwareDownloadType;

	// obs公钥
	private String obsAk;

	// obs私钥
	private String obsSk;

	// obs终端节点
	private String obsEndpoint;

	// obs桶名称
	private String obsBucketName;

}