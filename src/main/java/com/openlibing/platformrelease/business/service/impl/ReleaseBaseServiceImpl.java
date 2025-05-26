package com.openlibing.platformrelease.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.platformrelease.business.dto.base.ReleaseReviewDTO;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewEntity;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewVirusScanEntity;
import com.openlibing.platformrelease.business.entity.config.ReleaseGroupEntity;
import com.openlibing.platformrelease.business.entity.config.ReleaseTemplateEntity;
import com.openlibing.platformrelease.business.entity.config.ReleaseTemplateRepoEntity;
import com.openlibing.platformrelease.business.enums.DelFlagEnum;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewVirusScanDao;
import com.openlibing.platformrelease.business.mapper.config.ReleaseGroupDao;
import com.openlibing.platformrelease.business.mapper.config.ReleaseTemplateDao;
import com.openlibing.platformrelease.business.mapper.config.ReleaseTemplateRepoDao;
import com.openlibing.platformrelease.business.query.RepoPageQuery;
import com.openlibing.platformrelease.business.query.ReviewPageQuery;
import com.openlibing.platformrelease.business.query.TemplatePageQuery;
import com.openlibing.platformrelease.business.service.ReleaseBaseService;
import com.openlibing.platformrelease.business.vo.base.ReleaseReviewVirusScanVo;
import com.openlibing.platformrelease.business.vo.base.ReleaseReviewVo;
import com.openlibing.platformrelease.business.vo.base.RepoVo;
import com.openlibing.platformrelease.business.vo.config.ReleaseGroupVo;
import com.openlibing.platformrelease.business.vo.config.ReleaseTemplateVo;
import com.openlibing.platformrelease.common.page.PageData;
import com.openlibing.platformrelease.common.utils.ConvertUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Description: 发布基础功能
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
@Slf4j
@Service
public class ReleaseBaseServiceImpl extends ServiceImpl<ReleaseGroupDao, ReleaseGroupEntity> implements ReleaseBaseService {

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

    @Autowired
    private ReleaseDecisionServiceImpl releaseDecisionServiceImpl;

    @Autowired
    private ExternalInterfaceServiceImpl externalInterfaceServiceImpl;

    /**
     * 查询发布分组树
     * @param userId
     * @param projectId
     * @return
     */
    @Override
    public DataResult<List<ReleaseGroupVo>> queryReleaseGroupTree(String userId, String projectId) {
        List<ReleaseGroupEntity> groupEntityList = releaseGroupDao.selectList(new LambdaQueryWrapper<ReleaseGroupEntity>()
                .eq(ReleaseGroupEntity::getDelFlag, DelFlagEnum.NO.getCode())
                .eq(StringUtils.isNotBlank(projectId), ReleaseGroupEntity::getProjectId, projectId)
                .orderByDesc(ReleaseGroupEntity::getSortOrder));
        List<ReleaseGroupVo> groupVoList = ConvertUtils.sourceToTarget(groupEntityList, ReleaseGroupVo.class);
        return DataResult.successData(buildTree(groupVoList, 0));
    }

