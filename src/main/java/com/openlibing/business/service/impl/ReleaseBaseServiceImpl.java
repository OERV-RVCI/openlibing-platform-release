package com.openlibing.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.openlibing.business.entity.base.ReleaseReviewEntity;
import com.openlibing.business.entity.config.ReleaseGroupEntity;
import com.openlibing.business.enums.DelFlagEnum;
import com.openlibing.business.mapper.base.ReleaseReviewDao;
import com.openlibing.business.mapper.base.ReleaseReviewVirusScanDao;
import com.openlibing.business.mapper.config.ReleaseGroupDao;
import com.openlibing.business.mapper.config.ReleaseTemplateDao;
import com.openlibing.business.mapper.config.ReleaseTemplateRepoDao;
import com.openlibing.business.query.TemplatePageQuery;
import com.openlibing.business.service.ReleaseBaseService;
import com.openlibing.business.vo.base.ReleaseReviewVo;
import com.openlibing.business.vo.config.ReleaseGroupVo;
import com.openlibing.business.vo.config.ReleaseTemplateVo;
import com.openlibing.common.domain.DataResult;
import com.openlibing.common.page.PageData;
import com.openlibing.common.utils.ConvertUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

/**
 * Description: 发布基础功能
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
@Service
public class ReleaseBaseServiceImpl implements ReleaseBaseService {

    @Resource
    private ReleaseReviewDao releaseReviewDao;// 发布评审单
    @Resource
    private ReleaseGroupDao releaseGroupDao; // 发布分组
    @Resource
    private ReleaseTemplateDao releaseTemplateDao; // 发布模板
    @Resource
    private ReleaseTemplateRepoDao releaseTemplateRepoDao; // 发布模板仓库关联
    @Resource
    private ReleaseReviewVirusScanDao releaseReviewVirusScanDao; // 发布评审单病毒扫描详情

    /**
     * 查询发布分组树
     * @param userId
     * @param projectId
     * @return
     */
    @Override
    public DataResult queryReleaseGroupTree(String userId, String projectId) {
        List<ReleaseGroupEntity> groupEntityList = releaseGroupDao.selectList(new LambdaQueryWrapper<ReleaseGroupEntity>()
                .eq(ReleaseGroupEntity::getDelFlag, DelFlagEnum.NO.getCode())
                .eq(StringUtils.isNotBlank(projectId), ReleaseGroupEntity::getProjectId, projectId)
                .orderByDesc(ReleaseGroupEntity::getCreateTime));
        List<ReleaseGroupVo> groupVoList = ConvertUtils.sourceToTarget(groupEntityList, ReleaseGroupVo.class);
        return DataResult.success(buildTree(groupVoList, 0));
    }

    // 递归生成树形结构
    private List<ReleaseGroupVo> buildTree(List<ReleaseGroupVo> source, Integer pid) {
        List<ReleaseGroupVo> tree = new LinkedList<>();
        for (ReleaseGroupVo vo : source) {
            if (vo.getParentId().equals(pid)) {
                vo.setChild(buildTree(source, vo.getId()));
                tree.add(vo);
            }
        }
        return CollectionUtils.isNotEmpty(tree) ? tree : null;
    }

    /**
     * 查询发布模板分页
     * @param userId
     * @param query
     * @return
     */
    @Override
    public DataResult queryReleaseTemplatePage(String userId, String projectId, TemplatePageQuery query) {
        // 查询模板分页数据
        Page<Object> page = query.toPageRequest();
        List<ReleaseTemplateVo> templateVoPage = releaseReviewDao.queryReleaseTemplatePage(page, projectId, query);

        // 查询模板对应的最新一条评审单
        for (ReleaseTemplateVo templateVo : templateVoPage) {
            ReleaseReviewEntity reviewEntity = releaseReviewDao.selectOne(new LambdaQueryWrapper<ReleaseReviewEntity>()
                    .eq(ReleaseReviewEntity::getTemplateId, templateVo.getId())
                    .orderByDesc(ReleaseReviewEntity::getCreateTime) // 按创建时间倒序排列
                    .last("LIMIT 1")); // 限制查询结果为一条

            Optional.ofNullable(reviewEntity)
                    .ifPresent(entity -> templateVo.setReleaseReviewVo(ConvertUtils.sourceToTarget(entity, ReleaseReviewVo.class)));
        }

        return DataResult.success(new PageData<>(templateVoPage, page.getTotal()));
    }
}
