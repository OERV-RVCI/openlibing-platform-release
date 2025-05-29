package com.openlibing.platformrelease.business.vo.config;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 发布评审项表
 *
 * @author lzl
 * @since 1.0.0 2025-05-22
 */
@Data
public class ReleaseFieldItemsVo implements Serializable {

	/**
	 * 主键ID
	 */
	private Integer id;

	/**
	 * 项目ID
	 */
	private String projectId;
	/**
	 * 评审领域ID
	 */
	private Integer fieldId;
	/**
	 * 评审项内容
	 */
	private String itemContent;
	/**
	 * 创建人名称
	 */
	private String creatorName;
	/**
	 * 创建时间
	 */
	@JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime createTime;
	/**
	 * 更新人名称
	 */
	private String updaterName;
	/**
	 * 更新时间
	 */
	@JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime updateTime;

	/**
	 * 是否启用
	 */
	private Boolean enableStatus;

	// 评审人ID（多个用英文逗号隔开）
	private String reviewerIds;


}