package com.openlibing.platformrelease.openeuler.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 *
 * 漏洞扫面信息表
 *
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CveScanVo {

    /**
     * 主键ID
     */
    private String id;

    /**
     * 文件名称
     */
    @Field("file_name")
    private String fileName;

    /**
     * 文件大小
     */
    @Field("file_size")
    private String fileSize;

    /**
     * 创建人
     */
    @Field("user_name")
    private String userName;

    /**
     * 创建人ID
     */
    @Field("user_id")
    private String userId;

    /**
     * 任务描述
     */
    @Field("task_description")
    private String taskDescription;

    /**
     * 创建时间
     */
    @Field("create_time")
    private String createTime;

    /**
     * 任务状态
     * W: 等待中
     * B: 扫描中
     * R: 已完成
     * F: 已失败
     * S: 已终止
     */
    @Field("scan_state")
    private String scanState;

    /**
     * PDF报告id
     */
    @Field("report_id")
    private String reportId;


    /**
     * report任务状态
     * W: 等待中
     * B: 生成中
     * R: 已生成
     * F: 生成失败
     */
    @Field("report_state")
    private String reportState;

    /**
     * PDF报告生成时间
     */
    @Field("report_create_time")
    private String reportCreateTime;

    /**
     * excel报告生成时间
     */
    @Field("excel_create_time")
    private String excelCreateTime;

    /**
     * excel报告id
     */
    @Field("excel_id")
    private String excelId;

    /**
     * excl报告任务状态
     * W: 等待中
     * B: 生成中
     * R: 已生成
     * F: 生成失败
     */
    @Field("excel_state")
    private String excelState;

    /**
     * 开始时间
     */
    @Field("start_time")
    private String startTime;

    /**
     * 结束时间
     */
    @Field("end_time")
    private String endTime;

    /**
     * 分片任务路径
     */
    @Field("file_path")
    private String filePath;

    /**
     * 分片任务id
     */
    @Field("upload_id")
    private String uploadId;

    /**
     * 扫描任务id
     */
    @Field("task_id")
    private String taskId;

    /**
     * 是否进行扫描---1、已扫描；0、未扫描
     */
    @Field("is_scan")
    private String isScan;

    /**
     * 是否是发布流水线任务
     */
    @Field("is_release")
    private String isRelease;

    /**
     * 发布任务的父id
     */
    @Field("release_parent_id")
    private String releaseParentId;

    /**
     * 扫描的组件数
     */
    @Field("component")
    private Integer component;

    /**
     * 扫描的漏洞
     */
    @Field("vuln")
    private Integer vuln;

    /**
     * update版本
     */
    @Field("version")
    private String version;

    /**
     * 报告二进制
     */
    @Field("excel_binary")
    private String excelBinary;

    /**
     * 漏扫结果统计
     */
    @Field("vuln_count")
    private String vulnCount;

    /**
     * 是否进行复扫  0；表示没有； 1、表示已经完成复扫
     */
    @Field("is_rescan")
    private String isRescan;
}
