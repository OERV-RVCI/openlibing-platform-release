package com.openlibing.business.mapper.config;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.openlibing.business.entity.config.ReleaseTemplateEntity;
import com.openlibing.business.query.RepoPageQuery;
import com.openlibing.business.query.UserPageQuery;
import com.openlibing.business.vo.base.RepoVo;
import com.openlibing.business.vo.config.UserVo;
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
    List<RepoVo> queryRepoListByProjectId(Page<Object> page,
                                          @Param("projectId") String projectId,
                                          @Param("query") RepoPageQuery query);

    // 查询项目下用户
    List<UserVo> queryUserListByProjectId(Page<Object> page,
                                          @Param("projectId") String projectId,
                                          @Param("query") UserPageQuery query);

    // 验证仓库是否已绑定模板
    List<RepoVo> queryRepoListByRepoId(@Param("repoIdSet") Set<Integer> repoIdSet);

    // 验证仓库是否在该项目下
    List<RepoVo> queryRepoByRepoId(@Param("repoIdSet") Set<Integer> repoIdSet);

}