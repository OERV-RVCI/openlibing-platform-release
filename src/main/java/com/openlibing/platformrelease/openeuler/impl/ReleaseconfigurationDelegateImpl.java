package com.openlibing.platformrelease.openeuler.impl;

import com.openlibing.platformrelease.common.exception.BusinessException;
import com.openlibing.platformrelease.common.utils.RegexUtils;
import com.openlibing.platformrelease.openeuler.delegate.ReleaseconfigurationDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.*;
import com.openlibing.platformrelease.openeuler.entity.po.GiteeRepoPermissionPO;
import com.openlibing.platformrelease.openeuler.entity.po.ReleaseVersionInfoPO;
import com.openlibing.platformrelease.openeuler.enums.SundryConstantName;
import com.openlibing.platformrelease.openeuler.operation.GiteeRepoOperation;
import com.openlibing.platformrelease.openeuler.operation.ReleaseConfigurationOperation;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.collections4.map.HashedMap;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 发布设置
 * @author chentao
 */
@Log4j2
@Component
public class ReleaseconfigurationDelegateImpl implements ReleaseconfigurationDelegate {
    @Autowired
    private ReleaseConfigurationOperation releaseConfigurationOperation;


    @Autowired
    private GiteeRepoOperation giteeRepoOperation;

    /**
     * 新增发布版本
     * @param releaseVersionInfoModel 版本信息
     * @return MultiResponse
     */
    @Override
    public MultiResponse addReleaseVersion(ReleaseVersionInfoModel releaseVersionInfoModel, String userId) {
        try {
            if(verifyPermissions(userId, releaseVersionInfoModel.getProjectId())) {
                throw new BusinessException("no permission", 400);
            }
            if (StringUtils.isEmpty(releaseVersionInfoModel.getVersionNumber())) {
                throw new BusinessException("version number is null", 400);
            }
            Criteria criteria = new Criteria();
            criteria.and("version_number").is(releaseVersionInfoModel.getVersionNumber());
            criteria.and("project_id").is(releaseVersionInfoModel.getProjectId());
            List<ReleaseVersionInfoPO> infos =
                    releaseConfigurationOperation.queryReleaseVersionInfo(Query.query(criteria));
            if (!infos.isEmpty()) {
                throw new BusinessException("版本已存在", 400);
            }
            ReleaseVersionInfoPO releaseVersionInfo = new ReleaseVersionInfoPO();
            releaseVersionInfo.setVersionNumber(releaseVersionInfoModel.getVersionNumber());
            releaseVersionInfo.setProjectId(releaseVersionInfoModel.getProjectId());
            releaseVersionInfo.setHasTag(releaseVersionInfoModel.getHasTag());
            releaseVersionInfo.setIsMultiVersion(releaseVersionInfoModel.getIsMultiVersion());
            String releaseVersionId = releaseConfigurationOperation.addReleaseVersionInfo(releaseVersionInfo);
            saveReleaseVersionMilestoneList(releaseVersionInfoModel.getMilestoneList(), releaseVersionId,  releaseVersionInfoModel.getVersionNumber());
            return new MultiResponse().code(200).message("success");
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    // 添加版本里程碑
    public void saveReleaseVersionMilestoneList(List<ReviewVersionMilestoneModel> milestoneList, String releaseVersionId, String versionNumber) {
        if (!CollectionUtils.isEmpty(milestoneList)) {
            for (ReviewVersionMilestoneModel milestoneModel : milestoneList) {
                milestoneModel.setId(null);
                milestoneModel.setReleaseVersionId(releaseVersionId);
                milestoneModel.setVersionNumber(versionNumber);
            }
            releaseConfigurationOperation.insertReleaseVersionMilestoneList(milestoneList);
        }
    }

    /**
     * 批量删除
     * @param ids ids
     * @param projectId 社区
     * @return MultiResponse
     */
    @Override
    public MultiResponse batchDeleteReleaseVersion(String ids, String projectId, String userId) {
        try {
            if(verifyPermissions(userId, projectId)) {
                throw new BusinessException("no permission", 400);
            }
            List<String> idList = Arrays.asList(ids.split(","));
            Query query = new Query(Criteria.where("_id").in(idList).and("project_id").is(projectId));
            releaseConfigurationOperation.deleteReleaseVersion(query);
            releaseConfigurationOperation.removeReleaseVersionMilestoneList(idList);
            return new MultiResponse().message("success").code(200);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 删除发布版本
     * @param releaseVersionId 发布版本ID
     * @param projectId 社区
     * @return MultiResponse
     */

    @Override
    public MultiResponse deleteReleaseVersion(String releaseVersionId, String projectId, String userId) {
        try {
            if(verifyPermissions(userId, projectId)) {
                throw new BusinessException("no permission", 400);
            }
            Query query = new Query(Criteria.where("_id").is(releaseVersionId).and("project_id").is(projectId));
            releaseConfigurationOperation.deleteReleaseVersion(query);
            releaseConfigurationOperation.removeReleaseVersionMilestoneList(Collections.singletonList(releaseVersionId));
            return new MultiResponse().message("success").code(200);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 修改发布版本信息
     * @param releaseVersionInfo 修改内容
     * @return MultiResponse
     */
    @Override
    public MultiResponse modifyReleaseVersion(ReleaseVersionInfoModel releaseVersionInfo, String userId) {
        try {
            if(verifyPermissions(userId, releaseVersionInfo.getProjectId())) {
                throw new BusinessException("no permission", 400);
            }
            Criteria criteria = new Criteria();
            criteria.and("version_number").is(releaseVersionInfo.getVersionNumber());
            criteria.and("project_id").is(releaseVersionInfo.getProjectId());
            List<ReleaseVersionInfoPO> infos =
                    releaseConfigurationOperation.queryReleaseVersionInfo(Query.query(criteria));
            if (!infos.isEmpty() && !infos.get(0).getId().equals(releaseVersionInfo.getId())) {
                throw new BusinessException("版本已存在", 400);
            }
            releaseConfigurationOperation.modifyReleaseVersion(releaseVersionInfo);
            releaseConfigurationOperation.removeReleaseVersionMilestoneList(Collections.singletonList(releaseVersionInfo.getId()));
            saveReleaseVersionMilestoneList(releaseVersionInfo.getMilestoneList(), releaseVersionInfo.getId(),  releaseVersionInfo.getVersionNumber());
            return new MultiResponse().message("success").code(200);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 查询发布版本信息
     * @param queryInfo 查询条件
     * @param userId 操作人id
     * @return MultiResponse
     */
    @Override
    public MultiResponse queryReleaseVersion(QueryInfoModel queryInfo, String userId) {
        if(verifyPermissions(userId, queryInfo.getProjectId())) {
            return new MultiResponse().message("no permission").code(400);
        }
        Criteria criteria = new Criteria();
        criteria.and("project_id").is(queryInfo.getProjectId());
        if (StringUtils.isNotBlank(queryInfo.getVersionNumber())) {
            criteria.and("version_number").regex(RegexUtils.escapeRegExp(queryInfo.getVersionNumber()), "i");
        }
        Query query = new Query();
        query.addCriteria(criteria);
        long totalNumber = releaseConfigurationOperation.queryReleaseVersionTotalNum(query);
        // 分页信息
        int skipCount = (queryInfo.getCurrentPage() - 1) * queryInfo.getPageSize();
        query.skip(skipCount).limit(queryInfo.getPageSize());
        List<ReleaseVersionInfoPO> infos = releaseConfigurationOperation.queryReleaseVersionInfo(query);
        // 设置版本里程碑
        List<String> versionIds = infos.stream()
                .map(ReleaseVersionInfoPO::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(versionIds)) {
            List<ReviewVersionMilestoneModel> milestones = releaseConfigurationOperation
                    .queryReleaseVersionMilestoneList(versionIds);

            // 按 releaseVersionId 分组
            Map<String, List<ReviewVersionMilestoneModel>> milestoneMap = milestones.stream()
                    .collect(Collectors.groupingBy(ReviewVersionMilestoneModel::getReleaseVersionId));
            // 设置到每个 info 中
            for (ReleaseVersionInfoPO info : infos) {
                info.setMilestoneList(milestoneMap.getOrDefault(info.getId(), Collections.emptyList()));
            }
        }
        Map<String, Object> result = new HashedMap<>();
        result.put("totalNumber", totalNumber);
        result.put("releaseVersions", infos);
        return new MultiResponse().result(result).message("success").code(200);
    }

    /**
     *  校验权限
     *
     * @param userId    用户id
     * @param projectId 社区
     * @return boolean
     */
    public boolean verifyPermissions(String userId, String projectId) {
        List<GiteeRepoPermissionPO> giteeUser = giteeRepoOperation.findGiteeById(userId);
        for (GiteeRepoPermissionPO user : giteeUser) {
            if (StringUtils.isEmpty(user.getRepoFullName()) || StringUtils.isEmpty(user.getType())) {
                continue;
            }
            if (user.getRepoFullName().toLowerCase(Locale.ROOT).contains(projectId.toLowerCase(Locale.ROOT))
                    && SundryConstantName.COMMUNITY_VERSION_MANAGER.equals(user.getType())) {
                return false;
            }
        }
        return true;
    }

    /**
     * 添加仓库名与源码包对应关系
     * @param softwareRelationModel
     * @param userId
     * @return
     */
    @Override
    public MultiResponse addSoftwareRelation(SoftwareRelationModel softwareRelationModel, String userId) {
        try {
            verifySoftwareRelation(softwareRelationModel, userId);
            releaseConfigurationOperation.addSoftwareRelation(softwareRelationModel);
            return new MultiResponse().code(200).message("success");
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    public void verifySoftwareRelation(SoftwareRelationModel softwareRelationModel, String userId) throws BusinessException {
        if(verifyPermissions(userId, "openeuler")) {
            throw new BusinessException("no permission", 400);
        }
        if (StringUtils.isEmpty(softwareRelationModel.getSoftware())) {
            throw new BusinessException("仓库名不能为空", 400);
        }
        Criteria criteria = new Criteria();
        criteria.and("software").is(softwareRelationModel.getSoftware());
        //修改时校验重复排除当前ID
        if (StringUtils.isNotBlank(softwareRelationModel.getId())) {
            criteria.and("_id").ne(softwareRelationModel.getId());
        }
        List<SoftwareRelationModel> infos = releaseConfigurationOperation.querySoftwareRelation(Query.query(criteria));
        if (!infos.isEmpty()) {
            throw new BusinessException("仓库名已存在", 400);
        }
    }

    /**
     * 修改仓库名与源码包对应关系
     * @param softwareRelationModel
     * @param userId
     * @return
     */
    @Override
    public MultiResponse updateSoftwareRelationModel(SoftwareRelationModel softwareRelationModel, String userId) {
        try {
            verifySoftwareRelation(softwareRelationModel, userId);
            releaseConfigurationOperation.modifySoftwareRelation(softwareRelationModel);
            return new MultiResponse().message("success").code(200);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 批量删除仓库名与源码包对应关系
     * @param ids
     * @param userId
     * @return
     */
    @Override
    public MultiResponse batchDeleteSoftwareRelationModel(String ids, String userId) {
        try {
            if(verifyPermissions(userId, "openeuler")) {
                throw new BusinessException("no permission", 400);
            }
            List<String> idList;
            if (ids.contains(",")) {
                idList = Arrays.asList(ids.split(","));
            } else {
                idList = new ArrayList<>();
                idList.add(ids);
            }
            Query query = new Query(Criteria.where("_id").in(idList));
            releaseConfigurationOperation.deleteSoftwareRelation(query);
            return new MultiResponse().message("success").code(200);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 查询仓库名与源码包对应关系
     * @param queryModel
     * @return
     */
    @Override
    public MultiResponse querySoftwareRelationModel(SoftwareRelationQueryModel queryModel) {
        Criteria criteria = new Criteria();
        if (StringUtils.isNotBlank(queryModel.getSoftware())) {
            criteria.and("software").regex(RegexUtils.escapeRegExp(queryModel.getSoftware()), "i");
        }
        if (StringUtils.isNotBlank(queryModel.getSourceCode())) {
            criteria.and("sourceCode").regex(RegexUtils.escapeRegExp(queryModel.getSourceCode()), "i");
        }
        if (StringUtils.isNotBlank(queryModel.getSpecName())) {
            criteria.and("specName").regex(RegexUtils.escapeRegExp(queryModel.getSpecName()), "i");
        }
        Query query = new Query();
        query.addCriteria(criteria);
        query.with(Sort.by(Sort.Direction.DESC, "_id"));
        long totalNumber = releaseConfigurationOperation.querySoftwareRelationCount(query);
        // 分页信息
        queryModel.setPageSize(Math.min(queryModel.getPageSize(), 100));
        int skipCount = (queryModel.getCurrentPage() - 1) * queryModel.getPageSize();
        query.skip(skipCount).limit(queryModel.getPageSize());
        List<SoftwareRelationModel> resultList = releaseConfigurationOperation.querySoftwareRelation(query);
        Map<String, Object> result = new HashedMap<>();
        result.put("totalNumber", totalNumber);
        result.put("list", resultList);
        return new MultiResponse().code(200).message("success").result(result);
    }

    /**
     * 添加软件包仓库管理
     * @param softwareRepoManageModel
     * @param userId
     * @return
     */
    @Override
    public MultiResponse addSoftwareRepoManage(SoftwareRepoManageModel softwareRepoManageModel, String userId) {
        try {
            verifySoftwareRepoManage(softwareRepoManageModel, userId);
            releaseConfigurationOperation.addSoftwareRepoManage(softwareRepoManageModel);
            return new MultiResponse().code(200).message("success");
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    public void verifySoftwareRepoManage(SoftwareRepoManageModel softwareRepoManageModel, String userId) throws BusinessException {
        if(verifyPermissions(userId, "openeuler")) {
            throw new BusinessException("no permission", 400);
        }
        if (StringUtils.isEmpty(softwareRepoManageModel.getSoftware())) {
            throw new BusinessException("软件包名称不能为空", 400);
        }
        if (StringUtils.isEmpty(softwareRepoManageModel.getVersionNumSub())) {
            throw new BusinessException("版本号不能为空", 400);
        }
        String repoType = softwareRepoManageModel.getRepoType();
        if (StringUtils.isEmpty(repoType) || (!"standard".equals(repoType) && !"epol".equals(repoType))) {
            throw new BusinessException("仓库类型错误: " + repoType, 400);
        }
        Criteria criteria = new Criteria();
        criteria.and("software").is(softwareRepoManageModel.getSoftware());
        criteria.and("versionNumSub").is(softwareRepoManageModel.getVersionNumSub());
        //修改时校验重复排除当前ID
        if (StringUtils.isNotBlank(softwareRepoManageModel.getId())) {
            criteria.and("_id").ne(softwareRepoManageModel.getId());
        }
        List<SoftwareRepoManageModel> infos = releaseConfigurationOperation.querySoftwareRepoManage(Query.query(criteria));
        if (!infos.isEmpty()) {
            throw new BusinessException(softwareRepoManageModel.getSoftware() + "软件包在" + softwareRepoManageModel.getVersionNumSub() + "版本中已存在配置", 400);
        }
    }

    /**
     * 修改软件包仓库管理
     * @param softwareRepoManageModel
     * @param userId
     * @return
     */
    @Override
    public MultiResponse updateSoftwareRepoManage(SoftwareRepoManageModel softwareRepoManageModel, String userId) {
        try {
            verifySoftwareRepoManage(softwareRepoManageModel, userId);
            releaseConfigurationOperation.updateSoftwareRepoManage(softwareRepoManageModel);
            return new MultiResponse().message("success").code(200);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 批量删除软件包仓库管理
     * @param ids
     * @param userId
     * @return
     */
    @Override
    public MultiResponse batchDeleteSoftwareRepoManage(String ids, String userId) {
        try {
            if(verifyPermissions(userId, "openeuler")) {
                throw new BusinessException("no permission", 400);
            }
            List<String> idList = Arrays.stream(ids.split(","))
                    .collect(Collectors.toList());
            Query query = new Query(Criteria.where("_id").in(idList));
            releaseConfigurationOperation.deleteSoftwareRepoManage(query);
            return new MultiResponse().message("success").code(200);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 查询软件包仓库管理
     * @param queryModel
     * @return
     */
    @Override
    public MultiResponse querySoftwareRepoManage(SoftwareRepoManageModel queryModel) {
        Criteria criteria = new Criteria();
        if (StringUtils.isNotBlank(queryModel.getSoftware())) {
            criteria.and("software").regex(RegexUtils.escapeRegExp(queryModel.getSoftware()), "i");
        }
        if (StringUtils.isNotBlank(queryModel.getVersionNumSub())) {
            criteria.and("versionNumSub").regex(RegexUtils.escapeRegExp(queryModel.getVersionNumSub()), "i");
        }
        Query query = new Query();
        query.addCriteria(criteria);
        long totalNumber = releaseConfigurationOperation.querySoftwareRepoManageCount(query);
        // 分页信息
        queryModel.setPageSize(Math.min(queryModel.getPageSize(), 100));
        int skipCount = (queryModel.getCurrentPage() - 1) * queryModel.getPageSize();
        query.skip(skipCount).limit(queryModel.getPageSize());
        List<SoftwareRepoManageModel> resultList = releaseConfigurationOperation.querySoftwareRepoManage(query);
        Map<String, Object> result = new HashedMap<>();
        result.put("totalNumber", totalNumber);
        result.put("list", resultList);
        return new MultiResponse().code(200).message("success").result(result);
    }
}
