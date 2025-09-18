package com.openlibing.platformrelease.openeuler.entity.vo.platformboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;


/**
 * 发布情况概览
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CveOrBugfixSumVo implements Serializable {

    private String versionNumSub;
    private String updateDateName;
    private long sumTotal;

}
