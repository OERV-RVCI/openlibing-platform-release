package com.openlibing.business.dto.pipeline;

import lombok.Data;

/**
 * PipelineRunDTO类用于表示流水线运行的DTO（数据传输对象）
 * 它封装了流水线运行的相关信息，包括状态列表、数据偏移量和数据限制
 */
@Data
public class PipelineRunLogDTO {
    /**
     * 流水线的唯一标识符
     */
    String pipelineId;

    /**
     * 流水线运行的唯一标识符
     */
    String pipelineRunId;

    /**
     * 作业运行的唯一标识符
     */
    String jobRunId;

    /**
     * 步骤运行的唯一标识符
     */
    String stepRunId;

    /**
     * 日志开始读取的偏移量
     */
    Long startOffset;

    /**
     * 日志结束读取的偏移量
     */
    Long endOffset;

    /**
     * 单次查询的日志条数限制
     */
    Long limit;

    /**
     * 日志的排序方式
     */
    String sort;

    /**
     * 查询日志数据的偏移量
     */
    Long offset;
}
