package com.openlibing.platformrelease.business.dto.config;

import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;


/**
 * 发布分组表
 *
 * @author lzl
 * @since 1.0.0 2025-03-18
 */
@Data
public class ReleaseGroupDTO implements Serializable {

	// 主键ID
	@NotNull(message = "ID不能为空", groups = {CommonGroups.updateData.class})
	private Integer id;

	// 分组名称
	@NotBlank(message = "分组名称不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
	private String groupName;

	// 上级ID（顶层为0）
	@NotNull(message = "上级ID不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
	private Integer parentId;

	// 排序号
	@NotNull(message = "排序号不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
	private Integer sortOrder;

}