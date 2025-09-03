package com.openlibing.platformrelease.openeuler.operation;

import com.mongodb.client.result.UpdateResult;
import com.openlibing.platformrelease.common.utils.RegexUtils;
import com.openlibing.platformrelease.openeuler.entity.model.*;
import com.openlibing.platformrelease.openeuler.entity.po.PublishConfig;
import com.openlibing.platformrelease.openeuler.entity.po.ReviewMaterialPO;
import com.openlibing.platformrelease.openeuler.enums.PublishReviewCollectionName;
import org.apache.commons.lang3.StringUtils;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;


/**
 * 发布评审相关
 *
 * @author chentao
 * @since 2022/4/26 20:03
 */
@Component
public class PublishReviewOperation {
    @Autowired
    @Qualifier("platformReleaseMongoTemplate")
    private MongoTemplate mongoTemplate;

    @Autowired
    @Qualifier("publishTaskExecutor")
    private ThreadPoolTaskExecutor publishTaskExecutor;

    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    /**
     * 新建评审领域
     *
     * @param fieldModel 新建领域信息
     * @return ReviewFieldWriteModel
     */
    public ReviewFieldWriteModel addField(ReviewFieldWriteModel fieldModel) {
        if (fieldModel != null) {
            fieldModel.setCreateTime(dateFormat.format(new Date()));
            fieldModel.setDeleted(0);
            fieldModel.setId(mongoTemplate.save(fieldModel, PublishReviewCollectionName.REVIEW_FIELDS).getId());
        }
        return fieldModel;
    }

    /**
     * 保存评审单信息
     *
     * @param reviewInfo 评审单信息
     * @return ReviewInfoModel
     */
    public ReviewInfoModel saveReviewInfo(ReviewInfoModel reviewInfo) {
        return mongoTemplate.save(reviewInfo, PublishReviewCollectionName.REVIEW_ITEMS);
    }

    /**
     * 保存评审项评审结果
     *
     * @param item 评审项评审结果信息
     * @return ReviewFieldInReviewItemModel
     */
    public ReviewFieldInReviewItemModel saveReviewFieldInReviewItem(ReviewFieldInReviewItemModel item) {
        return mongoTemplate.save(item, PublishReviewCollectionName.REVIEW_FIELD_ITEMS_IN_REVIEW);
    }

    /**
     * 修改领域
     *
     * @param fieldModel 修改领域信息
     */
    public void modifyField(ReviewFieldWriteModel fieldModel) {
        Query queryCheck = Query.query(Criteria.where("_id").is(fieldModel.getId()));
        Update update = new Update();
        update.set("fieldName", fieldModel.getFieldName());
        mongoTemplate.updateFirst(queryCheck, update, PublishReviewCollectionName.REVIEW_FIELDS);
    }

    /**
     * 删除领域
     *
     * @param fieldId 领域id
     */
    public void deleteField(String fieldId) {
        // 先删除领域评审项
        deleteFieldItemByFieldId(fieldId);
        Query queryCheck = Query.query(Criteria.where("_id").is(fieldId));
        Update update = new Update();
        update.set("deleted", 1);
        mongoTemplate.updateFirst(queryCheck, update, PublishReviewCollectionName.REVIEW_FIELDS);
    }

    /**
     * 根据项目id获取领域信息
     *
     * @param projectId 项目id
     * @return List<ReviewFieldWriteModel> 领域信息
     */
    public List<ReviewFieldWriteModel> getFieldByProjectId(String projectId) {
        Criteria criteria = new Criteria();
        if (StringUtils.isNotBlank(projectId)) {
            criteria.and("projectId").is(projectId);
            criteria.and("deleted").ne(1);
        }
        Query query = Query.query(criteria);
        return mongoTemplate.find(query, ReviewFieldWriteModel.class,
            PublishReviewCollectionName.REVIEW_FIELDS);
    }

