package com.openlibing.platformrelease.openeuler.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.openlibing.platformrelease.common.exception.BusinessException;
import com.openlibing.platformrelease.common.utils.*;
import com.openlibing.platformrelease.openeuler.delegate.ManyframeworkreleaseDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.*;
import com.openlibing.platformrelease.openeuler.entity.po.JenkinsJobConfig;
import com.openlibing.platformrelease.openeuler.entity.po.ReleaseVersionInfoPO;
import com.openlibing.platformrelease.openeuler.enums.JobStatus;
import com.openlibing.platformrelease.openeuler.enums.OperateRepoAction;
import com.openlibing.platformrelease.openeuler.enums.SundryConstantName;
import com.openlibing.platformrelease.openeuler.enums.YesOrNoEnum;
import com.openlibing.platformrelease.openeuler.operation.ManyFrameworkReleaseOperation;
import com.openlibing.platformrelease.openeuler.operation.OpenEulerJenkinsOperation;
import com.openlibing.platformrelease.openeuler.operation.PlatformReleaseOperation;
import com.openlibing.platformrelease.openeuler.operation.ReleaseConfigurationOperation;

import lombok.extern.log4j.Log4j2;
import okhttp3.Response;

import org.apache.commons.collections4.map.HashedMap;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.safety.Safelist;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Log4j2
@Component
public class ManyframeworkreleaseDelegateImpl implements ManyframeworkreleaseDelegate {

    @Autowired
    private ManyFrameworkReleaseOperation manyFrameworkReleaseOperation;

    @Autowired
    private ReleaseConfigurationOperation releaseConfigurationOperation;

    @Autowired
    private OpeneulerjenkinsDelegateImpl openeulerjenkinsDelegateImpl;

    @Autowired
    private OpenEulerJenkinsOperation openEulerJenkinsOperation;

    @Autowired
    private PlatformReleaseOperation platformReleaseOperation;

    @Value("${spring.profiles.active}")
    private String environment;

