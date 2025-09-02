package com.openlibing.platformrelease.openeuler.entity.vo.lts;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *@author lidebin11
 *@data 2024/9/22 9:45
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LtsAtTestResultVo {

    private String id;

    private String testSuiteName;

    private String arrch64Status;

    private String x8664Status;

    private String arrch64Switch;

    private String x8664Switch;

    private String sortFlag;
}
