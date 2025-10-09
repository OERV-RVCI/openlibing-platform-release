package com.openlibing.platformrelease.openeuler.entity.po;

import lombok.Data;

/**
 * public IssuePO
 *
 * @Author xiongfengbo
 * @since 2022/06/01
 */
@Data
public class GiteeRepoPermissionPO {
    private String id = null;

    private String repoFullName = null;

    private String userId = null;

    private String userLogin = null;

    private String userName = null;

    private String userUrl = null;

    private String type = null;

    private String source = null;

    private String createTime = null;

    private String email = null;
}