    /**
     * 多架构发布-新建评审单
     *
     * @param manyFrameworkReviewsVoModel 新建评审单信息
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse addManyFrameworkReviews(ManyFrameworkReviewsVoModel manyFrameworkReviewsVoModel,
        String userId) {
        String reviewNames = manyFrameworkReviewsVoModel.getReviewName();
        Set<String> reviewNameSet = Arrays.stream(reviewNames.split(",")).collect(Collectors.toSet());
        List<ManyFrameworkReviewsModel> manyFrameworkReviewsModelList = new ArrayList<>();
        for (String reviewName : reviewNameSet) {
            manyFrameworkReviewsVoModel.setReviewName(reviewName);
            ManyFrameworkReviewsModel manyFrameworkReviewsModel = ConvertUtils.sourceToTarget(
                manyFrameworkReviewsVoModel, ManyFrameworkReviewsModel.class);
            MultiResponse multiResponse = verifyManyFrameworkReviewsModel("add", userId, manyFrameworkReviewsModel);
            if (!ObjectUtils.isEmpty(multiResponse)) {
                return multiResponse;
            }
            manyFrameworkReviewsModelList.add(manyFrameworkReviewsModel);
        }
        try {
            List<String> manyFrameworkReviewIdList = new ArrayList<>();
            for (ManyFrameworkReviewsModel manyFrameworkReviewsModel : manyFrameworkReviewsModelList) {
                String manyFrameworkReviewId = manyFrameworkReleaseOperation.addManyFrameworkReviews(
                    manyFrameworkReviewsModel, userId);
                manyFrameworkReviewIdList.add(manyFrameworkReviewId);
                initJenkinsJobExecStatus(manyFrameworkReviewId);
            }
            return new MultiResponse().code(200).message("success").result(manyFrameworkReviewIdList);
        } catch (Exception e) {
            return new MultiResponse().code(500).message("添加多架构评审单失败");
        }
    }

    // 多架构评审单参数校验
    public MultiResponse verifyManyFrameworkReviewsModel(String type, String userId,
        ManyFrameworkReviewsModel manyFrameworkReviewsModel) {
        try {
            if ("update".equals(type)) {
                ManyFrameworkReviewsModel reviewInfo = manyFrameworkReleaseOperation.queryManyFrameworkReviewsById(
                    manyFrameworkReviewsModel.getId());
                if (!userId.equals(reviewInfo.getCreatorId())) {
                    return new MultiResponse().code(400).message("Modification failed, no permission");
                }
            }
            if (StringUtils.isEmpty(manyFrameworkReviewsModel.getProjectId())) {
                return new MultiResponse().code(400).message("社区名称不能为空");
            }
            String reviewName = manyFrameworkReviewsModel.getReviewName();
            String[] parts = reviewName.split("_");
            String versionNumber = parts[0];
            if (StringUtils.isEmpty(versionNumber)) {
                return new MultiResponse().code(400)
                    .message("版本号不能为空：" + manyFrameworkReviewsModel.getReviewName());
            }
            manyFrameworkReviewsModel.setVersionNum(versionNumber);
            String manyFrameworkTypeName = parts[1];
            if (StringUtils.isEmpty(manyFrameworkTypeName)) {
                return new MultiResponse().code(400)
                    .message("多架构类型不能为空：" + manyFrameworkReviewsModel.getReviewName());
            }
            manyFrameworkReviewsModel.setManyFrameworkTypeName(manyFrameworkTypeName);
            String updateDateName = parts[2];
            if (StringUtils.isEmpty(updateDateName)) {
                return new MultiResponse().code(400)
                    .message("update日期不能为空：" + manyFrameworkReviewsModel.getReviewName());
            }
            if (!validateFormat(updateDateName)) {
                return new MultiResponse().code(400)
                    .message("版本号格式错误：" + manyFrameworkReviewsModel.getReviewName());
            }
            manyFrameworkReviewsModel.setUpdateDateName(updateDateName);
            Criteria versionCriteria = new Criteria();
            versionCriteria.and("isMultiVersion").is(YesOrNoEnum.YES.getCode());
            versionCriteria.and("version_number").is(versionNumber);
            versionCriteria.and("project_id").is(manyFrameworkReviewsModel.getProjectId());
            List<ReleaseVersionInfoPO> versionList = releaseConfigurationOperation.queryReleaseVersionInfo(
                Query.query(versionCriteria));
            if (CollectionUtils.isEmpty(versionList)) {
                return new MultiResponse().code(400).message("评审单名称不存在");
            }
            Criteria nameCriteria = new Criteria();
            nameCriteria.and("reviewName").is(manyFrameworkReviewsModel.getReviewName());
            nameCriteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
            //修改时校验重复排除当前ID
            if (StringUtils.isNotBlank(manyFrameworkReviewsModel.getId())) {
                nameCriteria.and("_id").ne(manyFrameworkReviewsModel.getId());
            }
            List<ManyFrameworkReviewsModel> infos = manyFrameworkReleaseOperation.queryManyFrameworkReviews(
                Query.query(nameCriteria));
            if (!infos.isEmpty()) {
                return new MultiResponse().code(400)
                    .message("评审单名称已存在：" + manyFrameworkReviewsModel.getReviewName());
            }
            // 富文本防御xss攻击
            String richText = manyFrameworkReviewsModel.getDecisionContent();
            Safelist safelist = DefenseXssUtil.getSafeList();
            richText = DefenseXssUtil.htmlStr(richText, safelist);
            manyFrameworkReviewsModel.setDecisionContent(richText);
            return null;
        } catch (Exception e) {
            return new MultiResponse().code(500).message("参数校验失败");
        }
    }

    public boolean validateFormat(String updateDateName) {
        // 校验版本号格式
        boolean validDatePart;
        try {
            String datePart = updateDateName.substring("update".length());
            // 尝试解析字符串为 LocalDate 对象
            LocalDate.parse(datePart, DateTimeFormatter.BASIC_ISO_DATE);
            validDatePart = true;
        } catch (Exception e) {
            validDatePart = false;
        }
        return validDatePart;
    }

    public void initJenkinsJobExecStatus(String manyFrameworkReviewId) {
        ManyFrameworkReviewsStatusModel statusModel = new ManyFrameworkReviewsStatusModel();
        statusModel.setManyFrameworkReviewId(manyFrameworkReviewId);
        statusModel.setSaveCveAndBugfixStatus(JobStatus.CAN_EXECUTE);
        statusModel.setCreateOrUpdateRepo(JobStatus.CAN_EXECUTE);
        statusModel.setReleaseDecisionStatus(JobStatus.CAN_EXECUTE);
        statusModel.releaseSoftwareResult(JobStatus.CAN_EXECUTE);
        statusModel.setGenerateSafeNoticeResult(JobStatus.CAN_EXECUTE);
        statusModel.setReleaseSafeNoticeResult(JobStatus.CAN_EXECUTE);
        statusModel.setUpdateInfoStatus(JobStatus.CAN_EXECUTE);
        statusModel.setFileArchiveStatus(JobStatus.CAN_EXECUTE);
        manyFrameworkReleaseOperation.initJenkinsJobExecStatus(statusModel);
    }

    /**
     * 多架构发布-修改评审单
     *
     * @param manyFrameworkReviewsVoModel 评审单信息
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse updateManyFrameworkReviews(ManyFrameworkReviewsVoModel manyFrameworkReviewsVoModel,
        String userId) {
        ManyFrameworkReviewsModel manyFrameworkReviewsModel = ConvertUtils.sourceToTarget(manyFrameworkReviewsVoModel,
            ManyFrameworkReviewsModel.class);
        MultiResponse multiResponse = verifyManyFrameworkReviewsModel("update", userId, manyFrameworkReviewsModel);
        if (!ObjectUtils.isEmpty(multiResponse)) {
            return multiResponse;
        }
        try {
            manyFrameworkReleaseOperation.updateManyFrameworkReviews(manyFrameworkReviewsModel, userId);
            return new MultiResponse().code(200).message("success").result(manyFrameworkReviewsModel.getId());
        } catch (Exception e) {
            return new MultiResponse().code(500).message("修改多架构评审单失败");
        }
    }

    /**
     * 多架构发布-删除评审单
     *
     * @param ids 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse deleteManyFrameworkReviews(String ids, String userId) {
        try {
            Set<String> idSet = Arrays.stream(ids.split(",")).collect(Collectors.toSet());
            for (String id : idSet) {
                ManyFrameworkReviewsModel reviewInfo = manyFrameworkReleaseOperation.queryManyFrameworkReviewsById(id);
                if (reviewInfo == null) {
                    return new MultiResponse().code(400).message("Modification failed, review info not found");
                }
                if (!userId.equals(reviewInfo.getCreatorId())) {
                    return new MultiResponse().code(400).message("Modification failed, no permission");
                }
            }
            // 删除多架构评审单
            manyFrameworkReleaseOperation.deleteManyFrameworkReviewsById(ids);
            // 删除多架构评审单状态
            manyFrameworkReleaseOperation.removeJenkinsJobExecStatus(ids);
            // 删除多架构评审单CVE和Bugfix
            manyFrameworkReleaseOperation.removeCveAndBugfix(ids);
            return new MultiResponse().message("success").code(200).result(ids);
        } catch (Exception e) {
            return new MultiResponse().code(500).message("删除失败");
        }
    }

    /**
     * 多架构发布-查询评审单列表
     *
     * @param queryModel 查询参数
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse queryManyFrameworkReviewsList(ManyFrameworkReviewsQueryModel queryModel, String userId) {
        Criteria criteria = new Criteria();
        criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
        if (StringUtils.isNotBlank(queryModel.getReviewName())) {
            criteria.and("reviewName").regex(RegexUtils.escapeRegExp(queryModel.getReviewName()), "i");
        }
        if ("我的评审单".equals(queryModel.getMainReviewer())) {
            Criteria orCondition = new Criteria().orOperator(Criteria.where("creatorId").is(userId),
                Criteria.where("decisionMakerId").is(userId));
            criteria.andOperator(orCondition);
        }
        if (StringUtils.isNotBlank(queryModel.getReviewStatus())) {
            criteria.and("reviewStatus").is(queryModel.getReviewStatus());
        }
        Query query = new Query();
        query.addCriteria(criteria);
        query.with(Sort.by(Sort.Direction.DESC, "createTime"));
        long totalNumber = manyFrameworkReleaseOperation.queryManyFrameworkReviewsCount(query);
        // 分页信息
        int skipCount = (queryModel.getCurrentPage() - 1) * queryModel.getPageSize();
        query.skip(skipCount).limit(queryModel.getPageSize());
        List<ManyFrameworkReviewsModel> resultList = manyFrameworkReleaseOperation.queryManyFrameworkReviews(query);
        Map<String, Object> result = new HashedMap<>();
        result.put("totalNumber", totalNumber);
        result.put("list", resultList);
        return new MultiResponse().code(200).message("success").result(result);
    }

    /**
     * 多架构发布-查询评审单详情
     *
     * @param id 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse queryManyFrameworkReviewsDetail(String id, String userId) {
        ManyFrameworkReviewsDetailModel detailModel = new ManyFrameworkReviewsDetailModel();
        detailModel.setReviewsModel(manyFrameworkReleaseOperation.queryManyFrameworkReviewsById(id));
        detailModel.setReviewsStatusModel(manyFrameworkReleaseOperation.queryManyFrameworkReviewsStatus(id));
        detailModel.setCveAndBugfixModelList(manyFrameworkReleaseOperation.queryManyFrameworkCveAndBugfixModel(id));
        detailModel.setTestingRepos(manyFrameworkReleaseOperation.queryTestingRepoInfoByReviewIdAndType(id, null));
        return new MultiResponse().code(200).message("success").result(detailModel);
    }

    /**
     * 多架构发布-保存CVE和Bugfix
     *
     * @param saveCveAndBugfixModel 保存CVE和Bugfix的参数
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse saveCveAndBugfix(SaveCveAndBugfixModel saveCveAndBugfixModel, String userId) {
        String manyFrameworkReviewId = saveCveAndBugfixModel.getManyFrameworkReviewId();
        ManyFrameworkReviewsModel reviewInfo = manyFrameworkReleaseOperation.queryManyFrameworkReviewsById(
            manyFrameworkReviewId);
        if (!userId.equals(reviewInfo.getCreatorId())) {
            return new MultiResponse().code(400).message("Modification failed, no permission");
        }
        List<CveAndBugfixModel> cveAndBugfixModelList = saveCveAndBugfixModel.getCveAndBugfixModelList();
        if (CollectionUtils.isEmpty(cveAndBugfixModelList)) {
            return new MultiResponse().code(400).message("CVE and Bugfix cannot be empty");
        }
        if (cveAndBugfixModelList.size() > 1000) {
            return new MultiResponse().code(400).message("CVE或Bugfix数量过多");
        }

        List<ManyFrameworkCveAndBugfixModel> manyFrameworkCveAndBugfixModels = ConvertUtils.sourceToTarget(
            cveAndBugfixModelList, ManyFrameworkCveAndBugfixModel.class);
        // 删除CVE和Bugfix
        Set<String> newCveAndBugfixIdSet = manyFrameworkCveAndBugfixModels.stream()
            .map(ManyFrameworkCveAndBugfixModel::getCveAndBugfixId)
            .collect(Collectors.toSet());
        manyFrameworkReleaseOperation.removeCveAndBugfixByCveAndBugfixId(newCveAndBugfixIdSet, manyFrameworkReviewId);
        // 保存CVE和Bugfix
        List<ManyFrameworkCveAndBugfixModel> newManyFrameworkCveAndBugfixModelList = new ArrayList<>();
        for (ManyFrameworkCveAndBugfixModel manyFrameworkCveAndBugfixModel : manyFrameworkCveAndBugfixModels) {
            ManyFrameworkCveAndBugfixModel oldCveAndBugfixModel
                = manyFrameworkReleaseOperation.queryCveOrBugfixByCveAndBugfixId(
                manyFrameworkCveAndBugfixModel.getCveAndBugfixId(), manyFrameworkReviewId);
            if (ObjectUtils.isEmpty(oldCveAndBugfixModel)) {
                manyFrameworkCveAndBugfixModel.setManyFrameworkReviewId(manyFrameworkReviewId);
                manyFrameworkCveAndBugfixModel.setId(null);
                newManyFrameworkCveAndBugfixModelList.add(manyFrameworkCveAndBugfixModel);
            }
        }
        if (!CollectionUtils.isEmpty(newManyFrameworkCveAndBugfixModelList)) {
            manyFrameworkReleaseOperation.saveCveAndBugfix(newManyFrameworkCveAndBugfixModelList);
        }
        manyFrameworkReleaseOperation.updateJenkinsJobExecStatus(manyFrameworkReviewId, "saveCveAndBugfixStatus",
            JobStatus.EXECUTE_SUCCESS);
        return new MultiResponse().code(200).message("success");
    }

    /**
     * 多架构发布-查询cve&bugfix表头
     *
     * @param queryModel 查询参数
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse queryCveAndBugfixHeader(ManyFrameworkCveAndBugfixHeaderModel queryModel, String userId) {
        String manyFrameworkReviewId = queryModel.getManyFrameworkReviewId();

        String headerField = getHeaderField(queryModel.getHeaderType());
        if (headerField == null) {
            return new MultiResponse().code(400).message("Invalid headerType");
        }

        Query query = new Query();
        List<String> manyFrameworkReviewIdList = Arrays.asList(manyFrameworkReviewId.split(","));
        if (manyFrameworkReviewIdList.size() > 10) {
            return new MultiResponse().code(400).message("评审单数量过多");
        }
        Criteria criteria = Criteria.where("manyFrameworkReviewId").in(manyFrameworkReviewIdList);
        criteria.and("isDelete").is(0);
        criteria.and("operations").is("accept");

        String headerName = queryModel.getHeaderName();
        if (StringUtils.isNotBlank(headerName)) {
            criteria.and(headerField).regex(RegexUtils.escapeRegExp(headerName), "i");
        }
        query.addCriteria(criteria);

        try {
            long totalNumber = manyFrameworkReleaseOperation.queryCveAndBugfixHeaderFieldCount(criteria, headerField);
            List<String> fieldList = manyFrameworkReleaseOperation.queryCveAndBugfixFieldHeader(query, headerField);
            List resultList = getResult(fieldList, queryModel.getCurrentPage(), queryModel.getPageSize());
            Map<String, Object> result = new HashMap<>();
            result.put("totalNumber", totalNumber);
            result.put("list", resultList);

            return new MultiResponse().code(200).message("success").result(result);
        } catch (Exception e) {
            return new MultiResponse().code(500).message("查询失败");
        }
    }

    //自定义分页
    public List getResult(List result, int pageNo, int pageSize) {
        if (result == null || result.isEmpty() || pageSize <= 0) {
            return Collections.emptyList();
        }
        int totalSize = result.size();
        int curPage = pageNo - 1;
        int beginIndex = curPage * pageSize;
        // 检查开始索引是否超出范围
        if (beginIndex >= totalSize) {
            return Collections.emptyList();
        }
        // 计算结束索引，确保不超过总大小
        int endIndex = Math.min(beginIndex + pageSize, totalSize);
        return result.subList(beginIndex, endIndex);
    }

    private String getHeaderField(String headerType) {
        switch (headerType) {
            case "1":
                return "issueTitle";
            case "2":
                return "issueId";
            case "3":
                return "type";
            case "4":
                return "score";
            case "5":
                return "software";
            case "6":
                return "sourceType";
            case "7":
                return "failMsg";
            case "8":
                return "operations";
            case "9":
                return "sourceCodeTestName";
            default:
                return null;
        }
    }

    /**
     * 多架构发布-查询cve&bugfix列表
     *
     * @param manyFrameworkCveAndBugfixModel 查询参数
     * @return MultiResponse
     */
    @Override
    public MultiResponse queryCveAndBugfix(ManyFrameworkCveAndBugfixModel manyFrameworkCveAndBugfixModel,
        String userId) {
        String manyFrameworkReviewId = manyFrameworkCveAndBugfixModel.getManyFrameworkReviewId();

        Criteria criteria = new Criteria();
        List<String> manyFrameworkReviewIdList = Arrays.asList(manyFrameworkReviewId.split(","));
        if (manyFrameworkReviewIdList.size() > 10) {
            return new MultiResponse().code(400).message("评审单数量过多");
        }
        criteria.and("manyFrameworkReviewId").in(Arrays.asList(manyFrameworkReviewId.split(",")));
        criteria.and("isDelete").is(0);
        criteria.and("operations").is("accept");
        addCriteriaIfNotBlank(criteria, "issueTitle", manyFrameworkCveAndBugfixModel.getIssueTitle());
        addCriteriaIfNotBlank(criteria, "issueId", manyFrameworkCveAndBugfixModel.getIssueId());
        addCriteriaIfNotBlank(criteria, "type", manyFrameworkCveAndBugfixModel.getType());
        addCriteriaIfNotBlank(criteria, "score", manyFrameworkCveAndBugfixModel.getScore());
        addCriteriaIfNotBlank(criteria, "software", manyFrameworkCveAndBugfixModel.getSoftware());
        addCriteriaIfNotBlank(criteria, "sourceType", manyFrameworkCveAndBugfixModel.getSourceType());
        addCriteriaIfNotBlank(criteria, "failMsg", manyFrameworkCveAndBugfixModel.getFailMsg());
        addCriteriaIfNotBlank(criteria, "operations", manyFrameworkCveAndBugfixModel.getOperations());
        addCriteriaIfNotBlank(criteria, "sourceCodeTestName", manyFrameworkCveAndBugfixModel.getSourceCodeTestName());

        Query query = new Query();
        query.addCriteria(criteria);
        long totalNumber = manyFrameworkReleaseOperation.queryCveAndBugfixHeaderCount(query);
        if (manyFrameworkCveAndBugfixModel.getCurrentPage() != null
            && manyFrameworkCveAndBugfixModel.getPageSize() != null) {
            int skipCount = (manyFrameworkCveAndBugfixModel.getCurrentPage() - 1)
                * manyFrameworkCveAndBugfixModel.getPageSize();
            query.skip(skipCount).limit(manyFrameworkCveAndBugfixModel.getPageSize());
        }

        List<ManyFrameworkCveAndBugfixModel> cveAndBugfixModelList
            = manyFrameworkReleaseOperation.queryCveAndBugfixHeader(query);
        Map<String, Object> result = new HashMap<>();
        result.put("totalNumber", totalNumber);
        result.put("list", cveAndBugfixModelList);
        return new MultiResponse().code(200).message("success").result(result);
    }

