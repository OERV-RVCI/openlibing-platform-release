package com.openlibing.platformrelease.business.query;

import lombok.Data;

/**
 * 仓库列表查询参数
 */
@Data
public class RepoListQuery {

    // 模板ID
    private String templateId;

    // 仓库名称
    private String repoName;

    // 仓库链接
    private String repoUrl;

}
