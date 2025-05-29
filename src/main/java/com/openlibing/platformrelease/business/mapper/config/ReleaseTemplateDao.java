package com.openlibing.platformrelease.business.mapper.config;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.openlibing.platformrelease.business.entity.config.ReleaseTemplateEntity;
import com.openlibing.platformrelease.business.query.ReleaseFieldItemsPageQuery;
import com.openlibing.platformrelease.business.query.RepoListQuery;
import com.openlibing.platformrelease.business.query.UserPageQuery;
import com.openlibing.platformrelease.business.vo.base.RepoVo;
import com.openlibing.platformrelease.business.vo.config.ReleaseFieldItemsVo;
import com.openlibing.platformrelease.business.vo.config.UserVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * 发布模板表
 *
 * @author lzl
 * @since 1.0.0 2025-03-18
 */
@Mapper
public interface ReleaseTemplateDao extends BaseMapper<ReleaseTemplateEntity> {

    // 查询项目下仓库
    List<RepoVo> queryRepoListByProjectId(@Param("projectId") String projectId,
                                          @Param("query") RepoListQuery query);

    // 查询项目下用户
    List<UserVo> queryUserListByProjectId(@Param("projectId") String projectId,
                                          @Param("query") UserPageQuery query);

    // 验证仓库是否已绑定模板
    List<RepoVo> queryRepoListByRepoId(@Param("repoIdSet") Set<Integer> repoIdSet,
                                       @Param("templateId") Integer templateId);

    // 验证仓库是否在该项目下
    List<RepoVo> queryRepoByRepoId(@Param("repoIdSet") Set<Integer> repoIdSet);

    // 查询仓库
    RepoVo queryRepoById(@Param("repoId") Integer repoId);

    // 验证决策人是否在该项目下
    List<UserVo> queryDecisionUser(@Param("projectId") String projectId,
                                   @Param("decisionUserId") String decisionUserId,
                                   @Param("decisionUserName") String decisionUserName);

    // 查询发布评审项列表分页
    List<ReleaseFieldItemsVo> queryReleaseFieldItemsPage(Page<Object> page,
                                                         @Param("query") ReleaseFieldItemsPageQuery query,
                                                         @Param("projectId") String projectId);

    // 验证人是否在该项目下
    List<UserVo> queryUserList(@Param("projectId") String projectId,
                               @Param("userIdSet") Set<String> userIdSet);
}