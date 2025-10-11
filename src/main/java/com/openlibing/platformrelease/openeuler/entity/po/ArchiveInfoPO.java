package com.openlibing.platformrelease.openeuler.entity.po;

import lombok.Data;

/**
 * 归档信息-->app-publish
 *
 * @author jrsgxtc
 * @since 2023/3/21
 */
@Data
public class ArchiveInfoPO {
    /**
     * 版本号
     */
    private String versionNum;

    /**
     * 发布公告信息
     */
    private byte[] bulletin;

    /**
     * 发布评审信息
     */
    private byte[] reviewDetail;

    /**
     * 归档目标ip
     */
    private String remoteRepoIp;

    /**
     * 发布公告归档地址
     */
    private String bulletinArchivePath;

    /**
     * 评审详情归档地址
     */
    private String reviewArchivePath;

    /**
     * 唯一标识，reviewId
     */
    private String archiveId;

    /**
     * 存储库的所有者或组织
     */
    private String owner;

    /**
     * 存储库的名称
     */
    private String repoName;

    /**
     * 文件在存储库中的路径
     */
    private String filePath;

    /**
     * 分支名称，用于指定要将文件添加到哪个分支中。
     */
    private String branch;

    /**
     *  Gitee 令牌，用于进行身份验证
     */
    private String giteeUploadAccessToken ;
}
