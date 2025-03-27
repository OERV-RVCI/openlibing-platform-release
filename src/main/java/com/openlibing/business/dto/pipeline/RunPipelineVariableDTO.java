package com.openlibing.business.dto.pipeline;

import lombok.Data;

@Data
public class RunPipelineVariableDTO {
    /**
     * 参数名称
     */
    private String name;
    /**
     * 参数值
     */
    private String value;
}
