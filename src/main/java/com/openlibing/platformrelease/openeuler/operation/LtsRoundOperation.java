package com.openlibing.platformrelease.openeuler.operation;

import com.openlibing.platformrelease.openeuler.entity.model.lts.*;
import com.openlibing.platformrelease.openeuler.entity.po.GiteeRepoPermissionPO;
import com.openlibing.platformrelease.openeuler.entity.vo.IssueOwnerVo;
import com.openlibing.platformrelease.openeuler.enums.LtsApprovalStatusEnum;
import com.openlibing.platformrelease.openeuler.enums.LtsReviewCollectionName;
import com.openlibing.platformrelease.openeuler.enums.YesOrNoEnum;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Component
public class LtsRoundOperation {

    @Autowired
    private GiteeRepoOperation giteeRepoOperation;

    @Autowired
    @Qualifier("platformReleaseMongoTemplate")
    private MongoTemplate mongoTemplate;

    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    // 查询轮次名称表
    public List<LtsReviewRoundNameModel> queryReviewRoundNameList(String roundName) {
        Criteria criteria = new Criteria();
        criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
        if (StringUtils.isNotBlank(roundName)) {
            criteria.and("roundName").is(roundName);
        }
        Query query = new Query().addCriteria(criteria);
        query.with(Sort.by(Sort.Direction.ASC, "dataSort"));
        return mongoTemplate.find(query, LtsReviewRoundNameModel.class,
                LtsReviewCollectionName.LTS_REVIEW_ROUND_NAME);
    }

    // 查询评审领域列表
    public List<LtsReviewFieldVo> queryReviewFieldList() {
        Criteria criteria = new Criteria();
        criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
        Query query = new Query().addCriteria(criteria);
        query.with(Sort.by(Sort.Direction.ASC, "dataSort"));
        return mongoTemplate.find(query, LtsReviewFieldVo.class,
                LtsReviewCollectionName.LTS_REVIEW_FIELD);
    }

    // 查询评审项列表
    public List<LtsReviewFieldItemVo> queryReviewFieldItemList() {
        Criteria criteria = new Criteria();
        criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
        Query query = new Query().addCriteria(criteria);
        query.with(Sort.by(Sort.Direction.ASC, "dataSort"));
        return mongoTemplate.find(query, LtsReviewFieldItemVo.class,
                LtsReviewCollectionName.LTS_REVIEW_FIELD_ITEM);
    }

    // 查询评审领域
    public LtsReviewFieldVo queryReviewField(String id) {
        Criteria criteria = new Criteria();
        criteria.and("_id").is(id);
        criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
        Query query = Query.query(criteria);
        return mongoTemplate.findOne(query, LtsReviewFieldVo.class,
                LtsReviewCollectionName.LTS_REVIEW_FIELD);
    }

    // 查询评审项
    public LtsReviewFieldItemVo queryReviewFieldItem(String id) {
        Criteria criteria = new Criteria();
        criteria.and("_id").is(id);
        criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
        Query query = Query.query(criteria);
        return mongoTemplate.findOne(query, LtsReviewFieldItemVo.class,
                LtsReviewCollectionName.LTS_REVIEW_FIELD_ITEM);
    }

    // 查询轮次评审领域列表
    public List<LtsReviewFieldRoundModel> queryReviewFieldRoundList(String roundId) {
        if (StringUtils.isBlank(roundId)) {
            return null;
        }
        Criteria criteria = new Criteria();
        criteria.and("roundId").is(roundId);
        criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
        Query query = new Query().addCriteria(criteria);
        query.with(Sort.by(Sort.Direction.ASC, "dataSort"));
        return mongoTemplate.find(query, LtsReviewFieldRoundModel.class,
                LtsReviewCollectionName.LTS_REVIEW_FIELD_ROUND);
    }

    // 查询轮次评审项列表
    public List<LtsReviewFieldItemRoundModel> queryReviewFieldItemRoundList(String roundId) {
        if (StringUtils.isBlank(roundId)) {
            return null;
        }
        Criteria criteria = new Criteria();
        criteria.and("roundId").is(roundId);
        criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
        Query query = new Query().addCriteria(criteria);
        query.with(Sort.by(Sort.Direction.ASC, "dataSort"));
        return mongoTemplate.find(query, LtsReviewFieldItemRoundModel.class,
                LtsReviewCollectionName.LTS_REVIEW_FIELD_ITEM_ROUND);
    }

