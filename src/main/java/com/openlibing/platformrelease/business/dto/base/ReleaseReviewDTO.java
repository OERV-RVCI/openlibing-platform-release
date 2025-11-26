package com.openlibing.platformrelease.business.dto.base;

import com.openlibing.platformrelease.business.dto.config.ReleaseFieldDTO;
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
//	@NotNull(message = "仓库ID不能为空", groups = {CommonGroups.addReleaseReviewByUser.class, CommonGroups.addReleaseReviewAuto.class})
	private Integer repoId;

    // 发布流水线ID
    private String pipelineId;

	// 仓库名称
	private String repoName;

	// 流水线编号
	private Integer runNumber;

	// 分支
	private String targetBranch;

	// 构建流水线编号
	private String cicdPipelineId;
	// 构建流水线运行编号
	private String cicdPipelineRunId;

    private String operation;

    private Integer id;

    private Integer haveReview;

    private List<ReleaseFieldDTO>  fieldItemList;

    @NotBlank(message = "产品名称不能为空", groups = {CommonGroups.submitReleaseReview.class})
    private String productName;

    @NotBlank(message = "产品版本不能为空", groups = {CommonGroups.submitReleaseReview.class})
    private String productVersion;

    @NotBlank(message = "发布软件包不能为空", groups = {CommonGroups.submitReleaseReview.class})
    private List<String> softwareUrls;

    private String obsBucketName;

    private String obsEndpoint;

    private Integer releaseMethod;
}