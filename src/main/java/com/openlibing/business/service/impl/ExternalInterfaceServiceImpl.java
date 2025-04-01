package com.openlibing.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.openlibing.business.dto.base.ReleaseReviewDTO;
import com.openlibing.business.entity.base.ReleaseReviewEntity;
import com.openlibing.business.entity.config.ReleaseTemplateEntity;
import com.openlibing.business.entity.config.ReleaseTemplateRepoEntity;
import com.openlibing.business.enums.DelFlagEnum;
import com.openlibing.business.enums.ExecuteStatusEnum;
import com.openlibing.business.enums.YesOrNoEnum;
import com.openlibing.business.mapper.base.ReleaseReviewDao;
import com.openlibing.business.mapper.config.ReleaseTemplateDao;
import com.openlibing.business.mapper.config.ReleaseTemplateRepoDao;
import com.openlibing.business.service.ExternalInterfaceService;
import com.openlibing.common.domain.DataResult;
import com.openlibing.common.utils.ConvertUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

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


    /**
     * 添加发布评审单
     * @param dto
     * @return
     */
    @Override
    public DataResult addReleaseReview(ReleaseReviewDTO dto) {
        try {
            // 查询该流水线是否已存在该仓库发布评审单
            ReleaseReviewEntity reviewEntityOld = releaseReviewDao.selectOne(new LambdaQueryWrapper<ReleaseReviewEntity>()
                    .eq(ReleaseReviewEntity::getDelFlag, DelFlagEnum.NO.getCode())
                    .eq(ReleaseReviewEntity::getRepoId, dto.getRepoId())
                    .eq(ReleaseReviewEntity::getRunNumber, dto.getRunNumber())
                    .last("LIMIT 1"));
            if (reviewEntityOld != null) {
                return DataResult.failure("该流水线已存在该仓库发布评审单");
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
                return DataResult.failure("未找到对应的模板仓库记录");
            }

            // 查询模板
            ReleaseTemplateEntity templateEntity = releaseTemplateDao.selectById(templateRepoEntity.getTemplateId());
            if (templateEntity == null) {
                return DataResult.failure("未找到对应的模板记录");
            }

            // 新增发布评审单
            insertReviewEntity(reviewEntity, templateEntity);

            return DataResult.success(reviewEntity.getId());
        } catch (Exception e) {
            log.error("Failed to add release review", e);
            return DataResult.failure("添加发布评审失败");
        }
    }

    // 新增发布评审单
    public void insertReviewEntity(ReleaseReviewEntity reviewEntity, ReleaseTemplateEntity templateEntity) {
        BeanUtils.copyProperties(templateEntity, reviewEntity,
                "id", "creatorId", "creatorName", "updaterId", "updaterName", "createTime", "updateTime");

        reviewEntity.setTemplateId(templateEntity.getId());
        reviewEntity.setCreatorName(releaseReviewDao.queryUserName(reviewEntity.getCreatorId()));
        reviewEntity.setReviewStatus(YesOrNoEnum.NO.getCode());
        reviewEntity.setDecisionStatus(YesOrNoEnum.NO.getCode());
        reviewEntity.setVirusScanStatus(ExecuteStatusEnum.WAIT.getCode());

        releaseReviewDao.insert(reviewEntity);
    }
}
