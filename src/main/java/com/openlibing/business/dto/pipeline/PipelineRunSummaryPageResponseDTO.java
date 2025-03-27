package com.openlibing.business.dto.pipeline;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Description: 流水线运行统计请求分页DTO
 *
 * @author zhanglei
 * @since 2024-11-30 15:29
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PipelineRunSummaryPageResponseDTO {
    /**
     * 总记录数
     * 用于表示符合查询条件的总记录数，帮助前端计算总页数
     */
    private int total;

    /**
     * 当前页数
     * 表示当前查询的页数，从1开始计数
     */
    private int pageNum;

    /**
     * 页面大小
     * 表示每页显示的记录数
     */
    private int pageSize;

    /**
     * 数据列表
     * 用于存储当前页的流水线运行摘要信息列表，每个元素都是一个流水线运行摘要响应DTO
     */
    private List<PipelineRunSummaryResponseDTO> data;
}