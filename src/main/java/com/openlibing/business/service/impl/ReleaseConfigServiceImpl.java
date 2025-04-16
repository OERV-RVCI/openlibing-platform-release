package com.openlibing.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.openlibing.business.dto.config.ReleaseGroupDTO;
import com.openlibing.business.dto.config.ReleaseTemplateConfigDTO;
import com.openlibing.business.entity.config.ReleaseGroupEntity;
import com.openlibing.business.entity.config.ReleaseTemplateEntity;
import com.openlibing.business.entity.config.ReleaseTemplateRepoEntity;
import com.openlibing.business.enums.DelFlagEnum;
import com.openlibing.business.enums.YesOrNoEnum;
import com.openlibing.business.mapper.base.ReleaseReviewDao;
import com.openlibing.business.mapper.base.ReleaseReviewVirusScanDao;
import com.openlibing.business.mapper.config.ReleaseGroupDao;
import com.openlibing.business.mapper.config.ReleaseTemplateDao;
import com.openlibing.business.mapper.config.ReleaseTemplateRepoDao;
import com.openlibing.business.query.RepoListQuery;
import com.openlibing.business.query.UserPageQuery;
import com.openlibing.business.service.ReleaseConfigService;
import com.openlibing.business.vo.base.RepoVo;
import com.openlibing.business.vo.config.ReleaseGroupVo;
import com.openlibing.common.domain.DataResult;
import com.openlibing.common.security.security.SecurityUtil;
import com.openlibing.common.utils.ConvertUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Description: 发布配置
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
@Slf4j
@Service
public class ReleaseConfigServiceImpl extends ServiceImpl<ReleaseTemplateRepoDao, ReleaseTemplateRepoEntity> implements ReleaseConfigService {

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
    private ReleaseReviewVirusScanDao releaseReviewVirusScanDao; // 发布评审单病毒扫描详情

    @Autowired
    private ReleaseBaseServiceImpl releaseBaseServiceImpl;


