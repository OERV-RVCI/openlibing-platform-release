package com.openlibing.common.constants.pipeline;


/**
 * Description: 流水线运行步骤状态枚举
 *
 * @author zhanglei
 * @since 2024-11-29 21:17
 */
public enum PipelineRunStageStatusEnum {

    INIT("INIT", "初始化"),
    QUEUED("QUEUED", "排队"),
    RUNNING("RUNNING", "运行中"),
    CANCELED("CANCELED", "取消"),
    COMPLETED("COMPLETED", "已完成"),
    FAILED("FAILED", "失败"),
    SKIPPED("SKIPPED", "跳过"),
    IGNORED("IGNORED", "忽略"),
    PAUSED("PAUSED", "暂停"),
    SUSPEND("SUSPEND", "挂起"),
    ASYNC_RUNNING("ASYNC_RUNNING", "异步运行"),
    ASYNC_FAILED("ASYNC_FAILED", "异步失败"),
    UNSELECTED("UNSELECTED", "未选择"),
    REDISPATCH("REDISPATCH", "重新调度");

    private final String name;

    private final String msg;

    PipelineRunStageStatusEnum(String name, String msg) {
        this.name = name;
        this.msg = msg;
    }
}
