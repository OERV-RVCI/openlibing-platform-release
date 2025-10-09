package com.openlibing.platformrelease.openeuler.operation;

import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewRoundScanAddressModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewRoundScanModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewScanSoftwareModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewScanTaskModel;
import com.openlibing.platformrelease.openeuler.entity.po.GiteeRepoPermissionPO;
import com.openlibing.platformrelease.openeuler.enums.LtsReviewCollectionName;
import com.openlibing.platformrelease.openeuler.enums.LtsScanStatusType;
import com.openlibing.platformrelease.openeuler.enums.YesOrNoEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.*;

@Component
public class LtsSafeScanOperation {

    @Autowired
    private GiteeRepoOperation giteeRepoOperation;

    @Autowired
    @Qualifier("platformReleaseMongoTemplate")
    private MongoTemplate mongoTemplate;

    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    /**
     * 发布的子任务漏扫表
     */
    public static final String CVE_RELEASE_CHILD_SCAN = "cve_release_child_scan";

    /**
     * 添加扫描
     * @param ltsReviewRoundScanModel
     * @param userId
     * @return
     */
    public LtsReviewRoundScanModel addLtsReviewRoundScanModel(LtsReviewRoundScanModel ltsReviewRoundScanModel, String userId) {
        ltsReviewRoundScanModel.setDelFlag(YesOrNoEnum.NO.getCode());
        ltsReviewRoundScanModel.setCreatorId(userId);
        ltsReviewRoundScanModel.setCreateTime(dateFormat.format(new Date()));
        ltsReviewRoundScanModel.setScanStatus(LtsScanStatusType.EXECUTING);
        GiteeRepoPermissionPO creatorInfo = giteeRepoOperation.findGiteeById(ltsReviewRoundScanModel.getCreatorId()).get(0);
        ltsReviewRoundScanModel.setCreatorName(creatorInfo.getUserName());
        return mongoTemplate.save(ltsReviewRoundScanModel, LtsReviewCollectionName.LTS_REVIEW_ROUND_SCAN);
    }

    /**
     * 添加扫描地址
     * @param scanAddressModelList
     * @return
     */
    public List<LtsReviewRoundScanAddressModel> addLtsReviewRoundScanAddress(List<LtsReviewRoundScanAddressModel> scanAddressModelList) {
        Collection<LtsReviewRoundScanAddressModel> roundAddressCollection = mongoTemplate
                .insert(scanAddressModelList, LtsReviewCollectionName.LTS_REVIEW_ROUND_SCAN_ADDRESS);
        return new ArrayList<>(roundAddressCollection);
    }

    /**
     * 添加扫描软件包
     * @param softwareModelList
     * @return
     */
    public List<LtsReviewScanSoftwareModel> addLtsReviewScanSoftware(List<LtsReviewScanSoftwareModel> softwareModelList) {
        Collection<LtsReviewScanSoftwareModel> roundAddressCollection = mongoTemplate
                .insert(softwareModelList, LtsReviewCollectionName.LTS_REVIEW_SCAN_SOFTWARE);
        return new ArrayList<>(roundAddressCollection);
    }

    /**
     * 添加软件包扫描任务
     * @param taskModel
     * @return
     */
    public String addLtsReviewScanTask(LtsReviewScanTaskModel taskModel) {
        taskModel.setCreateTime(dateFormat.format(new Date()));
        return mongoTemplate.insert(taskModel, LtsReviewCollectionName.LTS_REVIEW_SCAN_TASK).getId();
    }



    /**
     * 删除扫描
     * @param roundId
     */
    public void deleteLtsReviewRoundScanByRoundId(String roundId) {
        Query query = Query.query(Criteria.where("roundId").is(roundId));
        Update update = new Update();
        update.set("delFlag", YesOrNoEnum.YES.getCode());
        mongoTemplate.updateMulti(query, update, LtsReviewCollectionName.LTS_REVIEW_ROUND_SCAN);
    }

    /**
     * 删除扫描地址
     * @param roundId
     */
    public void deleteLtsReviewRoundScanAddressByRoundId(String roundId) {
        Query query = Query.query(Criteria.where("roundId").is(roundId));
        Update update = new Update();
        update.set("delFlag", YesOrNoEnum.YES.getCode());
        mongoTemplate.updateMulti(query, update, LtsReviewCollectionName.LTS_REVIEW_ROUND_SCAN_ADDRESS);
    }

    /**
     * 删除扫描软件包
     * @param roundId
     */
    public void removeLtsReviewScanSoftwareByRoundId(String roundId) {
        Query query = Query.query(Criteria.where("roundId").is(roundId));
        mongoTemplate.remove(query, LtsReviewCollectionName.LTS_REVIEW_SCAN_SOFTWARE);
    }

    /**
     * 删除软件包扫描任务
     * @param roundId
     */
    public void removeLtsReviewScanTaskByRoundId(String roundId) {
        Query query = Query.query(Criteria.where("roundId").is(roundId));
        mongoTemplate.remove(query, LtsReviewCollectionName.LTS_REVIEW_SCAN_TASK);
    }

    /**
     * 查询扫描详情
     * @param roundId
     * @return
     */
    public LtsReviewRoundScanModel queryLtsReviewRoundScanDetails(String roundId) {
        Query query = Query.query(Criteria.where("roundId").is(roundId).and("delFlag").is(YesOrNoEnum.NO.getCode()));
        return mongoTemplate.findOne(query, LtsReviewRoundScanModel.class, LtsReviewCollectionName.LTS_REVIEW_ROUND_SCAN);
    }

