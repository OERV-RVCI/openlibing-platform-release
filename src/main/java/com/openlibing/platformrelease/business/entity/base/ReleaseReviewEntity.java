package com.openlibing.platformrelease.business.entity.base;

import com.baomidou.mybatisplus.annotation.TableName;
import com.openlibing.platformrelease.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 发布评审单表
 *
 * @author lzl
 * @since 1.0.0 2025-03-18
 */
@Data
@EqualsAndHashCode(callSuper=false)
@TableName("release_review")
public class ReleaseReviewEntity extends BaseEntity {

    /**
     * 项目ID
     */
    private String projectId;

    private String productName;
    private String productVersion;
    /**
     * 模板ID
     */
	private Integer templateId;
    /**
     * 仓库ID
     */
	private Integer repoId;
    /**
     * 仓库名称
     */
	private String repoName;
    /**
     * 仓库链接
     */
    private String repoUrl;
    /**
     * 流水线编号
     */
	private Integer runNumber;
    /**
     * 分支
     */
	private String targetBranch;
    /**
     * 状态（-1：新建状态，0：评审中，1：发布中，2：发布失败，3：发布成功）
     */
	private Integer reviewStatus;
    /**
     * 发布仓地址
     */
    private String releaseUrl;
    /**
     * 发布决策状态（0：未决策，1：已决策）
     */
	private Integer decisionStatus;
    /**
     * 发布决策内容
     */
	private String decisionContent;
    /**
     * 病毒扫描执行状态（0：待执行，1：执行中，2：执行成功，3：执行失败）
     */
    private Integer virusScanStatus;
    /**
     * 发布评审执行状态（0：待执行，1：执行中，2：执行成功，3：执行失败）
     */
    private Integer releaseReviewStatus;



    /**
     * 发布决策人ID
     */
	private String decisionUserId;
    /**
     * 发布决策人名称
     */
	private String decisionUserName;
    /**
     * 发布方式（1：华为云流水线，2：代码仓发行版，3：pypi仓库）
     */
    private String releaseMethod;
    /**
     * 发布流水线ID
     */
    private String pipelineId;
    /**
     * 发布流水线运行ID
     */
    private String pipelineRunId;
    /**
     * 构建流水线编号
     */
    private String cicdPipelineId;
    /**
     * 构建流水线运行编号
     */
    private String cicdPipelineRunId;
    /**
     * 是否执行病毒扫描（0：否，1：是）
     */
	private Integer haveVirusScan;
    /**
     * 是否执行多人评审（0：否，1：是）
     */
	private Integer haveReview;
    /**
     * 软件包下载途径（1：制品包，2：源码包）
     */
    private Integer softwareDownloadType;

    /**
     * obs公钥
     */
    private String obsAk;
    /**
     * obs公钥
     */
    private String obsSk;
    /**
     * obs终端节点
     */
    private String obsEndpoint;
    /**
     * obs桶名称
     */
    private String obsBucketName;
    /**
     * 是否启用自动评审（0：否，1：是）
     */
    private Integer autoReview;
    /**
     * 自动评审执行状态（0：待执行，1：执行中，2：执行成功，3：执行失败）
     */
    private Integer autoReviewStatus;
    /**
     * 自动评审失败次数
     */
    private Integer autoReviewFailCount;
    /**
     * tag名称
     */
    private String tagName;

    /**
     * Release名称
     */
    private String releaseName;
    /**
     * Release描述
     */
    private String releaseDescription;

    /**
     * 评审单tag
     */
    private String reviewTag;

    /**
     * 发布流水线自定义参数
     */
    private String releasePipelineParams;

    /**
     * tag描述
     */
    private String tagMessage;

    /**
     * 1-分支，2-commitId
     */
    private Integer tagSource;

    /**
     * 分支或commitid信息
     */
    private String tagSourceData;

    /**
     * 创建tag执行状态（0：待执行，1：执行中，2：执行成功，3：执行失败）
     */
    private Integer releaseTagStatus;

    private String pypiRepoId;

}