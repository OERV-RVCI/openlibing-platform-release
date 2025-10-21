package com.openlibing.platformrelease.openeuler.operation;

import com.openlibing.platformrelease.openeuler.entity.model.ReleaseVersionInfoModel;
import com.openlibing.platformrelease.openeuler.entity.model.ReviewVersionMilestoneModel;
import com.openlibing.platformrelease.openeuler.entity.model.SoftwareRelationModel;
import com.openlibing.platformrelease.openeuler.entity.model.SoftwareRepoManageModel;
import com.openlibing.platformrelease.openeuler.entity.po.ReleaseVersionInfoPO;
import com.openlibing.platformrelease.openeuler.enums.PublishReviewCollectionName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @author chentao
 */
@Component
public class ReleaseConfigurationOperation {
    @Autowired
    @Qualifier("platformReleaseMongoTemplate")
    private MongoTemplate mongoTemplate;

    /**
     * 查询分发布版本信息
     * @param query 查询条件
     * @return 版本信息
     */
    public List<ReleaseVersionInfoPO> queryReleaseVersionInfo(Query query) {
        return mongoTemplate.find(query, ReleaseVersionInfoPO.class,
                PublishReviewCollectionName.RELEASE_VERSION_INFO);
    }

    public Map queryReleaseVersionInfoById(String id) {
        Criteria criteria = new Criteria();
        criteria.and("_id").is(id);
        Query query = Query.query(criteria);
        Map map = mongoTemplate.findOne(query, Map.class,
                PublishReviewCollectionName.RELEASE_VERSION_INFO);
        if (!ObjectUtils.isEmpty(map)) {
            map.put("milestoneList", queryReleaseVersionMilestoneList(Collections.singletonList(id)));
        }
        return map;
    }

    public ReleaseVersionInfoPO queryReleaseVersionById(String versionNumber) {
        Criteria criteria = new Criteria();
        criteria.and("version_number").is(versionNumber);
        Query query = Query.query(criteria);
        return mongoTemplate.findOne(query, ReleaseVersionInfoPO.class,
                PublishReviewCollectionName.RELEASE_VERSION_INFO);
    }

    /**
     * 保存发布版本信息
     * @param releaseVersionInfo 版本信息
     */
    public String addReleaseVersionInfo(ReleaseVersionInfoPO releaseVersionInfo) {
        return mongoTemplate.save(releaseVersionInfo, PublishReviewCollectionName.RELEASE_VERSION_INFO).getId();
    }

    /**
     * 删除发布版本信息
     * @param query 条件信息
     */
    public void deleteReleaseVersion(Query query) {
        mongoTemplate.remove(query, PublishReviewCollectionName.RELEASE_VERSION_INFO);
    }

    /**
     * 查询发布版本总数
     * @param query 查询条件
     * @return long
     */
    public long queryReleaseVersionTotalNum(Query query) {
        return mongoTemplate.count(query, PublishReviewCollectionName.RELEASE_VERSION_INFO);
    }

    /**
     * 修改发布版本信息
     * @param releaseVersionInfo 修改内容
     */
    public void modifyReleaseVersion(ReleaseVersionInfoModel releaseVersionInfo) {
        Query queryCheck = Query.query(Criteria.where("_id").is(releaseVersionInfo.getId()));
        Update update = new Update();
        update.set("version_number", releaseVersionInfo.getVersionNumber());
        update.set("has_tag", releaseVersionInfo.getHasTag());
        update.set("is_multi_version", releaseVersionInfo.getIsMultiVersion());
        mongoTemplate.updateFirst(queryCheck, update, PublishReviewCollectionName.RELEASE_VERSION_INFO);
    }

    /**
     * 查询仓库名与源码包对应关系
     */
    public List<SoftwareRelationModel> querySoftwareRelation(Query query) {
        return mongoTemplate.find(query, SoftwareRelationModel.class,
                PublishReviewCollectionName.SOFTWARE_RELATION);
    }

    public SoftwareRelationModel querySoftwareRelationById(String id) {
        Criteria criteria = new Criteria();
        criteria.and("_id").is(id);
        Query query = Query.query(criteria);
        return mongoTemplate.findOne(query, SoftwareRelationModel.class,
                PublishReviewCollectionName.SOFTWARE_RELATION);
    }

    public SoftwareRelationModel querySoftwareRelationBySourceCode(String sourceCode) {
        Criteria criteria = new Criteria();
        criteria.and("sourceCode").is(sourceCode);
        Query query = Query.query(criteria);
        return mongoTemplate.findOne(query, SoftwareRelationModel.class,
                PublishReviewCollectionName.SOFTWARE_RELATION);
    }

    /**
     * 保存仓库名与源码包对应关系
     */
    public void addSoftwareRelation(SoftwareRelationModel softwareRelationModel) {
        mongoTemplate.save(softwareRelationModel, PublishReviewCollectionName.SOFTWARE_RELATION);
    }

