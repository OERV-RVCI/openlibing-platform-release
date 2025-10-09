package com.openlibing.platformrelease.openeuler.entity.po;

import lombok.Getter;
import lombok.Setter;

/**
 * public IssuePO
 *
 * @Author xiongfengbo
 * @since 2022/06/01
 */
@Getter
@Setter
public class IssuePO {
    private String issueNumber;
    private String title;
    private String state;
    private String issueUrl;
}