    /**
     * 根据评审领域id查询评审领域信息
     *
     * @param fieldId 评审领域id
     * @return ReviewFieldWriteModel 评审领域信息
     */
    public ReviewFieldWriteModel getFieldByFieldId(String fieldId) {
        Criteria criteria = new Criteria();
        if (StringUtils.isNotBlank(fieldId)) {
            criteria.and("_id").is(fieldId);
            criteria.and("deleted").ne(1);
        }
        Query query = Query.query(criteria);
        return mongoTemplate.findOne(query, ReviewFieldWriteModel.class,
            PublishReviewCollectionName.REVIEW_FIELDS);
    }

    /**
     * 查询项目下的所有领域
     *
     * @param projectId projectId
     * @return List<ReviewFieldWriteModel>
     */
    public List<ReviewFieldWriteModel> queryReviewFieldsByProjectId(String projectId) {
        Query queryFields = Query.query(Criteria.where("projectId").is(projectId).and("deleted").ne(1));
        return mongoTemplate.find(queryFields, ReviewFieldWriteModel.class,
            PublishReviewCollectionName.REVIEW_FIELDS);
    }

    /**
     * 查询领域下所有评审项
     *
     * @param query query
     * @return List<ReviewFieldItemWriteModel>
     */
    public List<ReviewFieldItemWriteModel> queryReviewFieldItems(Query query) {
        return mongoTemplate.find(query,
            ReviewFieldItemWriteModel.class, PublishReviewCollectionName.REVIEW_FIELD_ITEMS);
    }

    /**
     * 根据评审领域id查询评审领域信息
     *
     * @param id 评审领域id
     * @return ReviewFieldWriteModel 评审领域信息
     */
    public ReviewFieldItemWriteModel queryReviewFieldItemId(String id) {
        Criteria criteria = new Criteria();
        criteria.and("_id").is(id);
        Query query = Query.query(criteria);
        return mongoTemplate.findOne(query, ReviewFieldItemWriteModel.class,
                PublishReviewCollectionName.REVIEW_FIELD_ITEMS);
    }

    /**
     * 新增领域评审项
     *
     * @param itemModel 领域评审项信息
     * @return ReviewFieldItemWriteModel
     */
    public ReviewFieldItemWriteModel addFieldItem(ReviewFieldItemWriteModel itemModel) {
        if (itemModel != null) {
            itemModel.setDeleted(0);
            itemModel.setCreateTime(dateFormat.format(new Date()));
            itemModel.setId(mongoTemplate.save(itemModel,
                PublishReviewCollectionName.REVIEW_FIELD_ITEMS).getId());
        }
        return itemModel;
    }

    /**
     * 修改领域评审项
     *
     * @param itemModel 评审项信息
     */
    public void modifyFieldItem(ReviewFieldItemWriteModel itemModel) {
        Query queryCheck = Query.query(Criteria.where("_id").is(itemModel.getId()));
        Update update = new Update();
        update.set("content", itemModel.getContent());
        mongoTemplate.updateFirst(queryCheck, update, PublishReviewCollectionName.REVIEW_FIELD_ITEMS);
    }

    /**
     * 根据领域评审项id删除领域评审项
     *
     * @param fieldItemId 领域评审项id
     */
    public void deleteFieldItemByFieldItemId(String fieldItemId) {
        List<String> fieldItemIds = Arrays.asList(fieldItemId.split(","));
        Query queryCheck = Query.query(Criteria.where("_id").in(fieldItemIds));
        Update update = new Update();
        update.set("deleted", 1);
        mongoTemplate.updateMulti(queryCheck, update, PublishReviewCollectionName.REVIEW_FIELD_ITEMS);
    }

    /**
     * 根据领域id删除领域评审项（领域被删除，领域下评审项也要删除）
     *
     * @param fieldId 领域id
     */
    public void deleteFieldItemByFieldId(String fieldId) {
        Query queryFieldItem = Query.query(Criteria.where("fieldId").in(fieldId));
        Update update = new Update();
        update.set("deleted", 1);
        UpdateResult updateResult = mongoTemplate
            .updateMulti(queryFieldItem, update, PublishReviewCollectionName.REVIEW_FIELD_ITEMS);
        updateResult.getUpsertedId();
    }

