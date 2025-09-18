package com.openlibing.platformrelease.openeuler.entity.vo;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 评审任务同步工作台
 *
 * @Author chentao
 * @since 2022/6/16 11:46
 */
@Data
@Accessors(chain = true)
public class ReviewTaskToWorkingPlatformVo {
    /**
     * 任务名称
     */
    private String taskName;

    /**
     *  评审单id
     */
    private String reviewId;

    /**
     * 任务状态
     */
    private String status;

    /**
     * 任务创建时间
     */
    private String createTime;

    /**
     * 评审任务类型
     */
    private String reviewType;
}

