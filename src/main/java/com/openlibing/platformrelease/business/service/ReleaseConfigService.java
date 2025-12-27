package com.openlibing.platformrelease.business.service;

import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.platformrelease.business.dto.config.ReleaseCentralRepoInfoDTO;
import com.openlibing.platformrelease.business.dto.config.ReleaseFieldDTO;
import com.openlibing.platformrelease.business.dto.config.ReleaseFieldItemsDTO;
import com.openlibing.platformrelease.business.dto.config.ReleaseGroupDTO;
import com.openlibing.platformrelease.business.dto.config.ReleaseTemplateConfigDTO;
import com.openlibing.platformrelease.business.entity.config.RoleInfoEntity;
import com.openlibing.platformrelease.business.query.ReleaseFieldItemsPageQuery;
import com.openlibing.platformrelease.business.query.RepoListQuery;
import com.openlibing.platformrelease.business.query.UserPageQuery;
import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import com.openlibing.platformrelease.business.vo.base.RepoVo;
import com.openlibing.platformrelease.business.vo.config.ReleaseCentralRepoInfoVo;
import com.openlibing.platformrelease.business.vo.config.ReleaseFieldItemsVo;
import com.openlibing.platformrelease.business.vo.config.ReleaseFieldVo;
import com.openlibing.platformrelease.business.vo.config.ReleaseGroupVo;
import com.openlibing.platformrelease.business.vo.config.UserVo;
import com.openlibing.platformrelease.common.page.PageData;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Description: 发布配置
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
public interface ReleaseConfigService {

    DataResult<List<RepoVo>> queryRepoList(String userId, String projectId, RepoListQuery query);

    DataResult<List<UserVo>> queryUserList(String userId, String projectId, UserPageQuery query);

    DataResult<Integer> addTemplate(String userId, String projectId, ReleaseTemplateConfigDTO dto);

    DataResult<Integer> configTemplate(String userId, String projectId, ReleaseTemplateConfigDTO dto);

    DataResult<Void> batchDeleteTemplate(String userId, String projectId, List<Integer> idList);

    DataResult<Integer> addReleaseGroup(String userId, String projectId, ReleaseGroupDTO dto);

    DataResult<Integer> updateReleaseGroup(String userId, String projectId, ReleaseGroupDTO dto);

    DataResult<Void> deleteReleaseGroup(String userId, String projectId, Integer id);

    DataResult<List<Integer>> updateReleaseGroupSort(String userId, String projectId, List<ReleaseGroupVo> voList);

    DataResult<Integer> addReleaseField(String userId, String projectId, ReleaseFieldDTO dto);

    DataResult<Integer> updateReleaseField(String userId, String projectId, ReleaseFieldDTO dto);

    DataResult<Void> deleteReleaseField(String userId, String projectId, Integer id);

    DataResult<List<ReleaseFieldVo>> queryReleaseFieldList(String userId, String projectId);

    DataResult<Integer> addReleaseFieldItems(String userId, String projectId, ReleaseFieldItemsDTO dto);

    DataResult<Integer> updateReleaseFieldItems(String userId, String projectId, ReleaseFieldItemsDTO dto);

    DataResult<Void> deleteReleaseFieldItems(String userId, String projectId, List<Integer> idList);

    DataResult<PageData<ReleaseFieldItemsVo>> queryReleaseFieldItemsPage(String userId, String projectId, ReleaseFieldItemsPageQuery query);

    DataResult<List<ReleaseFieldVo>> queryReleaseFieldItemsList(String userId, String projectId, Integer templateId);

    DataResult<List<RoleInfoEntity>> queryRepoUserRole(String userId, String projectId);

    DataResult<List<ReleaseCentralRepoInfoVo>> queryCentralRepoInfoList(String userId, String projectId);

    DataResult<Integer> addCentralRepoInfo(String userId, String projectId, ReleaseCentralRepoInfoDTO dto);

    DataResult<Integer> deleteCentralRepoInfo(String userId, String projectId, List<Integer> idList);

    DataResult<Integer> updateCentralRepoInfo(String userId, String projectId, ReleaseCentralRepoInfoDTO dto);
}