    private void addCriteriaIfNotBlank(Criteria criteria, String fieldName, String value) {
        if (StringUtils.isNotBlank(value)) {
            criteria.and(fieldName).in(Arrays.asList(value.split(",")));
        }
    }

    /**
     * 多架构发布-导入测试repo
     *
     * @param manyFrameworkJenkinsQuery 参数
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse operateTestingRepo(ManyFrameworkJenkinsQuery manyFrameworkJenkinsQuery, String userId) {
        String manyFrameworkReviewId = manyFrameworkJenkinsQuery.getManyFrameworkReviewId();
        ManyFrameworkReviewsModel reviewInfo = manyFrameworkReleaseOperation.queryManyFrameworkReviewsById(
            manyFrameworkReviewId);
        if (!userId.equals(reviewInfo.getCreatorId())) {
            return new MultiResponse().code(400).message("Modification failed, no permission");
        }

        if (StringUtils.isBlank(manyFrameworkJenkinsQuery.getAction()) || !OperateRepoAction.getOperateRepoActionList()
            .contains(manyFrameworkJenkinsQuery.getAction())) {
            return new MultiResponse().code(400).message("请选择操作类型");
        }
        List<ManyFrameworkTestingRepoModel> testRepos
            = manyFrameworkReleaseOperation.queryTestingRepoInfoByReviewIdAndType(manyFrameworkReviewId, null);
        if (OperateRepoAction.DELETE.equals(manyFrameworkJenkinsQuery.getAction()) && CollectionUtils.isEmpty(
            testRepos)) {
            return new MultiResponse().code(400).message("请先添加测试repo");
        }
        // 执行中 不继续执行
        ManyFrameworkReviewsStatusModel jobExecStatus = manyFrameworkReleaseOperation.queryManyFrameworkReviewsStatus(
            manyFrameworkJenkinsQuery.getManyFrameworkReviewId());
        if (JobStatus.EXECUTING.equals(jobExecStatus.getCreateOrUpdateRepo())) {
            return new MultiResponse().message("success").code(200).result(jobExecStatus.getCreateOrUpdateRepo());
        }
        List<String> softwareList = manyFrameworkReleaseOperation.querySoftwareListById(
            manyFrameworkJenkinsQuery.getIds(), manyFrameworkJenkinsQuery.getManyFrameworkReviewId());
        if (CollectionUtils.isEmpty(softwareList)) {
            return new MultiResponse().code(400).message("请选择需要操作的、已接受的cve或bugfix");
        }
        // 更新jenkins job执行状态为执行中
        manyFrameworkReleaseOperation.updateJenkinsJobExecStatus(manyFrameworkReviewId, "createOrUpdateRepo",
            JobStatus.EXECUTING);
        CompletableFuture.runAsync(() -> {
            try {
                // 匹配仓库名与源码包名称不一致的名称,返回源码包名
                Set<String> sourceCodeSet = openeulerjenkinsDelegateImpl.getSourceCodeSet(softwareList);
                // 区分出everything还是epol的软件包-本次
                Map<String, String> softWareTypeMap = openeulerjenkinsDelegateImpl.getSoftWareTypeMap(
                    reviewInfo.getVersionNum(), sourceCodeSet);

                // 获取操作类型
                Map<String, String> actionMap = getAction(manyFrameworkJenkinsQuery, softWareTypeMap, softwareList,
                    reviewInfo.getVersionNum());
                String actionStandard = actionMap.get("actionStandard");
                String actionEpol = actionMap.get("actionEpol");

                // 触发工程Jenkins
                Map<String, String> map = triggerJenkins(manyFrameworkJenkinsQuery.getAction(), actionStandard,
                    actionEpol, reviewInfo.getReviewName(), softWareTypeMap);

                // 更新jenkins job执行状态
                manyFrameworkReleaseOperation.updateJenkinsJobExecStatus(manyFrameworkReviewId, "createOrUpdateRepo",
                    JobStatus.EXECUTE_SUCCESS);
                // 保存记录
                manyFrameworkReleaseOperation.saveManyFrameworkReviewHistory(
                    manyFrameworkJenkinsQuery.getManyFrameworkReviewId(), map.get("content"), userId,
                    JobStatus.EXECUTE_SUCCESS);

                // 处理repo结果
                updateRepoResult(map, manyFrameworkJenkinsQuery.getAction(), actionStandard, actionEpol,
                    manyFrameworkReviewId, softwareList);
            } catch (BusinessException e) {
                // 更新jenkins job执行状态
                manyFrameworkReleaseOperation.updateJenkinsJobExecStatus(manyFrameworkReviewId, "createOrUpdateRepo",
                    JobStatus.EXECUTE_FAILED);
                // 保存记录
                manyFrameworkReleaseOperation.saveManyFrameworkReviewHistory(
                    manyFrameworkJenkinsQuery.getManyFrameworkReviewId(), "操作测试repo", userId,
                    JobStatus.EXECUTE_FAILED);
            }
        });

        return new MultiResponse().code(200).message("success").result(JobStatus.EXECUTING);
    }

    public void updateRepoResult(Map<String, String> map, String action, String actionStandard, String actionEpol,
        String manyFrameworkReviewId, List<String> softwareList) {
        if (OperateRepoAction.CREATE_OR_UPDATE.equals(action)) {
            if (OperateRepoAction.CREATE.equals(actionStandard)) {
                // 保存测试repo信息
                ManyFrameworkTestingRepoModel testRepoModel = getTestingRepo(map, "standard", manyFrameworkReviewId);
                if (!ObjectUtils.isEmpty(testRepoModel)) {
                    manyFrameworkReleaseOperation.deleteTestingRepoInfoByType(manyFrameworkReviewId, "standard");
                    manyFrameworkReleaseOperation.insertTestingRepoInfo(testRepoModel);
                }
            }
            if (OperateRepoAction.CREATE.equals(actionEpol)) {
                // 保存测试repo信息
                ManyFrameworkTestingRepoModel testRepoModel = getTestingRepo(map, "epol", manyFrameworkReviewId);
                if (!ObjectUtils.isEmpty(testRepoModel)) {
                    manyFrameworkReleaseOperation.deleteTestingRepoInfoByType(manyFrameworkReviewId, "epol");
                    manyFrameworkReleaseOperation.insertTestingRepoInfo(testRepoModel);
                }
            }
        }
        if (OperateRepoAction.DELETE.equals(action)) {
            // 删除pkglist包下的cve/bugfix
            manyFrameworkReleaseOperation.deleteCveAndBugfixByPkgList(softwareList, manyFrameworkReviewId);
            if (OperateRepoAction.DEL_UPDATE_DIR.equals(actionStandard)) {
                // del_update_dir：删除对应repo_type和repo_url
                manyFrameworkReleaseOperation.deleteTestingRepoInfoByType(manyFrameworkReviewId, "standard");
            }
            if (OperateRepoAction.DEL_UPDATE_DIR.equals(actionEpol)) {
                // del_update_dir：删除对应repo_type和repo_url
                manyFrameworkReleaseOperation.deleteTestingRepoInfoByType(manyFrameworkReviewId, "epol");
            }
            if (OperateRepoAction.DEL_UPDATE_DIR.equals(actionStandard) && OperateRepoAction.DEL_UPDATE_DIR.equals(
                actionEpol)) {
                // 重置jenkins任务状态
                initJenkinsJobExecStatus(manyFrameworkReviewId);
            }
        }
    }

    private ManyFrameworkTestingRepoModel getTestingRepo(Map<String, String> map, String repoType,
        String manyFrameworkReviewId) {
        if (map.containsKey(repoType) && StringUtils.isNotBlank(map.get(repoType))) {
            ManyFrameworkTestingRepoModel repoModel = new ManyFrameworkTestingRepoModel();
            repoModel.setRepoType(repoType);
            repoModel.setRepoUrl(map.get(repoType));
            repoModel.setManyFrameworkReviewId(manyFrameworkReviewId);
            repoModel.setIsDelete(0);
            return repoModel;
        }
        return null;
    }

    // 获取操作测试repo源操作类型
    public Map<String, String> getAction(ManyFrameworkJenkinsQuery manyFrameworkJenkinsQuery,
        Map<String, String> softWareTypeMap, List<String> softwareList, String versionNumSub) throws BusinessException {
        Map<String, String> actionMap = new HashMap<>();
        String actionStandard = null;
        String actionEpol = null;
        String primaryAction = manyFrameworkJenkinsQuery.getAction();
        String manyFrameworkReviewId = manyFrameworkJenkinsQuery.getManyFrameworkReviewId();
        if (OperateRepoAction.CREATE_OR_UPDATE.equals(primaryAction)) {
            List<ManyFrameworkTestingRepoModel> repoInfoStandard
                = manyFrameworkReleaseOperation.queryTestingRepoInfoByReviewIdAndType(manyFrameworkReviewId,
                "standard");
            actionStandard = (!CollectionUtils.isEmpty(repoInfoStandard))
                ? OperateRepoAction.UPDATE
                : OperateRepoAction.CREATE;
            List<ManyFrameworkTestingRepoModel> repoInfoEpol
                = manyFrameworkReleaseOperation.queryTestingRepoInfoByReviewIdAndType(manyFrameworkReviewId, "epol");
            actionEpol = (!CollectionUtils.isEmpty(repoInfoEpol)) ? OperateRepoAction.UPDATE : OperateRepoAction.CREATE;
        } else if (OperateRepoAction.DELETE.equals(primaryAction)) {
            List<String> softwareAllList = manyFrameworkReleaseOperation.querySoftwareListById(null,
                manyFrameworkJenkinsQuery.getManyFrameworkReviewId());
            boolean isEqual = new HashSet<>(softwareList).equals(new HashSet<>(softwareAllList));
            Map<String, String> softWareTypeAllMap;
            if (isEqual) {
                softWareTypeAllMap = softWareTypeMap;
            } else {
                // 匹配仓库名与源码包名称不一致的名称,返回源码包名-全部
                Set<String> sourceCodeAllSet = openeulerjenkinsDelegateImpl.getSourceCodeSet(softwareAllList);
                // 区分出everything还是epol的软件包-全部
                softWareTypeAllMap = openeulerjenkinsDelegateImpl.getSoftWareTypeMap(versionNumSub, sourceCodeAllSet);
            }
            // standard
            // 查询所有standard软件包
            Set<String> softwareStandardAllSet = null;
            if (softWareTypeAllMap.containsKey("everythingSetString") && StringUtils.isNotBlank(
                softWareTypeAllMap.get("everythingSetString"))) {
                List<String> pkgStandardList = Arrays.asList(softWareTypeAllMap.get("everythingSetString").split(","));
                softwareStandardAllSet = new HashSet<>(pkgStandardList);
            }
            // 查询本次standard软件包
            Set<String> softwareStandardSet = null;
            if (softWareTypeMap.containsKey("everythingSetString") && StringUtils.isNotBlank(
                softWareTypeMap.get("everythingSetString"))) {
                List<String> pkgStandardList = Arrays.asList(softWareTypeMap.get("everythingSetString").split(","));
                softwareStandardSet = new HashSet<>(pkgStandardList);
            }
            if (!CollectionUtils.isEmpty(softwareStandardSet) && !CollectionUtils.isEmpty(softwareStandardAllSet)
                && softwareStandardAllSet.containsAll(softwareStandardSet) && softwareStandardSet.containsAll(
                softwareStandardAllSet)) {
                actionStandard = OperateRepoAction.DEL_UPDATE_DIR;
            } else if (CollectionUtils.isEmpty(softwareStandardAllSet) && CollectionUtils.isEmpty(
                softwareStandardSet)) {
                actionStandard = OperateRepoAction.DEL_UPDATE_DIR;
            } else {
                actionStandard = OperateRepoAction.DEL_PKG_RPM;
            }

            // epol
            // 查询所有epol软件包
            Set<String> softwareEpolAllSet = null;
            if (softWareTypeAllMap.containsKey("epolSetString") && StringUtils.isNotBlank(
                softWareTypeAllMap.get("epolSetString"))) {
                List<String> pkgEpolList = Arrays.asList(softWareTypeAllMap.get("epolSetString").split(","));
                // 匹配仓库名与源码包名称不一致的名称,返回仓库名
                softwareEpolAllSet = new HashSet<>(pkgEpolList);
            }
            // 查询本次epol软件包
            Set<String> softwareEpolSet = null;
            if (softWareTypeMap.containsKey("epolSetString") && StringUtils.isNotBlank(
                softWareTypeMap.get("epolSetString"))) {
                List<String> pkgEpolList = Arrays.asList(softWareTypeMap.get("epolSetString").split(","));
                // 匹配仓库名与源码包名称不一致的名称,返回仓库名
                softwareEpolSet = new HashSet<>(pkgEpolList);
            }
            if (!CollectionUtils.isEmpty(softwareEpolSet) && !CollectionUtils.isEmpty(softwareEpolAllSet)
                && new HashSet<>(softwareEpolAllSet).containsAll(softwareEpolSet) && new HashSet<>(
                softwareEpolSet).containsAll(softwareEpolAllSet)) {
                actionEpol = OperateRepoAction.DEL_UPDATE_DIR;
            } else if (CollectionUtils.isEmpty(softwareEpolSet) && CollectionUtils.isEmpty(softwareEpolAllSet)) {
                actionEpol = OperateRepoAction.DEL_UPDATE_DIR;
            } else {
                actionEpol = OperateRepoAction.DEL_PKG_RPM;
            }
        }
        if (StringUtils.isBlank(actionStandard)) {
            throw new BusinessException("不支持的操作类型", 400);
        }
        if (StringUtils.isBlank(actionEpol)) {
            throw new BusinessException("不支持的操作类型", 400);
        }
        actionMap.put("actionStandard", actionStandard);
        actionMap.put("actionEpol", actionEpol);
        return actionMap;
    }

    // 触发工程Jenkins
    public Map<String, String> triggerJenkins(String action, String actionStandard, String actionEpol,
        String reviewName, Map<String, String> softWareTypeMap) throws BusinessException {
        Map<String, String> resultMap = new HashMap<>();
        StringBuilder content = new StringBuilder();

        // 处理版本号
        String[] parts = reviewName.split("_");
        String versionNumSub = parts[0]; // openEuler-24.03-LTS
        String versionNumFramework = parts[1]; // loongarch
        String datePart = new SimpleDateFormat("yyyyMMdd").format(new Date());
        // 格式化新日期为所需格式 "update_20220101"
        String formattedDate = "update_" + datePart;

        // 触发工程Jenkins
        if (softWareTypeMap.containsKey("everythingSetString") && StringUtils.isNotBlank(
            softWareTypeMap.get("everythingSetString"))) {
            String everythingSetString = softWareTypeMap.get("everythingSetString");
            // 将源码包名转化为仓库名
            String softwareString = openeulerjenkinsDelegateImpl.getSoftwareSet(everythingSetString);
            content.append("测试repo操作类型:")
                .append(actionStandard)
                .append("，包含standard软件包:")
                .append(softwareString);
            String softwareStringReplace = softwareString.replace("kernel", "kernel:kernel");
            String jenkinsUrl = this.buildJenkinsUrl(actionStandard, versionNumSub, formattedDate, "standard",
                softwareStringReplace, versionNumFramework);
            openeulerjenkinsDelegateImpl.executeJenkinsJob(jenkinsUrl);
            this.handleJenkinsJobResult(resultMap, "standard", versionNumSub, formattedDate, action,
                versionNumFramework);
        }
        if (softWareTypeMap.containsKey("epolSetString") && StringUtils.isNotBlank(
            softWareTypeMap.get("epolSetString"))) {
            String epolSetString = softWareTypeMap.get("epolSetString");
            // 将源码包名转化为仓库名
            String softwareString = openeulerjenkinsDelegateImpl.getSoftwareSet(epolSetString);
            content.append("；测试repo操作类型:").append(actionEpol).append("，包含epol软件包:").append(softwareString);
            String softwareStringReplace = softwareString.replace("kernel", "kernel:kernel");
            String jenkinsUrl = this.buildJenkinsUrl(actionEpol, versionNumSub, formattedDate, "EPOL-main",
                softwareStringReplace, versionNumFramework);
            openeulerjenkinsDelegateImpl.executeJenkinsJob(jenkinsUrl);
            this.handleJenkinsJobResult(resultMap, "epol", versionNumSub, formattedDate, action, versionNumFramework);
        }
        if (softWareTypeMap.containsKey("othersSetString") && StringUtils.isNotBlank(
            softWareTypeMap.get("othersSetString"))) {
            String othersSetString = softWareTypeMap.get("othersSetString");
            // 将源码包名转化为仓库名
            String softwareString = openeulerjenkinsDelegateImpl.getSoftwareSet(othersSetString);
            content.append("；查询异常软件包:").append(softwareString);
        }
        resultMap.put("content", content.toString());
        return resultMap;
    }

    /**
     * 构建Jenkins URL
     *
     * @param action 操作类型
     * @param versionNumSub 版本号
     * @param formattedDate 格式化日期
     * @param packageFamily 包类型
     * @param pkgnamelist 包名列表
     * @param versionNumFramework 架构类型
     * @return Jenkins URL
     */
    private String buildJenkinsUrl(String action, String versionNumSub, String formattedDate, String packageFamily,
        String pkgnamelist, String versionNumFramework) {
        JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName(
            "operate-repo-many-framework-jenkins");

        String jenkinsNewUrl = jenkinsJobConfig.getJenkinsUrl()
            .replace("openeulerjenkins.osinfra.cn", "ci.openeuler.openatom.cn");

        String jenkinsUrl = jenkinsNewUrl + "buildWithParameters?token=" + SecurityManagerUtil.decrypt(
            jenkinsJobConfig.getTokenName()) + "&action=" + action + "&update_dir=" + formattedDate;

        String projectPrefix = packageFamily.equals("standard")
            ? versionNumSub + ":everything"
            : versionNumSub + ":epol";

        jenkinsUrl += "&project=" + projectPrefix + "&architecture=" + versionNumFramework + "64";

        if (!"release".equals(action)) {
            jenkinsUrl += "&pkgnamelist=" + pkgnamelist;
        }

        return jenkinsUrl;
    }

