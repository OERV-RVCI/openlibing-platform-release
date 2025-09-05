package com.openlibing.platformrelease.openeuler.impl;

import com.openlibing.platformrelease.common.utils.PermissionsVerifyUtil;
import com.openlibing.platformrelease.openeuler.delegate.PlatformboardDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.PlatformBoardQueryModel;
import com.openlibing.platformrelease.openeuler.entity.model.ReviewInfoModel;
import com.openlibing.platformrelease.openeuler.entity.vo.platformboard.BugFixesVo;
import com.openlibing.platformrelease.openeuler.entity.vo.platformboard.CveOrBugfixSumVo;
import com.openlibing.platformrelease.openeuler.operation.PlatformBoardOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.map.HashedMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
public class PlatformboardDelegateImpl implements PlatformboardDelegate {

    @Autowired
    private PlatformBoardOperation platformBoardOperation;


    /**
     * 查询发布情况概览
     * @param queryModel
     * @param userId
     * @return
     */
    @Override
    public MultiResponse queryPlatformCveOrBugfixSumList(PlatformBoardQueryModel queryModel, String userId) {
        try {
            if (PermissionsVerifyUtil.permissionsVerifyByOpenEuler(userId)) {
                return new MultiResponse().code(400).message("No permission");
            }
            if (!"cve".equals(queryModel.getQueryType()) && !"bugfix".equals(queryModel.getQueryType())) {
                return new MultiResponse().code(400).message("Invalid query type").result(null);
            }
            // 验证时间范围
            MultiResponse timeRangeValidationResponse = validateTimeRange(queryModel);
            if (timeRangeValidationResponse != null) {
                return timeRangeValidationResponse;
            }

            // 查询评审单数据
            List<ReviewInfoModel> reviewInfoModelList = platformBoardOperation.queryReviewLst(queryModel.getCreateTimeStart(), queryModel.getCreateTimeEnd());
            if (reviewInfoModelList.isEmpty()) {
                Map<String, Object> result = new HashMap<>();
                result.put("header", new ArrayList<>());
                result.put("rows", new ArrayList<>());
                return new MultiResponse().code(200).message("success").result(result);
            }
            Map<String, Object> result = queryPlatformCveOrBugfixSumListResult(queryModel.getQueryType(), reviewInfoModelList);

            return new MultiResponse().code(200).message("success").result(result);
        } catch (Exception e) {
            return new MultiResponse().code(500).message("Internal Server Error").result(null);
        }
    }

    public Map<String, Object> queryPlatformCveOrBugfixSumListResult(String queryType, List<ReviewInfoModel> reviewInfoModelList) {
        // 一次性查询所有 CVE 或 Bugfix 总数
        List<String> reviewIds = reviewInfoModelList.stream()
                .map(ReviewInfoModel::getId)
                .collect(Collectors.toList());

        Map<String, Long> sumTotalMap = platformBoardOperation.queryAllCveOrBugfixSumTotals(reviewIds, queryType);

        List<CveOrBugfixSumVo> cveOrBugfixSumVoList = reviewInfoModelList.stream()
                .map(reviewInfoModel -> CveOrBugfixSumVo.builder()
                        .versionNumSub(reviewInfoModel.getVersionNumSub())
                        .updateDateName(reviewInfoModel.getUpdateDateName())
                        .sumTotal(sumTotalMap.getOrDefault(reviewInfoModel.getId(), 0L))
                        .build())
                .collect(Collectors.toList());

        // 用于存储最终结果的 Map
        LinkedHashMap<String, Map<String, Long>> rowData = new LinkedHashMap<>();
        LinkedHashSet<String> headers = new LinkedHashSet<>();

        for (CveOrBugfixSumVo vo : cveOrBugfixSumVoList) {
            String rowKey = vo.getUpdateDateName();
            String columnKey = vo.getVersionNumSub();
            long value = vo.getSumTotal();
            // 将数据按行存储
            rowData.computeIfAbsent(rowKey, k -> new HashMap<>()).put(columnKey, value);
            // 收集所有列名
            headers.add(columnKey);
        }

        // 构造结果 Map
        Map<String, Object> result = new HashMap<>();

        // 添加表头
        List<String> headerList = new ArrayList<>(headers);
        result.put("header", headerList);

        // 添加行数据
        List<LinkedHashMap<String, Object>> rowsList = new ArrayList<>();
        for (Map.Entry<String, Map<String, Long>> rowEntry : rowData.entrySet()) {
            LinkedHashMap<String, Object> rowMap = new LinkedHashMap<>();
            rowMap.put("updateDateName", rowEntry.getKey());

            List<Long> rowValues = new ArrayList<>();
            for (String header : headerList) {
                rowValues.add(rowEntry.getValue().getOrDefault(header, 0L)); // 如果某列没有数据，默认填充 0
            }

            rowMap.put("values", rowValues);
            rowsList.add(rowMap);
        }
        result.put("rows", rowsList);
        return result;
    }

