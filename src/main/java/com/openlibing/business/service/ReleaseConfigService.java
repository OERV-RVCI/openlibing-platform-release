package com.openlibing.business.service;

import com.openlibing.business.dto.config.ReleaseGroupDTO;
import com.openlibing.business.dto.config.ReleaseTemplateConfigDTO;
import com.openlibing.business.query.RepoListQuery;
import com.openlibing.business.query.UserPageQuery;
import com.openlibing.business.vo.config.ReleaseGroupVo;
import com.openlibing.common.domain.DataResult;

import java.util.List;

/**
 * Description: 发布配置
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
public interface ReleaseConfigService {

    DataResult queryRepoList(String userId, String projectId, RepoListQuery query);

    DataResult queryUserList(String userId, String projectId, UserPageQuery query);

    DataResult addTemplate(String userId, String projectId, ReleaseTemplateConfigDTO dto);

    DataResult configTemplate(String userId, String projectId, ReleaseTemplateConfigDTO dto);

    DataResult batchDeleteTemplate(String userId, String projectId, List<Integer> idList);

    DataResult addReleaseGroup(String userId, String projectId, ReleaseGroupDTO dto);

    DataResult updateReleaseGroup(String userId, String projectId, ReleaseGroupDTO dto);

    DataResult deleteReleaseGroup(String userId, String projectId, Integer id);

    DataResult updateReleaseGroupSort(String userId, String projectId, List<ReleaseGroupVo> voList);
}
