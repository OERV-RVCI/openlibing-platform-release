package com.openlibing.platformrelease.openeuler.entity.vo;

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
public class CveModelVo implements Serializable {

    private String issueTitle;
    private String versionNumSub;

}
