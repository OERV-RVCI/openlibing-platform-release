package com.openlibing.business.dto.pipeline;

import lombok.Data;

import java.util.List;

/**
 * 运行流水线数据传输对象
 * 该类用于封装运行流水线所需的参数信息
 */
@Data
public class RunPipelineDTO {
    /**
     * 标签名称
     * 用于指定代码仓库中的特定标签
     */
    private String tag;

    /**
     * 分支名称
     * 用于指定代码仓库中的特定分支
     */
    private String branch;

    /**
     * 仓库地址
     * 用于指定代码仓库的地址
     */
    private String repo;

    /**
     * 构建类型
     * 用于指定构建的类型，例如Debug或Release
     */
    private String buildType;

    /**
     * Git类型
     * 用于指定Git仓库的类型，例如GitHub、GitLab等
     */
    private String gitType;

    /**
     * 流水线ID
     * 用于唯一标识一个流水线
     */
    private String pipelineId;

    /**
     * 变量列表
     * 包含运行流水线所需的各种变量信息
     */
    private List<RunPipelineVariableDTO> variables;

    /**
     * 仓库类型为git时需要endpointId参数定位
     */
    private String endpointId;
}
