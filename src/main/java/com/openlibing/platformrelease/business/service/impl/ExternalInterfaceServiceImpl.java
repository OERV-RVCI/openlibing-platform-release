package com.openlibing.platformrelease.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.platformrelease.business.dto.base.ReleaseReviewDTO;
import com.openlibing.platformrelease.business.dto.config.ReleaseFieldItemsDTO;
import com.openlibing.platformrelease.business.entity.base.ReleaseFieldItemsReviewEntity;
import com.openlibing.platformrelease.business.entity.base.ReleaseFieldReviewEntity;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewEntity;
import com.openlibing.platformrelease.business.entity.config.*;
import com.openlibing.platformrelease.business.enums.DelFlagEnum;
import com.openlibing.platformrelease.business.enums.ExecuteStatusEnum;
import com.openlibing.platformrelease.business.enums.YesOrNoEnum;
import com.openlibing.platformrelease.business.mapper.base.ReleaseFieldItemsReviewDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseFieldReviewDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewDao;
import com.openlibing.platformrelease.business.mapper.config.*;
import com.openlibing.platformrelease.business.service.ExternalInterfaceService;
import com.openlibing.platformrelease.business.vo.base.RepoVo;
import com.openlibing.platformrelease.business.vo.config.UserVo;
import com.openlibing.platformrelease.common.utils.ConvertUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.executor.BatchResult;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Description: 外部接口
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
@Slf4j
@Service
public class ExternalInterfaceServiceImpl implements ExternalInterfaceService {

    @Resource
    private ReleaseReviewDao releaseReviewDao;// 发布评审单
    @Resource
    private ReleaseTemplateDao releaseTemplateDao; // 发布模板
    @Resource
    private ReleaseTemplateRepoDao releaseTemplateRepoDao; // 发布模板仓库关联
    @Resource
    private ReleaseFieldItemsLinkDao releaseFieldItemLinkDao;// 评审项评审模板关联表
    @Resource
    private ReleaseFieldDao releaseFieldDao;// 发布领域表
    @Resource
    private ReleaseFieldItemsDao releaseFieldItemsDao;// 发布评审项表
    @Resource
    private ReleaseFieldReviewDao releaseFieldReviewDao;// 评审单评审领域表
    @Resource
    private ReleaseFieldItemsReviewDao releaseFieldItemReviewDao;// 评审单评审项表


