package com.openlibing.platformrelease.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.common.security.security.SecurityUtil;
import com.openlibing.platformrelease.business.dto.config.ReleaseCentralRepoInfoDTO;
import com.openlibing.platformrelease.business.dto.config.ReleaseFieldDTO;
import com.openlibing.platformrelease.business.dto.config.ReleaseFieldItemsDTO;
import com.openlibing.platformrelease.business.dto.config.ReleaseGroupDTO;
import com.openlibing.platformrelease.business.dto.config.ReleaseTemplateConfigDTO;
import com.openlibing.platformrelease.business.entity.config.*;
import com.openlibing.platformrelease.business.enums.DelFlagEnum;
import com.openlibing.platformrelease.business.enums.YesOrNoEnum;
import com.openlibing.platformrelease.business.mapper.base.ReleaseFieldItemsReviewDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseFieldReviewDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewDao;
import com.openlibing.platformrelease.business.mapper.config.*;
import com.openlibing.platformrelease.business.query.ReleaseFieldItemsPageQuery;
import com.openlibing.platformrelease.business.query.RepoListQuery;
import com.openlibing.platformrelease.business.query.UserPageQuery;
import com.openlibing.platformrelease.business.service.ReleaseConfigService;
import com.openlibing.platformrelease.business.vo.base.RepoVo;
import com.openlibing.platformrelease.business.vo.config.ReleaseCentralRepoInfoVo;
import com.openlibing.platformrelease.business.vo.config.ReleaseFieldItemsVo;
import com.openlibing.platformrelease.business.vo.config.ReleaseFieldVo;
import com.openlibing.platformrelease.business.vo.config.ReleaseGroupVo;
import com.openlibing.platformrelease.business.vo.config.UserVo;
import com.openlibing.platformrelease.common.constants.NumberConstant;
import com.openlibing.platformrelease.common.page.PageData;
import com.openlibing.platformrelease.common.utils.ConvertUtils;
import com.openlibing.platformrelease.common.utils.SecurityManagerUtil;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Description: 发布配置
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
@Slf4j
@Service
public class ReleaseConfigServiceImpl extends ServiceImpl<ReleaseTemplateRepoDao, ReleaseTemplateRepoEntity>
    implements ReleaseConfigService {

    @Value("${security.part1}")
    private String part1;

    @Resource
    private ReleaseReviewDao releaseReviewDao;// 发布评审单

    @Resource
    private ReleaseGroupDao releaseGroupDao; // 发布分组

    @Resource
    private ReleaseTemplateDao releaseTemplateDao; // 发布模板

    @Resource
    private ReleaseTemplateRepoDao releaseTemplateRepoDao; // 发布模板仓库关联

    @Resource
    private ReleaseFieldDao releaseFieldDao;// 发布领域表

    @Resource
    private ReleaseFieldItemsDao releaseFieldItemsDao;// 发布评审项表

    @Resource
    private ReleaseFieldItemsLinkDao releaseFieldItemLinkDao;// 评审项评审模板关联表

    @Resource
    private ReleaseFieldReviewDao releaseFieldReviewDao;// 评审单评审领域表

    @Resource
    private ReleaseFieldItemsReviewDao releaseFieldItemReviewDao;// 评审单评审项表

    @Resource
    private ReleaseCentralRepoInfoDao releaseCentralRepoInfoDao; // 发布中心仓信息表

    @Autowired
    private ReleaseBaseServiceImpl releaseBaseServiceImpl;

    @Autowired
    private ReleaseFieldItemsLinkServiceImpl releaseFieldItemsLinkServiceImpl;

    /**
     * 查询项目下仓库分页
     *
     * @param userId
     * @param projectId
     * @param query
     * @return
     */
    @Override
    public DataResult<List<RepoVo>> queryRepoList(String userId, String projectId, RepoListQuery query) {
        return DataResult.successData(releaseTemplateDao.queryRepoListByProjectId(projectId, query));
    }

    /**
     * 查询项目下用户分页
     *
     * @param userId
     * @param projectId
     * @param query
     * @return
     */
    @Override
    public DataResult<List<UserVo>> queryUserList(String userId, String projectId, UserPageQuery query) {
        return DataResult.successData(releaseTemplateDao.queryUserListByProjectId(projectId, query));
    }

    /**
     * 新增发布模板
     *
     * @param userId
     * @param projectId
     * @param dto
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public DataResult<Integer> addTemplate(String userId, String projectId, ReleaseTemplateConfigDTO dto) {
        try {
            DataResult<Integer> validationDataResult = validateQuery(projectId, dto);
            if (validationDataResult != null) {
                return validationDataResult;
            }
            // 转换并加密敏感数据
            ReleaseTemplateEntity templateEntity = convertAndEncryptTemplate(dto);
            if (NumberConstant.INTEGER_TWO.equals(dto.getSoftwareDownloadType())) {
                dto.setReleaseMethod("2");
            }
            if (dto.getReleaseMethod().contains("2") && dto.getRepoId() == null) {
                return DataResult.failureMessage("请选择代码仓");
            }
            if (dto.getRepoId() != null) {
                // 查询仓库信息
                RepoVo repoVo = releaseTemplateDao.queryRepoById(dto.getRepoId());
                if (!projectId.equals(repoVo.getProjectId())) {
                    return DataResult.failureMessage("仓库不在该项目下");
                }
                templateEntity.setRepoUrl(repoVo.getRepoUrl());
            }

            // 验证仓库是否在该项目下
            templateEntity.setRepoId(dto.getRepoId());
            templateEntity.setProjectId(projectId);
            templateEntity.setCreatorId(userId);
            templateEntity.setCreatorName(releaseReviewDao.queryUserName(userId));
            // 新增模板信息
            releaseTemplateDao.insert(templateEntity);

            // 新增发布领域和发布评审项关联-线下评审时才会有评审项 1-线下 2-线上
            if (Integer.valueOf(1).equals(dto.getHaveReview()) && CollectionUtils.isNotEmpty(dto.getFieldVoList())) {
                this.saveFieldItemsLink(templateEntity.getId(), dto.getFieldVoList(), userId, projectId);
            }
            return DataResult.successData(templateEntity.getId());
        } catch (Exception e) {
            log.error("Failed to config template", e);
            return DataResult.failureMessage("新增发布模板失败");
        }
    }

    /**
     * 保存发布领域和发布评审项关联
     *
     * @param templateId
     * @param fieldVoList
     * @param userId
     * @param projectId
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveFieldItemsLink(Integer templateId, List<ReleaseFieldVo> fieldVoList, String userId,
        String projectId) {
        // 过滤启用的发布评审项
        List<ReleaseFieldItemsVo> newFieldItemsList = fieldVoList.stream()
            .flatMap(field -> field.getReleaseFieldItemsList().stream())
            .filter(ReleaseFieldItemsVo::getEnableStatus)
            .collect(Collectors.toList());

        // 保存发布评审项关联
        saveFieldLink(templateId, userId, projectId, newFieldItemsList);
    }

    /**
     * 保存发布领域和发布评审项关联
     *
     * @param templateId
     * @param newList
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveFieldLink(Integer templateId, String userId, String projectId, List<ReleaseFieldItemsVo> newList) {
        String creatorName = releaseReviewDao.queryUserName(userId);
        // 插入新增权限的记录
        if (CollectionUtils.isNotEmpty(newList)) {
            List<ReleaseFieldItemsLinkEntity> linkEntities = new ArrayList<>();
            for (ReleaseFieldItemsVo item : newList) {
                ReleaseFieldItemsLinkEntity linkEntity = new ReleaseFieldItemsLinkEntity();
                linkEntity.setCreatorId(userId);
                linkEntity.setCreatorName(creatorName);
                linkEntity.setProjectId(projectId);
                linkEntity.setTemplateId(templateId);
                linkEntity.setFieldId(item.getFieldId());
                linkEntity.setDataId(item.getId());
                linkEntity.setReviewerIds(item.getReviewerIds());

                linkEntities.add(linkEntity);
            }
            releaseFieldItemsLinkServiceImpl.saveBatch(linkEntities);
        }
    }

    /**
     * 配置发布模板
     *
     * @param userId
     * @param projectId
     * @param dto
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public DataResult<Integer> configTemplate(String userId, String projectId, ReleaseTemplateConfigDTO dto) {
        try {
            DataResult<Integer> validationDataResult = validateQuery(projectId, dto);
            if (validationDataResult != null) {
                return validationDataResult;
            }

            // 1.转换并加密敏感数据
            ReleaseTemplateEntity templateEntity = convertAndEncryptTemplate(dto);
            templateEntity.setUpdaterId(userId);
            templateEntity.setUpdaterName(releaseReviewDao.queryUserName(userId));
            // 2.更新模板信息
            releaseTemplateDao.updateById(templateEntity);

            // 3.删除旧数据, 重新添加发布领域和发布评审项关联-不管是线上评审还是线下评审时都可以删除
            releaseFieldItemLinkDao.delete(
                new LambdaQueryWrapper<ReleaseFieldItemsLinkEntity>().eq(ReleaseFieldItemsLinkEntity::getProjectId,
                    projectId).eq(ReleaseFieldItemsLinkEntity::getTemplateId, templateEntity.getId()));

            // 4.保存发布领域和发布评审项关联-线上评审时才会用评审项
            if (Integer.valueOf(1).equals(dto.getHaveReview()) && CollectionUtils.isNotEmpty(dto.getFieldVoList())) {
                this.saveFieldItemsLink(templateEntity.getId(), dto.getFieldVoList(), userId, projectId);
            }
            return DataResult.successData(dto.getId());
        } catch (Exception e) {
            log.error("Failed to config template", e);
            return DataResult.failureMessage("配置发布模板失败");
        }
    }

    /**
     * 验证数据
     *
     * @param projectId
     * @param dto
     * @return
     */
    public DataResult<Integer> validateQuery(String projectId, ReleaseTemplateConfigDTO dto) {
        // 1.修改时验证模板是否存在
        if (dto.getId() != null) {
            ReleaseTemplateEntity templateEntity = releaseTemplateDao.selectOne(
                new LambdaQueryWrapper<ReleaseTemplateEntity>().eq(ReleaseTemplateEntity::getId, dto.getId())
                    .eq(ReleaseTemplateEntity::getProjectId, projectId));
            if (templateEntity == null) {
                return DataResult.failureMessage("模板不存在");
            }
        }

        // 2.验证软件包下载方式
        if (NumberConstant.INTEGER_ONE.equals(dto.getSoftwareDownloadType())
            && StringUtils.isBlank(dto.getObsBucketName())) {
            return DataResult.failureMessage("请填写obs桶名称");
        }

        // 3.验证线上评审
        if (Integer.valueOf(1).equals(dto.getHaveReview())) {
            List<ReleaseFieldVo> fieldVoList = dto.getFieldVoList();
            if (CollectionUtils.isEmpty(fieldVoList)) {
                return DataResult.failureMessage("请选择多人评审领域");
            }
            Set<String> reviewerIdSet = new HashSet<>();
            // 校验领域下面如果勾选了评审项，则必须选择评审人
            for (ReleaseFieldVo fieldVo : fieldVoList) {
                List<ReleaseFieldItemsVo> releaseFieldItemsList = fieldVo.getReleaseFieldItemsList();
                for (ReleaseFieldItemsVo item : releaseFieldItemsList) {
                    if (item.getEnableStatus()) {
                        if (StringUtils.isBlank(item.getReviewerIds())) {
                            return DataResult.failureMessage("请选择领域：" + fieldVo.getFieldName() + "的评审人");
                        }
                        // 收集评审人ID
                        String reviewerIds = item.getReviewerIds();
                        if (StringUtils.isNotBlank(reviewerIds)) {
                            String[] ids = reviewerIds.split(",");
                            Collections.addAll(reviewerIdSet, ids);
                        }
                    }
                }
            }

            List<UserVo> userVos = releaseTemplateDao.queryUserList(projectId, reviewerIdSet);
            if (CollectionUtils.isEmpty(userVos) || userVos.size() != reviewerIdSet.size()) {
                return DataResult.failureMessage("评审人不存在");
            }
        }

        // 验证发布分组是否在该项目下
        if (dto.getGroupId() != null) {
            ReleaseGroupEntity groupEntity = releaseGroupDao.selectOne(
                new LambdaQueryWrapper<ReleaseGroupEntity>().eq(ReleaseGroupEntity::getDelFlag,
                        YesOrNoEnum.NO.getCode())
                    .eq(ReleaseGroupEntity::getId, dto.getGroupId())
                    .eq(ReleaseGroupEntity::getProjectId, projectId));
            if (groupEntity == null) {
                return DataResult.failureMessage("分组不存在");
            }
        }
        if (dto.getReleaseMethod().contains("1") && StringUtils.isBlank(dto.getPipelineId())) {
            return DataResult.failureMessage("请填写流水线ID");
        }
        return null; // 验证通过
    }

    /**
     * 配置模板
     *
     * @param dto
     * @return
     */
    private ReleaseTemplateEntity convertAndEncryptTemplate(ReleaseTemplateConfigDTO dto) {

        ReleaseTemplateEntity templateEntity = ConvertUtils.sourceToTarget(dto, ReleaseTemplateEntity.class);
        Optional.ofNullable(templateEntity.getObsAk())
            .filter(StringUtils::isNotBlank)
            .ifPresent(ak -> templateEntity.setObsAk(SecurityUtil.encrypt(ak, part1)));

        Optional.ofNullable(templateEntity.getObsSk())
            .filter(StringUtils::isNotBlank)
            .ifPresent(sk -> templateEntity.setObsSk(SecurityUtil.encrypt(sk, part1)));

        return templateEntity;
    }

    /**
     * 批量删除发布模板
     *
     * @param userId
     * @param projectId
     * @param idList
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public DataResult<Void> batchDeleteTemplate(String userId, String projectId, List<Integer> idList) {
        for (Integer id : idList) {
            ReleaseTemplateEntity templateEntity = releaseTemplateDao.selectOne(
                new LambdaQueryWrapper<ReleaseTemplateEntity>().eq(ReleaseTemplateEntity::getId, id)
                    .eq(ReleaseTemplateEntity::getProjectId, projectId));
            if (templateEntity != null) {
                templateEntity.setDelFlag(DelFlagEnum.YES.getCode());
                releaseTemplateDao.updateById(templateEntity);
            }
        }

        // 删除模板评审项关联
        releaseFieldItemLinkDao.delete(
            new LambdaQueryWrapper<ReleaseFieldItemsLinkEntity>().eq(ReleaseFieldItemsLinkEntity::getProjectId,
                projectId).in(ReleaseFieldItemsLinkEntity::getTemplateId, idList));
        return DataResult.success();
    }

    /**
     * 添加发布分组
     *
     * @param userId
     * @param projectId
     * @param dto
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public DataResult<Integer> addReleaseGroup(String userId, String projectId, ReleaseGroupDTO dto) {
        DataResult<Integer> validationDataResult = validateReleaseGroupQuery(projectId, dto);
        if (validationDataResult != null) {
            return validationDataResult;
        }
        ReleaseGroupEntity groupEntity = ConvertUtils.sourceToTarget(dto, ReleaseGroupEntity.class);
        groupEntity.setProjectId(projectId);
        groupEntity.setCreatorId(userId);
        groupEntity.setCreatorName(releaseReviewDao.queryUserName(userId));
        releaseGroupDao.insert(groupEntity);
        return DataResult.successData(groupEntity.getId());
    }

    /**
     * 修改发布分组
     *
     * @param userId
     * @param projectId
     * @param dto
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public DataResult<Integer> updateReleaseGroup(String userId, String projectId, ReleaseGroupDTO dto) {
        DataResult<Integer> validationDataResult = validateReleaseGroupQuery(projectId, dto);
        if (validationDataResult != null) {
            return validationDataResult;
        }
        ReleaseGroupEntity groupEntity = ConvertUtils.sourceToTarget(dto, ReleaseGroupEntity.class);
        groupEntity.setUpdaterId(userId);
        groupEntity.setUpdaterName(releaseReviewDao.queryUserName(userId));
        releaseGroupDao.updateById(groupEntity);
        return DataResult.successData(groupEntity.getId());
    }

    public DataResult<Integer> validateReleaseGroupQuery(String projectId, ReleaseGroupDTO dto) {
        // 修改时验证父分组是否存在
        if (dto.getParentId() != null && dto.getParentId() != 0) {
            ReleaseGroupEntity groupEntity = releaseGroupDao.selectOne(
                new LambdaQueryWrapper<ReleaseGroupEntity>().eq(ReleaseGroupEntity::getDelFlag,
                        YesOrNoEnum.NO.getCode())
                    .eq(ReleaseGroupEntity::getId, dto.getParentId())
                    .eq(ReleaseGroupEntity::getProjectId, projectId));
            if (groupEntity == null) {
                return DataResult.failureMessage("父分组不存在");
            }
        }
        // 修改时验证分组是否存在
        if (dto.getId() != null) {
            ReleaseGroupEntity groupEntity = releaseGroupDao.selectOne(
                new LambdaQueryWrapper<ReleaseGroupEntity>().eq(ReleaseGroupEntity::getDelFlag,
                        YesOrNoEnum.NO.getCode())
                    .eq(ReleaseGroupEntity::getId, dto.getId())
                    .eq(ReleaseGroupEntity::getProjectId, projectId));
            if (groupEntity == null) {
                return DataResult.failureMessage("分组不存在");
            }
        }
        return null; // 验证通过
    }

    /**
     * 删除发布分组
     *
     * @param userId
     * @param projectId
     * @param id
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public DataResult<Void> deleteReleaseGroup(String userId, String projectId, Integer id) {
        List<ReleaseGroupEntity> groupEntityList = releaseGroupDao.selectList(
            new LambdaQueryWrapper<ReleaseGroupEntity>().eq(ReleaseGroupEntity::getDelFlag, DelFlagEnum.NO.getCode())
                .eq(ReleaseGroupEntity::getParentId, id));
        if (CollectionUtils.isNotEmpty(groupEntityList)) {
            return DataResult.failureMessage("该分组下存在子分组，请先删除子分组");
        }

        // 逻辑删除分组
        ReleaseGroupEntity groupEntity = releaseGroupDao.selectOne(
            new LambdaQueryWrapper<ReleaseGroupEntity>().eq(ReleaseGroupEntity::getId, id)
                .eq(ReleaseGroupEntity::getProjectId, projectId));
        if (groupEntity == null) {
            return DataResult.failureMessage("分组不存在");
        }
        groupEntity.setDelFlag(DelFlagEnum.YES.getCode());
        releaseGroupDao.updateById(groupEntity);
        return DataResult.success();
    }

    /**
     * 发布分组排序
     *
     * @param userId
     * @param projectId
     * @param voList
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public DataResult<List<Integer>> updateReleaseGroupSort(String userId, String projectId,
        List<ReleaseGroupVo> voList) {
        List<ReleaseGroupVo> releaseGroupVos = flattenTree(voList);
        List<ReleaseGroupEntity> releaseGroupEntityList = new ArrayList<>();
        for (ReleaseGroupVo releaseGroupVo : releaseGroupVos) {
            ReleaseGroupEntity groupEntity = releaseGroupDao.selectOne(
                new LambdaQueryWrapper<ReleaseGroupEntity>().eq(ReleaseGroupEntity::getId, releaseGroupVo.getId())
                    .eq(ReleaseGroupEntity::getProjectId, projectId));
            groupEntity.setSortOrder(releaseGroupVo.getSortOrder());
            groupEntity.setUpdaterId(userId);
            groupEntity.setUpdaterName(releaseReviewDao.queryUserName(userId));
            releaseGroupEntityList.add(groupEntity);
        }
        releaseBaseServiceImpl.updateBatchById(releaseGroupEntityList);
        List<Integer> idList = releaseGroupVos.stream().map(ReleaseGroupVo::getId).collect(Collectors.toList());
        return DataResult.successData(idList);
    }

    // 展平树形结构为单一列表
    public List<ReleaseGroupVo> flattenTree(List<ReleaseGroupVo> tree) {
        List<ReleaseGroupVo> flatList = new ArrayList<>();
        for (ReleaseGroupVo vo : tree) {
            flatList.add(vo);  // 直接添加当前节点
            if (vo.getChild() != null && !vo.getChild().isEmpty()) {
                flatList.addAll(flattenTree(vo.getChild()));  // 展平子节点
            }
        }
        return flatList;
    }

    /**
     * 添加发布领域
     *
     * @param userId 用户ID
     * @param projectId 项目ID
     * @param dto 实体对象
     * @return id
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public DataResult<Integer> addReleaseField(String userId, String projectId, ReleaseFieldDTO dto) {
        DataResult<Integer> validationDataResult = validateReleaseFieldQuery(projectId, dto);
        if (validationDataResult != null) {
            return validationDataResult;
        }
        ReleaseFieldEntity fieldEntity = ConvertUtils.sourceToTarget(dto, ReleaseFieldEntity.class);
        fieldEntity.setProjectId(projectId);
        fieldEntity.setCreatorId(userId);
        fieldEntity.setCreatorName(releaseReviewDao.queryUserName(userId));
        releaseFieldDao.insert(fieldEntity);
        return DataResult.successData(fieldEntity.getId());
    }

    public DataResult<Integer> validateReleaseFieldQuery(String projectId, ReleaseFieldDTO dto) {
        // 修改时验证数据是否存在
        if (dto.getId() != null) {
            ReleaseFieldEntity fieldEntity = releaseFieldDao.selectOne(
                new LambdaQueryWrapper<ReleaseFieldEntity>().eq(ReleaseFieldEntity::getDelFlag,
                        YesOrNoEnum.NO.getCode())
                    .eq(ReleaseFieldEntity::getId, dto.getId())
                    .eq(ReleaseFieldEntity::getProjectId, projectId));
            if (fieldEntity == null) {
                return DataResult.failureMessage("数据不存在");
            }
        }
        return null; // 验证通过
    }

    /**
     * 修改发布领域
     *
     * @param userId 用户ID
     * @param projectId 项目ID
     * @param dto 实体对象
     * @return id
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public DataResult<Integer> updateReleaseField(String userId, String projectId, ReleaseFieldDTO dto) {
        DataResult<Integer> validationDataResult = validateReleaseFieldQuery(projectId, dto);
        if (validationDataResult != null) {
            return validationDataResult;
        }
        ReleaseFieldEntity fieldEntity = ConvertUtils.sourceToTarget(dto, ReleaseFieldEntity.class);
        fieldEntity.setUpdaterId(userId);
        fieldEntity.setUpdaterName(releaseReviewDao.queryUserName(userId));
        releaseFieldDao.updateById(fieldEntity);
        return DataResult.successData(fieldEntity.getId());
    }

    /**
     * 删除发布领域
     *
     * @param userId 用户ID
     * @param projectId 项目ID
     * @param id 数据ID
     * @return id
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public DataResult<Void> deleteReleaseField(String userId, String projectId, Integer id) {
        // 验证数据是否被使用
        List<ReleaseFieldItemsLinkEntity> fieldItemsLinkEntityList = releaseFieldItemLinkDao.selectList(
            new LambdaQueryWrapper<ReleaseFieldItemsLinkEntity>().eq(ReleaseFieldItemsLinkEntity::getDelFlag,
                DelFlagEnum.NO.getCode()).eq(ReleaseFieldItemsLinkEntity::getFieldId, id));

        if (CollectionUtils.isNotEmpty(fieldItemsLinkEntityList)) {
            // 查询绑定该领域模板名称
            Set<Integer> templateIdSet = fieldItemsLinkEntityList.stream()
                .map(ReleaseFieldItemsLinkEntity::getTemplateId)
                .collect(Collectors.toSet());
            List<ReleaseTemplateEntity> templateList = releaseTemplateDao.selectList(
                new LambdaQueryWrapper<ReleaseTemplateEntity>().eq(ReleaseTemplateEntity::getDelFlag,
                    DelFlagEnum.NO.getCode()).in(ReleaseTemplateEntity::getId, templateIdSet));

            if (CollectionUtils.isEmpty(templateList)) {
                return DataResult.failureMessage("存在关联记录，但未找到对应模板信息");
            }

            Set<String> templateNameSet = templateList.stream()
                .map(ReleaseTemplateEntity::getTemplateName)
                .collect(Collectors.toSet());
            return DataResult.failureMessage(
                "模板：" + String.join(", ", templateNameSet) + "已绑定该领域，请先解除绑定");
        }

        // 逻辑删除
        ReleaseFieldEntity fieldEntity = releaseFieldDao.selectOne(
            new LambdaQueryWrapper<ReleaseFieldEntity>().eq(ReleaseFieldEntity::getId, id)
                .eq(ReleaseFieldEntity::getDelFlag, DelFlagEnum.NO.getCode())
                .eq(ReleaseFieldEntity::getProjectId, projectId));
        if (fieldEntity == null) {
            return DataResult.failureMessage("数据不存在");
        }
        fieldEntity.setDelFlag(DelFlagEnum.YES.getCode());
        releaseFieldDao.updateById(fieldEntity);
        return DataResult.success();
    }

    /**
     * 查询发布领域列表
     *
     * @param userId 用户ID
     * @param projectId 项目ID
     * @return 发布领域表
     */
    @Override
    public DataResult<List<ReleaseFieldVo>> queryReleaseFieldList(String userId, String projectId) {
        List<ReleaseFieldEntity> fieldEntityList = releaseFieldDao.selectList(
            new LambdaQueryWrapper<ReleaseFieldEntity>().eq(ReleaseFieldEntity::getDelFlag, DelFlagEnum.NO.getCode())
                .eq(ReleaseFieldEntity::getProjectId, projectId));
        return DataResult.successData(ConvertUtils.sourceToTarget(fieldEntityList, ReleaseFieldVo.class));
    }

    /**
     * 添加发布评审项
     *
     * @param userId 用户ID
     * @param projectId 项目ID
     * @param dto 发布评审项
     * @return ID
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public DataResult<Integer> addReleaseFieldItems(String userId, String projectId, ReleaseFieldItemsDTO dto) {
        DataResult<Integer> validationDataResult = validateReleaseFieldItemsQuery(projectId, dto);
        if (validationDataResult != null) {
            return validationDataResult;
        }
        ReleaseFieldItemsEntity fieldItemsEntity = ConvertUtils.sourceToTarget(dto, ReleaseFieldItemsEntity.class);
        fieldItemsEntity.setProjectId(projectId);
        fieldItemsEntity.setCreatorId(userId);
        fieldItemsEntity.setCreatorName(releaseReviewDao.queryUserName(userId));
        releaseFieldItemsDao.insert(fieldItemsEntity);
        return DataResult.successData(fieldItemsEntity.getId());
    }

    public DataResult<Integer> validateReleaseFieldItemsQuery(String projectId, ReleaseFieldItemsDTO dto) {
        //验证绑定发布领域是否存在
        ReleaseFieldEntity fieldEntity = releaseFieldDao.selectOne(
            new LambdaQueryWrapper<ReleaseFieldEntity>().eq(ReleaseFieldEntity::getDelFlag, YesOrNoEnum.NO.getCode())
                .eq(ReleaseFieldEntity::getId, dto.getFieldId())
                .eq(ReleaseFieldEntity::getProjectId, projectId));
        if (fieldEntity == null) {
            return DataResult.failureMessage("发布领域不存在");
        }

        // 修改时验证数据是否存在
        if (dto.getId() != null) {
            ReleaseFieldItemsEntity fieldItemsEntity = releaseFieldItemsDao.selectOne(
                new LambdaQueryWrapper<ReleaseFieldItemsEntity>().eq(ReleaseFieldItemsEntity::getDelFlag,
                        YesOrNoEnum.NO.getCode())
                    .eq(ReleaseFieldItemsEntity::getId, dto.getId())
                    .eq(ReleaseFieldItemsEntity::getProjectId, projectId));
            if (fieldItemsEntity == null) {
                return DataResult.failureMessage("数据不存在");
            }
        }
        return null; // 验证通过
    }

    /**
     * 修改发布评审项
     *
     * @param userId 用户ID
     * @param projectId 项目ID
     * @param dto 发布评审项
     * @return ID
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public DataResult<Integer> updateReleaseFieldItems(String userId, String projectId, ReleaseFieldItemsDTO dto) {
        DataResult<Integer> validationDataResult = validateReleaseFieldItemsQuery(projectId, dto);
        if (validationDataResult != null) {
            return validationDataResult;
        }
        ReleaseFieldItemsEntity fieldItemsEntity = ConvertUtils.sourceToTarget(dto, ReleaseFieldItemsEntity.class);
        fieldItemsEntity.setUpdaterId(userId);
        fieldItemsEntity.setUpdaterName(releaseReviewDao.queryUserName(userId));
        releaseFieldItemsDao.updateById(fieldItemsEntity);
        return DataResult.successData(fieldItemsEntity.getId());
    }

    /**
     * 删除发布评审项
     *
     * @param userId 用户ID
     * @param projectId 项目ID
     * @param idList 发布评审项ID
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public DataResult<Void> deleteReleaseFieldItems(String userId, String projectId, List<Integer> idList) {
        // 数据校验
        // 批量查询所有需要删除的项
        List<ReleaseFieldItemsEntity> fieldItemsEntities = releaseFieldItemsDao.selectList(
            new LambdaQueryWrapper<ReleaseFieldItemsEntity>().in(ReleaseFieldItemsEntity::getId, idList)
                .eq(ReleaseFieldItemsEntity::getDelFlag, DelFlagEnum.NO.getCode())
                .eq(ReleaseFieldItemsEntity::getProjectId, projectId));
        // 检查是否存在无效ID
        Set<Integer> existingIds = fieldItemsEntities.stream()
            .map(ReleaseFieldItemsEntity::getId)
            .collect(Collectors.toSet());
        List<Integer> invalidIds = idList.stream().filter(id -> !existingIds.contains(id)).toList();
        if (!invalidIds.isEmpty()) {
            return DataResult.failureMessage("以下ID不存在或已被删除: " + invalidIds);
        }
        // 批量检查关联关系
        List<ReleaseFieldItemsLinkEntity> fieldItemsLinkEntities = releaseFieldItemLinkDao.selectList(
            new LambdaQueryWrapper<ReleaseFieldItemsLinkEntity>().eq(ReleaseFieldItemsLinkEntity::getDelFlag,
                DelFlagEnum.NO.getCode()).in(ReleaseFieldItemsLinkEntity::getDataId, idList));

        if (CollectionUtils.isNotEmpty(fieldItemsLinkEntities)) {
            // 收集所有关联的模板ID
            Set<Integer> templateIdSet = fieldItemsLinkEntities.stream()
                .map(ReleaseFieldItemsLinkEntity::getTemplateId)
                .collect(Collectors.toSet());

            // 批量查询模板信息
            List<ReleaseTemplateEntity> templateList = releaseTemplateDao.selectList(
                new LambdaQueryWrapper<ReleaseTemplateEntity>().eq(ReleaseTemplateEntity::getDelFlag,
                    DelFlagEnum.NO.getCode()).in(ReleaseTemplateEntity::getId, templateIdSet));

            // 构建关联信息
            Map<Integer, String> itemIdToContentMap = fieldItemsEntities.stream()
                .collect(Collectors.toMap(ReleaseFieldItemsEntity::getId, ReleaseFieldItemsEntity::getItemContent));

            Map<Integer, String> templateIdToNameMap = templateList.stream()
                .collect(Collectors.toMap(ReleaseTemplateEntity::getId, ReleaseTemplateEntity::getTemplateName));

            // 构建错误信息
            String errorMessage = fieldItemsLinkEntities.stream()
                .filter(link -> templateIdToNameMap.containsKey(link.getTemplateId()))
                .map(link -> String.format("模板[%s]已绑定评审项[%s]", templateIdToNameMap.get(link.getTemplateId()),
                    itemIdToContentMap.get(link.getDataId())))
                .distinct()
                .collect(Collectors.joining("; "));

            return DataResult.failureMessage(errorMessage);
        }

        // 逻辑删除
        releaseFieldItemsDao.update(
            new LambdaUpdateWrapper<ReleaseFieldItemsEntity>().in(ReleaseFieldItemsEntity::getId, idList)
                .eq(ReleaseFieldItemsEntity::getDelFlag, DelFlagEnum.NO.getCode())
                .eq(ReleaseFieldItemsEntity::getProjectId, projectId)
                .set(ReleaseFieldItemsEntity::getDelFlag, DelFlagEnum.YES.getCode()));
        return DataResult.success();
    }

    /**
     * 查询发布评审项列表分页
     *
     * @param userId 用户ID
     * @param projectId 项目ID
     * @param query 查询条件
     * @return 发布评审项
     */
    @Override
    public DataResult<PageData<ReleaseFieldItemsVo>> queryReleaseFieldItemsPage(String userId, String projectId,
        ReleaseFieldItemsPageQuery query) {
        Page<Object> page = query.toPageRequest();
        List<ReleaseFieldItemsVo> repoList = releaseTemplateDao.queryReleaseFieldItemsPage(page, query, projectId);
        return DataResult.successData(new PageData<>(repoList, page.getTotal()));
    }

    /**
     * 查询发布领域评审项列表-配置发布模板弹窗调用
     *
     * @param userId 用户ID
     * @param projectId 项目ID
     * @param templateId 模板ID
     * @return 发布领域表
     */
    @Override
    public DataResult<List<ReleaseFieldVo>> queryReleaseFieldItemsList(String userId, String projectId,
        Integer templateId) {
        // 查询评审领域实体并转换为 VO
        List<ReleaseFieldEntity> fieldEntityList = releaseFieldDao.selectList(
            new LambdaQueryWrapper<ReleaseFieldEntity>().eq(ReleaseFieldEntity::getDelFlag, DelFlagEnum.NO.getCode())
                .eq(ReleaseFieldEntity::getProjectId, projectId)
                .orderByAsc(ReleaseFieldEntity::getCreateTime));
        if (CollectionUtils.isEmpty(fieldEntityList)) {
            return DataResult.failureMessage("暂无评审领域");
        }
        List<ReleaseFieldVo> releaseFieldVoList = ConvertUtils.sourceToTarget(fieldEntityList, ReleaseFieldVo.class);

        // 查询评审项实体并转换为 VO
        List<ReleaseFieldItemsEntity> fieldItemsEntityList = releaseFieldItemsDao.selectList(
            new LambdaQueryWrapper<ReleaseFieldItemsEntity>().eq(ReleaseFieldItemsEntity::getDelFlag,
                    DelFlagEnum.NO.getCode())
                .eq(ReleaseFieldItemsEntity::getProjectId, projectId)
                .orderByAsc(ReleaseFieldItemsEntity::getCreateTime));
        if (CollectionUtils.isEmpty(fieldItemsEntityList)) {
            return DataResult.failureMessage("暂无评审项");
        }
        List<ReleaseFieldItemsVo> releaseFieldItemsVoList = ConvertUtils.sourceToTarget(fieldItemsEntityList,
            ReleaseFieldItemsVo.class);

        // 设置评审领域的 reviewerIds 评审人，评审项的 EnableStatus 状态
        setEnableStatusForFieldItems(releaseFieldVoList, releaseFieldItemsVoList, templateId);

        // 构建评审领域和评审项的映射关系
        Map<Integer, List<ReleaseFieldItemsVo>> fieldItemsMap = releaseFieldItemsVoList.stream()
            .collect(Collectors.groupingBy(ReleaseFieldItemsVo::getFieldId));
        releaseFieldVoList.forEach(
            vo -> vo.setReleaseFieldItemsList(fieldItemsMap.getOrDefault(vo.getId(), Collections.emptyList())));

        return DataResult.successData(releaseFieldVoList);
    }

    /**
     * 设置评审项的启用状态
     *
     * @param releaseFieldVoList 领域列表
     * @param fieldItemsVoList 评审项列表
     * @param templateId 模板ID
     */
    private void setEnableStatusForFieldItems(List<ReleaseFieldVo> releaseFieldVoList,
        List<ReleaseFieldItemsVo> fieldItemsVoList, Integer templateId) {
        if (templateId == null) {
            fieldItemsVoList.forEach(vo -> vo.setEnableStatus(false));
            return;
        }

        // 获取评审项关联信息
        List<ReleaseFieldItemsLinkEntity> linkEntityList = releaseFieldItemLinkDao.selectList(
            new LambdaQueryWrapper<ReleaseFieldItemsLinkEntity>().eq(ReleaseFieldItemsLinkEntity::getDelFlag,
                DelFlagEnum.NO.getCode()).eq(ReleaseFieldItemsLinkEntity::getTemplateId, templateId));

        if (CollectionUtils.isEmpty(linkEntityList)) {
            return;
        }

        // 合并处理：同时构建enabledIds集合和linkEntityMap映射
        Map<Integer, ReleaseFieldItemsLinkEntity> linkEntityMap = linkEntityList.stream()
            .collect(Collectors.toMap(ReleaseFieldItemsLinkEntity::getDataId, entity -> entity,
                (existing, replacement) -> existing));

        for (ReleaseFieldItemsVo releaseFieldItemsVo : fieldItemsVoList) {
            if (linkEntityMap.containsKey(releaseFieldItemsVo.getId())) {
                ReleaseFieldItemsLinkEntity linkEntity = linkEntityMap.get(releaseFieldItemsVo.getId());
                releaseFieldItemsVo.setReviewerIds(linkEntity.getReviewerIds());
                releaseFieldItemsVo.setEnableStatus(true);
            }

        }

    }

    /**
     * 查询仓库用户角色
     *
     * @return 仓库用户角色
     */
    @Override
    public DataResult<List<RoleInfoEntity>> queryRepoUserRole(String userId, String projectId) {
        List<RoleInfoEntity> roleInfoEntities = releaseTemplateDao.queryByRoleType("repo");
        return DataResult.successData(roleInfoEntities);
    }


    /**
     * 查询发布中心仓信息列表
     *
     * @param userId 用户ID
     * @param projectId 项目ID
     * @return 仓库信息列表
     */
    @Override
    public DataResult<List<ReleaseCentralRepoInfoVo>> queryCentralRepoInfoList(String userId, String projectId) {
        Boolean hasPermissions = releaseReviewDao.queryHasPermissions(userId, projectId, "project_manager");
        if (!hasPermissions) {
            return DataResult.userNotAuthorized("No permission");
        }

        List<ReleaseCentralRepoInfoVo> releaseCentralRepoInfoVos
            = releaseCentralRepoInfoDao.queryReleaseCentralRepoInfoListByProjectId(projectId);
        if (CollectionUtils.isEmpty(releaseCentralRepoInfoVos)) {
            return DataResult.successData(Collections.emptyList());
        }
        return DataResult.successData(releaseCentralRepoInfoVos);
    }

    /**
     * 添加发布中心仓库信息
     *
     * @param userId 用户ID
     * @param projectId 项目ID
     * @param dto 仓库信息
     * @return 添加结果
     */
    @Override
    public DataResult<Integer> addCentralRepoInfo(String userId, String projectId, ReleaseCentralRepoInfoDTO dto) {
        Boolean hasPermissions = releaseReviewDao.queryHasPermissions(userId, projectId, "project_manager");
        if (!hasPermissions) {
            return DataResult.userNotAuthorized("No permission");
        }

        String newRepoName = dto.getRepoName();
        String newRepoUrl = dto.getRepoUrl();

        List<ReleaseCentralRepoInfoEntity> duplicateRepos = releaseCentralRepoInfoDao.selectList(
            new LambdaQueryWrapper<ReleaseCentralRepoInfoEntity>()
                .eq(ReleaseCentralRepoInfoEntity::getDelFlag, DelFlagEnum.NO.getCode())
                .eq(ReleaseCentralRepoInfoEntity::getProjectId, projectId)
                .and(wrapper -> wrapper
                    .eq(ReleaseCentralRepoInfoEntity::getRepoName, newRepoName)
                    .or()
                    .eq(ReleaseCentralRepoInfoEntity::getRepoUrl, newRepoUrl)
                )
        );

        if (CollectionUtils.isNotEmpty(duplicateRepos)) {
            // 检查仓库名重复
            Optional<ReleaseCentralRepoInfoEntity> nameDuplicate = duplicateRepos.stream()
                .filter(repo -> newRepoName.equals(repo.getRepoName()))
                .findFirst();  // 使用第一条匹配的记录

            if (nameDuplicate.isPresent()) {
                ReleaseCentralRepoInfoEntity duplicateRepo = nameDuplicate.get();
                return DataResult.paramError(
                    String.format("仓库名【%s】已存在，对应的仓库链接为【%s】",
                        newRepoName, duplicateRepo.getRepoUrl())
                );
            }

            // 检查仓库链接重复
            Optional<ReleaseCentralRepoInfoEntity> urlDuplicate = duplicateRepos.stream()
                .filter(repo -> newRepoUrl.equals(repo.getRepoUrl()))
                .findFirst();  // 使用第一条匹配的记录

            if (urlDuplicate.isPresent()) {
                ReleaseCentralRepoInfoEntity duplicateRepo = urlDuplicate.get();
                return DataResult.paramError(
                    String.format("仓库链接【%s】已存在，对应的仓库名为【%s】",
                        newRepoUrl, duplicateRepo.getRepoName())
                );
            }
        }
        ReleaseCentralRepoInfoEntity releaseCentralRepoInfoEntity = ConvertUtils.sourceToTarget(dto,
            ReleaseCentralRepoInfoEntity.class);
        String encrypt = SecurityManagerUtil.encrypt(dto.getPassword());
        releaseCentralRepoInfoEntity.setProjectId(projectId);
        releaseCentralRepoInfoEntity.setDelFlag(DelFlagEnum.NO.getCode());
        releaseCentralRepoInfoEntity.setPassword(encrypt);
        releaseCentralRepoInfoEntity.setCreatorId(userId);
        releaseCentralRepoInfoEntity.setCreatorName(releaseReviewDao.queryUserName(userId));

        int insert = releaseCentralRepoInfoDao.insert(releaseCentralRepoInfoEntity);
        if (insert > 0) {
            return DataResult.successData(releaseCentralRepoInfoEntity.getId());
        }
        return DataResult.failureMessage("创建失败，请重试");
    }

    /**
     * 删除发布中心仓库信息
     *
     * @param userId 用户ID
     * @param projectId 项目ID
     * @param idList 仓库ID列表
     * @return 删除结果
     */
    @Override
    public DataResult<Integer> deleteCentralRepoInfo(String userId, String projectId, List<Integer> idList) {
        Boolean hasPermissions = releaseReviewDao.queryHasPermissions(userId, projectId, "project_manager");
        if (!hasPermissions) {
            return DataResult.userNotAuthorized("No permission");
        }

        // 数据校验
        // 批量查询所有需要删除的项
        List<ReleaseCentralRepoInfoEntity> releaseCentralRepoInfoEntitis = releaseCentralRepoInfoDao.selectList(
            new LambdaQueryWrapper<ReleaseCentralRepoInfoEntity>().in(ReleaseCentralRepoInfoEntity::getId, idList)
                .eq(ReleaseCentralRepoInfoEntity::getDelFlag, DelFlagEnum.NO.getCode())
                .eq(ReleaseCentralRepoInfoEntity::getProjectId, projectId));
        // 检查是否存在无效ID
        Set<Integer> existingIds = releaseCentralRepoInfoEntitis.stream()
            .map(ReleaseCentralRepoInfoEntity::getId)
            .collect(Collectors.toSet());
        List<Integer> invalidIds = idList.stream().filter(id -> !existingIds.contains(id)).toList();
        if (!invalidIds.isEmpty()) {
            return DataResult.paramError("以下ID不存在或已被删除: " + invalidIds);
        }

        // 逻辑删除
        releaseCentralRepoInfoDao.update(
            new LambdaUpdateWrapper<ReleaseCentralRepoInfoEntity>().in(ReleaseCentralRepoInfoEntity::getId, idList)
                .eq(ReleaseCentralRepoInfoEntity::getDelFlag, DelFlagEnum.NO.getCode())
                .eq(ReleaseCentralRepoInfoEntity::getProjectId, projectId)
                .set(ReleaseCentralRepoInfoEntity::getDelFlag, DelFlagEnum.YES.getCode()));
        return DataResult.success();

    }

    /**
     * 更新发布中心仓库信息
     *
     * @param userId 用户ID
     * @param projectId 项目ID
     * @param dto 仓库信息
     * @return 更新结果
     */
    @Override
    public DataResult<Integer> updateCentralRepoInfo(String userId, String projectId, ReleaseCentralRepoInfoDTO dto) {
        Boolean hasPermissions = releaseReviewDao.queryHasPermissions(userId, projectId, "project_manager");
        if (!hasPermissions) {
            return DataResult.userNotAuthorized("No permission");
        }

        String repoName = dto.getRepoName();
        String repoUrl = dto.getRepoUrl();
        Integer id = dto.getId();

        // 3. 检查要修改的记录是否存在
        ReleaseCentralRepoInfoEntity existingEntity = releaseCentralRepoInfoDao.selectById(id);
        if (existingEntity == null) {
            return DataResult.paramError("该中心仓信息不存在");
        }
        if (!dto.getUserName().equals(existingEntity.getUserName()) && StringUtils.isBlank(dto.getPassword())) {
            return DataResult.paramError("请输入修改后的密码");
        }

        // 检查仓库名是否重复（排除自身）
        Long nameCount = releaseCentralRepoInfoDao.selectCount(
            new LambdaQueryWrapper<ReleaseCentralRepoInfoEntity>()
                .eq(ReleaseCentralRepoInfoEntity::getDelFlag, DelFlagEnum.NO.getCode())
                .eq(ReleaseCentralRepoInfoEntity::getProjectId, projectId)
                .eq(ReleaseCentralRepoInfoEntity::getRepoName, repoName)
                .ne(ReleaseCentralRepoInfoEntity::getId, id)  // 排除自身
        );

        if (nameCount > 0) {
            // 获取重复的仓库信息
            ReleaseCentralRepoInfoEntity duplicateRepo = releaseCentralRepoInfoDao.selectOne(
                new LambdaQueryWrapper<ReleaseCentralRepoInfoEntity>()
                    .eq(ReleaseCentralRepoInfoEntity::getDelFlag, DelFlagEnum.NO.getCode())
                    .eq(ReleaseCentralRepoInfoEntity::getProjectId, projectId)
                    .eq(ReleaseCentralRepoInfoEntity::getRepoName, repoName)
                    .ne(ReleaseCentralRepoInfoEntity::getId, id)
                    .last("LIMIT 1")
            );

            if (duplicateRepo != null) {
                return DataResult.paramError(
                    String.format("仓库名【%s】已存在，对应的仓库链接为【%s】",
                        repoName, duplicateRepo.getRepoUrl())
                );
            }
        }

        // 检查仓库链接是否重复（排除自身）
        Long urlCount = releaseCentralRepoInfoDao.selectCount(
            new LambdaQueryWrapper<ReleaseCentralRepoInfoEntity>()
                .eq(ReleaseCentralRepoInfoEntity::getDelFlag, DelFlagEnum.NO.getCode())
                .eq(ReleaseCentralRepoInfoEntity::getProjectId, projectId)
                .eq(ReleaseCentralRepoInfoEntity::getRepoUrl, repoUrl)
                .ne(ReleaseCentralRepoInfoEntity::getId, id)  // 排除自身
        );

        if (urlCount > 0) {
            // 获取重复的仓库信息
            ReleaseCentralRepoInfoEntity duplicateRepo = releaseCentralRepoInfoDao.selectOne(
                new LambdaQueryWrapper<ReleaseCentralRepoInfoEntity>()
                    .eq(ReleaseCentralRepoInfoEntity::getDelFlag, DelFlagEnum.NO.getCode())
                    .eq(ReleaseCentralRepoInfoEntity::getProjectId, projectId)
                    .eq(ReleaseCentralRepoInfoEntity::getRepoUrl, repoUrl)
                    .ne(ReleaseCentralRepoInfoEntity::getId, id)
                    .last("LIMIT 1")
            );

            if (duplicateRepo != null) {
                return DataResult.paramError(
                    String.format("仓库链接【%s】已存在，对应的仓库名为【%s】",
                        repoUrl, duplicateRepo.getRepoName())
                );
            }
        }

        ReleaseCentralRepoInfoEntity releaseCentralRepoInfoEntity = ConvertUtils.sourceToTarget(dto,
            ReleaseCentralRepoInfoEntity.class);
        if (StringUtils.isNotBlank(dto.getPassword())) {
            String encrypt = SecurityManagerUtil.encrypt(dto.getPassword());
            releaseCentralRepoInfoEntity.setPassword(encrypt);
        }
        releaseCentralRepoInfoEntity.setUpdaterId(userId);
        releaseCentralRepoInfoEntity.setUpdaterName(releaseReviewDao.queryUserName(userId));
        releaseCentralRepoInfoDao.updateById(releaseCentralRepoInfoEntity);
        return DataResult.successData(releaseCentralRepoInfoEntity.getId());
    }

}
