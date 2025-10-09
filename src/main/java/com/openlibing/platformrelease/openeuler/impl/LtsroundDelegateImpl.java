package com.openlibing.platformrelease.openeuler.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.TypeReference;
import com.google.common.collect.Lists;
import com.openlibing.platformrelease.common.aop.headertoken.HeaderTokenApi;
import com.openlibing.platformrelease.common.aop.ratelimiter.RequestLimiter;
import com.openlibing.platformrelease.common.exception.BusinessException;
import com.openlibing.platformrelease.common.utils.EmailUtil;
import com.openlibing.platformrelease.common.utils.HttpRequestUtil;
import com.openlibing.platformrelease.openeuler.delegate.LtsroundDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.bo.EmailBO;
import com.openlibing.platformrelease.openeuler.entity.model.LtsTransferTestEmailModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.*;
import com.openlibing.platformrelease.openeuler.entity.po.JenkinsJobConfig;
import com.openlibing.platformrelease.openeuler.entity.vo.IssueOwnerVo;
import com.openlibing.platformrelease.openeuler.entity.vo.ProblemTableVo;
import com.openlibing.platformrelease.openeuler.enums.LtsApprovalStatusEnum;
import com.openlibing.platformrelease.openeuler.enums.SundryConstantName;
import com.openlibing.platformrelease.openeuler.enums.YesOrNoEnum;
import com.openlibing.platformrelease.openeuler.operation.LtsRoundOperation;
import com.openlibing.platformrelease.openeuler.operation.OpenEulerJenkinsOperation;
import com.openlibing.platformrelease.openeuler.operation.PlatformReleaseOperation;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Component
public class LtsroundDelegateImpl implements LtsroundDelegate {

    @Autowired
    private LtsRoundOperation ltsRoundOperation;
    @Autowired
    private OpenEulerJenkinsOperation openEulerJenkinsOperation;
    @Autowired
    private PlatformreleaseDelegateImpl platformreleaseDelegateImpl;
    @Autowired
    private PlatformReleaseOperation platformReleaseOperation;
    @Autowired
    private LtssafescanDelegateImpl ltsafescanDelegateImpl;

    @Value("${platform.release.email.count}")
    private String releaseEmailCount;

    @Autowired
    @Qualifier("problemSolveSumExecutor")
    private ThreadPoolTaskExecutor problemSolveSumExecutor;