    public void handleJenkinsJobResult(Map<String, String> resultMap, String key, String versionNumSub,
        String formattedDate, String action, String versionNumFramework) {
        // repo地址前缀
        JenkinsJobConfig jenkinsJobConfigOperate = openEulerJenkinsOperation.queryJobConfigByJobName(
            "operate-repo-url-prefix");
        JenkinsJobConfig jenkinsJobConfigRelease = openEulerJenkinsOperation.queryJobConfigByJobName(
            "release-repo-url-prefix");
        List<String> operateRepoActionList = OperateRepoAction.getOperateRepoActionList();
        if (operateRepoActionList.contains(action)) {
            if ("standard".equals(key)) {
                resultMap.put("standard",
                    jenkinsJobConfigOperate.getJenkinsUrl() + versionNumSub + "/" + formattedDate + "_"
                        + versionNumFramework + "64/");
            } else if ("epol".equals(key)) {
                resultMap.put("epol",
                    jenkinsJobConfigOperate.getJenkinsUrl() + versionNumSub + "/EPOL/" + formattedDate + "_"
                        + versionNumFramework + "64/" + "/main/");
            }
        } else {
            if ("standard".equals(key)) {
                resultMap.put("standard", jenkinsJobConfigRelease.getJenkinsUrl() + versionNumSub + "/update");
            } else if ("epol".equals(key)) {
                resultMap.put("epol", jenkinsJobConfigRelease.getJenkinsUrl() + versionNumSub + "/EPOL/update/main");
            }
        }
    }

