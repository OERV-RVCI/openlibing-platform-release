package com.openlibing.business.vo.base;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 发布评审单表
 *
 * @author lzl
 * @since 1.0.0 2025-03-18
 */
@Data
public class ReleaseReviewVo implements Serializable {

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
	@JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime createTime;

	// 更新时间
	@JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime updateTime;

	// 模板ID
	private Integer templateId;

	// 仓库ID
	private Integer repoId;

	// 仓库名称
	private String repoName;

	// 流水线编号
	private Integer runNumber;

	// 分支
	private String targetBranch;

	// 状态（0：评审中，1：完成）
	private Integer reviewStatus;

	// 决策状态（0：未决策，1：已决策）
	private Integer decisionStatus;

	// 发布决策内容
	private String decisionContent;

	// 发布决策人ID
	private String decisionUserId;

	// 发布决策人名称
	private String decisionUserName;

	// 是否执行病毒扫描（0：否，1：是）
	private Integer haveVirusScan;

	// 是否执行多人评审（0：否，1：是）
	private Integer haveReview;

	// 软件包下载途径（1：华为云OBS）
	private String softwareDownloadType;

	// obs公钥
	private String obsAk;

	// obs私钥
	private String obsSk;

	// obs终端节点
	private String obsEndpoint;

	// obs桶名称
	private String obsBucketName;

}