    /**
     * lts发布评审-查询轮次名称
     *
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse queryRoundName(String userId) {
        List<LtsReviewRoundNameModel> roundNameList = ltsRoundOperation.queryReviewRoundNameList(null);
        return new MultiResponse().code(200).message("success").result(roundNameList.stream().map(LtsReviewRoundNameModel::getRoundName).collect(Collectors.toList()));
    }

    /**
     * lts发布评审-查询轮次评审领域
     *
     * @param userId 用户ID
     * @param roundId 轮次ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse queryReviewField(String userId, String roundId){
        // 查询所有评审领域和评审项
        List<LtsReviewFieldVo> fieldList = ltsRoundOperation.queryReviewFieldList();
        List<LtsReviewFieldItemVo> fieldItemList = ltsRoundOperation.queryReviewFieldItemList();
        // 查询轮次评审领域和评审项
        List<LtsReviewFieldRoundModel> fieldRoundList = ltsRoundOperation.queryReviewFieldRoundList(roundId);
        List<LtsReviewFieldItemRoundModel> fieldItemRoundList = ltsRoundOperation.queryReviewFieldItemRoundList(roundId);
        // 提取选择状态
        Set<String> selectedFieldIds = (fieldRoundList != null ?
                fieldRoundList.stream().map(LtsReviewFieldRoundModel::getReviewFieldId).collect(Collectors.toSet()) :
                Collections.emptySet());
        Set<String> selectedFieldItemIds = (fieldItemRoundList != null ?
                fieldItemRoundList.stream().map(LtsReviewFieldItemRoundModel::getReviewFieldItemId).collect(Collectors.toSet()) :
                Collections.emptySet());
        // 设置评审领域选择状态
        if (fieldList != null) {
            fieldList.forEach(fieldVo -> fieldVo.setSelectStatus(selectedFieldIds.contains(fieldVo.getId())));
        }
        // 设置评审项选择状态
        if (fieldItemList != null) {
            fieldItemList.forEach(fieldItemVo -> fieldItemVo.setSelectStatus(selectedFieldItemIds.contains(fieldItemVo.getId())));
        }
        // 按照 fieldId 进行分组
        Map<String, List<LtsReviewFieldItemVo>> fieldItemMap = (fieldItemList != null ?
                fieldItemList.stream().collect(Collectors.groupingBy(LtsReviewFieldItemVo::getFieldId)) :
                Collections.emptyMap());
        // 设置评审领域的评审项列表
        if (fieldList != null) {
            fieldList.forEach(fieldVo -> fieldVo.setFieldItemList(fieldItemMap.getOrDefault(fieldVo.getId(), Collections.emptyList())));
        }
        return new MultiResponse().code(200).message("success").result(fieldList);
    }

    /**
     * lts发布评审-添加轮次
     *
     * @param ltsReviewRoundModel  轮次信息
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse addRound(LtsReviewRoundModel ltsReviewRoundModel, String userId) {
        MultiResponse multiResponse = verifyLtsReviewRoundModel(ltsReviewRoundModel, userId);
        if (!ObjectUtils.isEmpty(multiResponse)) {
            return multiResponse;
        }
        try {
            List<LtsReviewFieldVo> fieldList = ltsReviewRoundModel.getFieldList();
            List<LtsReviewRoundMilestoneModel> milestoneList = ltsReviewRoundModel.getMilestoneList();
            // 添加轮次
            String roundId = ltsRoundOperation.addRound(ltsReviewRoundModel, userId);
            // 添加轮次评审领域和轮次评审项
            saveFieldRoundAndFieldItemRound(fieldList, userId, ltsReviewRoundModel.getReviewId(), roundId);
            // 添加轮次里程碑
            saveRoundMilestoneList(milestoneList, userId, ltsReviewRoundModel.getReviewId(), roundId);
            return new MultiResponse().code(200).message("success").result(roundId);
        } catch (Exception e) {
            Optional.ofNullable(ltsReviewRoundModel.getId())
                    .ifPresent(roundId -> {
                        this.deleteRound(ltsReviewRoundModel.getId(), userId);
                    });
            return new MultiResponse().code(500).message("添加轮次失败");
        }
    }

    // 轮次参数校验
    public MultiResponse verifyLtsReviewRoundModel(LtsReviewRoundModel ltsReviewRoundModel, String userId) {
        if (StringUtils.isEmpty(ltsReviewRoundModel.getReviewId())) {
            return new MultiResponse().code(400).message("评审单ID不能为空");
        }
        String roundName = ltsReviewRoundModel.getRoundName();
        if (StringUtils.isEmpty(roundName)) {
            return new MultiResponse().code(400).message("轮次名称不能为空");
        }
        List<LtsReviewRoundNameModel> roundNameList = ltsRoundOperation.queryReviewRoundNameList(roundName);
        if (CollectionUtils.isEmpty(roundNameList)) {
            return new MultiResponse().code(400).message("轮次名称不存在");
        }
        List<LtsReviewRoundMilestoneModel> milestoneList = ltsReviewRoundModel.getMilestoneList();
        if (CollectionUtils.isEmpty(milestoneList)) {
            return new MultiResponse().code(400).message("里程碑不能为空");
        }
        if (milestoneList.size() > 11) {
            return new MultiResponse().code(400).message("里程碑数量过多");
        }
        List<LtsReviewFieldVo> fieldList = ltsReviewRoundModel.getFieldList();
        if (CollectionUtils.isEmpty(fieldList)) {
            return new MultiResponse().code(400).message("轮次内容不能为空");
        }
        for (LtsReviewFieldVo fieldVo : fieldList) {
            LtsReviewFieldVo ltsReviewFieldVo = ltsRoundOperation.queryReviewField(fieldVo.getId());
            if (ObjectUtils.isEmpty(ltsReviewFieldVo)) {
                return new MultiResponse().code(400).message("评审领域不存在");
            }
            List<LtsReviewFieldItemVo> fieldItemList = fieldVo.getFieldItemList();
            for (LtsReviewFieldItemVo fieldItemVo : fieldItemList) {
                LtsReviewFieldItemVo ltsReviewFieldItemVo = ltsRoundOperation.queryReviewFieldItem(fieldItemVo.getId());
                if (ObjectUtils.isEmpty(ltsReviewFieldItemVo)) {
                    return new MultiResponse().code(400).message("评审项不存在");
                }
            }
        }
        Criteria criteria = new Criteria();
        criteria.and("roundName").is(ltsReviewRoundModel.getRoundName());
        criteria.and("reviewId").is(ltsReviewRoundModel.getReviewId());
        criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
        //修改时校验重复排除当前ID
        if (StringUtils.isNotBlank(ltsReviewRoundModel.getId())) {
            criteria.and("_id").ne(ltsReviewRoundModel.getId());
        }
        List<LtsReviewRoundModel> infos = ltsRoundOperation.queryRound(Query.query(criteria));
        if (!infos.isEmpty()) {
            return new MultiResponse().code(400).message("该轮次名称已存在");
        }
        return null;
    }

    // 添加轮次评审领域和轮次评审项
    public void saveFieldRoundAndFieldItemRound(List<LtsReviewFieldVo> fieldList, String userId, String reviewId, String roundId) {
        List<LtsReviewFieldRoundModel> fieldRoundList = new ArrayList<>();
        List<LtsReviewFieldItemRoundModel> fieldItemRoundList = new ArrayList<>();
        for (LtsReviewFieldVo fieldVo : fieldList) {
            // 评审领域
            LtsReviewFieldRoundModel fieldRoundModel = new LtsReviewFieldRoundModel();
            fieldRoundModel.setFieldName(fieldVo.getFieldName());
            fieldRoundModel.setDataSort(fieldVo.getDataSort());
            fieldRoundModel.setReviewFieldId(fieldVo.getId());
            fieldRoundModel.setReviewId(reviewId);
            fieldRoundModel.setRoundId(roundId);
            fieldRoundList.add(fieldRoundModel);
            // 评审项
            List<LtsReviewFieldItemVo> fieldItemList = fieldVo.getFieldItemList();
            for (LtsReviewFieldItemVo fieldItemVo : fieldItemList) {
                LtsReviewFieldItemRoundModel ltsReviewFieldItemRoundModel = new LtsReviewFieldItemRoundModel();
                ltsReviewFieldItemRoundModel.setFieldId(fieldItemVo.getFieldId());
                ltsReviewFieldItemRoundModel.setItemName(fieldItemVo.getItemName());
                ltsReviewFieldItemRoundModel.setResponsibleTeam(fieldItemVo.getResponsibleTeam());
                ltsReviewFieldItemRoundModel.setSigId(fieldItemVo.getSigId());
                ltsReviewFieldItemRoundModel.setReviewFieldItemId(fieldItemVo.getId());
                ltsReviewFieldItemRoundModel.setDataSort(fieldItemVo.getDataSort());
                ltsReviewFieldItemRoundModel.setReviewId(reviewId);
                ltsReviewFieldItemRoundModel.setRoundId(roundId);
                fieldItemRoundList.add(ltsReviewFieldItemRoundModel);
            }
        }
        ltsRoundOperation.insertFieldRoundList(fieldRoundList, userId);
        ltsRoundOperation.insertFieldItemRoundList(fieldItemRoundList, userId);
    }

    // 添加轮次里程碑
    public void saveRoundMilestoneList(List<LtsReviewRoundMilestoneModel> milestoneList, String userId, String reviewId, String roundId) {
        if (!CollectionUtils.isEmpty(milestoneList)) {
            for (LtsReviewRoundMilestoneModel milestoneModel : milestoneList) {
                milestoneModel.setId(null);
                milestoneModel.setReviewId(reviewId);
                milestoneModel.setRoundId(roundId);
            }
            ltsRoundOperation.insertRoundMilestoneList(milestoneList, userId);
        }
    }

    /**
     * lts发布评审-修改轮次
     *
     * @param ltsReviewRoundModel 轮次信息
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse updateRound(LtsReviewRoundModel ltsReviewRoundModel, String userId) {
        MultiResponse multiResponse = verifyLtsReviewRoundModel(ltsReviewRoundModel, userId);
        if (!ObjectUtils.isEmpty(multiResponse)) {
            return multiResponse;
        }
        // 修改轮次
        ltsRoundOperation.updateRound(ltsReviewRoundModel, userId);
        // 删除轮次评审领域
        ltsRoundOperation.deleteFiledRound(ltsReviewRoundModel.getId());
        // 删除轮次评审项
        ltsRoundOperation.deleteFiledItemRound(ltsReviewRoundModel.getId());
        // 添加轮次评审领域和轮次评审项
        saveFieldRoundAndFieldItemRound(ltsReviewRoundModel.getFieldList(), userId, ltsReviewRoundModel.getReviewId(), ltsReviewRoundModel.getId());
        // 删除轮次里程碑
        ltsRoundOperation.deleteRoundMilestoneByRoundId(ltsReviewRoundModel.getId());
        // 添加轮次里程碑
        saveRoundMilestoneList(ltsReviewRoundModel.getMilestoneList(), userId, ltsReviewRoundModel.getReviewId(), ltsReviewRoundModel.getId());
        return new MultiResponse().code(200).message("success").result(ltsReviewRoundModel.getId());
    }

    /**
     * lts发布评审-删除轮次
     *
     * @param roundId 轮次ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse deleteRound(String roundId, String userId) {
        deleteRoundRoundId(roundId);
        return new MultiResponse().message("success").code(200).result(roundId);
    }

    public void deleteRoundRoundId(String roundId) {
        // 删除轮次
        ltsRoundOperation.deleteRoundById(roundId);
        // 删除轮次评审领域
        ltsRoundOperation.deleteFiledRound(roundId);
        // 删除轮次评审项
        ltsRoundOperation.deleteFiledItemRound(roundId);
        // 删除轮次里程碑
        ltsRoundOperation.deleteRoundMilestoneByRoundId(roundId);

        // 删除轮次扫描
        ltsafescanDelegateImpl.deleteRoundScanByRoundId(roundId);
    }

    /**
     * lts发布评审-查询轮次列表
     *
     * @param reviewId 评审ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse queryRoundList(String reviewId, String userId){
        List<LtsReviewRoundModel> roundList = ltsRoundOperation.queryRoundList(reviewId);
        return new MultiResponse().code(200).message("success").result(roundList);
    }

    /**
     * lts发布评审-查询轮次详情
     *
     * @param roundId 轮次ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse queryRoundDetail(String roundId, String userId){
        LtsReviewRoundModel roundModel = ltsRoundOperation.queryRoundById(roundId);
        List<LtsReviewFieldRoundModel> fieldRoundList = ltsRoundOperation.queryReviewFieldRoundList(roundId);
        List<LtsReviewFieldItemRoundModel> fieldItemRoundList = ltsRoundOperation.queryReviewFieldItemRoundList(roundId);
        setHaveApprovalAndApprovalUser(userId, roundModel, fieldItemRoundList);
        // 按照 fieldId 进行分组
        Map<String, List<LtsReviewFieldItemRoundModel>> fieldItemMap = (fieldItemRoundList != null ?
                fieldItemRoundList.stream().collect(Collectors.groupingBy(LtsReviewFieldItemRoundModel::getFieldId)) :
                Collections.emptyMap());
        // 设置评审领域的评审项列表
        if (fieldRoundList != null) {
            fieldRoundList.forEach(FieldRoundModel -> FieldRoundModel.setFieldItemList(fieldItemMap.getOrDefault(FieldRoundModel.getReviewFieldId(), Collections.emptyList())));
        }
        roundModel.setFieldRoundList(fieldRoundList);
        // 查询轮次里程碑
        roundModel.setMilestoneList(ltsRoundOperation.queryRoundMilestoneList(roundId));
        return new MultiResponse().code(200).message("success").result(roundModel);
    }

    // 设置用户是否具有审批权限和审批人
    public void setHaveApprovalAndApprovalUser(String userId, LtsReviewRoundModel roundModel, List<LtsReviewFieldItemRoundModel> fieldItemRoundList) {
        // 1.轮次
        LtsReviewItems ltsReviewItems = ltsRoundOperation.queryLtsReviewById(roundModel.getReviewId());
        // 设置轮次决策者ID和名称
        String decisionMakerId = ltsReviewItems.getDecisionMakerId();
        roundModel.setDecisionMakerId(decisionMakerId);
        roundModel.setDecisionMakerName(ltsReviewItems.getDecisionMakerName());
        // 设置用户是否有轮次审批权限
        roundModel.setHaveApproval(userId.equals(decisionMakerId) ? "1" : "0");

         // 2.轮次评审项
        if (CollectionUtils.isEmpty(fieldItemRoundList)) {
            return;
        }
        // 提取所有sigId，并查询相关的sig信息和成员信息
        Set<String> allSigIds = fieldItemRoundList.stream()
                .flatMap(item -> Arrays.stream(item.getSigId().split(",")))
                .collect(Collectors.toSet());
        // 查询所有sig组名称
        List<LtsReviewSigModel> ltsReviewSigModels = ltsRoundOperation.queryReviewSigList(new ArrayList<>(allSigIds));
        Map<String, String> sigNameMap = ltsReviewSigModels.stream()
                .collect(Collectors.toMap(LtsReviewSigModel::getId, LtsReviewSigModel::getSigName));
        // 查询所有sig成员
        List<LtsReviewSigMemberModel> ltsReviewSigMemberModels = ltsRoundOperation.queryReviewSigMemberList(new ArrayList<>(allSigIds));
        Map<String, Set<String>> sigMembersMap = ltsReviewSigMemberModels.stream()
                .collect(Collectors.groupingBy(LtsReviewSigMemberModel::getSigId,
                        Collectors.mapping(LtsReviewSigMemberModel::getSigMemberId, Collectors.toSet())));

        // 设置每个评审项的sig组名称和审批权限
        for (LtsReviewFieldItemRoundModel fieldItemRoundModel : fieldItemRoundList) {
            String sigIds = fieldItemRoundModel.getSigId();
            List<String> sigIdList = Arrays.asList(sigIds.split(","));

            // 设置sig组名称
            Set<String> sigNames = sigIdList.stream()
                    .map(sigNameMap::get)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            fieldItemRoundModel.setSigName(String.join(",", sigNames));

            // 设置是否有审批权限
            Set<String> sigMemberIds = sigIdList.stream()
                    .map(sigMembersMap::get)
                    .filter(Objects::nonNull)
                    .flatMap(Set::stream)
                    .collect(Collectors.toSet());
            fieldItemRoundModel.setHaveApproval(sigMemberIds.contains(userId) ? "1" : "0");
        }
    }

    /**
     * lts发布评审-查询版本问题解决率统计
     *
     * @param roundId 轮次ID
     * @param userId 用户ID
     * @param domain 领域
     * @return MultiResponse
     */
    @Override
    public MultiResponse queryProblemSolveSum(String roundId, String userId, String domain) {
        List<LtsReviewRoundMilestoneModel> milestoneModelList = ltsRoundOperation.queryRoundMilestoneList(roundId);
        if (CollectionUtils.isEmpty(milestoneModelList)) {
            return new MultiResponse().code(400).message("里程碑不存在");
        }
        LinkedHashMap<String, Object> resultMap = queryProblemSolveSumMap(milestoneModelList, domain);


        return new MultiResponse().code(200).message("success").result(resultMap);
    }

