package com.openlibing.platformrelease.business.dto.config;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 评审领域评审项评审模板关联表
 *
 * @author lzl
 * @since 1.0.0 2025-05-22
 */
@Data
public class ReleaseFieldItemsLinkDTO implements Serializable {

	private Integer id;

	private Integer delFlag;

	private String creatorId;

	private String creatorName;

	private String updaterId;

	private String updaterName;

	private LocalDateTime createTime;

	private LocalDateTime updateTime;

	private Integer projectId;

	private Integer templateId;

	private Integer dataType;

	private Integer dataId;


}