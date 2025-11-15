package com.openlibing.platformrelease.business.entity.config;

import com.baomidou.mybatisplus.annotation.TableName;
import com.openlibing.platformrelease.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 发布模板表
 *
 * @author lzl
 * @since 1.0.0 2025-03-18
 */
@Data
@EqualsAndHashCode(callSuper=false)
@TableName("release_template")
public class ReleaseTemplateEntity extends BaseEntity {

    /**
     * 项目ID
     */
	private String projectId;
    /**
     * 分组ID
     */
	private Integer groupId;
    /**
     * 模板名称
     */
	private String templateName;
    /**
     * 发布决策人ID
     */
	private String decisionUserId;
    /**
     * 发布决策人名称
     */
	private String decisionUserName;
    /**
     * 发布方式（1：华为云流水线，2：代码仓发行版）
     */
    private Integer releaseMethod;
    /**
     * 发布流水线ID
     */
    private String pipelineId;
    /**
     * 是否执行病毒扫描（0：否，1：是）
     */
	private Integer haveVirusScan;
    /**
     * 是否执行多人评审（0：否，1：是）
     */
	private Integer haveReview;
    /**
     * 软件包下载途径（1：华为云OBS）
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
     * 是否启用自动评审（0：否-人工评审，1：是-自动评审）
     */
    private Integer autoReview;

    /**
     * 评审单创建方式（1：人工创建，2：自动创建）
     */
    private Integer releaseReviewCreateMethod;

    /**
     * 评审方式（1：人工评审，2：自动评审）
     */
    private Integer releaseReviewMethod;

}