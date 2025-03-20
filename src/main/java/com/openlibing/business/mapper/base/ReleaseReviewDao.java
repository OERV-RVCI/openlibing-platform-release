package com.openlibing.business.mapper.base;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.openlibing.business.entity.base.ReleaseReviewEntity;
import com.openlibing.business.query.TemplatePageQuery;
import com.openlibing.business.vo.config.ReleaseTemplateVo;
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
}