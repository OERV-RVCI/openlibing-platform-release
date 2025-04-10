package com.openlibing.platformrelease.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.common.security.security.SecurityUtil;
import com.openlibing.platformrelease.business.dto.config.ReleaseTemplateConfigDTO;
import com.openlibing.platformrelease.business.entity.config.ReleaseTemplateEntity;
import com.openlibing.platformrelease.business.entity.config.ReleaseTemplateRepoEntity;
import com.openlibing.platformrelease.business.enums.YesOrNoEnum;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewVirusScanDao;
import com.openlibing.platformrelease.business.mapper.config.ReleaseGroupDao;
import com.openlibing.platformrelease.business.mapper.config.ReleaseTemplateDao;
import com.openlibing.platformrelease.business.mapper.config.ReleaseTemplateRepoDao;
import com.openlibing.platformrelease.business.query.RepoListQuery;
import com.openlibing.platformrelease.business.query.UserPageQuery;
import com.openlibing.platformrelease.business.service.ReleaseConfigService;
import com.openlibing.platformrelease.business.vo.base.RepoVo;
import com.openlibing.platformrelease.common.utils.ConvertUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    public DataResult queryUserList(String userId, String projectId, UserPageQuery query) {
        return DataResult.successData(releaseTemplateDao.queryUserListByProjectId(projectId, query));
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
            // 更新模板信息
            releaseTemplateDao.updateById(templateEntity);
            // 删除模板仓库关联, 重新添加
            releaseTemplateRepoDao.delete(new LambdaQueryWrapper<ReleaseTemplateRepoEntity>()
                    .eq(ReleaseTemplateRepoEntity::getTemplateId, dto.getId()));
            this.saveBatch(templateRepoEntityList);

            return DataResult.successData(dto.getId());
        } catch (Exception e) {
            log.error("Failed to config template", e);
            return DataResult.failureMessage("配置发布模板失败");
        }
    }

    // 验证数据
    public DataResult validateQuery(String projectId, ReleaseTemplateConfigDTO dto) {
        if (YesOrNoEnum.YES.getCode().equals(dto.getHaveVirusScan())) {
            if (dto.getSoftwareDownloadType() == null
                    || StringUtils.isBlank(dto.getObsEndpoint()) || StringUtils.isBlank(dto.getObsBucketName())) {
                return DataResult.failureMessage("请填写软件包下载途径配置");
            }
        }

        Set<Integer> repoIdSet = dto.getRepoIdSet();
        // 验证仓库是否在该项目下
        List<RepoVo> repoVos = releaseTemplateDao.queryRepoByRepoId(repoIdSet);
        if (!CollectionUtils.isEmpty(repoVos)) {
            if (repoVos.size() != repoIdSet.size()) {
                return DataResult.failureMessage("仓库不在该项目下");
            }
            boolean isProjectMatched = repoVos.stream()
                    .allMatch(repo -> projectId.equals(repo.getProjectId()));
            if (!isProjectMatched) {
                return DataResult.failureMessage("仓库不在该项目下");
            }
        }
        // 验证仓库是否已绑定模板
        List<RepoVo> repoVoList = releaseTemplateDao.queryRepoListByRepoId(repoIdSet, dto.getId());
        if (!CollectionUtils.isEmpty(repoVoList)) {
            List<String> repoNameList = repoVoList.stream().map(RepoVo::getRepoName).collect(Collectors.toList());
            String repoNames = String.join(", ", repoNameList);
            return DataResult.failureMessage(repoNames + "仓库已绑定模板");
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

}
