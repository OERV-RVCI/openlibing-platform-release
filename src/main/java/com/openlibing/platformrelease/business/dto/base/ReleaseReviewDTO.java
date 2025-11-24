package com.openlibing.platformrelease.business.dto.base;

import com.openlibing.platformrelease.business.dto.config.ReleaseFieldItemsDTO;
import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;


/**
 * 发布评审单表
 *
 * @author lzl
 * @since 1.0.0 2025-03-18
 */
@Data
public class ReleaseReviewDTO implements Serializable {

	// 模板ID
	@NotNull(message = "模板ID不能为空", groups = {CommonGroups.addReleaseReviewByUser.class})
	private Integer templateId;

	// 创建人ID
	@NotBlank(message = "创建人ID不能为空", groups = {CommonGroups.addReleaseReviewAuto.class})
	private String creatorId;

	// 仓库ID
	@NotNull(message = "仓库ID不能为空", groups = {CommonGroups.addReleaseReviewByUser.class, CommonGroups.addReleaseReviewAuto.class})
	private Integer repoId;

	// 仓库名称
	private String repoName;

	// 流水线编号
	@NotNull(message = "流水线编号不能为空", groups = {CommonGroups.addReleaseReviewByUser.class, CommonGroups.addReleaseReviewAuto.class})
	private Integer runNumber;

	// 分支
	@NotBlank(message = "分支不能为空", groups = {CommonGroups.addReleaseReviewByUser.class, CommonGroups.addReleaseReviewAuto.class})
	private String targetBranch;

	// 构建流水线编号
	@NotBlank(message = "构建流水线编号不能为空", groups = {CommonGroups.addReleaseReviewAuto.class})
	private String cicdPipelineId;
	// 构建流水线运行编号
	@NotBlank(message = "构建流水线运行编号不能为空", groups = {CommonGroups.addReleaseReviewAuto.class})
	private String cicdPipelineRunId;

    @NotBlank(message = "操作类型不能为空", groups = {CommonGroups.addReleaseReviewAuto.class})
    private String operation;

    private Integer id;

    private List<ReleaseFieldItemsDTO> releaseFieldItems;

    private String productName;

    private String productVersion;

    private List<String> softwareUrls;
}