package com.openlibing.platformrelease.business.dto.base;

import com.openlibing.platformrelease.business.dto.config.ReleaseFieldDTO;
import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import com.openlibing.platformrelease.business.vo.base.ReleaseReviewVirusScanVo;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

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
    private Integer templateId;

    // 创建人ID
    @NotBlank(message = "创建人ID不能为空", groups = {CommonGroups.addReleaseReviewAuto.class})
    private String creatorId;

    // 仓库ID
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

    private List<ReleaseFieldDTO> fieldItemList;

    @NotBlank(message = "产品名称不能为空", groups = {CommonGroups.submitReleaseReview.class})
    private String productName;

    @NotBlank(message = "产品版本不能为空", groups = {CommonGroups.submitReleaseReview.class})
    private String productVersion;

    @NotEmpty(message = "发布软件包不能为空", groups = {CommonGroups.submitReleaseReview.class})
    private List<String> softwareUrls;

    private String obsBucketName;

    private String obsEndpoint;

    private String releaseMethod;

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
     * 软件包下载途径（1：制品包，2：源码包）
     */
    private Integer softwareDownloadType;

    /**
     * tag名称
     */
    private String tagName;

    /**
     * 病毒扫描包信息列表
     */
    private List<ReleaseReviewVirusScanVo> scanVirusScanVoList;

    /**
     * 发布名称
     */
    private String releaseName;

    /**
     * 发布描述
     */
    private String releaseDescription;


}