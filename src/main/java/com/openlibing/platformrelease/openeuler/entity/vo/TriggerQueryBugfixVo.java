package com.openlibing.platformrelease.openeuler.entity.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 获取并保存Bugfix
 */
@Data
public class TriggerQueryBugfixVo implements Serializable {

    private String issue_id;
    private String component;
    private String status;
    private String score;
    private String version;
    private String issue_url;
    private String title;
}
