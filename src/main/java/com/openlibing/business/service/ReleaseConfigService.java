package com.openlibing.business.service;

import com.openlibing.business.dto.config.ReleaseTemplateConfigDTO;
import com.openlibing.business.query.RepoPageQuery;
import com.openlibing.business.query.UserPageQuery;
import com.openlibing.common.domain.DataResult;

/**
 * Description: 发布配置
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
public interface ReleaseConfigService {

    DataResult queryRepoList(String userId, String projectId, RepoPageQuery query);

    DataResult queryUserList(String userId, String projectId, UserPageQuery query);

    DataResult configTemplate(String userId, String projectId, ReleaseTemplateConfigDTO dto);
}
