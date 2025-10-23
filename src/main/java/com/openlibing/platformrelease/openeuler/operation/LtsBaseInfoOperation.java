package com.openlibing.platformrelease.openeuler.operation;

import com.openlibing.platformrelease.openeuler.entity.model.ReviewInfoModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.*;
import com.openlibing.platformrelease.openeuler.enums.LtsReviewCollectionName;
import com.openlibing.platformrelease.openeuler.enums.YesOrNoEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class LtsBaseInfoOperation {

    @Autowired
    @Qualifier("platformReleaseMongoTemplate")
    private MongoTemplate mongoTemplate;

    /**
     * 查询LTS版本评审信息
     *
     * @param query 查询条件
     * @return 版本信息
     */
    public List<LtsReviewItems> queryLtsReview(Query query) {
        return mongoTemplate.find(query, LtsReviewItems.class,
                LtsReviewCollectionName.LTS_REVIEW_ITEMS);
    }

    /**
     * 保存LTS评审单信息
     *
     * @param ltsReviewItems LTS评审单信息
     * @return ReviewInfoModel
     */
    public String saveLtsReviewItem(LtsReviewItems ltsReviewItems) {
        return mongoTemplate.save(ltsReviewItems, LtsReviewCollectionName.LTS_REVIEW_ITEMS).getId();
    }

    /**
     * 保存LTS评审单信息
     *
     * @param reviewId 评审单id
     * @return LtsReviewItems
     */
    public LtsReviewItems queryLtsReviewItemByReviewId(String reviewId) {
        Query reviewQuery = Query.query(Criteria.where("_id").is(reviewId));
        return mongoTemplate.findOne(reviewQuery, LtsReviewItems.class, LtsReviewCollectionName.LTS_REVIEW_ITEMS);
    }

    /**
     * 查询评审单总数
     *
     * @param query query
     * @return long
     */
    public long queryLtsReviewTotalNum(Query query) {
        return mongoTemplate.count(query, LtsReviewCollectionName.LTS_REVIEW_ITEMS);
    }

    /**
     * 按条件查询评审单信息
     *
     * @param query query
     * @return List<ReviewInfoModel>
     */
    public List<LtsReviewItems> queryLtsReviewInfos(Query query) {
        return mongoTemplate.find(query, LtsReviewItems.class, LtsReviewCollectionName.LTS_REVIEW_ITEMS);
    }

    /**
     * 批量删除评审单各项数据
     *
     * @param reviewIdList 评审单id列表
     */
    public void deleteLtsReviewByReviewId(List<String> reviewIdList) {
        // 批量删除评审单
        this.batchDeleteLtsReviewByReviewId(reviewIdList);
    }

    /**
     * 批量删除评审单
     *
     * @param reviewIdList 评审单id列表
     */
    public void batchDeleteLtsReviewByReviewId(List<String> reviewIdList) {
        Query query = Query.query(Criteria.where("_id").in(reviewIdList));
        Update update = new Update();
        update.set("delFlag", YesOrNoEnum.YES.getCode());
        mongoTemplate.updateMulti(query, update, LtsReviewCollectionName.LTS_REVIEW_ITEMS);
    }

    /**
     * 更新评审单信息
     *
     * @param queryCheck 查询条件
     * @param update     更新内容
     */
    public void updateLtsReviewInfo(Query queryCheck, Update update) {
        mongoTemplate.updateFirst(queryCheck, update, LtsReviewCollectionName.LTS_REVIEW_ITEMS);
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
                LtsReviewCollectionName.LTS_REVIEW_ITEMS);
        return collect.stream().map(ReviewInfoModel::getId).collect(Collectors.toList());
    }

    /**
     * 查询当前账号为签发人的评审单id
     *
     * @param currentId 当前账号
     * @return List<String>
     */
    public List<String> queryReviewIdsByDecisionMaker(String currentId) {
        Criteria criteria = new Criteria();
        criteria.and("decisionMakerId").is(currentId);
        criteria.and("deleted").ne(1);
        List<ReviewInfoModel> collect = mongoTemplate.find(Query.query(criteria), ReviewInfoModel.class,
                LtsReviewCollectionName.LTS_REVIEW_ITEMS);
        return collect.stream().map(ReviewInfoModel::getId).collect(Collectors.toList());
    }

    /**
     * 查询LTS版本评审sig
     *
     * @param query 查询条件
     * @return sig信息
     */
    public List<LtsReviewSigModel> queryLtsReviewSig(Query query) {
        return mongoTemplate.find(query, LtsReviewSigModel.class, LtsReviewCollectionName.LTS_REVIEW_SIG);
    }

    /**
     * 保存LTS评审sig信息
     *
     * @param ltsReviewSigModel LTS评审sig信息
     * @return LtsReviewSigModel
     */
    public String saveLtsReviewSig(LtsReviewSigModel ltsReviewSigModel) {
        return mongoTemplate.save(ltsReviewSigModel, LtsReviewCollectionName.LTS_REVIEW_SIG).getId();
    }

    /**
     * 根据id查询sig信息
     *
     * @param sigId sigId
     * @return sig信息
     */
    public LtsReviewSigModel queryLtsReviewSigById(String sigId) {
        Query query = Query.query(Criteria.where("_id").is(sigId));
        return mongoTemplate.findOne(query, LtsReviewSigModel.class, LtsReviewCollectionName.LTS_REVIEW_SIG);
    }

    /**
     * 删除评审sig
     *
     * @param sigId sigId
     */
    public void deleteLtsReviewSig(String sigId) {
        // 先删除领域评审项
        this.deleteSigMemberBySigId(sigId);
        Query queryCheck = Query.query(Criteria.where("_id").is(sigId));
        Update update = new Update();
        update.set("delFlag", YesOrNoEnum.YES.getCode());
        mongoTemplate.updateFirst(queryCheck, update, LtsReviewCollectionName.LTS_REVIEW_SIG);
    }

    /**
     * 根据sigId删除sig成员
     *
     * @param sigId sigId
     */
    public void deleteSigMemberBySigId(String sigId) {
        Query querySigMember = Query.query(Criteria.where("sigId").in(sigId));
        Update update = new Update();
        update.set("delFlag", YesOrNoEnum.YES.getCode());
        mongoTemplate.updateMulti(querySigMember, update, LtsReviewCollectionName.LTS_REVIEW_SIG_MEMBER);
    }

    /**
     * 更新评审单sig信息
     *
     * @param queryCheck 查询条件
     * @param update     更新内容
     */
    public void updateLtsReviewSigInfo(Query queryCheck, Update update) {
        mongoTemplate.updateFirst(queryCheck, update, LtsReviewCollectionName.LTS_REVIEW_SIG);
    }

    /**
     * 查询LTS版本评审sig组成员
     *
     * @param query 查询条件
     * @return sig成员信息
     */
    public List<LtsReviewSigMemberModel> queryLtsReviewSigMember(Query query) {
        return mongoTemplate.find(query, LtsReviewSigMemberModel.class, LtsReviewCollectionName.LTS_REVIEW_SIG_MEMBER);
    }

    /**
     * 保存LTS评审sig成员信息
     *
     * @param ltsReviewSigMemberModel LTS评审sig成员信息
     * @return LtsReviewSigModel
     */
    public String saveLtsReviewSigMember(LtsReviewSigMemberModel ltsReviewSigMemberModel) {
        return mongoTemplate.save(ltsReviewSigMemberModel, LtsReviewCollectionName.LTS_REVIEW_SIG_MEMBER).getId();
    }

    /**
     * 查询sig组成员总数
     *
     * @param query query
     * @return long
     */
    public long queryLtsReviewSigMemberTotalNum(Query query) {
        return mongoTemplate.count(query, LtsReviewCollectionName.LTS_REVIEW_SIG_MEMBER);
    }

    /**
     * 根据id查询sig成员信息
     *
     * @param sigMemberId sigId
     * @return sig成员信息
     */
    public LtsReviewSigMemberModel queryLtsReviewSigMemberById(String sigMemberId) {
        Query query = Query.query(Criteria.where("_id").is(sigMemberId));
        return mongoTemplate.findOne(query, LtsReviewSigMemberModel.class, LtsReviewCollectionName.LTS_REVIEW_SIG_MEMBER);
    }

    /**
     * 删除评审sig成员
     *
     * @param sigMemberIdList sig成员idList
     */
    public void deleteLtsReviewSigMemberById(List<String> sigMemberIdList) {
        Query queryCheck = Query.query(Criteria.where("_id").in(sigMemberIdList));
        Update update = new Update();
        update.set("delFlag", YesOrNoEnum.YES.getCode());
        mongoTemplate.updateMulti(queryCheck, update, LtsReviewCollectionName.LTS_REVIEW_SIG_MEMBER);
    }

    /**
     * 更新评审单sig成员信息
     *
     * @param queryCheck 查询条件
     * @param update     更新内容
     */
    public void updateLtsReviewSigMemberInfo(Query queryCheck, Update update) {
        mongoTemplate.updateFirst(queryCheck, update, LtsReviewCollectionName.LTS_REVIEW_SIG_MEMBER);
    }

    /**
     * 查询LTS版本评审领域
     *
     * @param query 查询条件
     * @return sig信息
     */
    public List<LtsReviewFieldModel> queryLtsReviewField(Query query) {
        return mongoTemplate.find(query, LtsReviewFieldModel.class, LtsReviewCollectionName.LTS_REVIEW_FIELD);
    }

    /**
     * 查询领域评审项总数
     *
     * @param query query
     * @return long
     */
    public long queryLtsReviewFieldItemTotalNum(Query query) {
        return mongoTemplate.count(query, LtsReviewCollectionName.LTS_REVIEW_FIELD_ITEM);
    }

    /**
     * 查询LTS版本领域评审项
     *
     * @param query 查询条件
     * @return sig成员信息
     */
    public List<LtsReviewFieldItemModel> queryLtsReviewFieldItem(Query query) {
        return mongoTemplate.find(query, LtsReviewFieldItemModel.class, LtsReviewCollectionName.LTS_REVIEW_FIELD_ITEM);
    }

    /**
     * 根据id查询LTS版本领域评审项
     *
     * @param sigMemberId sigId
     * @return sig成员信息
     */
    public LtsReviewFieldItemModel queryLtsReviewFieldItemById(String id) {
        Query query = Query.query(Criteria.where("_id").is(id));
        return mongoTemplate.findOne(query, LtsReviewFieldItemModel.class, LtsReviewCollectionName.LTS_REVIEW_FIELD_ITEM);
    }

    /**
     * 更新LTS版本领域评审项
     *
     * @param queryCheck 查询条件
     * @param update     更新内容
     */
    public void updateLtsReviewFieldItemInfo(Query queryCheck, Update update) {
        mongoTemplate.updateFirst(queryCheck, update, LtsReviewCollectionName.LTS_REVIEW_FIELD_ITEM);
    }

    /**
     * 查询Lts评审单关联的sig组
     *
     * @param reviewId  reviewId
     */
    public List<LtsReviewFieldItemRoundModel> querySigByReviewId(String reviewId) {
        Query query = Query.query(Criteria.where("reviewId").is(reviewId));
        return mongoTemplate.find(query, LtsReviewFieldItemRoundModel.class, LtsReviewCollectionName.LTS_REVIEW_FIELD_ITEM_ROUND);
    }

    /**
     * 查询LTS版本version
     *
     * @param query 查询条件
     * @return version信息
     */
    public List<LtsReviewVersionModel> queryLtsReviewVersion(Query query) {
        return mongoTemplate.find(query, LtsReviewVersionModel.class, LtsReviewCollectionName.LTS_REVIEW_VERSION);
    }

    /**
     * 查询LTS版本version
     *
     * @param versionId ID
     * @return version信息
     */
    public LtsReviewVersionModel queryLtsReviewVersionById(String versionId) {
        Query query = Query.query(Criteria.where("_id").is(versionId));
        return mongoTemplate.findOne(query, LtsReviewVersionModel.class, LtsReviewCollectionName.LTS_REVIEW_VERSION);
    }

    /**
     * 保存LTS评审version信息
     *
     * @param ltsReviewVersionModel LTS评审sig信息
     * @return LtsReviewSigModel
     */
    public String saveLtsReviewRevision(LtsReviewVersionModel ltsReviewVersionModel) {
        return mongoTemplate.save(ltsReviewVersionModel, LtsReviewCollectionName.LTS_REVIEW_VERSION).getId();
    }

    /**
     * 删除LTS版本version信息
     * @param versionIdList 版本号列表
     */
    public void batchDeleteLtsReviewVersion(List<String> versionIdList) {
        Query queryCheck = Query.query(Criteria.where("_id").in(versionIdList));
        Update update = new Update();
        update.set("delFlag", YesOrNoEnum.YES.getCode());
        mongoTemplate.updateMulti(queryCheck, update, LtsReviewCollectionName.LTS_REVIEW_VERSION);
    }

    /**
     * 更新LTS版本version信息
     *
     * @param queryCheck 查询条件
     * @param update     更新内容
     */
    public void updateLtsReviewVersionInfo(Query queryCheck, Update update) {
        mongoTemplate.updateFirst(queryCheck, update, LtsReviewCollectionName.LTS_REVIEW_VERSION);
    }

    /**
     * 查询LTS版本version总数
     *
     * @param query query
     * @return long
     */
    public long queryLtsReviewVersionTotalNum(Query query) {
        return mongoTemplate.count(query, LtsReviewCollectionName.LTS_REVIEW_VERSION);
    }


}