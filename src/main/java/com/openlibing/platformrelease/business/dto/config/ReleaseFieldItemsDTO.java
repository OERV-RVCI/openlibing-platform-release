package com.openlibing.platformrelease.business.dto.config;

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
public class ReleaseFieldItemsDTO implements Serializable {

	private Integer id;

	private Integer delFlag;

	private String creatorId;

	private String creatorName;

	private String updaterId;

	private String updaterName;

	private LocalDateTime createTime;

	private LocalDateTime updateTime;

	private Integer projectId;

	private Integer fieldId;

	private String itemContent;


}