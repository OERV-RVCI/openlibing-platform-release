package com.openlibing.platformrelease.openeuler.operation;

import com.openlibing.platformrelease.openeuler.entity.model.*;
import com.openlibing.platformrelease.openeuler.entity.po.GiteeRepoPermissionPO;
import com.openlibing.platformrelease.openeuler.enums.PublishReviewCollectionName;
import com.openlibing.platformrelease.openeuler.enums.YesOrNoEnum;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class ManyFrameworkReleaseOperation {

    @Autowired
    private GiteeRepoOperation giteeRepoOperation;

    @Autowired
    @Qualifier("platformReleaseMongoTemplate")
    private MongoTemplate mongoTemplate;

    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    // 查询多架构评审单数量
    public long queryManyFrameworkReviewsCount(Query query) {
        return mongoTemplate.count(query, PublishReviewCollectionName.MANY_FRAMEWORK_REVIEWS);
    }

    // 查询多架构评审单
    public List<ManyFrameworkReviewsModel> queryManyFrameworkReviews(Query query) {
        return mongoTemplate.find(query, ManyFrameworkReviewsModel.class,
                PublishReviewCollectionName.MANY_FRAMEWORK_REVIEWS);
    }

    // 查询多架构评审单
    public ManyFrameworkReviewsModel queryManyFrameworkReviewsById(String manyFrameworkReviewId) {
        Query query = Query.query(Criteria.where("_id").is(manyFrameworkReviewId));
        return mongoTemplate.findOne(query, ManyFrameworkReviewsModel.class,
                PublishReviewCollectionName.MANY_FRAMEWORK_REVIEWS);
    }

    // 添加多架构评审单
    public String addManyFrameworkReviews(ManyFrameworkReviewsModel manyFrameworkReviewsModel, String userId) {
        manyFrameworkReviewsModel.setDelFlag(YesOrNoEnum.NO.getCode());
        manyFrameworkReviewsModel.setCreatorId(userId);
        List<GiteeRepoPermissionPO> creatorInfos = giteeRepoOperation.findGiteeById(userId);
        if (!creatorInfos.isEmpty()) {
            GiteeRepoPermissionPO creatorInfo = creatorInfos.get(0);
            manyFrameworkReviewsModel.setCreatorName(creatorInfo.getUserName());
        }
        manyFrameworkReviewsModel.setCreateTime(dateFormat.format(new Date()));
        manyFrameworkReviewsModel.setReviewStatus("评审中");
        return mongoTemplate.save(manyFrameworkReviewsModel, PublishReviewCollectionName.MANY_FRAMEWORK_REVIEWS).getId();
    }

    // 更新多架构评审单
    public void updateManyFrameworkReviews(ManyFrameworkReviewsModel manyFrameworkReviewsModel, String userId) {
        Query queryCheck = Query.query(Criteria.where("_id").is(manyFrameworkReviewsModel.getId()));
        Update update = new Update();
        update.set("updaterId", userId);
        List<GiteeRepoPermissionPO> creatorInfos = giteeRepoOperation.findGiteeById(userId);
        if (!creatorInfos.isEmpty()) {
            GiteeRepoPermissionPO creatorInfo = creatorInfos.get(0);
            update.set("updaterName", creatorInfo.getUserName());
        }
        update.set("updateTime", dateFormat.format(new Date()));

        update.set("projectId", manyFrameworkReviewsModel.getProjectId());
        update.set("reviewName", manyFrameworkReviewsModel.getReviewName());
        update.set("versionNum", manyFrameworkReviewsModel.getVersionNum());
        update.set("manyFrameworkTypeName", manyFrameworkReviewsModel.getManyFrameworkTypeName());
        update.set("updateDateName", manyFrameworkReviewsModel.getUpdateDateName());
        update.set("decisionMakerId", manyFrameworkReviewsModel.getDecisionMakerId());
        update.set("releaseDescription", manyFrameworkReviewsModel.getReleaseDescription());
        mongoTemplate.updateFirst(queryCheck, update, PublishReviewCollectionName.MANY_FRAMEWORK_REVIEWS);
    }

    // 更新多架构评审单
    public void updateReviewInfo(Query queryCheck, Update update) {
        mongoTemplate.updateFirst(queryCheck, update, PublishReviewCollectionName.MANY_FRAMEWORK_REVIEWS);
    }

    // 删除多架构评审单
    public void deleteManyFrameworkReviewsById(String manyFrameworkReviewIds) {
        Set<String> reviewIdSet = Arrays.stream(manyFrameworkReviewIds.split(",")).collect(Collectors.toSet());
        Query query = Query.query(Criteria.where("_id").in(reviewIdSet));
        Update update = new Update();
        update.set("delFlag", YesOrNoEnum.YES.getCode());
        mongoTemplate.updateMulti(query, update, PublishReviewCollectionName.MANY_FRAMEWORK_REVIEWS);
    }

    // 发布公告的结果更新到数据库
    public void updateReleaseSafeNoticeResultDetails(String manyFrameworkReviewId, String releaseSafeNoticeResultDetails) {
        Query query = new Query(Criteria.where("_id").is(manyFrameworkReviewId));
        Update update = new Update();
        update.set("releaseSafeNoticeResultDetails", releaseSafeNoticeResultDetails);
        mongoTemplate.updateFirst(query, update, ReviewInfoModel.class, PublishReviewCollectionName.MANY_FRAMEWORK_REVIEWS);
    }

    // 查询多架构评审单状态
    public ManyFrameworkReviewsStatusModel queryManyFrameworkReviewsStatus(String manyFrameworkReviewId) {
        Query query = Query.query(Criteria.where("manyFrameworkReviewId").is(manyFrameworkReviewId));
        return mongoTemplate.findOne(query, ManyFrameworkReviewsStatusModel.class,
                PublishReviewCollectionName.MANY_FRAMEWORK_STATUS);
    }

    // 添加多架构评审单状态
    public void initJenkinsJobExecStatus(ManyFrameworkReviewsStatusModel statusModel) {
        removeJenkinsJobExecStatus(statusModel.getManyFrameworkReviewId());
        mongoTemplate.save(statusModel, PublishReviewCollectionName.MANY_FRAMEWORK_STATUS);
    }

    // 更新多架构评审单状态
    public void updateJenkinsJobExecStatus(String manyFrameworkReviewId, String statusField, String status) {
        Query query = new Query(Criteria.where("manyFrameworkReviewId").is(manyFrameworkReviewId));
        Update update = new Update();
        update.set(statusField, status);
        mongoTemplate.updateFirst(query, update, PublishReviewCollectionName.MANY_FRAMEWORK_STATUS);
    }

    // 删除多架构评审单状态
    public void removeJenkinsJobExecStatus(String manyFrameworkReviewIds) {
        Set<String> reviewIdSet = Arrays.stream(manyFrameworkReviewIds.split(","))
                .collect(Collectors.toSet());
        Criteria criteria = new Criteria();
        criteria.and("manyFrameworkReviewId").in(reviewIdSet);
        Query query = new Query(criteria);
        mongoTemplate.remove(query, PublishReviewCollectionName.MANY_FRAMEWORK_STATUS);
    }

    public long queryCveAndBugfixHeaderCount(Query query) {
        return mongoTemplate.count(query, PublishReviewCollectionName.MANY_FRAMEWORK_CVE_AND_BUGFIXES);
    }

    public List<ManyFrameworkCveAndBugfixModel> queryCveAndBugfixHeader(Query query) {
        return mongoTemplate.find(query, ManyFrameworkCveAndBugfixModel.class,
                PublishReviewCollectionName.MANY_FRAMEWORK_CVE_AND_BUGFIXES);
    }

    public long queryCveAndBugfixHeaderFieldCount(Criteria criteria, String field) {
        Query query = new Query(criteria);
        query.fields().include(field);
        AggregationOperation matchOperation = Aggregation.match(criteria);

        AggregationOperation groupOperation = Aggregation.group(field)
                .first("$" + field).as(field);
        Aggregation aggregation = Aggregation.newAggregation(
                matchOperation,
                groupOperation
        );
        List<Map> distinctSourceTypes = mongoTemplate.aggregate(aggregation,
                PublishReviewCollectionName.MANY_FRAMEWORK_CVE_AND_BUGFIXES, Map.class).getMappedResults();
        return distinctSourceTypes.size();
    }

    public List<String> queryCveAndBugfixFieldHeader(Query query, String field) {
        query.fields().include(field);
        return mongoTemplate.findDistinct(query, field, PublishReviewCollectionName.MANY_FRAMEWORK_CVE_AND_BUGFIXES, String.class);
    }

    // 查询多架构评审单CVE和Bugfix信息
    public List<ManyFrameworkCveAndBugfixModel> queryManyFrameworkCveAndBugfixModel(String manyFrameworkReviewId) {
        Query query = Query.query(Criteria.where("manyFrameworkReviewId").is(manyFrameworkReviewId).and("isDelete").is(0));
        return mongoTemplate.find(query, ManyFrameworkCveAndBugfixModel.class,
                PublishReviewCollectionName.MANY_FRAMEWORK_CVE_AND_BUGFIXES);
    }

    // 保存多架构评审单CVE和Bugfix信息
    public void saveCveAndBugfix(List<ManyFrameworkCveAndBugfixModel> manyFrameworkCveAndBugfixModels) {
        mongoTemplate.insert(manyFrameworkCveAndBugfixModels, PublishReviewCollectionName.MANY_FRAMEWORK_CVE_AND_BUGFIXES);
    }

    // 删除多架构评审单CVE和Bugfix信息
    public void removeCveAndBugfix(String manyFrameworkReviewIds) {
        Set<String> reviewIdSet = Arrays.stream(manyFrameworkReviewIds.split(","))
                .collect(Collectors.toSet());
        Criteria criteria = new Criteria();
        criteria.and("manyFrameworkReviewId").in(reviewIdSet);
        Query query = new Query(criteria);
        mongoTemplate.remove(query, PublishReviewCollectionName.MANY_FRAMEWORK_CVE_AND_BUGFIXES);
    }

    public void removeCveAndBugfixByCveAndBugfixId(Set<String> cveAndBugfixIdSet, String manyFrameworkReviewId) {
        Criteria criteria = new Criteria();
        criteria.and("cveAndBugfixId").nin(cveAndBugfixIdSet);
        criteria.and("manyFrameworkReviewId").is(manyFrameworkReviewId);
        Query query = new Query(criteria);
        mongoTemplate.remove(query, PublishReviewCollectionName.MANY_FRAMEWORK_CVE_AND_BUGFIXES);
    }

    public ManyFrameworkCveAndBugfixModel queryCveOrBugfixByCveAndBugfixId(String cveAndBugfixId, String manyFrameworkReviewId) {
        Criteria criteria = new Criteria();
        criteria.and("cveAndBugfixId").is(cveAndBugfixId);
        criteria.and("manyFrameworkReviewId").is(manyFrameworkReviewId);
        criteria.and("isDelete").is(0);
        return mongoTemplate.findOne(new Query(criteria), ManyFrameworkCveAndBugfixModel.class,
                PublishReviewCollectionName.MANY_FRAMEWORK_CVE_AND_BUGFIXES);
    }

    public void deleteCveAndBugfixByPkgList(List<String> list, String manyFrameworkReviewId) {
        Criteria criteria = new Criteria();
        criteria.and("manyFrameworkReviewId").is(manyFrameworkReviewId);
        criteria.and("software").in(list);
        criteria.and("isDelete").is(0);
        Update update = new Update();
        update.set("isDelete", 1);
        mongoTemplate.updateMulti(new Query(criteria), update, PublishReviewCollectionName.MANY_FRAMEWORK_CVE_AND_BUGFIXES);
    }

    public void updateSourceCode(String id, String sourceCodeTestName) {
        Criteria criteria = new Criteria();
        criteria.and("_id").is(id);
        Update update = new Update();
        update.set("sourceCodeTestName", sourceCodeTestName);
        mongoTemplate.updateMulti(new Query(criteria), update, PublishReviewCollectionName.MANY_FRAMEWORK_CVE_AND_BUGFIXES);
    }

    /**
     * 根据id查询待发布的软件包列表
     *
     * @param ids      mongo存储id
     * @param manyFrameworkReviewId manyFrameworkReviewId
     * @return 软件包列表
     */
    public List<String> querySoftwareListById(List<String> ids, String manyFrameworkReviewId) {
        Criteria criteria = new Criteria();
        criteria.and("manyFrameworkReviewId").is(manyFrameworkReviewId);
        if (CollectionUtils.isNotEmpty(ids)) {
            criteria.and("_id").in(ids);
        }
        criteria.and("isDelete").is(0);
        List<ManyFrameworkCveAndBugfixModel> list = mongoTemplate.find(new Query(criteria), ManyFrameworkCveAndBugfixModel.class,
                PublishReviewCollectionName.MANY_FRAMEWORK_CVE_AND_BUGFIXES);
        return list.stream().map(ManyFrameworkCveAndBugfixModel::getSoftware).distinct().collect(Collectors.toList());
    }

    // 保存多架构评审单历史记录
    public void saveManyFrameworkReviewHistory(String manyFrameworkReviewId, String content, String operateId, String status) {
        ManyFrameworkReviewHistoryModel reviewHistoryModel = new ManyFrameworkReviewHistoryModel();
        reviewHistoryModel.setOperateId(operateId);
        reviewHistoryModel.setOperateTime(dateFormat.format(new Date()));
        reviewHistoryModel.setContent(content);
        reviewHistoryModel.setManyFrameworkReviewId(manyFrameworkReviewId);
        reviewHistoryModel.setStatus(status);
        mongoTemplate.save(reviewHistoryModel, PublishReviewCollectionName.MANY_FRAMEWORK_REVIEWS_HISTORY);
    }


    public List<ManyFrameworkTestingRepoModel> queryTestingRepoInfoByReviewIdAndType(String manyFrameworkReviewId, String repoType) {
        Criteria criteria = new Criteria();
        criteria.and("manyFrameworkReviewId").is(manyFrameworkReviewId);
        if (StringUtils.isNotBlank(repoType)) {
            criteria.and("repoType").in(repoType);
        }
        criteria.and("isDelete").is(0);
        return mongoTemplate.find(new Query(criteria), ManyFrameworkTestingRepoModel.class, PublishReviewCollectionName.MANY_FRAMEWORK_TESTING_REPO_INFO);
    }

    public void deleteTestingRepoInfoByType(String manyFrameworkReviewId, String repoType) {
        Query query = new Query(Criteria.where("manyFrameworkReviewId").is(manyFrameworkReviewId).and("repoType").is(repoType));
        Update update = new Update();
        update.set("isDelete", 1);
        mongoTemplate.updateMulti(query, update, PublishReviewCollectionName.MANY_FRAMEWORK_TESTING_REPO_INFO);
    }

    public void insertTestingRepoInfo(ManyFrameworkTestingRepoModel manyFrameworkTestingRepoModel) {
        mongoTemplate.insert(manyFrameworkTestingRepoModel, PublishReviewCollectionName.MANY_FRAMEWORK_TESTING_REPO_INFO);
    }

    // 查询update版本评审单“执行发布公告”历史记录
    public List<ReviewHistoryModel> getReviewHistory(Set<String> reviewIdList) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").in(reviewIdList);
        criteria.and("content").is("执行发布公告");
        return mongoTemplate.find(Query.query(criteria),
                ReviewHistoryModel.class, PublishReviewCollectionName.REVIEW_HISTORY);
    }
}
