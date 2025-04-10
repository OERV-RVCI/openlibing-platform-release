package com.openlibing.platformrelease.business.query;

import com.openlibing.platformrelease.common.page.BasePageReqVO;
import lombok.Data;

/**
 * 仓库分页查询参数
 */
@Data
public class RepoPageQuery extends BasePageReqVO {

    // 模板ID
    private String templateId;

    // 仓库名称
    private String repoName;

}
