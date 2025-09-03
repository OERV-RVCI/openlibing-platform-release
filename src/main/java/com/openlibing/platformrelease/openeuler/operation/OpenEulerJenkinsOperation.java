package com.openlibing.platformrelease.openeuler.operation;

import com.openlibing.platformrelease.openeuler.entity.model.*;
import com.openlibing.platformrelease.openeuler.entity.po.JenkinsJobConfig;
import com.openlibing.platformrelease.openeuler.entity.po.JenkinsJobReviewRelation;
import com.openlibing.platformrelease.openeuler.entity.po.PublishConfig;
import com.openlibing.platformrelease.openeuler.entity.po.RadiaTestPO;
import com.openlibing.platformrelease.openeuler.entity.po.virusscan.VirusScanDetail;
import com.openlibing.platformrelease.openeuler.entity.vo.CveModelVo;
import com.openlibing.platformrelease.openeuler.enums.*;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * OpenEuler发布环节相关操作
 *
 * @author jrsgxtc
 * @since 2022/10/31
 */
@Component
public class OpenEulerJenkinsOperation {

    @Autowired
    @Qualifier("platformReleaseMongoTemplate")
    private MongoTemplate mongoTemplate;

    /**
     * 查询待发布的软件包列表
     *
     * @param reviewId reviewId
     * @return 软件包列表
     */
    public List<String> querySoftwareList(String reviewId) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").is(reviewId);
        criteria.and("isDelete").is(0);
        List<CveAndBugfixModel> list = mongoTemplate.find(new Query(criteria), CveAndBugfixModel.class,
            PublishReviewCollectionName.CVE_AND_BUGFIXES);
        return list.stream().map(CveAndBugfixModel::getSoftware).distinct().collect(Collectors.toList());
    }

    /**
     * 查询已接纳的待发布的软件包列表
     *
     * @param reviewId reviewId
     * @return 软件包列表
     */
    public List<String> queryAcceptSoftwareList(String reviewId) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").is(reviewId);
        criteria.and("isDelete").is(0);
        criteria.and("operations").is("accept");
        List<CveAndBugfixModel> list = mongoTemplate.find(new Query(criteria), CveAndBugfixModel.class,
            PublishReviewCollectionName.CVE_AND_BUGFIXES);
        return list.stream().map(CveAndBugfixModel::getSoftware).distinct().collect(Collectors.toList());
    }

    /**
     * 根据id查询已接纳的待发布的软件包列表
     *
     * @param ids      mongo存储id
     * @param reviewId reviewId
     * @return 软件包列表
     */
    public List<String> querySoftwareListById(List<String> ids, String reviewId) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").is(reviewId);
        if (CollectionUtils.isNotEmpty(ids)) {
            criteria.and("_id").in(ids);
        }
        criteria.and("isDelete").is(0);
        criteria.and("operations").is("accept");
        List<CveAndBugfixModel> list = mongoTemplate.find(new Query(criteria), CveAndBugfixModel.class,
            PublishReviewCollectionName.CVE_AND_BUGFIXES);
        return list.stream().map(CveAndBugfixModel::getSoftware).distinct().collect(Collectors.toList());
    }

    /**
     * 根据id查询已接纳的待发布的软件包列表
     *
     * @param ids      mongo存储id
     * @param reviewId reviewId
     * @return CveAndBugfix列表
     */
    public List<CveAndBugfixModel> querySoftwareListByIdAndReviewId(List<String> ids, String reviewId) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").is(reviewId);
        if (CollectionUtils.isNotEmpty(ids)) {
            criteria.and("_id").in(ids);
        }
        criteria.and("isDelete").is(0);
        criteria.and("operations").is("accept");
        return mongoTemplate.find(new Query(criteria), CveAndBugfixModel.class,
                PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    /**
     * 根据jobName查询jenkins job相关配置
     *
     * @param jobName 任务名
     * @return JenkinsJobInfo
     */
    public JenkinsJobConfig queryJobConfigByJobName(String jobName) {
        Query query = new Query(Criteria.where("jobName").is(jobName));
        return mongoTemplate.findOne(query, JenkinsJobConfig.class,
            PublishReviewCollectionName.OPENEULER_JENKINS_JOBCONFIG);
    }

    /**
     * 保存job_uuid和评审单关系
     *
     * @param relation JenkinsJobReviewRelation
     */
    public void saveJobReviewRelation(JenkinsJobReviewRelation relation) {
        mongoTemplate.save(relation, PublishReviewCollectionName.JENKINS_JOB_REVIEW_RELATION);
    }

    /**
     * 保存jenkins job获取的cve_list
     *
     * @param cveAndBugfixList 待发布cve list
     */
    public void saveCveAndBugfixList(List<CveAndBugfixModel> cveAndBugfixList) {
        mongoTemplate.insert(cveAndBugfixList, PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    /**
     * 根据job_uuid查询 jenkins job和评审单关系
     *
     * @param uuid uuid
     * @return JenkinsJobReviewRelation
     */
    public JenkinsJobReviewRelation queryJobReviewRelationByUuid(String uuid) {
        Query query = new Query(Criteria.where("job_uuid").is(uuid));
        return mongoTemplate.findOne(query, JenkinsJobReviewRelation.class,
            PublishReviewCollectionName.JENKINS_JOB_REVIEW_RELATION);
    }

    public void insertCveOrBugfix(List<CveAndBugfixModel> cveAndBugfixModelList) {
        mongoTemplate.insert(cveAndBugfixModelList, PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    /**
     * 根据issueId和reviewId查询单个cve/bugfix
     *
     * @param issueId  issueId
     * @param reviewId reviewId
     * @return CveAndBugfixModel
     */
    public CveAndBugfixModel queryCveOrBugfix(String issueId, String reviewId) {
        Criteria criteria = new Criteria();
        criteria.and("issueId").is(issueId);
        criteria.and("reviewId").is(reviewId);
        criteria.and("isDelete").is(0);
        return mongoTemplate.findOne(new Query(criteria), CveAndBugfixModel.class,
            PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    public void updateFailMsgByIssueId(String issueId, String reviewId, String failMsg) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId).and("issueId").is(issueId));
        Update update = new Update();
        update.set("failMsg", failMsg);
        mongoTemplate.updateMulti(query, update, PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    public void updateIsGenerateNoticeByIssueId(String issueId, String reviewId, String isGenerateNotice) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId).and("issueId").is(issueId));
        Update update = new Update();
        update.set("isGenerateNotice", isGenerateNotice);
        mongoTemplate.updateMulti(query, update, PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    public void updateScoreByIssueId(String issueId, String reviewId, String score) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId).and("issueId").is(issueId));
        Update update = new Update();
        update.set("score", score);
        mongoTemplate.updateMulti(query, update, PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    public void updateScoreNumberByIssueId(String issueId, String reviewId, double scoreNumber) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId).and("issueId").is(issueId));
        Update update = new Update();
        update.set("scoreNumber", scoreNumber);
        mongoTemplate.updateMulti(query, update, PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    public void updateSigNameByIssueId(String issueId, String reviewId, String sigName) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId).and("issueId").is(issueId));
        Update update = new Update();
        update.set("sigName", sigName);
        mongoTemplate.updateMulti(query, update, PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    public void updateStatusByIssueId(String issueId, String reviewId, String status) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId).and("issueId").is(issueId));
        Update update = new Update();
        update.set("status", status);
        mongoTemplate.updateMulti(query, update, PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    public void updateNoticeStatusByIssueId(List<String> issueIdList, String reviewId, String noticeStatus) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId).and("issueId").in(issueIdList));
        Update update = new Update();
        update.set("noticeStatus", noticeStatus);
        mongoTemplate.updateMulti(query, update, PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    /**
     * 根据reviewId查询所有cve和bugfix
     *
     * @param reviewId reviewId
     * @return Map<String, List < CveAndBugfixModel>>
     */
    public Map<String, List<CveAndBugfixModel>> queryAllCveAndBugfix(String reviewId) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").is(reviewId);
        criteria.and("isDelete").is(0);
        List<CveAndBugfixModel> list = mongoTemplate.find(new Query(criteria), CveAndBugfixModel.class,
            PublishReviewCollectionName.CVE_AND_BUGFIXES);
        return list.stream().collect(Collectors.groupingBy(CveAndBugfixModel::getType));
    }

    /**
     * 根据reviewId查询所有cve
     *
     * @param reviewId reviewId
     * @return List<CveAndBugfixModel>
     */
    public List<CveAndBugfixModel> queryAllCveList(String reviewId) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").is(reviewId);
        criteria.and("type").is("cve");
        criteria.and("isDelete").is(0);
        return mongoTemplate.find(new Query(criteria).with(Sort.by(Sort.Direction.DESC, "type")), CveAndBugfixModel.class,
                PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    /**
     * 根据reviewId查询所有cve和bugfix--List
     *
     * @param reviewId reviewId
     * @param operations operations
     * @return List<CveAndBugfixModel>
     */
    public List<CveAndBugfixModel> queryAllCveAndBugfixList(String reviewId, String operations) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").is(reviewId);
        criteria.and("operations").is(operations);
        criteria.and("isDelete").is(0);
        return mongoTemplate.find(new Query(criteria).with(Sort.by(Sort.Direction.DESC, "type")), CveAndBugfixModel.class,
                PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    public List<CveAndBugfixModel> queryFromInterfaceBugfixListByReviewIdList(List<String> reviewIdList, String sourceType) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").in(reviewIdList);
        criteria.and("operations").is("accept");
        criteria.and("isDelete").is(0);
        criteria.and("sourceType").is(sourceType);
        return mongoTemplate.find(new Query(criteria), CveAndBugfixModel.class,
                PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    /**
     * 查询能生成公告的cve
     * @param reviewId
     * @return
     */
    public List<CveModelVo> queryIsGenerateNoticeCveList(String reviewId) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").is(reviewId);
        criteria.and("operations").is("accept");
        criteria.and("isDelete").is(0);
        criteria.and("isGenerateNotice").is(YesOrNoEnum.YES.getCode());
        Query query = new Query(criteria);
        query.fields().include("issueTitle");
        return mongoTemplate.find(new Query(criteria), CveModelVo.class,
                PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    /**
     * 根据reviewId查询所有已接受的cve和bugfix---List，cve和bugfix分类
     *
     * @param reviewId reviewId
     * @param operations operations
     * @return Map<String, List < CveAndBugfixModel>>
     */
    public Map<String, List<CveAndBugfixModel>> queryAllCveAndBugfixListByType(String reviewId, String operations) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").is(reviewId);
        criteria.and("operations").is(operations);
        criteria.and("isDelete").is(0);
        List<CveAndBugfixModel> list = mongoTemplate.find(new Query(criteria).with(Sort.by(Sort.Direction.DESC, "type")), CveAndBugfixModel.class,
                PublishReviewCollectionName.CVE_AND_BUGFIXES);
        return list.stream().collect(Collectors.groupingBy(CveAndBugfixModel::getType));
    }

    /**
     * 根据reviewIds批量删除所有cve和bugfix
     *
     * @param reviewIds reviewId列表
     */
    public void deleteAllCveAndBugfix(List<String> reviewIds) {
        Query query = new Query(Criteria.where("reviewId").in(reviewIds));
        Update update = new Update();
        update.set("isDelete", 1);
        mongoTemplate.updateMulti(query, update, PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    /**
     * 根据reviewId 和 software修改cve/bugfix版本状态
     *
     * @param softwares 软件包列表
     * @param reviewId  reviewId
     * @param status    版本状态
     */
    public void batchUpdateVersionStatus(List<String> softwares, String reviewId, String status) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").is(reviewId);
        criteria.and("software").in(softwares);
        criteria.and("isDelete").is(0);
        criteria.and("operations").is("accept");
        Update update = new Update();
        update.set("versionStatus", status);
        mongoTemplate.updateMulti(new Query(criteria), update, PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    /**
     * 根据reviewId 和 issueId 管理员手动修改cve/bugfix版本状态
     *
     * @param issueId  issueId
     * @param reviewId reviewId
     * @param status   版本状态
     */
    public void updateVersionStatus(String issueId, String reviewId, String status) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").is(reviewId);
        criteria.and("issueId").is(issueId);
        Update update = new Update();
        update.set("versionStatus", status);
        mongoTemplate.updateFirst(new Query(criteria), update, PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    /**
     * 保存测试repo信息
     *
     * @param list TestingRepoPO list
     */
    public void saveTestingRepoInfo(List<TestingRepoModel> list) {
        mongoTemplate.insert(list, PublishReviewCollectionName.TESTING_REPO_INFO);
    }

    /**
     * 保存测试repo信息
     * @param testingRepoModel
     */
    public void insertTestingRepoInfo(TestingRepoModel testingRepoModel) {
        mongoTemplate.insert(testingRepoModel, PublishReviewCollectionName.TESTING_REPO_INFO);
    }

    /**
     * 根据reviewId查询测试TestingRepoModel
     *
     * @param reviewId reviewId
     * @return List<TestingRepoModel>
     */
    public List<TestingRepoModel> queryTestingRepoInfo(String reviewId) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId).and("isDelete").is(0));
        return mongoTemplate.find(query, TestingRepoModel.class, PublishReviewCollectionName.TESTING_REPO_INFO);
    }

    public List<TestingRepoModel> queryTestingRepoInfoByReviewIdAndType(String reviewId, String repoType) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId).and("repoType").is(repoType).and("isDelete").is(0));
        return mongoTemplate.find(query, TestingRepoModel.class, PublishReviewCollectionName.TESTING_REPO_INFO);
    }

    public TestingRepoModel queryTestingRepoByReviewIdAndType(String reviewId, String repoType) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId).and("repoType").is(repoType).and("isDelete").is(0));
        return mongoTemplate.findOne(query, TestingRepoModel.class, PublishReviewCollectionName.TESTING_REPO_INFO);
    }

    /**
     * 批量接纳or拒绝cve和bugfix
     *
     * @param ids        id列表
     * @param reviewId   评审单id
     * @param operations 操作
     */
    public void batchModifyCveOrBugfixOperations(List<String> ids, String reviewId, String operations) {
        Criteria criteria = new Criteria();
        criteria.and("_id").in(ids);
        criteria.and("reviewId").is(reviewId);
        criteria.and("isDelete").is(0);
        Update update = new Update();
        update.set("operations", operations);
        mongoTemplate.updateMulti(new Query(criteria), update, PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    /**
     * 软删除对应repo_type和repo_url
     *
     * @param reviewId 评审单id
     */
    public void deleteTestingRepoInfo(String reviewId) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId));
        Update update = new Update();
        update.set("isDelete", 1);
        mongoTemplate.updateMulti(query, update, PublishReviewCollectionName.TESTING_REPO_INFO);
    }

    /**
     * 软删除对应repo_type和repo_url
     *
     * @param reviewId 评审单id
     */
    public void deleteTestingRepoInfoByType(String reviewId, String repoType) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId).and("repoType").is(repoType));
        Update update = new Update();
        update.set("isDelete", 1);
        mongoTemplate.updateMulti(query, update, PublishReviewCollectionName.TESTING_REPO_INFO);
    }

    /**
     * 批量软删除对应repo_type和repo_url
     *
     * @param reviewIds 评审单id
     */
    public void deleteTestingRepoInfo(List<String> reviewIds) {
        Query query = new Query(Criteria.where("reviewId").in(reviewIds));
        Update update = new Update();
        update.set("isDelete", 1);
        mongoTemplate.updateMulti(query, update, PublishReviewCollectionName.TESTING_REPO_INFO);
    }

    /**
     * 软删除对应pkglist包下的cve/bugfix
     *
     * @param list     pkglist
     * @param reviewId 评审单id
     */
    public void refuseCveAndBugfixByPkgList(List<String> list, String reviewId) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").is(reviewId);
        criteria.and("software").in(list);
        criteria.and("isDelete").is(0);
        criteria.and("operations").is("accept");
        Update update = new Update();
        update.set("operations", "refuse");
        mongoTemplate.updateMulti(new Query(criteria), update, PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    /**
     * 初始化jenkins job执行状态表
     *
     * @param statusModel statusModel
     */
    public void initJenkinsJobExecStatus(JenkinsJobExecStatusModel statusModel) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").is(statusModel.getReviewId());
        Query query = new Query(criteria);
        mongoTemplate.remove(query, PublishReviewCollectionName.JENKINS_JOB_EXEC_STATUS);
        mongoTemplate.save(statusModel, PublishReviewCollectionName.JENKINS_JOB_EXEC_STATUS);
    }

    /**
     * 根据jobName和reviewId更新jenkins job执行状态
     *
     * @param jobName   jobName
     * @param reviewId  评审单id
     * @param action    operate-repo时，传的值
     * @param jobStatus jenkins job执行状态
     */
    public void updateJenkinsJobExecStatus(String jobName, String reviewId, String action, String jobStatus) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId));
        Update update = new Update();
        if (JenkinsJobName.START_MODULE.equals(jobName)) {
            update.set("startModule", jobStatus);
        }
        if (JenkinsJobName.CHECK_VERSIONS.equals(jobName)) {
            update.set("checkVersion", jobStatus);
        }
        if (JenkinsJobName.SEND_EMAIL.equals(jobName)) {
            update.set("sendEmail", jobStatus);
        }
        if (JenkinsJobName.CVRF_UPDATEINFO.equals(jobName)) {
            update.set("cvrfAndUpdateInfo", jobStatus);
        }
        if (JenkinsJobName.SEND_DATA.equals(jobName)) {
            update.set("sendData", jobStatus);
        }
        if (JenkinsJobName.AT_TEST_ISO.equals(jobName)) {
            update.set("getAtTestIsoUrl", jobStatus);
        }
        if (JenkinsJobName.OPERATE_REPO.equals(jobName)) {
            update.set("createOrUpdateRepo", jobStatus);
            if (OperateRepoAction.DEL_UPDATE_DIR.equals(action) || OperateRepoAction.DEL_PKG_RPM.equals(action) || OperateRepoAction.DELETE.equals(action)) {
                update.set("delPkgOrRepo", jobStatus);
            }
        }
        if (JenkinsJobName.RELEASE_TOOLS_SOFTWARE.equals(jobName)) {
            update.set("releaseToolsSoftwareResult", jobStatus);
        }
        mongoTemplate.updateFirst(query, update, PublishReviewCollectionName.JENKINS_JOB_EXEC_STATUS);
    }

    /**
     * 修改确认基线job状态为”执行成功”（非jenkins job）
     *
     * @param reviewId 评审单id
     */
    public void updateCheckBaselineStatus(String reviewId) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId));
        Update update = new Update();
        update.set("checkBaseline", JobStatus.EXECUTE_SUCCESS);
        mongoTemplate.updateFirst(query, update, PublishReviewCollectionName.JENKINS_JOB_EXEC_STATUS);
    }

    /**
     * 更新触发cve-manager生成安全公告动作状态
     *
     * @param reviewId 评审单id
     * @param status   执行状态
     */
    public void updateGenerateSaStatus(String reviewId, String status) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId));
        Update update = new Update();
        update.set("generateSecurityAnnouncement", status);
        mongoTemplate.updateFirst(query, update, PublishReviewCollectionName.JENKINS_JOB_EXEC_STATUS);
    }

    /**
     * 根据reviewId查询jenkins job执行状态
     *
     * @param reviewId reviewId
     * @return JenkinsJobExecStatusModel
     */
    public JenkinsJobExecStatusModel queryJenkinsJobExecStatus(String reviewId) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId));
        return mongoTemplate.findOne(query, JenkinsJobExecStatusModel.class,
            PublishReviewCollectionName.JENKINS_JOB_EXEC_STATUS);
    }

    /**
     * 删除jenkins job执行状态
     *
     * @param reviewIds reviewId列表
     */
    public void deleteJenkinsJobExecStatus(List<String> reviewIds) {
        Query query = new Query(Criteria.where("reviewId").in(reviewIds));
        mongoTemplate.remove(query, PublishReviewCollectionName.JENKINS_JOB_EXEC_STATUS);
    }

    /**
     * 保存发布文件
     *
     * @param files 文件
     */
    public void savePublishFile(List<ReviewFileItemModel> files) {
        mongoTemplate.insert(files, PublishReviewCollectionName.REVIEW_FILES);
    }

    /**
     * 保存发布文件
     * @param fileItemModel
     */
    public void savePublishFileModel(ReviewFileItemModel fileItemModel) {
        mongoTemplate.insert(fileItemModel, PublishReviewCollectionName.REVIEW_FILES);
    }

    /**
     * 删除待发布文件信息
     *
     * @param reviewId 评审单id
     */
    public void removePublishFile(String reviewId) {
        mongoTemplate.remove(Query.query(Criteria.where("reviewId").is(reviewId)),
            PublishReviewCollectionName.REVIEW_FILES);
    }

    /**
     * 删除待发布文件信息
     * @param reviewId
     * @param repoType
     */
    public void removePublishFileByType(String reviewId, String repoType) {
        mongoTemplate.remove(Query.query(Criteria.where("reviewId").is(reviewId).and("repoType").is(repoType)),
                PublishReviewCollectionName.REVIEW_FILES);
    }

    /**
     * 查询已接纳的cve/bugfix
     *
     * @param reviewId reviewId
     * @return List<CveAndBugfixModel>
     */
    public List<CveAndBugfixModel> queryAcceptCveAndBugfix(String reviewId) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").is(reviewId);
        criteria.and("isDelete").is(0);
        criteria.and("operations").is("accept");
        return mongoTemplate.find(new Query(criteria), CveAndBugfixModel.class,
            PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    public List<CveAndBugfixModel> queryCveAndBugfixByReviewId(String reviewId) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").is(reviewId);
        criteria.and("isDelete").is(0);
        return mongoTemplate.find(new Query(criteria), CveAndBugfixModel.class,
                PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    /**
     * 查询未处理的cve/bugfix
     *
     * @param reviewId reviewId
     * @return List<CveAndBugfixModel>
     */
    public List<CveAndBugfixModel> queryUnresolvedCveAndBugfix(String reviewId) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").is(reviewId);
        criteria.and("isDelete").is(0);
        criteria.and("operations").is("unresolved");
        return mongoTemplate.find(new Query(criteria), CveAndBugfixModel.class,
            PublishReviewCollectionName.CVE_AND_BUGFIXES);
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
     * 保存评审版本号与RadiaTest测试版本号的关系
     *
     * @param reviewId      评审单id
     * @param milestoneName 里程碑名
     */
    public void updateMilestoneName(String reviewId, String milestoneName) {
        Query query = new Query(Criteria.where("_id").is(reviewId));
        Update update = new Update();
        update.set("milestoneName", milestoneName);
        mongoTemplate.updateFirst(query, update, PublishReviewCollectionName.REVIEW_ITEMS);
    }

    /**
     * radia版本测试任务状态更新
     *
     * @param reviewId 评审单id
     * @param status   状态信息
     */
    public void updateRadiaVersionTestStatus(String reviewId, String status) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId));
        Update update = new Update();
        update.set("radiaVersionTest", status);
        mongoTemplate.updateFirst(query, update, PublishReviewCollectionName.JENKINS_JOB_EXEC_STATUS);
    }

    /**
     * 保存RadiaTest AT测试的查询参数
     *
     * @param reviewId 评审单id
     * @param isoUrl   镜像url
     */
    public void updateIsoUrl(String reviewId, String isoUrl) {
        Query query = new Query(Criteria.where("_id").is(reviewId));
        Update update = new Update();
        update.set("isoUrl", isoUrl);
        mongoTemplate.updateFirst(query, update, PublishReviewCollectionName.REVIEW_ITEMS);
    }

    /**
     * radia at测试任务状态更新
     *
     * @param reviewId 评审单id
     * @param status   状态信息
     */
    public void updateRadiaAtTestStatus(String reviewId, String status) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId));
        Update update = new Update();
        update.set("radiaAtTest", status);
        mongoTemplate.updateFirst(query, update, PublishReviewCollectionName.JENKINS_JOB_EXEC_STATUS);
    }

    /**
     * 重置radiaTest版本测试,生成安全公告任务状态
     *
     * @param reviewId 评审单id
     */
    public void resetRadiaTestStatus(String reviewId) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId));
        Update update = new Update();
        update.set("generateSecurityAnnouncement", JobStatus.CAN_EXECUTE);
        update.set("radiaVersionTest", JobStatus.CAN_EXECUTE);
        update.set("sendData", JobStatus.CAN_EXECUTE);
        mongoTemplate.updateFirst(query, update, PublishReviewCollectionName.JENKINS_JOB_EXEC_STATUS);
    }

    /**
     * 拒绝所有cve和bugfix
     *
     * @param reviewId 评审单id
     */
    public void refuseAllCveAndBugfix(String reviewId) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId));
        Update update = new Update();
        update.set("operations", "refuse");
        mongoTemplate.updateMulti(query, update, PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    /**
     * 保存测试结果
     *
     * @param radiaTest radiaTestPO
     */
    public void saveRadiaTestResult(RadiaTestPO radiaTest) {
        mongoTemplate.save(radiaTest, PublishReviewCollectionName.RADIA_TEST_RESULT);
    }

    /**
     * 更新测试结果url
     *
     * @param reviewId 评审单id
     * @param type     测试类型
     * @param msg      测试信息
     */
    public void updateRadiaTestUrl(String reviewId, String type, String url, String msg) {
        Query query = new Query(Criteria.where("review_id").is(reviewId).and("test_type").is(type));
        Update update = new Update();
        update.set("test_result_url", url);
        update.set("test_msg", msg);
        mongoTemplate.updateFirst(query, update, PublishReviewCollectionName.RADIA_TEST_RESULT);
    }

    /**
     * 根据reviewId查询RadiaTest结果
     *
     * @param reviewId 评审单id
     * @return RadiaTestPO
     */
    public List<RadiaTestPO> queryRadiaTestResult(String reviewId) {
        Query query = new Query(Criteria.where("review_id").is(reviewId));
        return mongoTemplate.find(query, RadiaTestPO.class, PublishReviewCollectionName.RADIA_TEST_RESULT);
    }

    /**
     * 根据reviewId拒绝此次未处理的cve/bugfix
     *
     * @param reviewId 评审单id
     */
    public void refuseUnresolvedCveAndBugfix(String reviewId) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").is(reviewId);
        criteria.and("operations").is("unresolved");
        Update update = new Update();
        update.set("operations", "refuse");
        mongoTemplate.updateMulti(new Query(criteria), update, PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    /**
     * 通过id查询cve/bugfix
     *
     * @param idList   id列表
     * @param reviewId 评审单id
     * @return List<CveAndBugfixModel>
     */
    public List<CveAndBugfixModel> queryCveOrBugfixById(List<String> idList, String reviewId) {
        Criteria criteria = new Criteria();
        criteria.and("_id").in(idList);
        criteria.and("reviewId").is(reviewId);
        criteria.and("isDelete").is(0);
        return mongoTemplate.find(new Query(criteria),
            CveAndBugfixModel.class, PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    /**
     * 更新发布详情及发布公告任务状态
     *
     * @param reviewId 评审单id
     * @param status   执行结果
     */
    public void updatePushPublishBulletinStatus(String reviewId, String status) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId));
        Update update = new Update();
        update.set("pushPublishBulletin", status);
        mongoTemplate.updateFirst(query, update, PublishReviewCollectionName.JENKINS_JOB_EXEC_STATUS);
    }

    /**
     * 更新发布详情及发布公告归档地址
     *
     * @param reviewId 评审单id
     * @param address   执行结果
     */
    public void updateArchiveAddress(String reviewId, String address) {
        Query query = new Query(Criteria.where("_id").is(reviewId));
        Update update = new Update();
        update.set("archiveAddress", address);
        mongoTemplate.updateFirst(query, update, ReviewInfoModel.class, PublishReviewCollectionName.REVIEW_ITEMS);
    }

    /**
     * 更新病毒扫描结果
     *
     * @param reviewId 评审单id
     * @param status   执行结果
     */
    public void updateVirusScanStatus(String reviewId, String status) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId));
        Update update = new Update();
        update.set("virusScan", status);
        mongoTemplate.updateFirst(query, update, PublishReviewCollectionName.JENKINS_JOB_EXEC_STATUS);
    }

    /**
     * 更新验签结果
     *
     * @param reviewId 评审单id
     * @param status   执行结果
     */
    public void updateVerifySignatureResult(String reviewId, String status) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId));
        Update update = new Update();
        update.set("verifySignatureResult", status);
        mongoTemplate.updateFirst(query, update, PublishReviewCollectionName.JENKINS_JOB_EXEC_STATUS);
    }

    /**
     * 更新生成公告结果
     *
     * @param reviewId 评审单id
     * @param status   执行结果
     */
    public void updateGenerateSafeNoticeResult(String reviewId, String status) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId));
        Update update = new Update();
        update.set("generateSafeNoticeResult", status);
        mongoTemplate.updateFirst(query, update, PublishReviewCollectionName.JENKINS_JOB_EXEC_STATUS);
    }

    public void generateBugfixSafeNoticeResult(String reviewId, String status) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId));
        Update update = new Update();
        update.set("generateBugfixSafeNoticeResult", status);
        mongoTemplate.updateFirst(query, update, PublishReviewCollectionName.JENKINS_JOB_EXEC_STATUS);
    }

    /**
     * 更新发布公告结果
     *
     * @param reviewId 评审单id
     * @param status   执行结果
     */
    public void updateReleaseSafeNoticeResult(String reviewId, String status) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId));
        Update update = new Update();
        update.set("releaseSafeNoticeResult", status);
        mongoTemplate.updateFirst(query, update, PublishReviewCollectionName.JENKINS_JOB_EXEC_STATUS);
    }

    /**
     * 更新发布公告结果
     *
     * @param reviewId 评审单id
     * @param status   执行结果
     */
    public void updateExecuteSbomResult(String reviewId, String status) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId));
        Update update = new Update();
        update.set("executeSbomResult", status);
        mongoTemplate.updateFirst(query, update, PublishReviewCollectionName.JENKINS_JOB_EXEC_STATUS);
    }

    /**
     * 更新执行tag状态
     *
     * @param reviewId 评审单id
     * @param status   执行结果
     */
    public void updateTagStatus(String reviewId, String status) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId));
        Update update = new Update();
        update.set("tagStatus", status);
        mongoTemplate.updateFirst(query, update, PublishReviewCollectionName.JENKINS_JOB_EXEC_STATUS);
    }

    /**
     * 更新确认cve公告结果
     *
     * @param reviewId 评审单id
     * @param status   执行结果
     */
    public void updateConfirmCveNoticeResult(String reviewId, String status) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId));
        Update update = new Update();
        update.set("confirmCveNoticeStatus", status);
        mongoTemplate.updateFirst(query, update, PublishReviewCollectionName.JENKINS_JOB_EXEC_STATUS);
    }

    /**
     * 更新评审状态
     *
     * @param reviewId 评审单id
     * @param status   执行结果
     */
    public void updateReviewCommentResult(String reviewId, String status) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId));
        Update update = new Update();
        update.set("reviewCommentResult", status);
        mongoTemplate.updateFirst(query, update, PublishReviewCollectionName.JENKINS_JOB_EXEC_STATUS);
    }

    /**
     * 收集bugfix列表状态
     *
     * @param reviewId 评审单id
     * @param status   执行结果
     */
    public void updateCollectBugfixResult(String reviewId, String status) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId));
        Update update = new Update();
        update.set("collectBugfixResult", status);
        mongoTemplate.updateFirst(query, update, PublishReviewCollectionName.JENKINS_JOB_EXEC_STATUS);
    }

    /**
     * 同步到公示链接状态
     *
     * @param reviewId 评审单id
     * @param status   执行结果
     */
    public void updatePublicityIssueAddressResult(String reviewId, String status) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId));
        Update update = new Update();
        update.set("publicityIssueAddressResult", status);
        mongoTemplate.updateFirst(query, update, PublishReviewCollectionName.JENKINS_JOB_EXEC_STATUS);
    }

    /**
     * 保存病毒扫描结果
     *
     * @param reviewId 评审单id
     * @param details   执行结果
     */
    public void saveVirusScanDetails(String reviewId, List<VirusScanDetail> details) {
        for (VirusScanDetail detail: details) {
            detail.setReviewId(reviewId);
        }
        Query query = new Query(Criteria.where("reviewId").is(reviewId));
        mongoTemplate.remove(query, PublishReviewCollectionName.REVIEW_VIRUS_SCAN_DETAILS);
        mongoTemplate.insert(details, PublishReviewCollectionName.REVIEW_VIRUS_SCAN_DETAILS);

    }

    /**
     * 查询病毒扫描明细
     * @param reviewId
     * @param type
     */
    public List<VirusScanDetail> queryVirusScanDetails(String reviewId, String type) {
        Criteria criteria = new Criteria();
        criteria.and("reviewId").is(reviewId);
        // type=all(查询所有的):fail(查询有病毒);success(查询病毒扫描通过)
        if (!"all".equals(type)) {
            criteria.and("virusScanResult").is(type);
        }
        return mongoTemplate.find(new Query(criteria), VirusScanDetail.class,
                PublishReviewCollectionName.REVIEW_VIRUS_SCAN_DETAILS);
    }

    /**
     * 更新发布cvrf数据任务的结果
     *
     * @param reviewId 评审单id
     * @param status   执行结果
     */
    public void updateBinaryVulnerabilityScanStatus(String reviewId, String status) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId));
        Update update = new Update();
        update.set("binaryVulnerabilityScan", status);
        mongoTemplate.updateFirst(query, update, PublishReviewCollectionName.JENKINS_JOB_EXEC_STATUS);
    }

    public void updateVirusScanResult(String reviewId, String virusScanResult) {
        Query query = new Query(Criteria.where("_id").is(reviewId));
        Update update = new Update();
        update.set("virusScanResult", virusScanResult);
        mongoTemplate.updateFirst(query, update, ReviewInfoModel.class, PublishReviewCollectionName.REVIEW_ITEMS);
    }

    /**
     * 二进制漏洞扫描的任务id更新到数据库
     *
     * @param reviewId  评审单id
     * @param binaryVulnerabilityScanResult  二进制扫描任务id
     */
    public void updateBinaryVulnerabilityScanResult(String reviewId, String binaryVulnerabilityScanResult) {
        Query query = new Query(Criteria.where("_id").is(reviewId));
        Update update = new Update();
        update.set("binaryVulnerabilityScanResult", binaryVulnerabilityScanResult);
        mongoTemplate.updateFirst(query, update, ReviewInfoModel.class, PublishReviewCollectionName.REVIEW_ITEMS);
    }

    /**
     * 二进制漏洞扫描的结果更新到数据库
     *
     * @param reviewId  评审单id
     * @param binaryVulnerabilityScanDetails  二进制扫描结果
     */
    public void updateBinaryVulnerabilityScanDetails(String reviewId, String binaryVulnerabilityScanDetails) {
        Query query = new Query(Criteria.where("_id").is(reviewId));
        Update update = new Update();
        update.set("binaryVulnerabilityScanDetails", binaryVulnerabilityScanDetails);
        mongoTemplate.updateFirst(query, update, ReviewInfoModel.class, PublishReviewCollectionName.REVIEW_ITEMS);
    }

    /**
     * 发布公告的结果更新到数据库
     *
     * @param reviewId  评审单id
     * @param releaseSafeNoticeResultDetails  生成公告结果
     */
    public void updateReleaseSafeNoticeResultDetails(String reviewId, String releaseSafeNoticeResultDetails) {
        Query query = new Query(Criteria.where("_id").is(reviewId));
        Update update = new Update();
        update.set("releaseSafeNoticeResultDetails", releaseSafeNoticeResultDetails);
        mongoTemplate.updateFirst(query, update, ReviewInfoModel.class, PublishReviewCollectionName.REVIEW_ITEMS);
    }

    /**
     * 根据ID更新评审单字段
     *
     * @param reviewId  评审单id
     */
    public void updateReviewInfoModelById(String reviewId, String key, String value) {
        Query query = new Query(Criteria.where("_id").is(reviewId));
        Update update = new Update();
        update.set(key, value);
        mongoTemplate.updateFirst(query, update, ReviewInfoModel.class, PublishReviewCollectionName.REVIEW_ITEMS);
    }

    /**
     * 更新仲裁任务状态
     * @param reviewId 评审单id
     * @param status 任务状态
     */
    public void updateArbitrateStatus(String reviewId, String status) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId));
        Update update = new Update();
        update.set("arbitrateResult", status);
        mongoTemplate.updateFirst(query, update, PublishReviewCollectionName.JENKINS_JOB_EXEC_STATUS);
    }

    /**
     * 更新签发任务状态
     * @param reviewId 评审单id
     * @param status 任务状态
     */
    public void updateIssueStatus(String reviewId, String status) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId));
        Update update = new Update();
        update.set("signAndIssueResult", status);
        mongoTemplate.updateFirst(query, update, PublishReviewCollectionName.JENKINS_JOB_EXEC_STATUS);
    }

    /**
     * 文件归档地址更新到数据库
     *
     * @param reviewId  评审单id
     * @param fileArchiveDetails  文件归档地址
     */
    public void updateFileArchiveDetails(String reviewId, String fileArchiveDetails) {
        Query query = new Query(Criteria.where("_id").is(reviewId));
        Update update = new Update();
        update.set("fileArchiveDetails", fileArchiveDetails);
        mongoTemplate.updateFirst(query, update, ReviewInfoModel.class, PublishReviewCollectionName.REVIEW_ITEMS);
    }

    /**
     * 更新文件归档状态
     * @param reviewId 评审单id
     * @param status 任务状态
     */
    public void updateFileArchiveStatus(String reviewId, String status) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId));
        Update update = new Update();
        update.set("fileArchiveStatus", status);
        mongoTemplate.updateFirst(query, update, PublishReviewCollectionName.JENKINS_JOB_EXEC_STATUS);
    }

    public Map<String, Object> getTagDetailByReviewId(String reviewId) {
        Query query = Query.query(Criteria.where("_id").is(reviewId));
        query.fields().include("tagDetails");
        return mongoTemplate.findOne(query, Map.class, PublishReviewCollectionName.REVIEW_ITEMS);
    }

    public void updateTagDetail(String reviewId, String tagDetails) {
        Query query = new Query(Criteria.where("_id").is(reviewId));
        Update update = new Update();
        update.set("tagDetails", tagDetails);
        mongoTemplate.updateFirst(query, update, ReviewInfoModel.class, PublishReviewCollectionName.REVIEW_ITEMS);
    }

    /**
     * 更新执行文件归档结果状态
     * @param reviewId 评审单id
     * @param status 任务状态
     */
    public void updateExecuteFileArchiveStatus(String reviewId, String status) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId));
        Update update = new Update();
        update.set("executeFileArchiveStatus", status);
        mongoTemplate.updateFirst(query, update, PublishReviewCollectionName.JENKINS_JOB_EXEC_STATUS);
    }
}
