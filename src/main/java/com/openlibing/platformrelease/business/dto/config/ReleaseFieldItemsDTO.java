/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2025. All rights reserved.
 */

package com.openlibing.platformrelease.business.dto.config;

import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;


/**
 * 发布评审项表
 *
 * @author lzl
 * @since 1.0.0 2025-05-22
 */
@Data
public class ReleaseFieldItemsDTO implements Serializable {

	@NotNull(message = "ID不能为空", groups = {CommonGroups.updateData.class})
	private Integer id;

	@NotNull(message = "评审领域ID不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
	private Integer fieldId;

	@NotBlank(message = "评审项内容不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
	private String itemContent;

    private String reviewerIds;

    private boolean enableStatus;
}