    /**
     * 修改仓库名与源码包对应关系
     */
    public void modifySoftwareRelation(SoftwareRelationModel softwareRelationModel) {
        Query queryCheck = Query.query(Criteria.where("_id").is(softwareRelationModel.getId()));
        Update update = new Update();
        update.set("software", softwareRelationModel.getSoftware());
        update.set("sourceCode", softwareRelationModel.getSourceCode());
        update.set("specName", softwareRelationModel.getSpecName());
        mongoTemplate.updateFirst(queryCheck, update, PublishReviewCollectionName.SOFTWARE_RELATION);
    }

    /**
     * 删除仓库名与源码包对应关系
     */
    public void deleteSoftwareRelation(Query query) {
        mongoTemplate.remove(query, PublishReviewCollectionName.SOFTWARE_RELATION);
    }

    /**
     * 查询仓库名与源码包对应关系数量
     */
    public long querySoftwareRelationCount(Query query) {
        return mongoTemplate.count(query, PublishReviewCollectionName.SOFTWARE_RELATION);
    }

    /**
     * 添加软件包仓库管理
     */
    public void addSoftwareRepoManage(SoftwareRepoManageModel softwareRepoManageModel) {
        mongoTemplate.save(softwareRepoManageModel, PublishReviewCollectionName.SOFTWARE_REPO_MANAGE);
    }

    /**
     * 修改软件包仓库管理
     */
    public void updateSoftwareRepoManage(SoftwareRepoManageModel softwareRepoManageModel) {
        Query queryCheck = Query.query(Criteria.where("_id").is(softwareRepoManageModel.getId()));
        Update update = new Update();
        update.set("software", softwareRepoManageModel.getSoftware());
        update.set("versionNumSub", softwareRepoManageModel.getVersionNumSub());
        update.set("repoType", softwareRepoManageModel.getRepoType());
        mongoTemplate.updateFirst(queryCheck, update, PublishReviewCollectionName.SOFTWARE_REPO_MANAGE);
    }

    /**
     * 批量删除软件包仓库管理
     */
    public void deleteSoftwareRepoManage(Query query) {
        mongoTemplate.remove(query, PublishReviewCollectionName.SOFTWARE_REPO_MANAGE);
    }

    /**
     * 查询软件包仓库管理数量
     */
    public long querySoftwareRepoManageCount(Query query) {
        return mongoTemplate.count(query, PublishReviewCollectionName.SOFTWARE_REPO_MANAGE);
    }

    /**
     * 查询软件包仓库管理
     */
    public List<SoftwareRepoManageModel> querySoftwareRepoManage(Query query) {
        return mongoTemplate.find(query, SoftwareRepoManageModel.class,
                PublishReviewCollectionName.SOFTWARE_REPO_MANAGE);
    }

    /**
     * 查询软件包仓库管理
     */
    public SoftwareRepoManageModel querySoftwareRepoManageById(String id) {
        Criteria criteria = new Criteria();
        criteria.and("_id").is(id);
        Query query = Query.query(criteria);
        return mongoTemplate.findOne(query, SoftwareRepoManageModel.class,
                PublishReviewCollectionName.SOFTWARE_REPO_MANAGE);
    }

    /**
     * 查询软件包仓库管理
     */
    public SoftwareRepoManageModel queryOneSoftwareRepoManage(String software, String versionNumSub) {
        Criteria criteria = new Criteria();
        criteria.and("software").is(software);
        criteria.and("versionNumSub").is(versionNumSub);
        return mongoTemplate.findOne(Query.query(criteria), SoftwareRepoManageModel.class,
                PublishReviewCollectionName.SOFTWARE_REPO_MANAGE);
    }

    /**
     * 添加版本里程碑
     */
    public void insertReleaseVersionMilestoneList(List<ReviewVersionMilestoneModel> milestoneList) {
        mongoTemplate.insert(milestoneList, PublishReviewCollectionName.RELEASE_VERSION_INFO_MILESTONE);
    }

    /**
     * 删除版本里程碑
     */
    public void removeReleaseVersionMilestoneList(List<String> releaseVersionIdList) {
        Query query = new Query(Criteria.where("releaseVersionId").in(releaseVersionIdList));
        mongoTemplate.remove(query, PublishReviewCollectionName.RELEASE_VERSION_INFO_MILESTONE);
    }

    /**
     * 查询版本里程碑
     */
    public List<ReviewVersionMilestoneModel> queryReleaseVersionMilestoneList(List<String> releaseVersionIdList) {
        Criteria criteria = new Criteria();
        criteria.and("releaseVersionId").in(releaseVersionIdList);
        Query query = Query.query(criteria);
        return mongoTemplate.find(query, ReviewVersionMilestoneModel.class,
                PublishReviewCollectionName.RELEASE_VERSION_INFO_MILESTONE);
    }
}
