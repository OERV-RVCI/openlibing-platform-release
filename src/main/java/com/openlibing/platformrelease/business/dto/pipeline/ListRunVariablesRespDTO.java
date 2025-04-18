package com.openlibing.platformrelease.business.dto.pipeline;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 流水线运行变量响应DTO类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ListRunVariablesRespDTO {
    /**
     * 自定义参数
     */
    private List<RunVariablesDTO> define;
    /**
     * 系统参数
     */
    private List<RunVariablesDTO> system;
    /**
     * 通用参数
     */
    private List<RunVariablesDTO> common;
}
