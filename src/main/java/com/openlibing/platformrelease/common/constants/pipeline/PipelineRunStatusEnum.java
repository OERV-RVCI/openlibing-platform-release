package com.openlibing.platformrelease.common.constants.pipeline;


/**
 * Description: 流水线运行状态枚举
 *
 * @author zhanglei
 * @since 2024-11-29 21:09
 */
public enum PipelineRunStatusEnum {

    COMPLETED("COMPLETED", "已完成"),
    RUNNING("RUNNING", "运行中"),
    FAILED("FAILED", "失败"),
    CANCELED("CANCELED", "取消"),
    PAUSED("PAUSED", "暂停"),
    SUSPEND("SUSPEND", "挂起"),
    IGNORED("IGNORED", "忽略");

    private final String name;

    private final String msg;

    PipelineRunStatusEnum(String name, String msg) {
        this.name = name;
        this.msg = msg;
    }
}
