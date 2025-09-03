package com.openlibing.platformrelease.openeuler.operation;

import com.openlibing.platformrelease.common.utils.RegexUtils;
import com.openlibing.platformrelease.openeuler.entity.model.ResponsibilityModel;
import com.openlibing.platformrelease.openeuler.entity.model.ReviewHistoryModel;
import com.openlibing.platformrelease.openeuler.entity.model.TransferTestEmailAddressModel;
import com.openlibing.platformrelease.openeuler.entity.model.TransferTestEmailHistoryModel;
import com.openlibing.platformrelease.openeuler.enums.PublishReviewCollectionName;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class PlatformReleaseOperation {

    @Autowired
    @Qualifier("platformReleaseMongoTemplate")
    private MongoTemplate mongoTemplate;

    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    /**
     * 保存责任田
     * @param responsibilityModel
     * @return
     */
    public ResponsibilityModel saveResponsibility(ResponsibilityModel responsibilityModel) {
        if (!ObjectUtils.isEmpty(responsibilityModel)) {
            responsibilityModel.setCreateTime(dateFormat.format(new Date()));
            responsibilityModel.setIsDelete(0);
            responsibilityModel.setId(mongoTemplate.save(responsibilityModel, PublishReviewCollectionName.RELEASE_RESPONSIBILITY).getId());
        }
        return responsibilityModel;
    }

    /**
     * 新增责任田
     * @param modelList
     * @return
     */
    public void insertResponsibility(List<ResponsibilityModel> modelList) {
        if (CollectionUtils.isNotEmpty(modelList)) {
            for (ResponsibilityModel responsibilityModel : modelList) {
                responsibilityModel.setCreateTime(dateFormat.format(new Date()));
                responsibilityModel.setIsDelete(0);
            }
            mongoTemplate.remove(new Query(), PublishReviewCollectionName.RELEASE_RESPONSIBILITY);
            mongoTemplate.insert(modelList, PublishReviewCollectionName.RELEASE_RESPONSIBILITY);
        }
    }

    /**
     * 根据仓库名称 查询责任田名称
     * @param warehouseName
     * @return
     */
    public String queryResponsibilityByWarehouse(String warehouseName) {
        Criteria criteria = new Criteria();
        criteria.and("warehouseName").is(warehouseName);
        criteria.and("isDelete").is(0);
        ResponsibilityModel responsibilityModel = mongoTemplate.findOne(new Query(criteria), ResponsibilityModel.class,
                PublishReviewCollectionName.RELEASE_RESPONSIBILITY);
        return Optional.ofNullable(responsibilityModel).map(ResponsibilityModel::getResponsibilityName).orElse(null);
    }

    /**
     * 根据软件包名 查询源码包名
     * @param software
     * @return
     */
    public String querySourceCodeBySoftware(String software) {
        Criteria criteria = new Criteria();
        criteria.and("software").is(software);
        Query query = new Query(criteria);
        query.fields().include("sourceCode");
        Map resultMap = mongoTemplate.findOne(query, Map.class, PublishReviewCollectionName.SOFTWARE_RELATION);
        if (resultMap != null && resultMap.containsKey("sourceCode") && resultMap.get("sourceCode") != null) {
            return resultMap.get("sourceCode").toString();
        } else {
            return null;
        }
    }

    /**
     * 根据类型（recipient-收件人,carBonCopy-抄送人） 收件人地址/抄送人地址
     * @param emailType
     * @return
     */
    public List<String> queryEmailAddressByType(String emailType, String emailSource) {
        Criteria criteria = new Criteria();
        criteria.and("emailType").is(emailType);
        criteria.and("emailSource").is(emailSource);
        criteria.and("isDelete").is(0);
        List<TransferTestEmailAddressModel> emailAddressModelList = mongoTemplate.find(new Query(criteria), TransferTestEmailAddressModel.class,
                PublishReviewCollectionName.RELEASE_TRANSFER_TEST_EMAIL_ADDRESS);
        if (CollectionUtils.isNotEmpty(emailAddressModelList)) {
            return emailAddressModelList.stream().map(TransferTestEmailAddressModel::getEmailAddress).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }

    /**
     * 更改收件人地址/抄送人地址
     * @param emailAddressList
     * @param emailType （recipient-收件人,carBonCopy-抄送人）
     * @return
     */
    public void insertEmailAddress(List<String> emailAddressList, String emailType, String emailSource) {
        if (CollectionUtils.isNotEmpty(emailAddressList)) {
            List<TransferTestEmailAddressModel> emailAddressModelList = new ArrayList<>();
            for (String emailAddress : emailAddressList) {
                TransferTestEmailAddressModel emailAddressModel = new TransferTestEmailAddressModel();
                emailAddressModel.setEmailType(emailType);
                emailAddressModel.setEmailSource(emailSource);
                emailAddressModel.setEmailAddress(emailAddress);
                emailAddressModel.setCreateTime(dateFormat.format(new Date()));
                emailAddressModel.setIsDelete(0);
                emailAddressModelList.add(emailAddressModel);
            }
            this.removeEmailAddress(emailType, emailSource);
            mongoTemplate.insert(emailAddressModelList, PublishReviewCollectionName.RELEASE_TRANSFER_TEST_EMAIL_ADDRESS);
        }
    }

    public void removeEmailAddress(String emailType, String emailSource) {
        Criteria criteria = new Criteria();
        criteria.and("emailType").is(emailType);
        criteria.and("emailSource").is(emailSource);
        criteria.and("isDelete").is(0);
        mongoTemplate.remove(new Query(criteria), PublishReviewCollectionName.RELEASE_TRANSFER_TEST_EMAIL_ADDRESS);
    }

    /**
     * 新增邮件发送历史
     * @param model
     * @return
     */
    public void insertTransferTestEmailHistory(TransferTestEmailHistoryModel model) {
        if (!ObjectUtils.isEmpty(model)) {
            model.setCreateTime(dateFormat.format(new Date()));
            model.setIsDelete(0);
            mongoTemplate.insert(model, PublishReviewCollectionName.RELEASE_TRANSFER_TEST_EMAIL_HISTORY);
        }
    }

    /**
     * 查询时间范围内评审单操作次数
     * @return
     */
    public int queryOperateCountByTimePeriod(String startTime, String endTime, String reviewId, String content) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").regex(RegexUtils.escapeRegExp(reviewId), "i");
        criteria.and("content").regex(RegexUtils.escapeRegExp(content), "i");
        criteria.andOperator(
                Criteria.where("operateTime").gte(startTime),
                Criteria.where("operateTime").lte(endTime)
        );
        Query query = new Query(criteria);
        List<ReviewHistoryModel> modelList = mongoTemplate.find(query, ReviewHistoryModel.class,
                PublishReviewCollectionName.REVIEW_HISTORY);
        if (org.springframework.util.CollectionUtils.isEmpty(modelList)) {
            return 0;
        }
        return modelList.size();
    }

    public void updateSourceCode(String id, String sourceCodeTestName) {
        Criteria criteria = new Criteria();
        criteria.and("_id").is(id);
        Update update = new Update();
        update.set("sourceCodeTestName", sourceCodeTestName);
        mongoTemplate.updateMulti(new Query(criteria), update, PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    public String queryReleaseOperateTime(String reviewId) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").is(reviewId);
        criteria.and("content").regex(RegexUtils.escapeRegExp("测试repo操作类型:release"), "i");
        Query query = new Query();
        query.addCriteria(criteria)
                .with(Sort.by(Sort.Direction.DESC, "operateTime"));
        ReviewHistoryModel historyModel = mongoTemplate.findOne(query, ReviewHistoryModel.class,
                PublishReviewCollectionName.REVIEW_HISTORY);
        return Optional.ofNullable(historyModel).map(ReviewHistoryModel::getOperateTime).orElse(null);
    }

    public void deleteRepoInfo(List<String> idList) {
        Criteria criteria = new Criteria();
        criteria.and("_id").in(idList);
        Update update = new Update();
        update.set("isDelete", 1);
        mongoTemplate.updateMulti(new Query(criteria), update, PublishReviewCollectionName.TESTING_REPO_INFO);
    }
}