    /**
     * 多架构发布-更新转测源码包
     *
     * @param manyFrameworkReviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse updateSourceCode(String manyFrameworkReviewId, String userId) {
        ManyFrameworkReviewsModel reviewInfo = manyFrameworkReleaseOperation.queryManyFrameworkReviewsById(
            manyFrameworkReviewId);
        if (!userId.equals(reviewInfo.getCreatorId())) {
            return new MultiResponse().code(400).message("Modification failed, no permission");
        }
        // 操作测试repo未执行成功 不继续执行
        ManyFrameworkReviewsStatusModel jobExecStatus = manyFrameworkReleaseOperation.queryManyFrameworkReviewsStatus(
            manyFrameworkReviewId);
        if (!JobStatus.EXECUTE_SUCCESS.equals(jobExecStatus.getCreateOrUpdateRepo())) {
            return new MultiResponse().code(400)
                .message("测试repo操作未执行成功，请等待测试repo操作执行成功后再进行操作");
        }
        // rpm源码包
        List<ManyFrameworkTestingRepoModel> testingRepoModelList
            = manyFrameworkReleaseOperation.queryTestingRepoInfoByReviewIdAndType(manyFrameworkReviewId, null);
        List<String> publishFileList = new ArrayList<>();
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(testingRepoModelList)) {
            JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName(
                "operate-repo-url-prefix");
            for (ManyFrameworkTestingRepoModel testingRepoModel : testingRepoModelList) {
                if (StringUtils.isNotBlank(testingRepoModel.getRepoUrl())) {
                    String url = testingRepoModel.getRepoUrl() + reviewInfo.getManyFrameworkTypeName() + "64/Packages/";
                    if (url.contains(jenkinsJobConfig.getJenkinsUrl())) {
                        url = url.replace(jenkinsJobConfig.getJenkinsUrl(), jenkinsJobConfig.getJenkinsMateUrl());
                    }
                    List<String> publishFiles = FileFromRepoUtil.getFilesByUrl(url);
                    publishFileList.addAll(publishFiles);
                }
            }
        }

        List<ManyFrameworkCveAndBugfixModel> cveAndBugfixModelList
            = manyFrameworkReleaseOperation.queryManyFrameworkCveAndBugfixModel(manyFrameworkReviewId);
        for (ManyFrameworkCveAndBugfixModel cveAndBugfixModel : cveAndBugfixModelList) {
            String software = cveAndBugfixModel.getSoftware();
            if (StringUtils.isNotBlank(software)) {
                String sourceCode = platformReleaseOperation.querySourceCodeBySoftware(software);
                if (StringUtils.isNotBlank(sourceCode)) {
                    software = sourceCode;
                }
                String finalSoftware = software;
                String sourceCodeTestName = publishFileList.stream()
                    .filter(publishFile -> publishFile.replace(".rpm", "").contains(finalSoftware))
                    .findFirst() // 获取第一个匹配的文件名
                    .orElse(""); // 如果没有找到匹配的文件名，返回空字符串
                if (StringUtils.isNotBlank(sourceCodeTestName)) {
                    manyFrameworkReleaseOperation.updateSourceCode(cveAndBugfixModel.getId(), sourceCodeTestName);
                }
            }
        }

        return new MultiResponse().code(200).message("success");
    }

    /**
     * 多架构发布-发布决策
     *
     * @param releaseDecisionQuery 参数
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse releaseDecision(ReleaseDecisionQuery releaseDecisionQuery, String userId) {
        String manyFrameworkReviewId = releaseDecisionQuery.getManyFrameworkReviewId();
        ManyFrameworkReviewsModel reviewInfo = manyFrameworkReleaseOperation.queryManyFrameworkReviewsById(
            manyFrameworkReviewId);
        if (!userId.equals(reviewInfo.getDecisionMakerId())) {
            return new MultiResponse().code(400).message("Modification failed, no permission");
        }
        ManyFrameworkReviewsStatusModel jobExecStatus = manyFrameworkReleaseOperation.queryManyFrameworkReviewsStatus(
            manyFrameworkReviewId);
        // 导入测试repo未执行成功 不继续执行
        if (!JobStatus.EXECUTE_SUCCESS.equals(jobExecStatus.getCreateOrUpdateRepo())) {
            return new MultiResponse().code(400)
                .message("导入测试repo未执行成功，请等待导入测试repo执行成功后再进行操作");
        }
        // 发布决策已执行成功 不继续执行
        if (JobStatus.EXECUTE_SUCCESS.equals(jobExecStatus.getReleaseDecisionStatus())) {
            return new MultiResponse().code(400).message("发布决策已执行成功，请勿重复执行");
        }
        String decisionStatus = releaseDecisionQuery.getDecisionStatus();
        String decisionContent = releaseDecisionQuery.getDecisionContent();
        if (!"通过".equals(decisionStatus) && !"驳回".equals(decisionStatus)) {
            return new MultiResponse().code(400).message("不支持的评审类型");
        }
        if (StringUtils.isBlank(decisionContent)) {
            return new MultiResponse().code(400).message("请填写评审意见");
        }

        Query queryCheck = Query.query(Criteria.where("_id").is(manyFrameworkReviewId));
        Update update = new Update().set("decisionStatus", decisionStatus).set("decisionContent", decisionContent);
        manyFrameworkReleaseOperation.updateReviewInfo(queryCheck, update);
        manyFrameworkReleaseOperation.updateJenkinsJobExecStatus(manyFrameworkReviewId, "releaseDecisionStatus",
            "通过".equals(decisionStatus) ? JobStatus.EXECUTE_SUCCESS : JobStatus.EXECUTE_FAILED);

        return new MultiResponse().code(200).message("success");
    }

    /**
     * 发布软件包
     *
     * @param manyFrameworkReviewId
     * @param userId
     * @return
     */
    @Override
    public MultiResponse releaseSoftware(String manyFrameworkReviewId, String userId) {
        ManyFrameworkReviewsModel reviewInfo = manyFrameworkReleaseOperation.queryManyFrameworkReviewsById(
            manyFrameworkReviewId);
        if (!userId.equals(reviewInfo.getCreatorId())) {
            return new MultiResponse().code(400).message("Modification failed, no permission");
        }
        ManyFrameworkReviewsStatusModel jobExecStatus = manyFrameworkReleaseOperation.queryManyFrameworkReviewsStatus(
            manyFrameworkReviewId);
        // 发布决策未执行成功 不继续执行
        if (!JobStatus.EXECUTE_SUCCESS.equals(jobExecStatus.getReleaseDecisionStatus())) {
            return new MultiResponse().code(400).message("发布决策未执行成功，请等待发布决策执行成功后再进行操作");
        }
        // 执行中 不继续执行
        if (JobStatus.EXECUTING.equals(jobExecStatus.getReleaseSoftwareResult())) {
            return new MultiResponse().message("success").code(200).result(jobExecStatus.getReleaseSoftwareResult());
        }
        List<String> softwareList = manyFrameworkReleaseOperation.querySoftwareListById(null, manyFrameworkReviewId);
        if (CollectionUtils.isEmpty(softwareList)) {
            return new MultiResponse().code(400).message("没有可发布的软件包");
        }
        // 更新jenkins job执行状态为执行中
        manyFrameworkReleaseOperation.updateJenkinsJobExecStatus(manyFrameworkReviewId, "releaseSoftwareResult",
            JobStatus.EXECUTING);

        CompletableFuture.runAsync(() -> {
            try {
                // 查询repo信息
                List<ManyFrameworkTestingRepoModel> repoInfoEpol
                    = manyFrameworkReleaseOperation.queryTestingRepoInfoByReviewIdAndType(manyFrameworkReviewId,
                    "epol");
                String actionStandard = ("prod".equals(environment)) ? "release" : "update";
                String actionEpol = (org.apache.commons.collections4.CollectionUtils.isEmpty(repoInfoEpol))
                    ? null
                    : actionStandard;

                // 触发工程Jenkins
                Map<String, String> map = triggerReleaseJenkins("release", actionStandard, actionEpol,
                    reviewInfo.getReviewName());
                // 更新jenkins job执行状态
                manyFrameworkReleaseOperation.updateJenkinsJobExecStatus(manyFrameworkReviewId, "releaseSoftwareResult",
                    JobStatus.EXECUTE_SUCCESS);
                // 保存记录
                manyFrameworkReleaseOperation.saveManyFrameworkReviewHistory(manyFrameworkReviewId, map.get("content"),
                    userId, JobStatus.EXECUTE_SUCCESS);
                // 处理结果
                updateReleaseResult(map, manyFrameworkReviewId);
            } catch (BusinessException e) {
                // 更新jenkins job执行状态
                manyFrameworkReleaseOperation.updateJenkinsJobExecStatus(manyFrameworkReviewId, "releaseSoftwareResult",
                    JobStatus.EXECUTE_FAILED);
                // 保存记录
                manyFrameworkReleaseOperation.saveManyFrameworkReviewHistory(manyFrameworkReviewId, "发布软件包",
                    userId, JobStatus.EXECUTE_FAILED);
            }
        });
        return new MultiResponse().code(200).message("success").result(JobStatus.EXECUTING);
    }

