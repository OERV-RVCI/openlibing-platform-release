package com.openlibing.platformrelease.business.entity.base;

import com.baomidou.mybatisplus.annotation.TableName;
import com.openlibing.platformrelease.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 发布评审病毒扫描详情表
 *
 * @author lzl
 * @since 1.0.0 2025-03-18
 */
@Data
@EqualsAndHashCode(callSuper=false)
@TableName("release_review_virus_scan")
public class ReleaseReviewVirusScanEntity extends BaseEntity {

    /**
     * 评审单ID
     */
    private Integer reviewId;
    /**
     * 扫描详情
     */
    private String scanDetails;
    /**
     * 扫描结果
     */
    private String scanResult;
    /**
     * 文件名称
     */
    private String fileName;

    /**
     * 文件路径
     */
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
    private String contentLength;


    /**
     * 文件最后修改时间
     */
    private String lastModified;

}