    public LinkedHashMap<String, Object> queryProblemSolveSumMap(List<LtsReviewRoundMilestoneModel> milestoneModelList, String domain) {
        List<ProblemTableVo> resultList = getProblemTableAll(milestoneModelList, null, null, domain, null);
        // 查询所有-所有
        CompletableFuture<Integer> allFuture = fetchProblemsSumFilter(resultList, null, null);
        // 查询所有-未解决
        CompletableFuture<Integer> allIncompleteFuture = fetchProblemsSumFilter(resultList, null, "待办的,已确认,修复中");
        // 查询严重-所有
        CompletableFuture<Integer> seriousFuture = fetchProblemsSumFilter(resultList, "严重", null);
        // 查询严重-未解决
        CompletableFuture<Integer> seriousIncompleteFuture = fetchProblemsSumFilter(resultList, "严重", "待办的,已确认,修复中");
        // 查询主要-所有
        CompletableFuture<Integer> mainFuture = fetchProblemsSumFilter(resultList, "主要", null);
        // 查询主要-未解决
        CompletableFuture<Integer> mainIncompleteFuture = fetchProblemsSumFilter(resultList, "主要", "待办的,已确认,修复中");
        // 查询次要-所有
        CompletableFuture<Integer> secondaryFuture = fetchProblemsSumFilter(resultList, "次要", null);
        // 查询次要-未解决
        CompletableFuture<Integer> secondaryIncompleteFuture = fetchProblemsSumFilter(resultList, "次要", "待办的,已确认,修复中");

        CompletableFuture<Void> allFutures = CompletableFuture.allOf(allFuture
                , allIncompleteFuture
                , seriousFuture
                , seriousIncompleteFuture
                , mainFuture
                , mainIncompleteFuture
                , secondaryFuture
                , secondaryIncompleteFuture);
        try {
            // 设置超时时间
            allFutures.get(20, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("Query problem statistics timed out, using completed task results", e);
            // 取消未完成的任务
            cancelUnfinishedFutures(allFuture, allIncompleteFuture, seriousFuture, seriousIncompleteFuture,
                    mainFuture, mainIncompleteFuture, secondaryFuture, secondaryIncompleteFuture);
        }

        // 获取结果
        Integer allCount = getResultWithDefault(allFuture);
        Integer allIncompleteCount = getResultWithDefault(allIncompleteFuture);
        Integer seriousCount = getResultWithDefault(seriousFuture);
        Integer seriousIncompleteCount = getResultWithDefault(seriousIncompleteFuture);
        Integer mainCount = getResultWithDefault(mainFuture);
        Integer mainIncompleteCount = getResultWithDefault(mainIncompleteFuture);
        Integer secondaryCount = getResultWithDefault(secondaryFuture);
        Integer secondaryIncompleteCount = getResultWithDefault(secondaryIncompleteFuture);

        LinkedHashMap<String, Object> resultMap = new LinkedHashMap<>();
        resultMap.put("all", calculateProblemSolveSummary(allCount, allIncompleteCount));
        resultMap.put("severity", calculateProblemSolveSummary(seriousCount, seriousIncompleteCount));
        resultMap.put("main", calculateProblemSolveSummary(mainCount, mainIncompleteCount));
        resultMap.put("secondary", calculateProblemSolveSummary(secondaryCount, secondaryIncompleteCount));
        return resultMap;
    }

    private CompletableFuture<Integer> fetchProblemsSumFilter(
            List<ProblemTableVo> resultList,
            String priority,
            String state) {

        return CompletableFuture.supplyAsync(() -> {
            try {
                Set<String> validStates = StringUtils.isNotBlank(state) ?
                        new HashSet<>(Arrays.asList(state.split(","))) : Collections.emptySet();

                List<ProblemTableVo> filteredList = resultList.stream()
                        .filter(next -> {
                            // 优先级过滤
                            boolean priorityMatch = StringUtils.isBlank(priority) || priority.equals(next.getPriority());
                            // 状态过滤
                            boolean stateMatch = validStates.isEmpty() || validStates.contains(next.getIssue_state());
                            // 保留符合过滤条件的元素
                            return priorityMatch && stateMatch;
                        })
                        .toList();

                return filteredList.size();
            } catch (Exception e) {
                return 0;
            }
        }, problemSolveSumExecutor);
    }

    // 取消未完成的任务
    private void cancelUnfinishedFutures(CompletableFuture<Integer>... futures) {
        for (CompletableFuture<Integer> future : futures) {
            if (future != null && !future.isDone()) {
                future.cancel(true);
            }
        }
    }

    // 获取结果，如果任务未完成或被取消则返回默认值0
    private Integer getResultWithDefault(CompletableFuture<Integer> future) {
        try {
            if (future != null && future.isDone() && !future.isCancelled()) {
                return future.get();
            }
        } catch (Exception e) {
            log.warn("Failed to get async task result", e);
        }
        return 0;
    }

    private LinkedHashMap<String, Object> calculateProblemSolveSummary(Integer totalCount, Integer incompleteCount) {
        int completeCount = totalCount - incompleteCount;
        double rate = totalCount > 0 ? (double) completeCount / totalCount * 100 : 100;
        BigDecimal rateBD = new BigDecimal(Double.toString(rate));
        // 进行四舍五入到小数点后一位
        BigDecimal roundedRate = rateBD.multiply(new BigDecimal("10"))
                .setScale(0, RoundingMode.HALF_UP)
                .divide(new BigDecimal("10"), 1, RoundingMode.HALF_UP);

        LinkedHashMap<String, Object> summary = new LinkedHashMap<>();
        summary.put("total", totalCount);
        summary.put("complete", completeCount);
        summary.put("incomplete", incompleteCount);
        summary.put("rate", roundedRate + "%");
        return summary;
    }

    /**
     * lts发布评审-查询版本问题解决率列表头
     *
     * @param queryModel 查询条件
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse queryProblemSolveListHeader(ProblemSolveListHeaderModel queryModel, String userId) {
        List<LtsReviewRoundMilestoneModel> milestoneModelList = ltsRoundOperation.queryRoundMilestoneList(queryModel.getRoundId());
        if (CollectionUtils.isEmpty(milestoneModelList)) {
            return new MultiResponse().code(400).message("里程碑不存在");
        }

        // 设置过滤条件
        QueryProblemSolveFilterModel filterModel =  new QueryProblemSolveFilterModel();
        setFilterModelField(filterModel, queryModel.getHeaderType(), queryModel.getHeaderName());

        // 查询问题列表
        List<ProblemTableVo> problemTableVoList = getProblemTableAll(milestoneModelList, queryModel.getPriority(), null, queryModel.getDomain(), filterModel);

        // 提取结果集
        Set<String> resultSet = extractResultSet(problemTableVoList, queryModel.getHeaderType());

        LinkedHashMap<String, Object> resultMap = new LinkedHashMap<>();
        resultMap.put("totalNumber", resultSet.size());
        List<String> resultList = new ArrayList<>(resultSet);
        List subList = getResult(resultList, queryModel.getCurrentPage(), queryModel.getPageSize());
        resultMap.put("list", subList);

        return new MultiResponse().code(200).message("success").result(resultMap);
    }

    // 设置过滤条件
    private void setFilterModelField(QueryProblemSolveFilterModel filterModel, String headerType, String headerName) {
        Map<String, Consumer<String>> fieldSetters = new HashMap<>();
        fieldSetters.put("number", filterModel::setNumber);
        fieldSetters.put("title", filterModel::setTitle);
        fieldSetters.put("issue_state", filterModel::setIssueState);
        fieldSetters.put("priority", filterModel::setPriority);
        fieldSetters.put("assignee", filterModel::setAssignee);
        fieldSetters.put("labels", filterModel::setLabels);
        fieldSetters.put("issue_type", filterModel::setIssueType);
        fieldSetters.put("created_at", filterModel::setCreatedAt);
        fieldSetters.put("repo", filterModel::setRepo);
        fieldSetters.put("sig", filterModel::setSig);
        fieldSetters.put("milestone", filterModel::setMilestone);
        fieldSetters.put("ownerName", filterModel::setOwnerName);
        fieldSetters.put("domain", filterModel::setDomain);
        fieldSetters.put("department", filterModel::setDepartment);
        fieldSetters.put("ownerRemark", filterModel::setOwnerRemark);
        fieldSetters.put("author", filterModel::setAuthor);
        fieldSetters.put("stayTime", filterModel::setStayTime);

        Consumer<String> setter = fieldSetters.get(headerType);
        if (setter != null) {
            setter.accept(headerName);
        }
    }

    // 提取结果集
    private Set<String> extractResultSet(List<ProblemTableVo> problemTableVoList, String headerType) {
        Map<String, Function<ProblemTableVo, String>> fieldGetters = new HashMap<>();
        fieldGetters.put("number", ProblemTableVo::getNumber);
        fieldGetters.put("title", ProblemTableVo::getTitle);
        fieldGetters.put("issue_state", ProblemTableVo::getIssue_state);
        fieldGetters.put("priority", ProblemTableVo::getPriority);
        fieldGetters.put("assignee", ProblemTableVo::getAssignee);
        fieldGetters.put("labels", ProblemTableVo::getLabels);
        fieldGetters.put("issue_type", ProblemTableVo::getIssue_type);
        fieldGetters.put("created_at", ProblemTableVo::getCreated_at);
        fieldGetters.put("repo", ProblemTableVo::getRepo);
        fieldGetters.put("sig", ProblemTableVo::getSig);
        fieldGetters.put("milestone", ProblemTableVo::getMilestone);
        fieldGetters.put("ownerName", ProblemTableVo::getOwnerName);
        fieldGetters.put("domain", ProblemTableVo::getDomain);
        fieldGetters.put("department", ProblemTableVo::getDepartment);
        fieldGetters.put("ownerRemark", ProblemTableVo::getOwnerRemark);
        fieldGetters.put("author", ProblemTableVo::getAuthor);
        fieldGetters.put("stayTime", ProblemTableVo::getStayTime);

        Function<ProblemTableVo, String> getter = fieldGetters.get(headerType);
        if (getter != null) {
            return problemTableVoList.stream().map(getter).collect(Collectors.toSet());
        }
        return new HashSet<>();
    }


    /**
     * lts发布评审-查询版本问题解决率列表
     *
     * @param queryInfo 查询条件
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse queryProblemSolveList(QueryProblemSolveModel queryInfo, String userId) {
        List<LtsReviewRoundMilestoneModel> milestoneModelList = ltsRoundOperation.queryRoundMilestoneList(queryInfo.getRoundId());
        if (CollectionUtils.isEmpty(milestoneModelList)) {
            return new MultiResponse().code(400).message("里程碑不存在");
        }
        List<ProblemTableVo> resultList = getProblemTableAll(milestoneModelList, queryInfo.getPriority(), null, queryInfo.getDomain(), queryInfo.getFilterModel());

        LinkedHashMap<String, Object> resultMap = new LinkedHashMap<>();
        resultMap.put("totalNumber", resultList.size());
        List subList = getResult(resultList, queryInfo.getCurrentPage(), queryInfo.getPageSize());
        resultMap.put("list", subList);

        return new MultiResponse().code(200).message("success").result(resultMap);
    }

    // 获取所有缺陷
    public List<ProblemTableVo> getProblemTableAll(List<LtsReviewRoundMilestoneModel> milestoneModelList, String priority, String state, String domain, QueryProblemSolveFilterModel filterModel) {
        List<List<LtsReviewRoundMilestoneModel>> lists = Lists.partition(milestoneModelList, 5);
        List<ProblemTableVo> resultList = new ArrayList<>();
        for (List<LtsReviewRoundMilestoneModel> list : lists) {
            String milestonesName = list.stream()
                    .map(LtsReviewRoundMilestoneModel::getMilestoneName)
                    .collect(Collectors.joining(","));
            List<ProblemTableVo> problemTableList = platformreleaseDelegateImpl.getProblemTableByMilestone(milestonesName, "缺陷", priority, state);
            resultList.addAll(problemTableList);
        }

        if (CollectionUtils.isEmpty(resultList)) {
            return resultList;
        }

        // 查询所有问题负责人
        List<IssueOwnerVo> issueOwnerVos = ltsRoundOperation.queryIssueOwnerAll();
        Map<String, IssueOwnerVo> issueOwnerMap = issueOwnerVos.stream()
                .filter(issueOwnerVo -> StringUtils.isNotBlank(issueOwnerVo.getOwnerLogin()))
                .collect(Collectors.toMap(IssueOwnerVo::getOwnerLogin, issueOwnerVo -> issueOwnerVo));

        for (ProblemTableVo problemTableVo : resultList) {
            // 设置所属领域、所属边界
            String assignee = problemTableVo.getAssignee();
            if (StringUtils.isNotBlank(assignee) && issueOwnerMap.containsKey(assignee)) {
                IssueOwnerVo issueOwnerVo = issueOwnerMap.get(assignee);
                problemTableVo.setOwnerName(issueOwnerVo.getOwnerName());
                problemTableVo.setDomain(issueOwnerVo.getDomain());
                problemTableVo.setDepartment(issueOwnerVo.getDepartment());
                problemTableVo.setOwnerRemark(issueOwnerVo.getOwnerRemark());
            }

            // 设置停留时间(天)
            List<String> validStates = Arrays.asList("待办的", "已确认", "修复中");
            if (validStates.contains(problemTableVo.getIssue_state()) && StringUtils.isNotBlank(problemTableVo.getCreated_at())) {
                try {
                    // 解析 created_at 字符串为 LocalDateTime
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                    LocalDateTime createdAt = LocalDateTime.parse(problemTableVo.getCreated_at(), formatter);
                    // 获取当前时间
                    LocalDateTime now = LocalDateTime.now();
                    // 计算时间差（天数）
                    long hoursBetween = Duration.between(createdAt, now).toHours();
                    long daysBetween = (long) Math.ceil((double) hoursBetween / 24);
                    problemTableVo.setStayTime(String.valueOf(daysBetween));
                } catch (DateTimeParseException e) {
                    problemTableVo.setStayTime(null);
                }
            }
        }

        // 动态构建过滤器
        Predicate<ProblemTableVo> domainFilter = StringUtils.isBlank(domain) ? p -> true : p -> domain.equals(p.getDomain());
        Predicate<ProblemTableVo> filterPredicate = buildFilterPredicate(filterModel);

        resultList = resultList.stream()
                .filter(domainFilter.and(filterPredicate))
                .collect(Collectors.toList());

        return resultList;
    }

    private Predicate<ProblemTableVo> buildFilterPredicate(QueryProblemSolveFilterModel filterModel) {
        if (filterModel == null) {
            return p -> true;
        }

        List<Predicate<ProblemTableVo>> predicates = new ArrayList<>();
        addPredicateIfNotBlank(predicates, filterModel.getNumber(), ProblemTableVo::getNumber);
        addPredicateIfNotBlank(predicates, filterModel.getTitle(), ProblemTableVo::getTitle);
        addPredicateIfNotBlank(predicates, filterModel.getIssueState(), ProblemTableVo::getIssue_state);
        addPredicateIfNotBlank(predicates, filterModel.getPriority(), ProblemTableVo::getPriority);
        addPredicateIfNotBlank(predicates, filterModel.getAssignee(), ProblemTableVo::getAssignee);
        addPredicateIfNotBlank(predicates, filterModel.getLabels(), ProblemTableVo::getLabels);
        addPredicateIfNotBlank(predicates, filterModel.getIssueType(), ProblemTableVo::getIssue_type);
        addPredicateIfNotBlank(predicates, filterModel.getCreatedAt(), ProblemTableVo::getCreated_at);
        addPredicateIfNotBlank(predicates, filterModel.getRepo(), ProblemTableVo::getRepo);
        addPredicateIfNotBlank(predicates, filterModel.getSig(), ProblemTableVo::getSig);
        addPredicateIfNotBlank(predicates, filterModel.getMilestone(), ProblemTableVo::getMilestone);
        addPredicateIfNotBlank(predicates, filterModel.getOwnerName(), ProblemTableVo::getOwnerName);
        addPredicateIfNotBlank(predicates, filterModel.getDomain(), ProblemTableVo::getDomain);
        addPredicateIfNotBlank(predicates, filterModel.getDepartment(), ProblemTableVo::getDepartment);
        addPredicateIfNotBlank(predicates, filterModel.getOwnerRemark(), ProblemTableVo::getOwnerRemark);
        addPredicateIfNotBlank(predicates, filterModel.getAuthor(), ProblemTableVo::getAuthor);
        addPredicateIfNotBlank(predicates, filterModel.getStayTime(), ProblemTableVo::getStayTime);

        return predicates.stream().reduce(p -> true, Predicate::and);
    }

    private <T> void addPredicateIfNotBlank(List<Predicate<ProblemTableVo>> predicates, String value, Function<ProblemTableVo, T> getter) {
        if (StringUtils.isNotBlank(value)) {
            predicates.add(problemTableVo -> Optional.ofNullable(getter.apply(problemTableVo)).map(v -> value.contains(v.toString())).orElse(false));
        }
    }

    // 自定义分页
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

    /**
     *
     * lts发布评审-查询里程碑列表
     *
     * @param queryInfo 查询条件
     * @param userId  用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse queryRoundMilestoneList(QueryProblemSolveModel queryInfo, String userId) {
        try {
            JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName("get-milestone");
            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(jenkinsJobConfig.getJenkinsUrl())
                    .queryParam("page", queryInfo.getCurrentPage())
                    .queryParam("per_page", queryInfo.getPageSize())
                    .queryParam("keyword", queryInfo.getMilestoneName());

            String url = builder.toUriString();

            Response response = HttpRequestUtil.getResponse(url);
            if (response.body() == null) {
                throw new BusinessException("请求异常", 400);
            }
            String responseString = response.body().string();
            Map<String, Object> responseMap = JSON.parseObject(responseString, new TypeReference<Map<String, Object>>() {
            });
            Object totalNumber = responseMap.get("total");
            JSONArray jsonArray = JSON.parseArray(responseMap.get("data").toString());
            List<LtsReviewRoundMilestoneModel> resultList = new ArrayList<>();
            if (!jsonArray.isEmpty()) {
                for (Object milestone : jsonArray) {
                    LtsReviewRoundMilestoneModel milestoneModel = new LtsReviewRoundMilestoneModel();
                    milestoneModel.setMilestoneName(milestone.toString());
                    resultList.add(milestoneModel);
                }
            }
            LinkedHashMap<String, Object> resultMap = new LinkedHashMap<>();
            resultMap.put("totalNumber", totalNumber);
            resultMap.put("list", resultList);
            return new MultiResponse().code(200).message("success").result(resultMap);
        } catch (Exception e) {
            log.error("Failed to query milestones", e);
            return new MultiResponse().code(500).message("查询里程碑失败");
        }
    }

    /**
     * lts发布评审-评审转测领域评审项
     *
     * @param approvalInfo 审批信息
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse approvalReviewFieldItem(ApprovalInfoModel approvalInfo, String userId) {
        LtsReviewFieldItemRoundModel fieldItemRoundModel = ltsRoundOperation.queryReviewFieldItemRound(approvalInfo.getDataId());
        List<LtsReviewSigMemberModel> ltsReviewSigMemberModels = ltsRoundOperation
                .queryReviewSigMemberList(Arrays.asList(fieldItemRoundModel.getSigId().split(",")));
        Set<String> sigMembers = ltsReviewSigMemberModels.stream()
                .map(LtsReviewSigMemberModel::getSigMemberId).collect(Collectors.toSet());
        if (!sigMembers.contains(userId)) {
            return new MultiResponse().code(400).message("暂无评审权限");
        }
        String approvalContent = approvalInfo.getApprovalContent();
        if (StringUtils.isNotBlank(approvalContent) && approvalContent.length() > 500) {
            return new MultiResponse().code(400).message("评审意见长度不能超过500");
        }
        if (LtsApprovalStatusEnum.PASS.getCode().equals(fieldItemRoundModel.getApprovalStatus())) {
            return new MultiResponse().code(400).message("已评审通过");
        }
        ltsRoundOperation.updateReviewFieldItemRound(approvalInfo, userId);

        return new MultiResponse().code(200).message("success").result(approvalInfo.getDataId());
    }

    /**
     * lts发布评审-评审决策轮次
     *
     * @param approvalInfo 审批信息
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse approvalReviewRound(ApprovalInfoModel approvalInfo, String userId) {
        LtsReviewRoundModel roundModel = ltsRoundOperation.queryReviewRound(approvalInfo.getDataId());
        LtsReviewItems ltsReviewItems = ltsRoundOperation.queryLtsReviewById(roundModel.getReviewId());
        if (!userId.equals(ltsReviewItems.getDecisionMakerId())) {
            return new MultiResponse().code(400).message("暂无评审权限");
        }
        String approvalContent = approvalInfo.getApprovalContent();
        if (StringUtils.isNotBlank(approvalContent) && approvalContent.length() > 500) {
            return new MultiResponse().code(400).message("评审意见长度不能超过500");
        }
        if (LtsApprovalStatusEnum.PASS.getCode().equals(roundModel.getApprovalStatus())) {
            return new MultiResponse().code(400).message("已评审通过");
        }
        ltsRoundOperation.updateReviewRound(approvalInfo, userId);

        return new MultiResponse().code(200).message("success").result(approvalInfo.getDataId());
    }

    /**
     * lts发布评审-获取lts转测邮件内容
     *
     * @param roundId 轮次ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse getLtsTransferTestEmail(String roundId, String userId) {
        try {
            LtsTransferTestEmailModel emailModel = new LtsTransferTestEmailModel();
            emailModel.setRoundId(roundId);
            EmailBO emailVo = this.getLtsTransferTestEmailBO(roundId);
            if (!ObjectUtils.isEmpty(emailVo)) {
                emailModel.setContent(emailVo.getContent().toString());
                emailModel.setRecipientList(emailVo.getRecipientTo());
                emailModel.setCarBonCopyList(emailVo.getRecipientCc());
            }
            return new MultiResponse().code(200).message("success").result(emailModel);
        } catch (Exception e) {
            log.error("Failed to get transfer test email content", e);
            return new MultiResponse().code(400).message("获取转测邮件内容失败");
        }
    }

    // 获取转测邮件内容
    public EmailBO getLtsTransferTestEmailBO(String roundId) {
        EmailBO emailVo = new EmailBO();

        // 查询评审单、轮次信息
        LtsReviewRoundModel roundModel = ltsRoundOperation.queryRoundById(roundId);
        String roundName = roundModel.getRoundName();
        LtsReviewItems ltsReviewInfo = ltsRoundOperation.queryLtsReviewById(roundModel.getReviewId());
        String reviewName = ltsReviewInfo.getReviewName();

        // 设置邮件标题
        emailVo.setTitle(String.format("%s_%s 版本release公告", reviewName, roundName));

        // 创建邮件内容
        StringBuilder content = new StringBuilder("<html><head></head><body>");
        String startContent = String.format(
                "%s_%s版本每日构建可全量完整构建通过，每日AT验证无阻塞问题验证通过。社区各sig组及用户可基于该版本开展功能验证、体验，" +
                        "QA sig组请基于该版本开展软件包验证适配。本次%s版本由EulerMaker构建系统统一编译构建，社区开发者可按需使用。" +
                        "各个SIG组可基于该版本开展组件自验证及试用，社区一起协作支撑%s_%s issue发现和定位修复，" +
                        "您发现和定位修复每一个issue不仅可以解决您使用openEuler版本的问题点，更可以帮助社区一起持续优化用户的体验！",
                reviewName, roundName, roundName, reviewName, roundName);

        content.append("<p>").append(startContent).append("</p>");
        content.append("<hr />");

        // 构建邮件内容部分
        StringBuilder emailContent = new StringBuilder();
        int index = 1;

        // 获取 gitee URL 前缀
        String giteeUrlPrefix = openEulerJenkinsOperation.queryJobConfigByJobName("gitee-url-prefix").getJenkinsUrl();

        // 生成 release plan 链接
        String giteeUrlOne = String.format("%sopeneuler/release-management/blob/master/%s/release-plan.md", giteeUrlPrefix, reviewName);
        emailContent.append(String.format(Locale.ROOT, "%d. %s版本release plan&特性清单公示链接：<a href='%s'>%s</a><br>", index++, reviewName, giteeUrlOne, giteeUrlOne));

        // 版本下载链接
        emailContent.append(String.format(Locale.ROOT, "%d. %s_%s版本下载链接：%s<br>", index++, reviewName, roundName, this.getVersionDownloadUrl(reviewName, roundName)));

        // 缺陷管理规范链接
        String giteeUrlTwo = String.format("%sopeneuler/QA/blob/master/社区版本issue创建处理流程与规范/社区版本issue创建处理流程与规范.md", giteeUrlPrefix);
        emailContent.append(String.format(Locale.ROOT, "%d. openEuler版本缺陷管理规范链接：<a href='%s'>%s</a><br>", index++, giteeUrlTwo, giteeUrlTwo));

        // EulerMaker 构建系统链接
        String eulerMakerUrl = openEulerJenkinsOperation.queryJobConfigByJobName("release-email-eulermaker-url-prefix").getJenkinsUrl();
        emailContent.append(String.format(Locale.ROOT, "%d. openEuler EulerMaker构建系统：<a href='%s'>%s</a><br>", index++, eulerMakerUrl, eulerMakerUrl));

        // 自验证进展与质量结果同步方式
        emailContent.append(String.format(Locale.ROOT, "%d. %s版本自验证进展与质量结果同步方式：建议各sig组及社区用户均可以在QA-sig下以ISSUE方式同步自验证进展和自验证结果，" +
                "您的自验证结果将是release版本质量评估的充分信息依据；<br>", index, reviewName));

        // 追加 release plan 信息
        emailContent.append(this.getReleasePlan(reviewName, roundName));

        content.append(emailContent);
        content.append("</body></html>");

        // 设置邮件内容
        emailVo.setContent(content.toString());

        // 获取收件人和抄送人地址并设置
        List<String> recipientEmailAddress = platformReleaseOperation.queryEmailAddressByType("recipient", "lts");
        emailVo.setRecipientTo(recipientEmailAddress);

        List<String> carBonCopyEmailAddress = platformReleaseOperation.queryEmailAddressByType("carBonCopy", "lts");
        emailVo.setRecipientCc(carBonCopyEmailAddress);

        return emailVo;
    }


    // 获取版本下载地址
    public String getVersionDownloadUrl(String reviewName, String roundName) {
        try {
            JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName("version -download-url");
            String baseUrl = jenkinsJobConfig.getJenkinsUrl() + reviewName + "/";
            Document doc = Jsoup.connect(baseUrl).get();

            // 查找符合条件的链接
            Elements links = doc.select("a[href]");
            for (Element link : links) {
                String href = link.attr("href");
                if (href.contains(roundName)) {
                    // 拼接完整的下载链接并返回
                    URI completeUrl = new URI(baseUrl).resolve(href);
                    return completeUrl.toString();
                }
            }
        } catch (IOException | URISyntaxException e) {
            log.error("Failed to get version download URL", e);
        }
        return null;
    }

    // 获取release plan
    public String getReleasePlan(String reviewName, String roundName) {
        JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName("gitee-url-prefix");
        String giteeUrlPrefix = jenkinsJobConfig.getJenkinsUrl();
        String url = giteeUrlPrefix + "openeuler/release-management/blob/master/" + reviewName + "/release-plan.md";

        // 创建请求
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder().url(url).build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                log.error("Request failed, response code: {}", response.code());
                return null;
            }

            // 获取网页内容并解析
            String content = response.body().string();
            Document doc = Jsoup.parse(content);
            // 找到包含 "Release Plan" 和 "Feature list" 之间的内容
            String bodyHtml = doc.body().html();
            int startIndex = bodyHtml.indexOf("# Release Plan");
            int endIndex = bodyHtml.indexOf("# Feature list");
            if (startIndex == -1 || endIndex == -1 || startIndex >= endIndex) {
                log.error("Unable to find suitable content range");
                return null;
            }

            // 提取表格内容并解析
            String tableString = bodyHtml.substring(startIndex + 14, endIndex).trim();
            return generateHtmlTableFromMdTable(tableString, roundName);
        } catch (Exception e) {
            log.error("Failed to get release plan", e);
        }

        return null;
    }

    private String generateHtmlTableFromMdTable(String tableString, String roundName) {
        String roundNameRound = roundName.replace("rc", "round ")
                .replace("alpha", "Alpha");
        // 分割行
        String[] rows = tableString.split("\n");

        // 提取表头
        List<String> columnNames = new ArrayList<>();
        String[] headers = rows[0].split("\\|");
        for (String header : headers) {
            String columnName = header.trim();
            if (!columnName.isEmpty()) {
                columnNames.add(columnName);
            }
        }

        // 遍历数据行（从第二行开始）
        List<Map<String, String>> tableData = new ArrayList<>();
        for (int i = 2; i < rows.length; i++) {
            String[] columns = rows[i].split("\\|");
            if (columns.length > 2) {
                Map<String, String> rowData = new LinkedHashMap<>();

                // 每一列与列名匹配
                for (int j = 0; j < columns.length && j < columnNames.size() && j + 1 < columns.length; j++) {
                    String columnName = columnNames.get(j);
                    String columnValue = columns[j + 1].trim();
                    if (j == 0 && columnValue.contains(roundNameRound)) {
                        columnValue = String.format("%s（NOW）", columnValue);
                    }
                    rowData.put(columnName, columnValue);
                }
                tableData.add(rowData);
            }
        }

        // 生成 HTML 表格
        StringBuilder tableBuilder = new StringBuilder();
        tableBuilder.append("<table style=\"width: 100%; overflow-x: scroll; font-size: 14px;\" border=\"1\" cellspacing=\"0\">");
        tableBuilder.append("<tr bgcolor=\"#FFCA28\" align=\"center\">");
        for (String columnName : columnNames) {
            tableBuilder.append("<td><b>").append(columnName).append("</b></td>");
        }
        tableBuilder.append("</tr>");

        for (Map<String, String> rowData : tableData) {
            tableBuilder.append("<tr bgcolor=\"#FFFFFF\" align=\"center\">");
            for (String columnName : columnNames) {
                tableBuilder.append("<td");
                String columnValue = rowData.get(columnName);
                if (StringUtils.isNotBlank(columnValue) && columnValue.contains("（NOW）")) {
                    tableBuilder.append(" style=\"color:red; font-weight:bold;\"");
                }
                tableBuilder.append(">").append(columnValue).append("</td>");
            }
            tableBuilder.append("</tr>");
        }
        tableBuilder.append("</table>");

        return tableBuilder.toString();
    }

    /**
     * lts发布评审-发送lts转测邮件
     *
     * @param ltsTransferTestEmailModel lts转测邮件信息
     * @param userId 用户ID
     * @return MultiResponse
     */
    @HeaderTokenApi(headerName = "Sendtransfertestemail-Header", returnCode = 400, returnMessage = "请阅读并同意《免责声明》")
    @RequestLimiter(timeRangeKey = "ltsTransferTimeRange", limitKey = "ltsTransferLimit")
    @Override
    public MultiResponse sendLtsTransferTestEmail(LtsTransferTestEmailModel ltsTransferTestEmailModel, String userId) {
        JSONObject jsonObject = JSON.parseObject(releaseEmailCount);
        String countString = jsonObject.getString("ltsTransfer");
        int count = Integer.parseInt(countString);
        if (!org.apache.commons.collections4.CollectionUtils.isEmpty(ltsTransferTestEmailModel.getRecipientList())) {
            List<String> recipientList = ltsTransferTestEmailModel.getRecipientList();
            Set<String> recipientSet = new HashSet<>(recipientList);
            ltsTransferTestEmailModel.setRecipientList(new ArrayList<>(recipientSet));
            if (recipientSet.size() > count) {
                return new MultiResponse().message("收件人列表不能超过" + count + "个").code(400);
            }
        } else {
            return new MultiResponse().message("收件人不能为空").code(400);
        }
        if (!org.apache.commons.collections4.CollectionUtils.isEmpty(ltsTransferTestEmailModel.getCarBonCopyList())) {
            List<String> carBonCopyList = ltsTransferTestEmailModel.getCarBonCopyList();
            Set<String> carBonCopySet = new HashSet<>(carBonCopyList);
            ltsTransferTestEmailModel.setCarBonCopyList(new ArrayList<>(carBonCopySet));
            if (carBonCopySet.size() > count) {
                return new MultiResponse().message("抄送人列表不能超过" + count + "个").code(400);
            }
        }
        //邮箱格式校验
        List<String> emailAddressList = new ArrayList<>();
        Optional.ofNullable(ltsTransferTestEmailModel.getRecipientList()).ifPresent(emailAddressList::addAll);
        Optional.ofNullable(ltsTransferTestEmailModel.getCarBonCopyList()).ifPresent(emailAddressList::addAll);
        Pattern pattern = SundryConstantName.EMAIL_REGEX;
        List<String> errorEmailAddressList = new ArrayList<>();
        for (String emailAddress : emailAddressList) {
            Matcher matcher = pattern.matcher(emailAddress);
            if (!matcher.matches()) {
                errorEmailAddressList.add(emailAddress);
            }
        }
        if (errorEmailAddressList.size() > 0) {
            return new MultiResponse().code(400).message("邮箱格式错误：" + String.join(",", errorEmailAddressList));
        }

        CompletableFuture.runAsync(() -> {
            try {
                //获取邮件内容
                EmailBO emailVo = this.getLtsTransferTestEmailBO(ltsTransferTestEmailModel.getRoundId());
                emailVo.setContent(emailVo.getContent());//邮件内容
                List<String> recipientList = ltsTransferTestEmailModel.getRecipientList();//收件人地址
                if (CollectionUtils.isEmpty(recipientList)) {
                    throw new BusinessException("recipientList is empty", 400);
                }
                emailVo.setRecipientTo(recipientList);
                platformReleaseOperation.insertEmailAddress(recipientList, "recipient", "lts");//修改收件人地址
                List<String> carBonCopyList = ltsTransferTestEmailModel.getCarBonCopyList();//抄送人地址
                if (!CollectionUtils.isEmpty(carBonCopyList)) {
                    emailVo.setRecipientCc(carBonCopyList);
                    platformReleaseOperation.insertEmailAddress(carBonCopyList, "carBonCopy", "lts");//修改抄送人地址
                } else {
                    emailVo.setRecipientCc(null);
                    platformReleaseOperation.removeEmailAddress("carBonCopy", "lts");//删除抄送人地址
                }
                //获取发件人信息
                platformreleaseDelegateImpl.setAccountInfo(emailVo);
                EmailUtil.sendEmailCustomUser(emailVo);
            } catch (Exception e) {
                log.error(e.getMessage());
            }
        });
        return new MultiResponse().code(200).message("success");
    }

}