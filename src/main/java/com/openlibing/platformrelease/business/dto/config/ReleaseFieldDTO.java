package com.openlibing.platformrelease.business.dto.config;

import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;


/**
 * 发布领域表
 *
 * @author lzl
 * @since 1.0.0 2025-05-22
 */
@Data
public class ReleaseFieldDTO implements Serializable {
    private static final long serialVersionUID = 1L;

	// 主键ID
	@NotNull(message = "ID不能为空", groups = {CommonGroups.updateData.class})
	private Integer id;

	// 领域名称
	@NotBlank(message = "领域名称不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
	private String fieldName;

    private List<ReleaseFieldItemsDTO> releaseFieldItemsList;

}