    /**
     * 查询当前账号作为创建人的评审单
     *
     * @param currentId 当前账号id
     * @return List<String> 评审单id集合
     */
    public List<String> queryReviewIdsByCreatorId(String currentId) {
        Criteria criteria = new Criteria();
        criteria.and("creatorId").is(currentId);
        criteria.and("deleted").ne(1);
        List<ReviewInfoModel> collect = mongoTemplate.find(Query.query(criteria), ReviewInfoModel.class,
            PublishReviewCollectionName.REVIEW_ITEMS);
        return collect.stream().map(ReviewInfoModel::getId).collect(Collectors.toList());
    }

    /**
     * 查询当前账号作为评审专家的评审单
     *
     * @param currentId 当前账号id
     * @return List<String> 评审单id集合
     */
    public List<String> queryReviewIdsByReviewer(String currentId) {
        Query query = new Query().addCriteria(Criteria.where("reviewers").is(currentId));
        List<ReviewFieldInReviewItemModel> collect = mongoTemplate.find(query, ReviewFieldInReviewItemModel.class,
            PublishReviewCollectionName.REVIEW_FIELD_ITEMS_IN_REVIEW);
        return collect.stream().map(ReviewFieldInReviewItemModel::getReviewId).collect(Collectors.toList());
    }

    /**
     * 查询当前账号作为主评审人的评审单
     *
     * @param currentId 当前账号id
     * @return List<String> 评审单id集合
     */
    public List<String> queryReviewIdsByMainReviewer(String currentId) {
        Criteria criteria = new Criteria();
        criteria.and("mainReviewer").is(currentId);
        criteria.and("deleted").ne(1);
        List<ReviewInfoModel> collect = mongoTemplate.find(Query.query(criteria), ReviewInfoModel.class,
            PublishReviewCollectionName.REVIEW_ITEMS);
        return collect.stream().map(ReviewInfoModel::getId).collect(Collectors.toList());
    }

    /**
     * 批量删除待发布文件
     *
     * @param reviewIds reviewIds
     */
    public void batchDeletionPublishFiles(List<String> reviewIds) {
        mongoTemplate.remove(Query.query(Criteria.where("reviewId").in(reviewIds)),
            PublishReviewCollectionName.REVIEW_FILES);
    }

    /**
     * 批量删除评审单
     *
     * @param reviewIds 评审单id列表
     */
    public void batchDeletionReviewByReviewId(List<String> reviewIds) {
        Query query = Query.query(Criteria.where("_id").in(reviewIds));
        Update update = new Update();
        update.set("deleted", 1);
        mongoTemplate.updateMulti(query, update, PublishReviewCollectionName.REVIEW_ITEMS);
    }

    /**
     * 删除radiaTest测试结果
     *
     * @param reviewIds 评审单id列表
     */
    public void deleteRadiaTestInfo(List<String> reviewIds) {
        Query query = Query.query(Criteria.where("review_id").in(reviewIds));
        mongoTemplate.remove(query, PublishReviewCollectionName.RADIA_TEST_RESULT);
    }

    /**
     * 根据id查评审信息
     *
     * @param reviewId 评审单id
     * @return ReviewInfoModel
     */
    public ReviewInfoModel queryReviewInfoByReviewId(String reviewId) {
        Query reviewQuery = Query.query(Criteria.where("_id").is(reviewId));
        return mongoTemplate.findOne(reviewQuery, ReviewInfoModel.class, PublishReviewCollectionName.REVIEW_ITEMS);
    }

