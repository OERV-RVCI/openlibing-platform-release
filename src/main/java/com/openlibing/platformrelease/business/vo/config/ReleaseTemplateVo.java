package com.openlibing.platformrelease.business.vo.config;

import com.openlibing.platformrelease.business.vo.base.ReleaseReviewVo;
import lombok.Data;

import java.io.Serializable;
import java.util.List;


/**
 * 发布模板表
 *
 * @author lzl
 * @since 1.0.0 2025-03-18
 */
@Data
public class ReleaseTemplateVo implements Serializable {
    private static final long serialVersionUID = 1L;

    // 主键ID
    private Integer id;

    // 项目ID
    private Integer projectId;

    // 分组ID
    private Integer groupId;

    // 模板名称
    private String templateName;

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


    // 发布评审单
    private ReleaseReviewVo releaseReviewVo;

    // 仓库ID集合
    private List<Integer> repoIdList;

    // 是否启用自动评审（0：否，1：是）
    private Integer autoReview;

    // 创建人名称
    private String creatorName;

    // 创建时间
    private String createTime;

    // 模板关联的仓库id
    private Integer repoId;

    /**
     * 模板关联的仓库链接
     */
    private  String repoUrl;
}