package com.openlibing.platformrelease.openeuler.operation;


import com.openlibing.platformrelease.openeuler.entity.model.lts.*;
import com.openlibing.platformrelease.openeuler.enums.LtsReviewCollectionName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 *@author lidebin11
 *@data 2024/9/10 21:59
 */
@Component
public class LtsReviewItemOperation {

    @Autowired
    @Qualifier("platformReleaseMongoTemplate")
    private MongoTemplate mongoTemplate;

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    /**
     * 查询AT测试配置表
     *
     * @param query
     * @return
     */
    public List<LtsAtTestConfigModel> queryAtTestConfigList(Query query) {
        return mongoTemplate.find(query, LtsAtTestConfigModel.class, LtsReviewCollectionName.LTS_AT_TEST_CONFIG);
    }

    /**
     * 查询AT测试结果表
     *
     * @param query
     * @return
     */
    public List<LtsAtTestResultModel> queryAtTestResultList(Query query) {
        return mongoTemplate.find(query, LtsAtTestResultModel.class, LtsReviewCollectionName.LTS_AT_TEST_RESULT);
    }

    /**
     * 插入或更新AT测试结果表
     *
     * @param query 查询条件
     * @param update
     */
    public void savaOrUpdateAtTestResult(Query query, Update update) {
        mongoTemplate.upsert(query, update, LtsReviewCollectionName.LTS_AT_TEST_RESULT);
    }
    /**
     * 查询buildingHealthResult表
     *
     * @param query
     * @return
     */
    public List<LtsBuildingHealthResultModel> queryBuildingHealthResultList(Query query) {
        return mongoTemplate.find(query, LtsBuildingHealthResultModel.class, LtsReviewCollectionName.LTS_BUILDING_RESULT);
    }
    /**
     * 查询buildingHealthConfig表
     *
     * @param query
     * @return
     */
    public List<LtsBuildingHealthConfigModel> queryBuildingHealthConfigList(Query query) {
        return mongoTemplate.find(query, LtsBuildingHealthConfigModel.class, LtsReviewCollectionName.LTS_BUILDING_CONFIG);
    }
    /**
     * 批量插入
     *
     * @param ltsBuildingHealthResultModels
     */
    public List<LtsBuildingHealthResultModel> addLtsBuildingHealthResultList(List<LtsBuildingHealthResultModel> ltsBuildingHealthResultModels) {
        Collection<LtsBuildingHealthResultModel> ltsBuildingHealthResultModelCollection = mongoTemplate
                .insert(ltsBuildingHealthResultModels, LtsReviewCollectionName.LTS_BUILDING_RESULT);
        return new ArrayList<>(ltsBuildingHealthResultModelCollection);
    }

    /**
     * 批量更新
     *
     * @param ltsBuildingHealthResultModels
     */
    public void bulkUpdate(List<LtsBuildingHealthResultModel> ltsBuildingHealthResultModels) {
        BulkOperations bulkOperations = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, LtsBuildingHealthResultModel.class, LtsReviewCollectionName.LTS_BUILDING_RESULT);
        for (LtsBuildingHealthResultModel ltsBuildingHealthResultModel : ltsBuildingHealthResultModels) {
            // 构建查询条件和更新操作
            Query query = new Query(Criteria.where("id").is(ltsBuildingHealthResultModel.getId()));
            Update update = new Update().set("buildingResult", ltsBuildingHealthResultModel.getBuildingResult());
            // 添加到批量操作中
            bulkOperations.updateOne(query, update);
            // 执行批量更新
        }
        bulkOperations.execute();
    }

    /**
     * 根据id查询
     *
     * @param id
     * @return
     */
    public LtsBuildingHealthResultModel queryBuildingHealthResultById(String id) {
        return mongoTemplate.findById(id, LtsBuildingHealthResultModel.class, LtsReviewCollectionName.LTS_BUILDING_RESULT);
    }

    /**
     * 根据itemName查询轮次下的评审项
     *
     * @param query
     * @return
     */
    public List<LtsReviewFieldItemRoundModel> queryReviewFieldItemRoundByItemName(Query query) {
        return mongoTemplate.find(query, LtsReviewFieldItemRoundModel.class, LtsReviewCollectionName.LTS_REVIEW_FIELD_ITEM_ROUND);
    }

    /**
     * 插入评审项历史表
     *
     * @param ltsReviewItemHistoryModel
     * @return
     */
    public LtsReviewItemHistoryModel addItemHistory(LtsReviewItemHistoryModel ltsReviewItemHistoryModel) {
        return mongoTemplate.save(ltsReviewItemHistoryModel, LtsReviewCollectionName.LTS_REVIEW_ITEM_HISTORY);
    }

    /**
     * 查询轮次表
     *
     * @param query
     * @return
     */
    public List<LtsReviewRoundModel> queryReviewRoundList(Query query) {
        return mongoTemplate.find(query, LtsReviewRoundModel.class, LtsReviewCollectionName.LTS_REVIEW_ROUND);
    }

    /**
     * 查询评审项表
     *
     * @param query
     * @return
     */
    public List<LtsReviewItems> queryReviewItemList(Query query) {
        return mongoTemplate.find(query, LtsReviewItems.class, LtsReviewCollectionName.LTS_REVIEW_ITEMS);
    }

}
