package com.openlibing.business.dto.pipeline;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Description: 流水线运行统计响应DTO
 *
 * @author zhanglei
 * @since 2024-11-29 19:04
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PipelineRunSummaryRequestDTO {

    // 名称
    private String pipelineName;

    // 排序字段
    private String sortField;

    // 排序方式: ASC升序, DESC降序
    private String sortType;

    // 查询起始时间
    private String startTime;

    // 查询结束时间
    private String endTime;

    // 每页条数
    private int pageSize;

    // 页码
    private int pageNumber;
}