    // 递归生成树形结构
    public List<ReleaseGroupVo> buildTree(List<ReleaseGroupVo> source, Integer pid) {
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
    public DataResult<PageData<ReleaseTemplateVo>> queryReleaseTemplatePage(String userId, String projectId, TemplatePageQuery query) {
        // 查询模板分页数据
        Page<Object> page = query.toPageRequest();
        List<ReleaseTemplateVo> templateVoPage = releaseReviewDao.queryReleaseTemplatePage(page, projectId, query);

        // 查询模板对应的最新一条评审单
        for (ReleaseTemplateVo templateVo : templateVoPage) {
            ReleaseReviewEntity reviewEntity = releaseReviewDao.selectOne(new LambdaQueryWrapper<ReleaseReviewEntity>()
                    .eq(ReleaseReviewEntity::getDelFlag, DelFlagEnum.NO.getCode())
                    .eq(ReleaseReviewEntity::getTemplateId, templateVo.getId())
                    .orderByDesc(ReleaseReviewEntity::getCreateTime) // 按创建时间倒序排列
                    .last("LIMIT 1")); // 限制查询结果为一条

            Optional.ofNullable(reviewEntity)
                    .ifPresent(entity -> templateVo.setReleaseReviewVo(ConvertUtils.sourceToTarget(entity, ReleaseReviewVo.class)));


            List<ReleaseTemplateRepoEntity> templateRepoEntityList = releaseTemplateRepoDao.selectList(new LambdaQueryWrapper<ReleaseTemplateRepoEntity>()
                    .eq(ReleaseTemplateRepoEntity::getDelFlag, DelFlagEnum.NO.getCode())
                    .eq(ReleaseTemplateRepoEntity::getTemplateId, templateVo.getId()));
            if (CollectionUtils.isNotEmpty(templateRepoEntityList)) {
                templateVo.setRepoIdList(templateRepoEntityList.stream().map(ReleaseTemplateRepoEntity::getRepoId).collect(Collectors.toList()));
            }
        }

        return DataResult.successData(new PageData<>(templateVoPage, page.getTotal()));
    }

    /**
     * 查询模板配置仓库分页
     * @param userId
     * @param projectId
     * @param query
     * @return
     */
    @Override
    public DataResult<PageData<RepoVo>> queryTemplateRepoList(String userId, String projectId, RepoPageQuery query) {
        Page<Object> page = query.toPageRequest();
        List<RepoVo> repoList = releaseReviewDao.queryTemplateRepoList(page, query, projectId);
        return DataResult.successData(new PageData<>(repoList, page.getTotal()));
    }

    /**
     * 手动添加发布评审单
     * @param userId
     * @param projectId
     * @param dto
     * @return
     */
    @Override
    public DataResult<Integer> addReleaseReview(String userId, String projectId, ReleaseReviewDTO dto) {
        try {
            // 查询该流水线是否已存在该仓库发布评审单
            ReleaseReviewEntity reviewEntityOld = releaseReviewDao.selectOne(new LambdaQueryWrapper<ReleaseReviewEntity>()
                    .eq(ReleaseReviewEntity::getDelFlag, DelFlagEnum.NO.getCode())
                    .eq(ReleaseReviewEntity::getRepoId, dto.getRepoId())
                    .eq(ReleaseReviewEntity::getRunNumber, dto.getRunNumber())
                    .last("LIMIT 1"));
            if (reviewEntityOld != null) {
                return DataResult.failureMessage("该流水线已存在该仓库发布评审单");
            }
            dto.setCreatorId(userId);
            ReleaseReviewEntity reviewEntity = ConvertUtils.sourceToTarget(dto, ReleaseReviewEntity.class);
            // 查询模板
            ReleaseTemplateEntity templateEntity = releaseTemplateDao.selectOne(
                    new LambdaQueryWrapper<ReleaseTemplateEntity>()
                            .eq(ReleaseTemplateEntity::getId, dto.getTemplateId())
                            .eq(ReleaseTemplateEntity::getProjectId, projectId)
            );
            if (templateEntity == null) {
                return DataResult.failureMessage("未找到对应的模板记录");
            }
            // 验证仓库是否在该项目下
            Set<Integer> repoIdSet = Collections.singleton(dto.getRepoId());
            List<RepoVo> repoVos = releaseTemplateDao.queryRepoByRepoId(repoIdSet);
            if (CollectionUtils.isEmpty(repoVos) || repoVos.size() != repoIdSet.size() ||
                    repoVos.stream().anyMatch(repo -> !projectId.equals(repo.getProjectId()))) {
                return DataResult.failureMessage("仓库不在该项目下");
            }

            // 新增发布评审单
            externalInterfaceServiceImpl.insertReviewEntity(reviewEntity, templateEntity);

            return DataResult.successData(reviewEntity.getId());
        } catch (Exception e) {
            log.error("Failed to add release review", e);
            return DataResult.failureMessage("添加发布评审失败");
        }
    }

    /**
     * 查询发布评审单分页
     * @param userId
     * @param projectId
     * @param query
     * @return
     */
    @Override
    public DataResult<PageData<ReleaseReviewVo>> queryReleaseReviewPage(String userId, String projectId, ReviewPageQuery query) {
        Page<Object> page = query.toPageRequest();
        query.addOneDayToCreateTimeEnd();
        List<ReleaseReviewVo> repoList = releaseReviewDao.queryReleaseReviewPage(page, query, projectId);
        return DataResult.successData(new PageData<>(repoList, page.getTotal()));
    }

    /**
     * 查询发布评审单详情
     * @param userId
     * @param projectId
     * @param reviewId
     * @return
     */
    @Override
    public DataResult<ReleaseReviewVo> queryReleaseReviewDetail(String userId, String projectId, Integer reviewId) {
        // 查询更新发布流水线结果
        releaseDecisionServiceImpl.getPipelineRunDetail(projectId, reviewId);
        // 查询发布评审单
        ReleaseReviewEntity reviewEntity = releaseReviewDao.selectOne(
                new LambdaQueryWrapper<ReleaseReviewEntity>()
                        .eq(ReleaseReviewEntity::getId, reviewId)
                        .eq(ReleaseReviewEntity::getProjectId, projectId)
        );
        if (reviewEntity == null) {
            return DataResult.failureMessage("发布评审单不存在");
        }
        ReleaseReviewVo reviewVo = ConvertUtils.sourceToTarget(reviewEntity, ReleaseReviewVo.class);

        // 查询病毒扫描结果
        List<ReleaseReviewVirusScanEntity> virusScanEntityList = releaseReviewVirusScanDao.selectList(
                new LambdaQueryWrapper<ReleaseReviewVirusScanEntity>()
                        .eq(ReleaseReviewVirusScanEntity::getDelFlag, DelFlagEnum.NO.getCode())
                        .eq(ReleaseReviewVirusScanEntity::getReviewId, reviewId)
        );
        if (!CollectionUtils.isEmpty(virusScanEntityList)) {
            List<ReleaseReviewVirusScanVo> virusScanVoList = ConvertUtils.sourceToTarget(virusScanEntityList, ReleaseReviewVirusScanVo.class);
            reviewVo.setScanVirusScanVoList(virusScanVoList);

            Map<String, Integer> scanVirusScanVoSum = calculateScanResultSummary(virusScanVoList);
            reviewVo.setScanVirusScanVoSum(scanVirusScanVoSum);
        }

        return DataResult.successData(reviewVo);
    }

    // 计算病毒扫描结果汇总
    private Map<String, Integer> calculateScanResultSummary(List<ReleaseReviewVirusScanVo> virusScanVoList) {
        Map<String, Integer> scanVirusScanVoSum = new HashMap<>();
        scanVirusScanVoSum.put("total", virusScanVoList.size());

        long successCount = virusScanVoList.stream()
                .filter(virusScanVo -> "success".equals(virusScanVo.getScanResult()))
                .count();
        scanVirusScanVoSum.put("success", (int) successCount);

        long failCount = virusScanVoList.stream()
                .filter(virusScanVo -> "fail".equals(virusScanVo.getScanResult()))
                .count();
        scanVirusScanVoSum.put("fail", (int) failCount);

        return scanVirusScanVoSum;
    }
}
