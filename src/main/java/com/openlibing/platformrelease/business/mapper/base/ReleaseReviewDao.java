package com.openlibing.platformrelease.business.mapper.base;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewEntity;
import com.openlibing.platformrelease.business.entity.decision.ProjectCommonAccountInfoEntity;
import com.openlibing.platformrelease.business.query.RepoPageQuery;
import com.openlibing.platformrelease.business.query.ReviewPageQuery;
import com.openlibing.platformrelease.business.query.TemplatePageQuery;
import com.openlibing.platformrelease.business.vo.base.ReleaseReviewVo;
import com.openlibing.platformrelease.business.vo.base.RepoVo;
import com.openlibing.platformrelease.business.vo.config.HwProjectInfoVo;
import com.openlibing.platformrelease.business.vo.config.ReleaseTemplateVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 发布评审单表
 *
 * @author lzl
 * @since 1.0.0 2025-03-18
 */
@Mapper
public interface ReleaseReviewDao extends BaseMapper<ReleaseReviewEntity> {

    // 查询模板分页数据
    List<ReleaseTemplateVo> queryReleaseTemplatePage(Page<Object> page,
                             @Param("projectId") String projectId,
                             @Param("query") TemplatePageQuery query);

    // 根据用户ID查询用户名
    String queryUserName(@Param("userId") String userId);

    // 查询模板配置仓库分页
    List<RepoVo> queryTemplateRepoList(Page<Object> page,
                                       @Param("query") RepoPageQuery query,
                                       @Param("projectId") String projectId);

    // 查询发布评审单分页
    List<ReleaseReviewVo> queryReleaseReviewPage(Page<Object> page,
                                                 @Param("query") ReviewPageQuery query,
                                                 @Param("projectId") String projectId);

    // 查询项目配置
    HwProjectInfoVo queryHwProjectInfoVo(@Param("projectId") String projectId);

    Boolean queryHasPermissions(@Param("userId") String userId,
                                @Param("projectId") String projectId,
                                @Param("role") String role);

    Boolean isAdmin(@Param("userId") String userId);

    List<String> queryUserRole(@Param("userId") String userId,
                               @Param("repoId") Integer repoId,
                               @Param("projectId") String projectId);

    ProjectCommonAccountInfoEntity queryProjectCommonAccountInfoEntity(@Param("projectId") String projectId);
}