    /**
     * 根据id查评审信息
     *
     * @param reviewIdList 评审单idList
     * @return List<ReviewInfoModel>
     */
    public List<ReviewInfoModel> queryReviewInfoByReviewIdList(List<String> reviewIdList) {
        Query reviewQuery = Query.query(Criteria.where("_id").in(reviewIdList));
        return mongoTemplate.find(reviewQuery, ReviewInfoModel.class, PublishReviewCollectionName.REVIEW_ITEMS);
    }

    /**
     * 查询发布评审文件信息
     *
     * @param reviewId 评审单id
     * @return List<ReviewFileItemModel>
     */
    public List<ReviewFileItemModel> queryReviewFiles(String reviewId) {
        Query fileQuery = Query.query(Criteria.where("reviewId").is(reviewId));
        return mongoTemplate.find(fileQuery, ReviewFileItemModel.class, PublishReviewCollectionName.REVIEW_FILES);
    }

    /**
     * 查询评审项信息
     *
     * @param reviewId 评审单id
     * @return 评审项信息
     */
    public List<ReviewFieldInReviewItemModel> queryReviewFieldItems(String reviewId) {
        Query query = Query.query(Criteria.where("reviewId").is(reviewId));
        return mongoTemplate.find(query, ReviewFieldInReviewItemModel.class,
            PublishReviewCollectionName.REVIEW_FIELD_ITEMS_IN_REVIEW);
    }

    /**
     * 根据评审单id查询publishResultDetail信息
     *
     * @param reviewId 评审单id
     * @return publishResultDetail信息
     */
    public Map<String, Object> getPublishResultDetailByReviewId(String reviewId) {
        Query query = Query.query(Criteria.where("_id").is(reviewId).and("publishResultDetail").exists(true));
        query.fields().include("publishResultDetail");
        return mongoTemplate.findOne(query, Map.class, PublishReviewCollectionName.REVIEW_ITEMS);
    }

    /**
     * 查询评审任务信息
     *
     * @param criteria 查询条件
     * @return List 查询结果集
     */
    public List<ReviewInfoModel> getReviews(Criteria criteria) {
        criteria.and("deleted").ne(1);
        return mongoTemplate.find(Query.query(criteria), ReviewInfoModel.class,
            PublishReviewCollectionName.REVIEW_ITEMS);
    }