    /**
     * 查询项目下仓库分页
     *
     * @param userId
     * @param projectId
     * @param query
     * @return
     */
    @Override
    public DataResult queryRepoList(String userId, String projectId, RepoListQuery query) {
        return DataResult.success(releaseTemplateDao.queryRepoListByProjectId(projectId, query));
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
    public DataResult queryUserList(String userId, String projectId, UserPageQuery query) {
        return DataResult.success(releaseTemplateDao.queryUserListByProjectId(projectId, query));
    }

    /**
     * 新增发布模板
     * @param userId
     * @param projectId
     * @param dto
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public DataResult addTemplate(String userId, String projectId, ReleaseTemplateConfigDTO dto) {
        try {
            DataResult validationDataResult = validateQuery(projectId, dto);
            if (validationDataResult != null) {
                return validationDataResult;
            }
            // 转换并加密敏感数据
            ReleaseTemplateEntity templateEntity = convertAndEncryptTemplate(dto);
            templateEntity.setProjectId(projectId);
            templateEntity.setCreatorId(userId);
            templateEntity.setCreatorName(releaseReviewDao.queryUserName(userId));
            // 新增模板信息
            releaseTemplateDao.insert(templateEntity);

            // 封装模板仓库关联信息
            List<ReleaseTemplateRepoEntity> templateRepoEntityList = new ArrayList<>();
            for (Integer repoId : dto.getRepoIdSet()) {
                ReleaseTemplateRepoEntity templateRepoEntity = new ReleaseTemplateRepoEntity();
                templateRepoEntity.setTemplateId(templateEntity.getId());
                templateRepoEntity.setRepoId(repoId);
                templateRepoEntityList.add(templateRepoEntity);
            }
            // 新增模板仓库关联
            this.saveBatch(templateRepoEntityList);

            return DataResult.success(templateEntity.getId());
        } catch (Exception e) {
            log.error("Failed to config template", e);
            return DataResult.failure("新增发布模板失败");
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
    public DataResult configTemplate(String userId, String projectId, ReleaseTemplateConfigDTO dto) {
        try {
            DataResult validationDataResult = validateQuery(projectId, dto);
            if (validationDataResult != null) {
                return validationDataResult;
            }
            // 封装模板仓库关联信息
            List<ReleaseTemplateRepoEntity> templateRepoEntityList = new ArrayList<>();
            for (Integer repoId : dto.getRepoIdSet()) {
                ReleaseTemplateRepoEntity templateRepoEntity = new ReleaseTemplateRepoEntity();
                templateRepoEntity.setTemplateId(dto.getId());
                templateRepoEntity.setRepoId(repoId);
                templateRepoEntityList.add(templateRepoEntity);
            }

            // 转换并加密敏感数据
            ReleaseTemplateEntity templateEntity = convertAndEncryptTemplate(dto);
            templateEntity.setUpdaterId(userId);
            templateEntity.setUpdaterName(releaseReviewDao.queryUserName(userId));
            // 更新模板信息
            releaseTemplateDao.updateById(templateEntity);
            // 删除模板仓库关联, 重新添加
            releaseTemplateRepoDao.delete(new LambdaQueryWrapper<ReleaseTemplateRepoEntity>()
                    .eq(ReleaseTemplateRepoEntity::getTemplateId, dto.getId()));
            this.saveBatch(templateRepoEntityList);

            return DataResult.success(dto.getId());
        } catch (Exception e) {
            log.error("Failed to config template", e);
            return DataResult.failure("配置发布模板失败");
        }
    }

    // 验证数据
    public DataResult validateQuery(String projectId, ReleaseTemplateConfigDTO dto) {
        if (YesOrNoEnum.YES.getCode().equals(dto.getHaveVirusScan())) {
            if (dto.getSoftwareDownloadType() == null
                    || StringUtils.isBlank(dto.getObsEndpoint()) || StringUtils.isBlank(dto.getObsBucketName())) {
                return DataResult.failure("请填写软件包下载途径配置");
            }
        }

        Set<Integer> repoIdSet = dto.getRepoIdSet();
        // 验证仓库是否在该项目下
        List<RepoVo> repoVos = releaseTemplateDao.queryRepoByRepoId(repoIdSet);
        if (!CollectionUtils.isEmpty(repoVos)) {
            if (repoVos.size() != repoIdSet.size()) {
                return DataResult.failure("仓库不在该项目下");
            }
            boolean isProjectMatched = repoVos.stream()
                    .allMatch(repo -> projectId.equals(repo.getProjectId()));
            if (!isProjectMatched) {
                return DataResult.failure("仓库不在该项目下");
            }
        }
        // 验证仓库是否已绑定模板
        List<RepoVo> repoVoList = releaseTemplateDao.queryRepoListByRepoId(repoIdSet, dto.getId());
        if (!CollectionUtils.isEmpty(repoVoList)) {
            Set<String> repoNameSet = repoVoList.stream().map(RepoVo::getRepoName).collect(Collectors.toSet());
            String repoNames = String.join(", ", repoNameSet);
            return DataResult.failure(repoNames + "仓库已绑定模板");
        }
        return null; // 验证通过
    }

    // 转换并加密敏感数据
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
     * @param userId
     * @param projectId
     * @param idList
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public DataResult batchDeleteTemplate(String userId, String projectId, List<Integer> idList) {
        for (Integer id : idList) {
            ReleaseTemplateEntity templateEntity = releaseTemplateDao.selectById(id);
            if (templateEntity != null) {
                templateEntity.setDelFlag(DelFlagEnum.YES.getCode());
                releaseTemplateDao.updateById(templateEntity);
            }
        }
        // 删除模板仓库关联
        releaseTemplateRepoDao.delete(new LambdaQueryWrapper<ReleaseTemplateRepoEntity>()
                .in(ReleaseTemplateRepoEntity::getTemplateId, idList));
        return DataResult.success();
    }

    /**
     * 添加发布分组
     * @param userId
     * @param projectId
     * @param dto
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public DataResult addReleaseGroup(String userId, String projectId, ReleaseGroupDTO dto) {
        ReleaseGroupEntity groupEntity = ConvertUtils.sourceToTarget(dto, ReleaseGroupEntity.class);
        groupEntity.setProjectId(projectId);
        groupEntity.setCreatorId(userId);
        groupEntity.setCreatorName(releaseReviewDao.queryUserName(userId));
        releaseGroupDao.insert(groupEntity);
        return DataResult.success(groupEntity.getId());
    }

    /**
     * 修改发布分组
     * @param userId
     * @param projectId
     * @param dto
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public DataResult updateReleaseGroup(String userId, String projectId, ReleaseGroupDTO dto) {
        ReleaseGroupEntity groupEntity = ConvertUtils.sourceToTarget(dto, ReleaseGroupEntity.class);
        groupEntity.setUpdaterId(userId);
        groupEntity.setUpdaterName(releaseReviewDao.queryUserName(userId));
        releaseGroupDao.updateById(groupEntity);
        return DataResult.success(groupEntity.getId());
    }

    /**
     * 删除发布分组
     * @param userId
     * @param projectId
     * @param id
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public DataResult deleteReleaseGroup(String userId, String projectId, Integer id) {
        List<ReleaseGroupEntity> groupEntityList = releaseGroupDao.selectList(new LambdaQueryWrapper<ReleaseGroupEntity>()
                .eq(ReleaseGroupEntity::getDelFlag, DelFlagEnum.NO.getCode())
                .eq(ReleaseGroupEntity::getParentId, id));
        if (CollectionUtils.isNotEmpty(groupEntityList)) {
            return DataResult.failure("该分组下存在子分组，请先删除子分组");
        }

        // 逻辑删除分组
        ReleaseGroupEntity groupEntity = releaseGroupDao.selectById(id);
        groupEntity.setDelFlag(DelFlagEnum.YES.getCode());
        releaseGroupDao.updateById(groupEntity);
        return DataResult.success();
    }

    /**
     * 发布分组排序
     * @param userId
     * @param projectId
     * @param voList
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public DataResult updateReleaseGroupSort(String userId, String projectId, List<ReleaseGroupVo> voList) {
        List<ReleaseGroupVo> releaseGroupVos = flattenTree(voList);
        List<ReleaseGroupEntity> releaseGroupEntityList = new ArrayList<>();
        for (ReleaseGroupVo releaseGroupVo : releaseGroupVos) {
            ReleaseGroupEntity groupEntity = releaseGroupDao.selectById(releaseGroupVo.getId());
            groupEntity.setSortOrder(releaseGroupVo.getSortOrder());
            groupEntity.setUpdaterId(userId);
            groupEntity.setUpdaterName(releaseReviewDao.queryUserName(userId));
            releaseGroupEntityList.add(groupEntity);
        }
        releaseBaseServiceImpl.updateBatchById(releaseGroupEntityList);
        List<Integer> idList = releaseGroupVos.stream().map(ReleaseGroupVo::getId).collect(Collectors.toList());
        return DataResult.success(idList);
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

}
