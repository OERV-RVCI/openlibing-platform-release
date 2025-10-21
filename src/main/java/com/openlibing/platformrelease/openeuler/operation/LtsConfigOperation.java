package com.openlibing.platformrelease.openeuler.operation;

import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsIssueOwnerModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewItemHistoryModel;
import com.openlibing.platformrelease.openeuler.enums.LtsReviewCollectionName;
import com.openlibing.platformrelease.openeuler.enums.YesOrNoEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 *@author lidebin11
 *@data 2024/12/10 10:57
 */
@Component
public class LtsConfigOperation {

    @Autowired
    @Qualifier("platformReleaseMongoTemplate")
    private MongoTemplate mongoTemplate;

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    /**
     * 查询lts配置信息
     * @param query 查询条件
     * @return  issue责任人信息列表
     */
    public List<LtsIssueOwnerModel> queryLtsIssueOwner(Query query) {
        return mongoTemplate.find(query, LtsIssueOwnerModel.class, LtsReviewCollectionName.LTS_ISSUE_OWNER);

    }

    /**
     * 根据id查询LTS版本领域评审项
     *
     * @param sigMemberId sigId
     * @return sig成员信息
     */
    public LtsIssueOwnerModel queryLtsIssueOwnerById(String id) {
        Query query = Query.query(Criteria.where("_id").is(id));
        return mongoTemplate.findOne(query, LtsIssueOwnerModel.class, LtsReviewCollectionName.LTS_ISSUE_OWNER);
    }

    /**
     * 保存lts issue责任人信息
     * @param ltsIssueOwnerModel issue责任人信息
     * @return issue责任人信息
     */
    public String saveLtsIssueOwner(LtsIssueOwnerModel ltsIssueOwnerModel) {
        return mongoTemplate.save(ltsIssueOwnerModel, LtsReviewCollectionName.LTS_ISSUE_OWNER).getId();
    }

    /**
     * 查询lts issue责任人信息总数
     * @param query 查询条件
     * @return issue责任人信息总数
     */
    public long queryLtsIssueOwnerTotalNum(Query query) {
        return mongoTemplate.count(query, LtsReviewCollectionName.LTS_ISSUE_OWNER);
    }

    /**
     * 批量删除lts issue责任人信息
     * @param idList issue责任人id列表
     */
    public void batchDeleteLtsIssueOwner(List<String> idList) {
        Query queryCheck = Query.query(Criteria.where("_id").in(idList));
        Update update = new Update();
        update.set("delFlag", YesOrNoEnum.YES.getCode());
        mongoTemplate.updateMulti(queryCheck, update, LtsReviewCollectionName.LTS_ISSUE_OWNER);
    }


    /**
     * 修改lts issue责任人信息
     * @param queryCheck 查询条件
     * @param update 修改内容
     */
    public void updateLtsIssueOwnerInfo(Query queryCheck, Update update) {
        mongoTemplate.updateFirst(queryCheck, update, LtsReviewCollectionName.LTS_ISSUE_OWNER);
    }

    /**
     * 查询lts issue责任人历史信息
     * @param query 查询条件
     * @return issue责任人历史信息列表
     */
    public List<LtsReviewItemHistoryModel> queryLtsReviewItemHistory(Query query) {
        return mongoTemplate.find(query, LtsReviewItemHistoryModel.class, LtsReviewCollectionName.LTS_REVIEW_ITEM_HISTORY);
    }

    /**
     * 查询lts issue责任人历史信息总数
     * @param query 查询条件
     * @return issue责任人历史信息总数
     */
    public long queryLtsReviewItemHistoryTotalNum(Query query) {
        return mongoTemplate.count(query, LtsReviewCollectionName.LTS_REVIEW_ITEM_HISTORY);
    }

    /**
     * 批量保存或更新lts issue责任人信息
     * @param newList 新issue责任人信息列表
     */
    public void savaOrUpdateIssueOwnerList(List<LtsIssueOwnerModel> newList) {
        Criteria queryCriteria = new Criteria();
        queryCriteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
        List<LtsIssueOwnerModel> existingList = queryLtsIssueOwner(Query.query(queryCriteria));
        Map<String, LtsIssueOwnerModel> existingMap = existingList.stream().collect(Collectors.toMap(LtsIssueOwnerModel::getOwnerId, Function.identity()));
        BulkOperations bulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, LtsReviewCollectionName.LTS_ISSUE_OWNER);
        for (LtsIssueOwnerModel newItem : newList) {
            if (existingMap.containsKey(newItem.getOwnerId())) {
                Query updateQuery = new Query(Criteria.where("ownerId").is(newItem.getOwnerId()).and("delFlag").is(YesOrNoEnum.NO.getCode()));
                Update update = new Update()
                        .set("ownerName", newItem.getOwnerName())
                        .set("ownerLogin", newItem.getOwnerLogin())
                        .set("ownerRemark", newItem.getOwnerRemark());
                bulkOps.upsert(updateQuery, update);
            } else {
                bulkOps.insert(newItem);
            }
        }
        bulkOps.execute();
    }
}
