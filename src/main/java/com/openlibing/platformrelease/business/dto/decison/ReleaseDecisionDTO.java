package com.openlibing.platformrelease.business.dto.decison;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @Title: ReleaseDecisonDTO
 * @Package: com.openlibing.releaseplatform.business.dto.decison
 * @Description:
 * @Author: lidebin
 * @Date: 2025/3/26 15:42
 * @Version: 1.0
 */

/**
 * 发布决策DTO对象
 */
@Data
public class ReleaseDecisionDTO {
    /**
     * 发布评审单主键ID
     */
    private Integer reviewId;

    /**
     * 发布决策内容
     */
    private String decisionContent;

    /**
     * tag名称
     */
    private String tagName;
    /**
     * Release名称
     */
    private String releaseName;
    /**
     * Release描述
     */
    private String releaseDescription;

    /**
     * 发布流水线自定义参数
     */
    private List<Map<String, String>> releasePipelineParams;

}
