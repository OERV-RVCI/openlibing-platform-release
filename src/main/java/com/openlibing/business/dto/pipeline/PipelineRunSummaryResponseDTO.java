package com.openlibing.business.dto.pipeline;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Description: 流水线运行统计请求DTO
 *
 * @author zhanglei
 * @since 2024-11-29 19:34
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PipelineRunSummaryResponseDTO {

    // 名称
    private String pipelineName;

    // 失败次数
    private Long failedCount;

    // 运行次数
    private Long runCount;

    // 成功率
    private Double successRate;

    // 构建次数
    private Long buildCount;

    // 构建成功率
    private Double buildSuccessRate;

    // 部署次数
    private Long deployCount;

    // 部署成功率
    private Double deploySuccessRate;

    // 测试次数
    private Long testCount;

    // 测试成功率
    private Double testSuccessRate;

    // 平均耗时
    private String avgTime;
}