    /**
     * 添加发布评审单
     * @param dto
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public DataResult<Integer> addReleaseReview(ReleaseReviewDTO dto) {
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
            ReleaseReviewEntity reviewEntity = ConvertUtils.sourceToTarget(dto, ReleaseReviewEntity.class);
            // 查询模板仓库关联
            ReleaseTemplateRepoEntity templateRepoEntity = releaseTemplateRepoDao.selectOne(
                    new LambdaQueryWrapper<ReleaseTemplateRepoEntity>()
                            .eq(ReleaseTemplateRepoEntity::getDelFlag, DelFlagEnum.NO.getCode())
                            .eq(ReleaseTemplateRepoEntity::getRepoId, reviewEntity.getRepoId())
                            .orderByDesc(ReleaseTemplateRepoEntity::getCreateTime)
                            .last("LIMIT 1")
            );
            if (templateRepoEntity == null) {
                return DataResult.failureMessage("未找到对应的模板仓库记录");
            }

            // 查询模板
            ReleaseTemplateEntity templateEntity = releaseTemplateDao.selectById(templateRepoEntity.getTemplateId());
            if (templateEntity == null) {
                return DataResult.failureMessage("未找到对应的模板记录");
            }

            // 新增发布评审单
            insertReviewEntity(reviewEntity, templateEntity); // 会修改reviewEntity属性
            // 添加评审单评审领域、评审项
            // 自动创建的评审单要根据模板进行查找评审内容
            insertReviewFieldAndItems(reviewEntity, templateEntity);
            return DataResult.successData(reviewEntity.getId());
        } catch (Exception e) {
            log.error("Failed to add release review", e);
            return DataResult.failureMessage("添加发布评审失败");
        }
    }

    // 新增发布评审单
    @Transactional(rollbackFor = Exception.class)
    public void insertReviewEntity(ReleaseReviewEntity reviewEntity, ReleaseTemplateEntity templateEntity) {
        if (YesOrNoEnum.YES.getCode().equals(reviewEntity.getAutoReview())) {
            BeanUtils.copyProperties(templateEntity, reviewEntity,
                    "id", "creatorId", "creatorName", "updaterId", "updaterName", "createTime", "updateTime");
            reviewEntity.setAutoReviewStatus(ExecuteStatusEnum.WAIT.getCode());
            reviewEntity.setAutoReviewFailCount(0);
            reviewEntity.setTemplateId(templateEntity.getId());
        }

        reviewEntity.setCreatorName(releaseReviewDao.queryUserName(reviewEntity.getCreatorId()));
//        reviewEntity.setReviewStatus(YesOrNoEnum.NO.getCode());
        reviewEntity.setDecisionStatus(YesOrNoEnum.NO.getCode());
//        reviewEntity.setVirusScanStatus(ExecuteStatusEnum.WAIT.getCode());
        reviewEntity.setReleaseReviewStatus(ExecuteStatusEnum.WAIT.getCode());

        RepoVo repoVo = releaseTemplateDao.queryRepoById(reviewEntity.getRepoId());
        if (repoVo != null) {
            reviewEntity.setRepoName(repoVo.getRepoName());
            reviewEntity.setRepoUrl(repoVo.getRepoUrl());
        }
        // 评审单已存在更新,新建生成的id会反射设置到reviewEntity对象中
        releaseReviewDao.insertOrUpdate(reviewEntity);
    }

    // 添加评审单评审领域、评审项
    @Transactional(rollbackFor = Exception.class)
    public void insertReviewFieldAndItems(ReleaseReviewEntity reviewEntity, ReleaseTemplateEntity templateEntity) {
        if (!YesOrNoEnum.YES.getCode().equals(reviewEntity.getHaveReview())) {
            return;
        }
        // 获取评审项关联信息
        List<ReleaseFieldItemsLinkEntity> linkEntityList = releaseFieldItemLinkDao.selectList(
                new LambdaQueryWrapper<ReleaseFieldItemsLinkEntity>()
                        .eq(ReleaseFieldItemsLinkEntity::getDelFlag, DelFlagEnum.NO.getCode())
                        .eq(ReleaseFieldItemsLinkEntity::getProjectId, templateEntity.getProjectId())
                        .eq(ReleaseFieldItemsLinkEntity::getTemplateId, templateEntity.getId())
        );
        if (CollectionUtils.isEmpty(linkEntityList)) {
            return;
        }

        // 按照字段ID分组
        Map<Integer, List<ReleaseFieldItemsLinkEntity>> fieldIdMap = linkEntityList.stream()
                .collect(Collectors.groupingBy(ReleaseFieldItemsLinkEntity::getFieldId));

        // 批量查询所有的 ReleaseFieldEntities
        List<Integer> fieldIds = new ArrayList<>(fieldIdMap.keySet());
        Map<Integer, ReleaseFieldEntity> fieldEntityMap = releaseFieldDao.selectBatchIds(fieldIds)
                .stream().collect(Collectors.toMap(ReleaseFieldEntity::getId, Function.identity()));

        // 批量查询所有的 ReleaseFieldItemsEntities
        List<Integer> dataIds = linkEntityList.stream()
                .map(ReleaseFieldItemsLinkEntity::getDataId)
                .collect(Collectors.toList());
        Map<Integer, ReleaseFieldItemsEntity> fieldItemsEntityMap = releaseFieldItemsDao.selectBatchIds(dataIds)
                .stream().collect(Collectors.toMap(ReleaseFieldItemsEntity::getId, Function.identity()));

        // 批量查询所有审核人名称
        Set<String> reviewerIdsSet = linkEntityList.stream()
                .map(ReleaseFieldItemsLinkEntity::getReviewerIds)
                .filter(StringUtils::isNotEmpty)
                .flatMap(reviewerIds -> Arrays.stream(reviewerIds.split(",")))
                .collect(Collectors.toSet());
        List<UserVo> userVos = releaseTemplateDao.queryUserList(templateEntity.getProjectId(), reviewerIdsSet);
        Map<String, String> reviewerNamesMap = userVos.stream()
                .collect(Collectors.toMap(
                        UserVo::getUserId,
                        UserVo::getUserName
                ));

        // 处理每个字段ID及其相关项
        for (Map.Entry<Integer, List<ReleaseFieldItemsLinkEntity>> fieldIdEntry : fieldIdMap.entrySet()) {
            ReleaseFieldEntity fieldEntity = fieldEntityMap.get(fieldIdEntry.getKey());
            if (fieldEntity == null) {
                continue;
            }

            // 创建字段评审实体
            ReleaseFieldReviewEntity fieldReviewEntity = new ReleaseFieldReviewEntity();
            fieldReviewEntity.setProjectId(reviewEntity.getProjectId());
            fieldReviewEntity.setReviewId(reviewEntity.getId());
            fieldReviewEntity.setCreatorId(reviewEntity.getCreatorId());
            fieldReviewEntity.setCreatorName(reviewEntity.getCreatorName());
            fieldReviewEntity.setFieldName(fieldEntity.getFieldName());
            releaseFieldReviewDao.insert(fieldReviewEntity);

            // 处理该字段相关的项
            for (ReleaseFieldItemsLinkEntity fieldItemsLinkEntity : fieldIdEntry.getValue()) {
                ReleaseFieldItemsEntity fieldItemsEntity = fieldItemsEntityMap.get(fieldItemsLinkEntity.getDataId());
                if (fieldItemsEntity == null) {
                    continue;
                }

                String reviewerIds = fieldItemsLinkEntity.getReviewerIds();
                if (StringUtils.isEmpty(reviewerIds)) {
                    continue;
                }
                Set<String> reviewerIdSet = Arrays.stream(reviewerIds.split(","))
                        .collect(Collectors.toSet());

                // 为每个审核人创建对应的评审项
                for (String reviewerId : reviewerIdSet) {
                    ReleaseFieldItemsReviewEntity fieldItemsReviewEntity = new ReleaseFieldItemsReviewEntity();
                    fieldItemsReviewEntity.setProjectId(reviewEntity.getProjectId());
                    fieldItemsReviewEntity.setFieldId(fieldReviewEntity.getId());
                    fieldItemsReviewEntity.setReviewId(reviewEntity.getId());
                    fieldItemsReviewEntity.setItemContent(fieldItemsEntity.getItemContent());
                    fieldItemsReviewEntity.setItemStatus(0); // 评审项状态（0：评审中，1：通过，2：驳回）
                    fieldItemsReviewEntity.setReviewerId(reviewerId);
                    fieldItemsReviewEntity.setReviewerName(reviewerNamesMap.get(reviewerId));
                    fieldItemsReviewEntity.setCreatorId(reviewEntity.getCreatorId());
                    fieldItemsReviewEntity.setCreatorName(reviewEntity.getCreatorName());
                    releaseFieldItemReviewDao.insert(fieldItemsReviewEntity);
                }
            }
        }
    }

    /**
     * 重试自动评审
     * @param dto 发布评审单
     * @return 发布评审单ID
     */
    @Override
    public DataResult<Integer> retryAutoReview(ReleaseReviewDTO dto) {
        // 查询发布评审单
        ReleaseReviewEntity reviewEntity = releaseReviewDao.selectOne(
                new LambdaQueryWrapper<ReleaseReviewEntity>()
                        .eq(ReleaseReviewEntity::getCicdPipelineId, dto.getCicdPipelineId())
                        .eq(ReleaseReviewEntity::getCicdPipelineRunId, dto.getCicdPipelineRunId())
                        .last("LIMIT 1")
        );

        if (reviewEntity == null) {
            return DataResult.failureMessage("发布评审单不存在");
        }

        // 检查是否支持自动评审
        if (!YesOrNoEnum.YES.getCode().equals(reviewEntity.getAutoReview())) {
            return DataResult.failureMessage("该评审单不支持自动评审");
        }

        // 重置自动评审状态和失败次数
       releaseReviewDao.update(new LambdaUpdateWrapper<ReleaseReviewEntity>()
                .set(ReleaseReviewEntity::getUpdaterId, dto.getCreatorId())
                .set(ReleaseReviewEntity::getAutoReviewStatus, ExecuteStatusEnum.WAIT.getCode())
                .set(ReleaseReviewEntity::getAutoReviewFailCount, 0)
                .eq(ReleaseReviewEntity::getId, reviewEntity.getId()));

        return DataResult.successData(reviewEntity.getId());
    }


}