    // 添加轮次
    public String addRound(LtsReviewRoundModel ltsReviewRoundModel, String userId) {
        ltsReviewRoundModel.setFieldList(null);
        ltsReviewRoundModel.setFieldRoundList(null);
        ltsReviewRoundModel.setMilestoneList(null);
        ltsReviewRoundModel.setApprovalStatus(LtsApprovalStatusEnum.PENDING.getCode());
        ltsReviewRoundModel.setDelFlag(YesOrNoEnum.NO.getCode());
        ltsReviewRoundModel.setCreatorId(userId);
        ltsReviewRoundModel.setCreateTime(dateFormat.format(new Date()));
        List<GiteeRepoPermissionPO> creatorInfos = giteeRepoOperation.findGiteeById(userId);
        if (!creatorInfos.isEmpty()) {
            GiteeRepoPermissionPO creatorInfo = creatorInfos.get(0);
            ltsReviewRoundModel.setCreatorName(creatorInfo.getUserName());
        }
        return mongoTemplate.save(ltsReviewRoundModel, LtsReviewCollectionName.LTS_REVIEW_ROUND).getId();
    }

    // 修改轮次
    public void updateRound(LtsReviewRoundModel ltsReviewRoundModel, String userId) {
        Query queryCheck = Query.query(Criteria.where("_id").is(ltsReviewRoundModel.getId()));
        Update update = new Update();
        update.set("roundName", ltsReviewRoundModel.getRoundName());
        update.set("updaterId", userId);
        List<GiteeRepoPermissionPO> creatorInfos = giteeRepoOperation.findGiteeById(userId);
        if (!creatorInfos.isEmpty()) {
            GiteeRepoPermissionPO creatorInfo = creatorInfos.get(0);
            update.set("updaterName", creatorInfo.getUserName());
        }
        update.set("updateTime", dateFormat.format(new Date()));
        mongoTemplate.updateFirst(queryCheck, update, LtsReviewCollectionName.LTS_REVIEW_ROUND);
    }

    // 添加轮次评审领域
    public void insertFieldRoundList(List<LtsReviewFieldRoundModel> fieldRoundList, String userId) {
        for (LtsReviewFieldRoundModel fieldRoundModel : fieldRoundList) {
            fieldRoundModel.setFieldItemList(null);
            fieldRoundModel.setDelFlag(YesOrNoEnum.NO.getCode());
            fieldRoundModel.setCreatorId(userId);
            fieldRoundModel.setCreateTime(dateFormat.format(new Date()));
        }
        mongoTemplate.insert(fieldRoundList, LtsReviewCollectionName.LTS_REVIEW_FIELD_ROUND);
    }

    // 添加轮次评审项
    public void insertFieldItemRoundList(List<LtsReviewFieldItemRoundModel> fieldItemRoundList, String userId) {
        for (LtsReviewFieldItemRoundModel fieldItemRoundModel : fieldItemRoundList) {
            fieldItemRoundModel.setApprovalStatus(LtsApprovalStatusEnum.PENDING.getCode());
            fieldItemRoundModel.setDelFlag(YesOrNoEnum.NO.getCode());
            fieldItemRoundModel.setCreatorId(userId);
            fieldItemRoundModel.setCreateTime(dateFormat.format(new Date()));
        }
        mongoTemplate.insert(fieldItemRoundList, LtsReviewCollectionName.LTS_REVIEW_FIELD_ITEM_ROUND);
    }

