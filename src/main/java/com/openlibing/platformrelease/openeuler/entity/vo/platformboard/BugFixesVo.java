package com.openlibing.platformrelease.openeuler.entity.vo.platformboard;

import lombok.Data;

import java.io.Serializable;

/**
 * 高危漏洞修复概览
 */
@Data
public class BugFixesVo implements Serializable {

    private String issueTitle;
    private String software;
    private double scoreNumber;

}