    // 更新轮次安全扫描表字段
    public void updateRoundScanById(String scanTaskId, String field, String fieldValue) {
        Query queryCheck = Query.query(Criteria.where("_id").is(scanTaskId));
        Update update = new Update();
        update.set(field, fieldValue);
        mongoTemplate.updateFirst(queryCheck, update, LtsReviewCollectionName.LTS_REVIEW_ROUND_SCAN);
    }

    /**
     * 查询扫描地址列表
     * @param roundId
     * @return
     */
    public List<LtsReviewRoundScanAddressModel> queryLtsReviewRoundScanAddressList(String roundId) {
        Criteria criteria = new Criteria();
        criteria.and("roundId").is(roundId);
        criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
        Query query = new Query().addCriteria(criteria);
        query.with(Sort.by(Sort.Direction.ASC, "scanSort"));
        return mongoTemplate.find(query, LtsReviewRoundScanAddressModel.class,
                LtsReviewCollectionName.LTS_REVIEW_ROUND_SCAN_ADDRESS);
    }

    /**
     * 查询扫描任务
     * @param roundId
     * @return
     */
    public List<LtsReviewScanTaskModel> queryLtsReviewScanTaskList(String roundId) {
        Criteria criteria = new Criteria();
        criteria.and("roundId").is(roundId);
        Query query = new Query().addCriteria(criteria);
        query.with(Sort.by(Sort.Direction.ASC, "scanSort"));
        return mongoTemplate.find(query, LtsReviewScanTaskModel.class,
                LtsReviewCollectionName.LTS_REVIEW_SCAN_TASK);
    }

    /**
     * 查询扫描任务
     * @param roundScanId
     * @return
     */
    public List<LtsReviewScanTaskModel> queryScanTaskListByRoundScanId(String roundScanId) {
        Criteria criteria = new Criteria();
        criteria.and("roundScanId").is(roundScanId);
        Query query = new Query().addCriteria(criteria);
        query.with(Sort.by(Sort.Direction.ASC, "scanSort"));
        return mongoTemplate.find(query, LtsReviewScanTaskModel.class,
                LtsReviewCollectionName.LTS_REVIEW_SCAN_TASK);
    }

    /**
     * 查询扫描任务
     * @param query
     * @return
     */
    public LtsReviewScanTaskModel queryScanTask(Query query) {
        return mongoTemplate.findOne(query, LtsReviewScanTaskModel.class,
                LtsReviewCollectionName.LTS_REVIEW_SCAN_TASK);
    }

    // 查询扫描任务
    public LtsReviewScanTaskModel queryScanTaskModelById(String taskId) {
        Query query = Query.query(Criteria.where("_id").is(taskId));
        return mongoTemplate.findOne(query, LtsReviewScanTaskModel.class, LtsReviewCollectionName.LTS_REVIEW_SCAN_TASK);
    }

    // 修改任务状态
    public void updateTaskStatus(String scanTaskId, Integer taskStatus) {
        Query queryCheck = Query.query(Criteria.where("_id").is(scanTaskId));
        Update update = new Update();
        update.set("taskStatus", taskStatus);
        mongoTemplate.updateFirst(queryCheck, update, LtsReviewCollectionName.LTS_REVIEW_SCAN_TASK);
    }

    // 更新任务表字段
    public void updateTaskFieldById(String scanTaskId, String field, String fieldValue) {
        Query queryCheck = Query.query(Criteria.where("_id").is(scanTaskId));
        Update update = new Update();
        update.set(field, fieldValue);
        mongoTemplate.updateFirst(queryCheck, update, LtsReviewCollectionName.LTS_REVIEW_SCAN_TASK);
    }

    public void updateTaskIntegerFieldById(String scanTaskId, String field, Integer fieldValue) {
        Query queryCheck = Query.query(Criteria.where("_id").is(scanTaskId));
        Update update = new Update();
        update.set(field, fieldValue);
        mongoTemplate.updateFirst(queryCheck, update, LtsReviewCollectionName.LTS_REVIEW_SCAN_TASK);
    }

    /**
     * 查询扫描任务软件包
     * @param scanTaskId
     * @return
     */
    public List<LtsReviewScanSoftwareModel> querySoftwareList(String scanTaskId) {
        Criteria criteria = new Criteria();
        criteria.and("scanTaskId").is(scanTaskId);
        Query query = new Query().addCriteria(criteria);
        return mongoTemplate.find(query, LtsReviewScanSoftwareModel.class,
                LtsReviewCollectionName.LTS_REVIEW_SCAN_SOFTWARE);
    }

    /**
     * 根据id查看是否存在任务
     *
     * @param id   数据库id
     * @return Map
     */
    public Map queryTaskById(String id) {
        return mongoTemplate.findOne(Query.query(Criteria.where("binaryVulnerabilityScanTaskId").is(id)), Map.class, LtsReviewCollectionName.LTS_REVIEW_SCAN_TASK);
    }

    /**
     * 查询update版本的任务
     *
     * @param id   任务id
     * @return Map
     */
    public Map queryUpdateTaskById(String id) {
        return mongoTemplate.findOne(Query.query(Criteria.where("task_id").is(id)), Map.class, CVE_RELEASE_CHILD_SCAN);
    }
}