    // 查询轮次列表
    public List<LtsReviewRoundModel> queryRoundList(String reviewId) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").is(reviewId);
        criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
        Query query = Query.query(criteria);
        query.with(Sort.by(Sort.Direction.ASC, "createTime"));
        return mongoTemplate.find(query,
                LtsReviewRoundModel.class,
                LtsReviewCollectionName.LTS_REVIEW_ROUND);
    }

    // 查询轮次详情
    public List<LtsReviewRoundModel> queryRound(Query query) {
        return mongoTemplate.find(query, LtsReviewRoundModel.class,
                LtsReviewCollectionName.LTS_REVIEW_ROUND);
    }

    // 查询轮次详情
    public LtsReviewRoundModel queryRoundById(String roundId) {
        Query query = Query.query(Criteria.where("_id").is(roundId));
        return mongoTemplate.findOne(query, LtsReviewRoundModel.class,
                LtsReviewCollectionName.LTS_REVIEW_ROUND);
    }

    // 查询lts评审单详情
    public LtsReviewItems queryLtsReviewById(String reviewId) {
        Query query = Query.query(Criteria.where("_id").is(reviewId));
        return mongoTemplate.findOne(query, LtsReviewItems.class,
                LtsReviewCollectionName.LTS_REVIEW_ITEMS);
    }

    // 删除轮次
    public void deleteRoundById(String roundId) {
        Query query = Query.query(Criteria.where("_id").is(roundId));
        Update update = new Update();
        update.set("delFlag", YesOrNoEnum.YES.getCode());
        mongoTemplate.updateMulti(query, update, LtsReviewCollectionName.LTS_REVIEW_ROUND);
    }

    // 删除轮次评审领域
    public void deleteFiledRound(String roundId) {
        Query query = Query.query(Criteria.where("roundId").is(roundId));
        Update update = new Update();
        update.set("delFlag", YesOrNoEnum.YES.getCode());
        mongoTemplate.updateMulti(query, update, LtsReviewCollectionName.LTS_REVIEW_FIELD_ROUND);
    }

    // 删除轮次评审项
    public void deleteFiledItemRound(String roundId) {
        Query query = Query.query(Criteria.where("roundId").is(roundId));
        Update update = new Update();
        update.set("delFlag", YesOrNoEnum.YES.getCode());
        mongoTemplate.updateMulti(query, update, LtsReviewCollectionName.LTS_REVIEW_FIELD_ITEM_ROUND);
    }

    // 添加轮次里程碑
    public void insertRoundMilestoneList(List<LtsReviewRoundMilestoneModel> milestoneList, String userId) {
        mongoTemplate.insert(milestoneList, LtsReviewCollectionName.LTS_REVIEW_ROUND_MILESTONE);
    }

    // 删除轮次里程碑
    public void deleteRoundMilestoneByRoundId(String roundId) {
        Query query = new Query(Criteria.where("roundId").is(roundId));
        mongoTemplate.remove(query, LtsReviewCollectionName.LTS_REVIEW_ROUND_MILESTONE);
    }

    // 查询轮次里程碑
    public List<LtsReviewRoundMilestoneModel> queryRoundMilestoneList(String roundId) {
        Criteria criteria = new Criteria();
        criteria.and("roundId").is(roundId);
        return mongoTemplate.find(Query.query(criteria), LtsReviewRoundMilestoneModel.class,
                LtsReviewCollectionName.LTS_REVIEW_ROUND_MILESTONE);
    }

    // 查询sig成员
    public List<LtsReviewSigModel> queryReviewSigList(List<String> sigIdList) {
        Query query = Query.query(Criteria.where("_id").in(sigIdList));
        return mongoTemplate.find(query, LtsReviewSigModel.class,
                LtsReviewCollectionName.LTS_REVIEW_SIG);
    }

    // 查询sig成员
    public List<LtsReviewSigMemberModel> queryReviewSigMemberList(List<String> sigIdList) {
        Criteria criteria = new Criteria();
        criteria.and("sigId").in(sigIdList);
        return mongoTemplate.find(Query.query(criteria), LtsReviewSigMemberModel.class,
                LtsReviewCollectionName.LTS_REVIEW_SIG_MEMBER);
    }

    // 查询轮次转测项
    public LtsReviewFieldItemRoundModel queryReviewFieldItemRound(String id) {
        Criteria criteria = new Criteria();
        criteria.and("_id").is(id);
        criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
        Query query = Query.query(criteria);
        return mongoTemplate.findOne(query, LtsReviewFieldItemRoundModel.class,
                LtsReviewCollectionName.LTS_REVIEW_FIELD_ITEM_ROUND);
    }

    // 修改轮次转测项
    public void updateReviewFieldItemRound(ApprovalInfoModel approvalInfo, String userId) {
        Query queryCheck = Query.query(Criteria.where("_id").is(approvalInfo.getDataId()));
        Update update = new Update();
        update.set("approvalStatus", approvalInfo.getApprovalStatus());
        update.set("approvalContent", approvalInfo.getApprovalContent());
        update.set("approvalUserId", userId);
        List<GiteeRepoPermissionPO> creatorInfos = giteeRepoOperation.findGiteeById(userId);
        if (!creatorInfos.isEmpty()) {
            GiteeRepoPermissionPO creatorInfo = creatorInfos.get(0);
            update.set("approvalUserName", creatorInfo.getUserName());
        }
        mongoTemplate.updateFirst(queryCheck, update, LtsReviewCollectionName.LTS_REVIEW_FIELD_ITEM_ROUND);
    }

    // 查询轮次
    public LtsReviewRoundModel queryReviewRound(String id) {
        Criteria criteria = new Criteria();
        criteria.and("_id").is(id);
        criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
        Query query = Query.query(criteria);
        return mongoTemplate.findOne(query, LtsReviewRoundModel.class,
                LtsReviewCollectionName.LTS_REVIEW_ROUND);
    }

    // 修改轮次
    public void updateReviewRound(ApprovalInfoModel approvalInfo, String userId) {
        Query queryCheck = Query.query(Criteria.where("_id").is(approvalInfo.getDataId()));
        Update update = new Update();
        update.set("approvalStatus", approvalInfo.getApprovalStatus());
        update.set("approvalContent", approvalInfo.getApprovalContent());
        update.set("approvalUserId", userId);
        List<GiteeRepoPermissionPO> creatorInfos = giteeRepoOperation.findGiteeById(userId);
        if (!creatorInfos.isEmpty()) {
            GiteeRepoPermissionPO creatorInfo = creatorInfos.get(0);
            update.set("approvalUserName", creatorInfo.getUserName());
        }
        mongoTemplate.updateFirst(queryCheck, update, LtsReviewCollectionName.LTS_REVIEW_ROUND);
    }

    public List<IssueOwnerVo> queryIssueOwnerAll() {
        Criteria criteria = new Criteria();
        criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
        Query query = Query.query(criteria);
        return mongoTemplate.find(query, IssueOwnerVo.class,
                "lts_issue_owner");
    }

}