    // 触发工程Jenkins
    public Map<String, String> triggerReleaseJenkins(String action, String actionStandard, String actionEpol,
        String reviewName) throws BusinessException {
        Map<String, String> resultMap = new HashMap<>();
        StringBuilder content = new StringBuilder();

        // 处理版本号
        String[] parts = reviewName.split("_");
        String versionNumSub = parts[0]; // openEuler-24.03-LTS
        String versionNumFramework = parts[1]; // loongarch
        String datePart = new SimpleDateFormat("yyyyMMdd").format(new Date());
        // 格式化新日期为所需格式 "update_20220101"
        String formattedDate = "update_" + datePart;

        // 触发工程Jenkins
        if (StringUtils.isNotBlank(actionStandard)) {
            content.append("测试repo操作类型:").append(actionStandard);
            String jenkinsUrl = this.buildJenkinsUrl(actionStandard, versionNumSub, formattedDate, "standard", null,
                versionNumFramework);
            openeulerjenkinsDelegateImpl.executeJenkinsJob(jenkinsUrl);
            this.handleJenkinsJobResult(resultMap, "standard", versionNumSub, formattedDate, action,
                versionNumFramework);
        }
        if (StringUtils.isNotBlank(actionEpol)) {
            content.append("；测试repo操作类型:").append(actionEpol);
            String jenkinsUrl = this.buildJenkinsUrl(actionEpol, versionNumSub, formattedDate, "EPOL-main", null,
                versionNumFramework);
            openeulerjenkinsDelegateImpl.executeJenkinsJob(jenkinsUrl);
            this.handleJenkinsJobResult(resultMap, "epol", versionNumSub, formattedDate, action, versionNumFramework);
        }
        resultMap.put("content", content.toString());
        return resultMap;
    }

