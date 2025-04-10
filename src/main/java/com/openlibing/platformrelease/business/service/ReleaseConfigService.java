package com.openlibing.platformrelease.business.service;

import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.platformrelease.business.dto.config.ReleaseTemplateConfigDTO;
import com.openlibing.platformrelease.business.query.RepoListQuery;
import com.openlibing.platformrelease.business.query.UserPageQuery;

/**
 * Description: 发布配置
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
public interface ReleaseConfigService {

    DataResult queryRepoList(String userId, String projectId, RepoListQuery query);

    DataResult queryUserList(String userId, String projectId, UserPageQuery query);

    DataResult configTemplate(String userId, String projectId, ReleaseTemplateConfigDTO dto);
}