    // 验证时间范围
    public MultiResponse validateTimeRange(PlatformBoardQueryModel queryModel) {
        final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        final int MAX_DAYS_BETWEEN = 62;

        if (queryModel.getCreateTimeStart() == null || queryModel.getCreateTimeEnd() == null) {
            return new MultiResponse().code(400).message("Time range is required").result(null);
        }

        try {
            LocalDate startDate = LocalDate.parse(queryModel.getCreateTimeStart(), DATE_FORMAT);
            LocalDate endDate = LocalDate.parse(queryModel.getCreateTimeEnd(), DATE_FORMAT);

            if (startDate.isAfter(endDate)) {
                return new MultiResponse().code(400).message("Invalid time range: start date should be before end date").result(null);
            }

            long daysBetween = ChronoUnit.DAYS.between(startDate, endDate);
            if (daysBetween > MAX_DAYS_BETWEEN) {
                return new MultiResponse().code(400).message("Time range should not exceed two months").result(null);
            }

            return null; // 验证通过
        } catch (DateTimeParseException e) {
            log.error("Error validating time range: Invalid date format", e);
            return new MultiResponse().code(400).message("Invalid date format").result(null);
        } catch (Exception e) {
            log.error("Error validating time range", e);
            return new MultiResponse().code(400).message("An unexpected error occurred").result(null);
        }
    }

