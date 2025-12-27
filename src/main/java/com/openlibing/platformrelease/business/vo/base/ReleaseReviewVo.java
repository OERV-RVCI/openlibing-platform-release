package com.openlibing.platformrelease.business.vo.base;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.openlibing.platformrelease.business.dto.base.ReleaseFieldReviewDTO;
import com.openlibing.platformrelease.business.vo.config.ReleaseCentralRepoInfoVo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 发布评审单表
 *
 * @author lzl
 * @since 1.0.0 2025-03-18
 */
@Data
public class ReleaseReviewVo implements Serializable {

    // 主键ID
    private Integer id;

    // 创建人ID
    private String creatorId;

    // 创建人名称
    private String creatorName;

    // 更新人ID
    private String updaterId;

    // 更新人名称
    private String updaterName;

    private String productName;

    private String productVersion;

    // 创建时间
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    // 更新时间
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    // 模板ID
    private Integer templateId;

    // 模板名称
    private String templateName;

    // 仓库ID
    private Integer repoId;

    // 仓库名称
    private String repoName;

    // 仓库链接
    private String repoUrl;

    // 流水线编号
    private Integer runNumber;

    // 分支
    private String targetBranch;

    // 状态（0：评审中，1：完成）
    private Integer reviewStatus;

    // 发布仓地址
    private String releaseUrl;

    // 决策状态（0：未决策，1：已决策）
    private Integer decisionStatus;

    // 病毒扫描执行状态（0：待执行，1：执行中，2：执行成功，3：执行失败）
    private Integer virusScanStatus;

    // 发布评审执行状态（0：待执行，1：执行中，2：执行成功，3：执行失败）
    private Integer releaseReviewStatus;

    // 发布决策内容
    private String decisionContent;

    // 发布决策人ID
    private String decisionUserId;

    // 发布决策人名称
    private String decisionUserName;

    /**
     * 发布方式（1：华为云流水线，2：代码仓发行版，3：pypi仓库）
     */
    private String releaseMethod;

    // 发布流水线ID
    private String pipelineId;

    // 是否执行病毒扫描（0：否，1：是）
    private Integer haveVirusScan;

    // 是否执行多人评审（0：否，1：是）
    private Integer haveReview;

    /**
     * 构建流水线编号
     */
    private String cicdPipelineId;

    /**
     * 构建流水线运行编号
     */
    private String cicdPipelineRunId;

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

    // 病毒扫描结果
    private Map<String, Integer> ScanVirusScanVoSum;

    private List<ReleaseReviewVirusScanVo> scanVirusScanVoList;

    List<ReleaseFieldReviewDTO> fieldItemList;

    /**
     * 评审单tag
     */
    private String reviewTag;

    /**
     * 发布流水线自定义参数
     */
    private List<Map<String, String>> releasePipelineParams;

    private List<String> softwareUrls;

    private String obsBucketName;

    private String obsEndpoint;

    /**
     * tag描述
     */
    private String tagMessage;

    /**
     * 0-分支，1-commitId
     */
    private Integer tagSource;

    /**
     * 分支或commitid信息
     */
    private String tagSourceData;

    /**
     * 发布到pypi的仓库地址
     */
    private String pypiRepositoryUrl;

    /**
     * 软件包下载途径（1：制品包，2：源码包）
     */
    private Integer softwareDownloadType;

    /**
     * 软件包发布结果列表
     */
    private List<ReleaseResultVo> releaseResultList;

    private List<ReleaseCentralRepoInfoVo> centralRepoInfoList;

    private List<Integer> pypiRepoIds;
}