package com.openlibing.platformrelease.business.dto.config;

import com.openlibing.platformrelease.business.entity.config.RoleInfoEntity;
import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import com.openlibing.platformrelease.business.vo.config.ReleaseFieldVo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Set;


/**
 * 发布模板表
 *
 * @author lzl
 * @since 1.0.0 2025-03-18
 */
@Data
public class ReleaseTemplateConfigDTO implements Serializable {
    private static final long serialVersionUID = 1L;

	// 主键
	@NotNull(message = "ID不能为空", groups = {CommonGroups.updateData.class})
	private Integer id;

	// 分组ID
	private Integer groupId;

	// 模板名称
	@NotBlank(message = "模板名称不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
	private String templateName;

	// 发布决策人ID
	private String decisionUserId;

	// 发布决策人名称
	private String decisionUserName;

	// 发布方式（1：华为云流水线，2：代码仓发行版）
	@NotNull(message = "发布方式不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
	private Integer releaseMethod;

	// 发布流水线ID
	private String pipelineId;

	// 是否执行病毒扫描（0：否，1：是）
	@NotNull(message = "是否执行病毒扫描不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
	private Integer haveVirusScan;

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

	// 是否执行多人评审（0：否，1：是）
	private Integer haveReview;

	// 多人评审内容
	private List<ReleaseFieldVo> fieldVoList;

	// 模板关联的仓库ID
	@NotEmpty(message = "模板关联的仓库ID不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
	private Set<Integer> repoIdSet;

	// 模板关联的仓库用户角色
	@NotEmpty(message = "模板关联的仓库用户角色不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
	private List<RoleInfoEntity> roleInfoEntities;

	// 是否启用自动评审（0：否，1：是）
	@NotNull(message = "是否启用自动评审不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
	private Integer autoReview;

}