    /**
     * 查询高危漏洞修复概览
     * @param queryModel
     * @param userId
     * @return
     */
    @Override
    public MultiResponse queryBugFixesList(PlatformBoardQueryModel queryModel, String userId) {
        if (PermissionsVerifyUtil.permissionsVerifyByOpenEuler(userId)) {
            return new MultiResponse().code(400).message("No permission");
        }
        // 验证时间范围
        MultiResponse timeRangeValidationResponse = validateTimeRange(queryModel);
        if (timeRangeValidationResponse != null) {
            return timeRangeValidationResponse;
        }

        Map<String, Object> result = new HashedMap<>();
        // 查询评审单数据
        List<ReviewInfoModel> reviewInfoModelList = platformBoardOperation.queryReviewLst(queryModel.getCreateTimeStart(), queryModel.getCreateTimeEnd());
        if (reviewInfoModelList.isEmpty()) {
            result.put("totalNumber", 0);
            result.put("list", new ArrayList<>());
            return new MultiResponse().code(200).message("success").result(result);
        }
        // 获取所有评审单的 ID
        List<String> reviewIds = reviewInfoModelList.stream()
                .map(ReviewInfoModel::getId)
                .collect(Collectors.toList());

        // 查询所有评审单的CVE数据
        Criteria criteria = new Criteria();
        criteria.and("reviewId").in(reviewIds)
                .and("isDelete").is(0)
                .and("type").is("cve")
                .and("operations").is("accept")
                .and("scoreNumber").gte(7);

        List<BugFixesVo> resultList = platformBoardOperation.queryCveList(new Query().addCriteria(criteria));

        Set<String> seenKeys = new HashSet<>();
        List<BugFixesVo> uniqueList = resultList.stream()
                .filter(vo -> {
                    String key = vo.getIssueTitle() + "||" + vo.getSoftware(); // 组合唯一标识符
                    return !seenKeys.contains(key) && seenKeys.add(key); // 第一次出现时添加到集合中
                })
                .sorted((vo1, vo2) -> Double.compare(vo2.getScoreNumber(), vo1.getScoreNumber())) // 按照scoreNumber倒序排序
                .collect(Collectors.toList());

        result.put("totalNumber", uniqueList.size());
        result.put("list", getResult(uniqueList, queryModel.getCurrentPage(), queryModel.getPageSize()));
        return new MultiResponse().code(200).message("success").result(result);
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
     * 查询缺陷修复各sig占比
     * @param queryModel
     * @param userId
     * @return
     */
    @Override
    public MultiResponse querySigProportionList(PlatformBoardQueryModel queryModel, String userId) {
        try {
            if (PermissionsVerifyUtil.permissionsVerifyByOpenEuler(userId)) {
                return new MultiResponse().code(400).message("No permission");
            }
            // 验证时间范围
            MultiResponse timeRangeValidationResponse = validateTimeRange(queryModel);
            if (timeRangeValidationResponse != null) {
                return timeRangeValidationResponse;
            }

            // 查询评审单数据
            List<ReviewInfoModel> reviewInfoModelList = platformBoardOperation.queryReviewLst(queryModel.getCreateTimeStart(), queryModel.getCreateTimeEnd());
            if (reviewInfoModelList.isEmpty()) {
                Map<String, Object> result = new HashMap<>();
                result.put("header", new ArrayList<>());
                result.put("rows", new ArrayList<>());
                return new MultiResponse().code(200).message("success").result(result);
            }

            List<String> reviewIds = reviewInfoModelList.stream()
                    .map(ReviewInfoModel::getId)
                    .collect(Collectors.toList());
            Set<String> sigNameSet = platformBoardOperation.queryAllCveAndBugfixSigNameSet(reviewIds);
            if (sigNameSet.isEmpty()) {
                Map<String, Object> result = new HashMap<>();
                result.put("header", new ArrayList<>());
                result.put("rows", new ArrayList<>());
                return new MultiResponse().code(200).message("success").result(result);
            }


            Map<String, Object> result = querySigProportionListResult(reviewInfoModelList, reviewIds, sigNameSet);

            return new MultiResponse().code(200).message("success").result(result);
        } catch (Exception e) {
            return new MultiResponse().code(500).message("Internal Server Error").result(null);
        }
    }

    public Map<String, Object> querySigProportionListResult(List<ReviewInfoModel> reviewInfoModelList
            , List<String> reviewIds
            , Set<String> sigNameSet) {
        // 构建 reviewId 到 versionNumSub 的映射
        Map<String, String> reviewIdToVersionMap = reviewInfoModelList.stream()
                .collect(Collectors.toMap(ReviewInfoModel::getId, ReviewInfoModel::getVersionNumSub));

        // 一次性查询所有需要的数据
        Map<String, Map<String, Long>> sumMap = platformBoardOperation.queryAllCveAndBugfixSigNameSum(reviewIds, sigNameSet, reviewIdToVersionMap);

        // 构造结果 Map
        Map<String, Object> result = new HashMap<>();

        // 添加表头
        List<String> headerList = reviewInfoModelList.stream()
                .map(ReviewInfoModel::getVersionNumSub)
                .distinct()
                .collect(Collectors.toList());
        headerList.add("合计"); // 将“合计”列添加到最后
        result.put("header", headerList);

        // 添加行数据
        List<LinkedHashMap<String, Object>> rowsList = new ArrayList<>();
        for (String sigName : sigNameSet) {
            LinkedHashMap<String, Object> rowMap = new LinkedHashMap<>();
            rowMap.put("updateDateName", sigName);

            List<Long> rowValues = new ArrayList<>();
            long totalSum = 0L;
            for (String versionNumSub : headerList.subList(0, headerList.size() - 1)) {
                long value = sumMap.getOrDefault(sigName, Collections.emptyMap()).getOrDefault(versionNumSub, 0L);
                rowValues.add(value);
                totalSum += value;
            }

            rowValues.add(totalSum); // 添加合计值
            rowMap.put("values", rowValues);
            rowsList.add(rowMap);
        }

        // 按照合计的数据倒序排序
        rowsList.sort((row1, row2) -> {
            List<Long> values1 = (List<Long>) row1.get("values");
            List<Long> values2 = (List<Long>) row2.get("values");
            Long sum1 = values1.get(values1.size() - 1);
            Long sum2 = values2.get(values2.size() - 1);
            return sum2.compareTo(sum1);
        });

        result.put("rows", rowsList);
        return result;
    }

}