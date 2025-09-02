package com.openlibing.platformrelease.openeuler.entity.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 超期cve清单
 */
@Data
public class OverdueCveVo implements Serializable {

    private String sig;
    private String overdueWarningTime;
    private String issueId;
    private String issueUrl;
    private String affectedSoftware;
    private String cvssScore;
    private String cveNum;
}
