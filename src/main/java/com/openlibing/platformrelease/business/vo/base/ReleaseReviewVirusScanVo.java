package com.openlibing.platformrelease.business.vo.base;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 发布评审病毒扫描详情表
 *
 * @author lzl
 * @since 1.0.0 2025-03-18
 */
@Data
public class ReleaseReviewVirusScanVo implements Serializable {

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

    // 创建时间
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    // 更新时间
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    // 评审单ID
    private Integer reviewId;

    // 扫描详情
    private String scanDetails;

    // 扫描结果
    private String scanResult;

    // 文件名称
    private String fileName;

    // 文件路径
    private String filePath;

    /**
     * 下载软件包的一致性检查结果
     */
    private String integrityCheck;

    /**
     * 下载软件包的sha256值
     */
    private String sha256Sum;

    /**
     * 文件大小
     */
    private Long contentLength;


    /**
     * 文件最后修改时间
     */
    private String lastModified;


}