    /**
     * 获取评审项历史信息
     *
     * @param reviewId 评审单id
     * @return 结果集
     */
    public List<ReviewHistoryModel> getReviewHistory(String reviewId) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").is(reviewId);
        return mongoTemplate.find(Query.query(criteria).with(Sort.by(Sort.Direction.DESC, "reviewTime")),
            ReviewHistoryModel.class, PublishReviewCollectionName.REVIEW_HISTORY);
    }

    /**
     * 保存评审项历史信息
     *
     * @param reviewHistories 评审项历史信息集合
     */
    public void saveReviewHistory(List<ReviewHistoryModel> reviewHistories) {
        mongoTemplate.insert(reviewHistories, PublishReviewCollectionName.REVIEW_HISTORY);
    }

    /**
     * 保存评审项历史信息
     *
     * @param reviewHistory 评审项历史信息
     */
    public void saveReviewHistory(ReviewHistoryModel reviewHistory) {
        mongoTemplate.save(reviewHistory, PublishReviewCollectionName.REVIEW_HISTORY);
    }

    /**
     * 删除评审项历史信息
     *
     * @param reviewIds 评审单id
     */
    public void deletedReviewHistory(List<String> reviewIds) {
        mongoTemplate.remove(Query.query(Criteria.where("reviewId").in(reviewIds)),
            PublishReviewCollectionName.REVIEW_HISTORY);
    }

    /**
     * 删除评审项信息
     *
     * @param reviewIds 评审单id
     */
    public void deletedReviewFieldItemInReview(List<String> reviewIds) {
        mongoTemplate.remove(Query.query(Criteria.where("reviewId").in(reviewIds)),
            PublishReviewCollectionName.REVIEW_FIELD_ITEMS_IN_REVIEW);
    }

    /**
     * 查询所有社区发布配置
     *
     * @return Map<String, PublishConfig>
     */
    public Map<String, PublishConfig> queryAllCommunityPublishConfig() {
        Query configQuery = new Query();
        List<PublishConfig> publishConfigList = mongoTemplate.find(configQuery,
            PublishConfig.class, PublishReviewCollectionName.PUBLISH_REVIEW_CONFIG);
        int initialCapacity = (int) (publishConfigList.size() / 0.75 + 1);
        Map<String, PublishConfig> publishConfigMap = new HashMap<>(initialCapacity);
        for (PublishConfig config : publishConfigList) {
            publishConfigMap.put(config.getProjectId(), config);
        }
        return publishConfigMap;
    }

    /**
     * 根据projectId查询对应社区相关配置
     *
     * @param projectId 社区名
     * @return PublishConfig
     */
    public PublishConfig queryPublishConfigByProjectId(String projectId) {
        Query query = new Query(Criteria.where("project_id").is(projectId));
        return mongoTemplate.findOne(query, PublishConfig.class, PublishReviewCollectionName.PUBLISH_REVIEW_CONFIG);
    }

    /**
     * 保存发布件
     *
     * @param file 待保存发布件
     */
    public void savePublishFiles(ReviewFileItemModel file) {
        mongoTemplate.save(file, PublishReviewCollectionName.REVIEW_FILES);
    }

    /**
     * 更新评审单信息
     *
     * @param queryCheck 查询条件
     * @param update     更新内容
     */
    public void updateReviewInfo(Query queryCheck, Update update) {
        mongoTemplate.updateFirst(queryCheck, update, PublishReviewCollectionName.REVIEW_ITEMS);
    }

    /**
     * 更新待发布件
     *
     * @param reviewId 评审单id
     * @param files    待保存发布件
     */
    public void updatePublishFiles(String reviewId, List<ReviewFileItemModel> files) {
        mongoTemplate.remove(Query.query(Criteria.where("reviewId").is(reviewId)),
            PublishReviewCollectionName.REVIEW_FILES);
        mongoTemplate.insert(files, PublishReviewCollectionName.REVIEW_FILES);
    }

    /**
     * 执行发布
     *
     * @param reviewItemModel reviewItemModel
     * @param files           files
     * @param queryCheck      queryCheck
     * @param update          update
     */
    public void executePublish(ReviewItemModel reviewItemModel, List<ReviewFileItemModel> files, Query queryCheck,
                               Update update) {
        publishTaskExecutor.execute(
            new PublishThread(reviewItemModel, queryCheck, update, files, mongoTemplate));
    }

    /**
     * 查询评审单总数
     *
     * @param query query
     * @return long
     */
    public long queryReviewTotalNum(Query query) {
        return mongoTemplate.count(query, PublishReviewCollectionName.REVIEW_ITEMS);
    }

    /**
     * 按条件查询评审单信息
     *
     * @param query query
     * @return List<ReviewInfoModel>
     */
    public List<ReviewInfoModel> queryReviewInfos(Query query) {
        return mongoTemplate.find(query, ReviewInfoModel.class, PublishReviewCollectionName.REVIEW_ITEMS);
    }

    /**
     * 查询领域评审项总数
     *
     * @param query query
     * @return long
     */
    public long queryReviewFieldItemTotalNum(Query query) {
        return mongoTemplate.count(query, PublishReviewCollectionName.REVIEW_FIELD_ITEMS);
    }

    /**
     * 查询评审项
     *
     * @param query query
     * @return List<ReviewFieldInReviewItemModel>
     */
    public List<ReviewFieldInReviewItemModel> queryReviewFieldInReviewItems(Query query) {
        return mongoTemplate.find(query,
            ReviewFieldInReviewItemModel.class, PublishReviewCollectionName.REVIEW_FIELD_ITEMS_IN_REVIEW);
    }

    /**
     *
     */

    public ReviewFieldInReviewItemModel queryReviewFieldInReviewItemById(String id) {
        Criteria criteria = new Criteria();
        criteria.and("_id").is(new ObjectId(id));
        return mongoTemplate.findOne(Query.query(criteria), ReviewFieldInReviewItemModel.class,
            PublishReviewCollectionName.REVIEW_FIELD_ITEMS_IN_REVIEW);
    }
    /**
     * 查询评审项
     *
     * @param reviewId 评审单id
     * @param itemId   评审项id
     * @return ReviewFieldInReviewItemModel
     */
    public ReviewFieldInReviewItemModel queryReviewFieldInReviewItems(String reviewId, String itemId) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").is(reviewId);
        criteria.and("fieldItemId").is(itemId);
        return mongoTemplate.findOne(Query.query(criteria),
            ReviewFieldInReviewItemModel.class, PublishReviewCollectionName.REVIEW_FIELD_ITEMS_IN_REVIEW);
    }

    /**
     * 保存评审材料清单
     *
     * @param reviewMaterials 清单列表
     */
    public void saveReviewMaterials(List<ReviewMaterialPO> reviewMaterials) {
        mongoTemplate.insert(reviewMaterials, PublishReviewCollectionName.REVIEW_MATERIAL);
    }

    /**
     * 更新评审材料清单
     *
     * @param reviewMaterials 清单列表
     * @param reviewId        评审单id
     */
    public void updateReviewMaterials(List<ReviewMaterialPO> reviewMaterials, String reviewId) {
        deleteReviewMaterials(reviewId);
        saveReviewMaterials(reviewMaterials);
    }

    /**
     * 删除评审材料清单
     *
     * @param reviewId 评审单id
     */
    public void deleteReviewMaterials(String reviewId) {
        Query query = new Query(Criteria.where("review_id").in(reviewId));
        mongoTemplate.remove(query, PublishReviewCollectionName.REVIEW_MATERIAL);
    }

    /**
     * 查询评审材料清单
     *
     * @param reviewId 评审单id
     * @return List<ReviewMaterialPO>
     */
    public List<ReviewMaterialPO> queryReviewMaterials(String reviewId) {
        Query query = new Query(Criteria.where("review_id").in(reviewId));
        return mongoTemplate.find(query, ReviewMaterialPO.class, PublishReviewCollectionName.REVIEW_MATERIAL);
    }

    /**
     * 查询当前账号为签发人的评审单id
     *
     * @param currentId 当前账号
     * @return List<String>
     */
    public List<String> queryReviewIdsByDecisionMaker(String currentId) {
        Criteria criteria = new Criteria();
        criteria.and("decisionMaker").is(currentId);
        criteria.and("deleted").ne(1);
        List<ReviewInfoModel> collect = mongoTemplate.find(Query.query(criteria), ReviewInfoModel.class,
            PublishReviewCollectionName.REVIEW_ITEMS);
        return collect.stream().map(ReviewInfoModel::getId).collect(Collectors.toList());
    }

    /**
     * 保存专家评论详情
     *
     * @param reviewCommentModel 专家评论model
     */
    public void saveReviewComment(ReviewCommentModel reviewCommentModel) {
        mongoTemplate.save(reviewCommentModel, PublishReviewCollectionName.REVIEW_COMMENT);
    }

    /**
     * 删除专家评审意见
     *
     * @param reviewId      评审单id
     * @param reviewComment 评审详情model
     */
    public void deleteReviewComment(String reviewId, ReviewCommentModel reviewComment) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").is(reviewId);
        criteria.and("fieldItemId").is(reviewComment.getFieldItemId());
        criteria.and("userId").is(reviewComment.getUserId());
        mongoTemplate.remove(new Query(criteria), PublishReviewCollectionName.REVIEW_COMMENT);
    }

    /**
     * 修改专家评审意见
     *
     * @param reviewId      评审单id
     * @param reviewComment 评审详情model
     */
    public void updateReviewComment(String reviewId, ReviewCommentModel reviewComment) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").is(reviewId);
        criteria.and("fieldItemId").is(reviewComment.getFieldItemId());
        criteria.and("userId").is(reviewComment.getUserId());
        Update update = new Update();
        update.set("comment", reviewComment.getComment());
        update.set("status", reviewComment.getStatus());
        update.set("userRole", reviewComment.getUserRole());
        mongoTemplate.updateFirst(Query.query(criteria), update, PublishReviewCollectionName.REVIEW_COMMENT);
    }

    /**
     * 查询专家评审意见
     *
     * @param reviewId 评审单id
     * @return List<ReviewCommentModel>
     */
    public List<ReviewCommentModel> queryReviewCommentByReviewId(String reviewId) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").is(reviewId);
        return mongoTemplate.find(new Query(criteria),
            ReviewCommentModel.class, PublishReviewCollectionName.REVIEW_COMMENT);
    }

    /**
     * 查询专家评审意见
     *
     * @param reviewId    评审单id
     * @param fieldItemId 评审项id
     * @return List<ReviewCommentModel>
     */
    public List<ReviewCommentModel> queryReviewCommentByFieldItemId(String reviewId, String fieldItemId) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").is(reviewId);
        criteria.and("fieldItemId").is(fieldItemId);
        return mongoTemplate.find(new Query(criteria),
            ReviewCommentModel.class, PublishReviewCollectionName.REVIEW_COMMENT);
    }

    /**
     * 修改评审记录的结果
     *
     * @param reviewId 评审单id
     * @param uuid     uuid
     * @param status   执行结果
     */
    public void updateReviewHistoryStatus(String reviewId, String uuid, String status) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").is(reviewId);
        criteria.and("jobUuid").is(uuid);
        Update update = new Update();
        update.set("status", status);
        mongoTemplate.updateFirst(Query.query(criteria), update, PublishReviewCollectionName.REVIEW_HISTORY);
    }

    public long queryCveAndBugfixHeaderCount(Query query) {
        return mongoTemplate.count(query, PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    public List<CveAndBugfixModel> queryCveAndBugfixHeader(Query query) {
        return mongoTemplate.find(query, CveAndBugfixModel.class,
                PublishReviewCollectionName.CVE_AND_BUGFIXES);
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
                PublishReviewCollectionName.CVE_AND_BUGFIXES, Map.class).getMappedResults();
        return distinctSourceTypes.size();
    }

    public List<String> queryCveAndBugfixFieldHeader(Query query, String field) {
        query.fields().include(field);
        return mongoTemplate.findDistinct(query, field, PublishReviewCollectionName.CVE_AND_BUGFIXES, String.class);
    }

    /**
     * 保存仲裁意见
     * @param reviewId 评审单id
     * @param arbitrationOpinion 仲裁意见
     */
    public void saveArbitrationOpinion(String reviewId, String arbitrationOpinion) {
        Query queryCheck = Query.query(Criteria.where("_id").is(reviewId));
        Update update = Update.update("_id", reviewId).set("reviewerContent", arbitrationOpinion);
        mongoTemplate.updateFirst(queryCheck, update, PublishReviewCollectionName.REVIEW_ITEMS);
    }

    /**
     * 根据用户ID 社区查询用户角色
     *
     * @param userId 用户ID
     * @param projectId 社区
     * @return publishResultDetail信息
     */
    public List<Map> getTypeByUserIdAndFullName(String userId, String projectId) {
        Criteria criteria = new Criteria();
        criteria.and("userId").is(userId);
        criteria.and("repoFullName").regex(RegexUtils.escapeRegExp(projectId), "i");
        criteria.and("type").exists(true);
        Query query = Query.query(criteria);
        query.fields().include("type");
        return mongoTemplate.find(query, Map.class, PublishReviewCollectionName.GITEE_REPOS);
    }
}
