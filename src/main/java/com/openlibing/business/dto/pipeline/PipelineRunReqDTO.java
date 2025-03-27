package com.openlibing.business.dto.pipeline;

import lombok.Data;

import java.util.List;

/**
 * PipelineRunDTO类用于表示流水线运行的DTO（数据传输对象）
 * 它封装了流水线运行的相关信息，包括状态列表、数据偏移量和数据限制
 */
@Data
public class PipelineRunReqDTO {
    /**
     * 流水线ID
     */
    private String pipelineId;
    /**
     * 状态列表，记录流水线运行的各种状态
     */
    private List<String> status;

    /**
     * 开始时间，表示查询数据的时间范围的起始点
     */
    private Long startTime;

    /**
     * 结束时间，表示查询数据的时间范围的终止点
     */
    private Long endTime;

    /**
     * 数据偏移量，用于分页查询时指定开始位置的偏移量
     */
    private Long offset;

    /**
     * 数据限制，用于分页查询时指定每页的数据量
     */
    private Long limit;

    /**
     * 排序键，用于指定排序的字段
     */
    private String sortKey;

    /**
     * 排序方向，用于指定排序的方式，如升序或降序
     */
    private String sortDir;
}