    public void updateReleaseResult(Map<String, String> map, String manyFrameworkReviewId) {
        Map<String, String> warehouseAddressMap = new HashMap<>();
        // 遍历map，只添加key为"standard"或"epol"的数据
        map.forEach((key, value) -> {
            if (("standard".equals(key) || "epol".equals(key)) && StringUtils.isNotBlank(value)) {
                warehouseAddressMap.put(key, value);
            }
        });
        //更新发布详情状态
        Query queryCheck = Query.query(Criteria.where("_id").is(manyFrameworkReviewId));
        Update update = new Update().set("warehouseAddress", JSON.toJSONString(warehouseAddressMap));
        manyFrameworkReleaseOperation.updateReviewInfo(queryCheck, update);
    }

    /**
     * 多架构发布-发布公告
     *
     * @param manyFrameworkReviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse releaseSafeNotice(String manyFrameworkReviewId, String userId) {
        ManyFrameworkReviewsModel reviewInfo = manyFrameworkReleaseOperation.queryManyFrameworkReviewsById(
            manyFrameworkReviewId);
        if (!userId.equals(reviewInfo.getCreatorId())) {
            return new MultiResponse().code(400).message("Modification failed, no permission");
        }
        ManyFrameworkReviewsStatusModel jobExecStatus = manyFrameworkReleaseOperation.queryManyFrameworkReviewsStatus(
            manyFrameworkReviewId);
        // 执行中 不继续执行
        if (JobStatus.EXECUTING.equals(jobExecStatus.getReleaseSafeNoticeResult())) {
            return new MultiResponse().message("success").code(200).result(jobExecStatus.getReleaseSafeNoticeResult());
        }
        // 获取测试repo源地址
        List<ManyFrameworkTestingRepoModel> repoModelList
            = manyFrameworkReleaseOperation.queryTestingRepoInfoByReviewIdAndType(manyFrameworkReviewId, "standard");
        if (CollectionUtils.isEmpty(repoModelList)) {
            return new MultiResponse().code(400).message("暂无测试repo源地址");
        }
        ManyFrameworkTestingRepoModel testRepo = repoModelList.get(0);
        Pattern pattern = SundryConstantName.REPO_URL_UPDATE;
        Matcher matcher1 = pattern.matcher(testRepo.getRepoUrl());
        String dir;
        if (matcher1.find()) {
            dir = matcher1.group();
        } else {
            return new MultiResponse().code(400).message("测试repo源地址解析错误");
        }
        // 获取公告发布日期
        List<ManyFrameworkCveAndBugfixModel> cveAndBugfixModels
            = manyFrameworkReleaseOperation.queryManyFrameworkCveAndBugfixModel(manyFrameworkReviewId);
        if (CollectionUtils.isEmpty(cveAndBugfixModels)) {
            return new MultiResponse().code(400).message("暂无cve&bugfix数据");
        }
        Set<String> reviewIdList = cveAndBugfixModels.stream()
            .map(ManyFrameworkCveAndBugfixModel::getReviewId)
            .collect(Collectors.toSet());
        List<ReviewHistoryModel> reviewHistoryList = manyFrameworkReleaseOperation.getReviewHistory(reviewIdList);
        if (CollectionUtils.isEmpty(reviewHistoryList)) {
            return new MultiResponse().code(400).message("暂无公告发布日期");
        }
        Set<String> dateSet = reviewHistoryList.stream()
            .map(ReviewHistoryModel::getOperateTime)
            .map(operateTime -> operateTime.substring(0, 10))
            .collect(Collectors.toSet());
        String date = String.join(",", dateSet);

        try {
            //触发cve发布公告
            this.triggerReleaseCveSecurityBulletin(dir, reviewInfo.getVersionNum(), date);
            String content = "执行发布公告，包含公告发布日期：" + date;
            updateReleaseCveSafeNoticeResult(manyFrameworkReviewId, JobStatus.EXECUTE_SUCCESS, userId, content);
            return new MultiResponse().message("success").code(200).result(JobStatus.EXECUTE_SUCCESS);
        } catch (Exception e) {
            updateReleaseCveSafeNoticeResult(manyFrameworkReviewId, JobStatus.EXECUTE_FAILED, userId, "执行发布公告");
            return new MultiResponse().message("fail").code(500).result(JobStatus.EXECUTE_FAILED);
        }
    }

    private void updateReleaseCveSafeNoticeResult(String manyFrameworkReviewId, String status, String userId,
        String content) {
        // 发布公告地址
        Map<String, Object> releaseSafeNoticeAddressMap = new HashMap();
        JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName(
            "release-email-url-prefix");
        releaseSafeNoticeAddressMap.put("cve", jenkinsJobConfig.getJenkinsUrl() + "zh/security/security-bulletins/");
        releaseSafeNoticeAddressMap.put("bugfix", jenkinsJobConfig.getJenkinsUrl() + "zh/security/bug-bulletins/");
        manyFrameworkReleaseOperation.updateReleaseSafeNoticeResultDetails(manyFrameworkReviewId,
            JSON.toJSONString(releaseSafeNoticeAddressMap));
        // 更新生成公告结果
        manyFrameworkReleaseOperation.updateJenkinsJobExecStatus(manyFrameworkReviewId, "releaseSafeNoticeResult",
            status);
        // 记录操作历史
        manyFrameworkReleaseOperation.saveManyFrameworkReviewHistory(manyFrameworkReviewId, content, userId, status);
    }

    // 触发cve发布安全公告
    public void triggerReleaseCveSecurityBulletin(String dir, String version, String date)
        throws BusinessException, IOException {
        JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName(
            "trigger-many-framework-release-cve-security-bulletin");
        Map<String, String> requestBodyMap = new HashMap<>();
        requestBodyMap.put("username", jenkinsJobConfig.getJenkinsMateUrl());
        requestBodyMap.put("password", SecurityManagerUtil.decrypt(jenkinsJobConfig.getTokenName()));
        requestBodyMap.put("dir", dir);
        requestBodyMap.put("version", version);
        requestBodyMap.put("date", date);
        try (Response response = HttpRequestUtil.postResponse(jenkinsJobConfig.getJenkinsUrl(), requestBodyMap)) {
            if (response.code() != 200) {
                throw new BusinessException("请求异常", 400);
            }
            String responseString = response.body().string();
            Map<String, Object> responseMap = JSON.parseObject(responseString,
                new TypeReference<Map<String, Object>>() { });
            log.info("CVE security bulletin release trigger result: {}", responseMap);
            String success = responseMap.get("success").toString();
            if (!success.equals("true")) {
                throw new BusinessException("请求异常", 400);
            }
        }
    }

}