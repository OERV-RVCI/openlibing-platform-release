package com.openlibing.platformrelease.business.entity;

import cn.hutool.core.date.DateTime;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.Date;

/**
 * obs_info;
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("obs_info")
public class ObsInfo implements Serializable, Cloneable {
    /**
     * 主键id
     */
    private Integer id;
    /**
     * openlibing项目
     */
    private Integer projectId;
    /**
     * 桶名称
     */
    private String bucketName;
    /**
     * 创建时间
     */
    private String createdTime;

    /**
     * 更新人
     */
    private String createdBy;

    /**
     * 创建时间
     */
    private String updateTime;

    /**
     * 桶策略
     */
    private String policy;

    /**
     * 桶展示开关
     */
    private String status;

    /**
     * 桶所在区域
     */
    private String location;

    /**
     * 操作人
     */
    private long storageSize;

    /**
     * 桶存储类别
     */
    private String storageClass;

    /**
     * 桶对象数量
     */
    private long objectNum;

    /**
     * 桶对象数量
     */
    private long  storageUsage;

    @TableField(exist = false)
    private int pageSize;

    @TableField(exist = false)
    private int pageNum;

    @TableField(exist = false)
    private long offset;

    @TableField(exist = false)
    private long pageCount;

    @TableField(exist = false)
    private String filePath;

    @TableField(exist = false)
    private String prevMarker;

    @TableField(exist = false)
    private String type;
}