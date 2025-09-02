package com.openlibing.platformrelease.openeuler.entity.vo.projectdomin;

import lombok.Data;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 领域名、社区列表包装类
 *
 * @author chentao
 * @since 2021-8-2
 */
@Data
public class DomainVo {
    /**
     * 领域名
     */
    private String domain;

    private Map<String, Object> resultMap = new LinkedHashMap<>();
}
