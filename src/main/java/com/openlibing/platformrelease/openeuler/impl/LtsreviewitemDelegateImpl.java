package com.openlibing.platformrelease.openeuler.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.TypeReference;
import com.openlibing.platformrelease.common.exception.BusinessException;
import com.openlibing.platformrelease.common.utils.HmacUtil;
import com.openlibing.platformrelease.common.utils.HttpRequestUtil;
import com.openlibing.platformrelease.common.utils.SecurityManagerUtil;
import com.openlibing.platformrelease.openeuler.delegate.LtsreviewitemDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.lts.*;
import com.openlibing.platformrelease.openeuler.entity.po.GiteeRepoPermissionPO;
import com.openlibing.platformrelease.openeuler.entity.po.JenkinsJobConfig;
import com.openlibing.platformrelease.openeuler.entity.vo.lts.LtsAtTestResultVo;
import com.openlibing.platformrelease.openeuler.entity.vo.lts.LtsFeatureVo;
import com.openlibing.platformrelease.openeuler.enums.YesOrNoEnum;
import com.openlibing.platformrelease.openeuler.operation.*;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class LtsreviewitemDelegateImpl implements LtsreviewitemDelegate {

    private static final Logger LOGGER = LoggerFactory.getLogger(LtsreviewitemDelegateImpl.class);


    @Value("${spring.profiles.active}")
    private String environment;

    @Value("${platform.release.sca.verification.verifySignHeader}")
    private String scaVerifySignHeader;

    @Autowired
    private ReleaseconfigurationDelegateImpl releaseconfigurationDelegate;

    @Autowired
    private LtsReviewItemOperation ltsReviewItemOperation;

    @Autowired
    private LtsRoundOperation ltsRoundOperation;

    @Autowired
    private LtsBaseInfoOperation ltsBaseInfoOperation;

    @Autowired
    private OpenEulerJenkinsOperation openEulerJenkinsOperation;

    @Autowired
    private GiteeRepoOperation giteeRepoOperation;

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    private final List<String> STATUS_LIST = Collections.unmodifiableList(Arrays.asList("pass", "fail"));

    /**
     * ISO文件路径枚举，用于传参校验
     */
    private static final List<String> ISO_PATHS = Collections.unmodifiableList(Arrays.asList(
            "/ISO/aarch64/",
            "/ISO/x86_64/",
            "/ISO/source/",
            "/edge_img/aarch64/",
            "/edge_img/x86_64/"
    ));

    /**
     * @param ltsAtTestResultModels AT测试结果
     * @param userId                用户id
     * @return 提交结果成功信息
     */
    @Override
    public MultiResponse submitAtTestResultList(LtsAtTestResultModels ltsAtTestResultModels, String userId) {
        try {
            // 1.横向鉴权
            if (releaseconfigurationDelegate.verifyPermissions(userId, "openEuler")) {
                throw new BusinessException("no permission", 400);
            }
            List<LtsAtTestResultModel> ltsAtTestResultModelList = ltsAtTestResultModels.getAtTestResultModels();
            // 2.内层对象属性参数校验
            for (LtsAtTestResultModel ltsAtTestResultModel : ltsAtTestResultModelList) {
                // 检查arch64Status是否不在statusList中
                boolean arch64StatusCheck = StringUtils.isNotBlank(ltsAtTestResultModel.getArrch64Status()) && !STATUS_LIST.contains(ltsAtTestResultModel.getArrch64Status());
                // 检查x8664Status是否不在statusList中
                boolean x8664StatusCheck = StringUtils.isNotBlank(ltsAtTestResultModel.getX8664Status()) && !STATUS_LIST.contains(ltsAtTestResultModel.getX8664Status());
                // 检查testSuiteId长度是否不等于24
                boolean testSuiteIdCheck = ltsAtTestResultModel.getTestSuiteId().length() != 24;
                // 如果任一条件满足，则抛出异常
                if (arch64StatusCheck || x8664StatusCheck || testSuiteIdCheck) {
                    throw new BusinessException("invalid data", 400);
                }
            }
            for (LtsAtTestResultModel ltsAtTestResultModel : ltsAtTestResultModelList) {
                Criteria criteria = new Criteria();
                criteria.and("roundId").is(ltsAtTestResultModels.getRoundId());
                criteria.and("testSuiteId").is(ltsAtTestResultModel.getTestSuiteId());
                Update update = new Update();
                update.set("roundId", ltsAtTestResultModels.getRoundId());
                update.set("arrch64Status", ltsAtTestResultModel.getArrch64Status());
                update.set("x8664Status", ltsAtTestResultModel.getX8664Status());
                ltsReviewItemOperation.savaOrUpdateAtTestResult(Query.query(criteria), update);
            }
            // 保存操作记录
            this.saveAtTestResultHistory(ltsAtTestResultModelList, ltsAtTestResultModels.getRoundId(), userId);
            return new MultiResponse().code(200).message("success");
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 保存AT测试结果历史记录
     *
     * @param ltsAtTestResultModelList AT测试结果列表
     * @param roundId                  轮次ID
     * @param userId                   用户ID
     */
    private void saveAtTestResultHistory(List<LtsAtTestResultModel> ltsAtTestResultModelList, String roundId, String userId) {
        Query query = new Query();
        query.with(Sort.by(Sort.Direction.ASC, "sortFlag"));
        List<LtsAtTestConfigModel> ltsAtTestConfigModels = ltsReviewItemOperation.queryAtTestConfigList(query);
        StringBuilder contentSb = new StringBuilder();
        // 将ltsAtTestResultModelList转换为Map
        Map<String, LtsAtTestResultModel> ltsAtTestResultMap = ltsAtTestResultModelList.stream()
                .collect(Collectors.toMap(LtsAtTestResultModel::getTestSuiteId, Function.identity()));
        // 遍历ltsAtTestConfigModels列表
        for (int i = 0; i < ltsAtTestConfigModels.size(); i++) {
            LtsAtTestConfigModel model = ltsAtTestConfigModels.get(i);
            String testSuiteName = model.getTestSuiteName();
            String id = model.getId();
            LtsAtTestResultModel resultModel = ltsAtTestResultMap.get(id);
            if (resultModel != null) {
                contentSb.append(testSuiteName + ":");
                if (StringUtils.isNotBlank(resultModel.getArrch64Status())) {
                    String arrch64Status = resultModel.getArrch64Status().equals("pass") ? "成功" : "失败";
                    contentSb.append("arrch64-" + arrch64Status);
                }
                if (StringUtils.isNotBlank(resultModel.getArrch64Status()) && StringUtils.isNotBlank(resultModel.getX8664Status())) {
                    contentSb.append(", "); // 添加逗号和空格
                }
                if (StringUtils.isNotBlank(resultModel.getX8664Status())) {
                    String x8664Status = resultModel.getX8664Status().equals("pass") ? "成功" : "失败";
                    contentSb.append("x8664-" + x8664Status);
                }
                // 只有在不是最后一个配置项时添加分号和空格
                if (i < ltsAtTestConfigModels.size() - 1) {
                    contentSb.append("; ");
                }
            }
        }
        this.saveItemHistoryById(roundId, userId, contentSb, "AT通过率");
    }

    /**
     * 保存评审项历史记录
     *
     * @param roundId   轮次ID
     * @param userId    用户ID
     * @param contentSb 内容
     * @param itemName  评审项名称
     */
    private void saveItemHistoryById(String roundId, String userId, StringBuilder contentSb, String itemName) {
        try {
            Query itemQuery = new Query();
            itemQuery.addCriteria(Criteria.where("roundId").is(roundId));
            itemQuery.addCriteria(Criteria.where("itemName").is(itemName));
            itemQuery.addCriteria(Criteria.where("delFlag").is(YesOrNoEnum.NO.getCode()));
            List<LtsReviewFieldItemRoundModel> ltsReviewFieldItemRoundModels = ltsReviewItemOperation.queryReviewFieldItemRoundByItemName(itemQuery);
            if (ltsReviewFieldItemRoundModels.size() != 1) {
                throw new BusinessException("获取轮次下评审项异常", 400);
            }
            String itemRoundId = ltsReviewFieldItemRoundModels.get(0).getId();
            GiteeRepoPermissionPO operatorInfo = giteeRepoOperation.findGiteeById(userId).get(0);
            LtsReviewItemHistoryModel ltsReviewItemHistoryModel = new LtsReviewItemHistoryModel();
            ltsReviewItemHistoryModel.setReviewItemId(itemRoundId);
            ltsReviewItemHistoryModel.setContent(contentSb.toString());
            ltsReviewItemHistoryModel.setOperatorId(userId);
            ltsReviewItemHistoryModel.setOperatorName(operatorInfo.getUserName());
            ltsReviewItemHistoryModel.setOperatingTime(dateFormat.format(new Date()));
            ltsReviewItemOperation.addItemHistory(ltsReviewItemHistoryModel);
        } catch (BusinessException e) {
            LOGGER.error("保存评审项历史记录异常", e);
        }
    }


    /**
     * 查询AT测试结果列表
     *
     * @param roundId 轮次id
     * @param userId  用户Id
     * @return at测试结果列表
     */
    @Override
    public MultiResponse queryAtTestResultList(String roundId, String userId) {
        try {
            // 1.横向鉴权
            if (releaseconfigurationDelegate.verifyPermissions(userId, "openEuler")) {
                throw new BusinessException("no permission", 400);
            }

            Criteria roundCriteria = new Criteria();
            roundCriteria.and("id").is(roundId);
            List<LtsReviewRoundModel> ltsReviewRoundModels = ltsReviewItemOperation.queryReviewRoundList(Query.query(roundCriteria));
            if (ltsReviewRoundModels.size() != 1) {
                throw new BusinessException("获取轮次信息异常", 400);
            }
            String reviewId = ltsReviewRoundModels.get(0).getReviewId();
            Criteria reviewCriteria = new Criteria();
            reviewCriteria.and("id").is(reviewId);
            List<LtsReviewItems> ltsReviewItems = ltsReviewItemOperation.queryReviewItemList(Query.query(reviewCriteria));
            if (ltsReviewItems.size() != 1) {
                throw new BusinessException("获取评审项信息异常", 400);
            }
            String reviewName = ltsReviewItems.get(0).getReviewName();
            String versionNumber = reviewName.substring(10);

            Query query = new Query();
            query.with(Sort.by(Sort.Direction.ASC, "sortFlag"));
            List<LtsAtTestConfigModel> ltsAtTestConfigModels = ltsReviewItemOperation.queryAtTestConfigList(query);
            Criteria criteria = new Criteria();
            criteria.and("roundId").is(roundId);
            List<LtsAtTestResultModel> ltsAtTestResultModels = ltsReviewItemOperation.queryAtTestResultList(Query.query(criteria));
            Map<String, LtsAtTestResultModel> ltsAtTestResultMap = ltsAtTestResultModels.stream().collect(Collectors.toMap(LtsAtTestResultModel::getTestSuiteId, Function.identity()));
            for (LtsAtTestConfigModel ltsAtTestConfigModel : ltsAtTestConfigModels) {
                LtsAtTestResultModel ltsAtTestResult = ltsAtTestResultMap.get(ltsAtTestConfigModel.getId());
                if (ltsAtTestResult != null) {
                    ltsAtTestConfigModel.setArrch64Status(ltsAtTestResult.getArrch64Status());
                    ltsAtTestConfigModel.setX8664Status(ltsAtTestResult.getX8664Status());
                }
            }
            List<LtsAtTestResultVo> ltsAtTestResultVoList = new ArrayList<>();
            for (LtsAtTestConfigModel ltsAtTestConfigModel : ltsAtTestConfigModels) {
                if (ltsAtTestConfigModel.getTestSuiteName().contains("RELEASE-NUMBER")) {
                    String replaceTestSuiteName = ltsAtTestConfigModel.getTestSuiteName().replace("RELEASE-NUMBER", versionNumber);
                    ltsAtTestConfigModel.setTestSuiteName(replaceTestSuiteName);
                }
                LtsAtTestResultVo ltsAtTestResultVo = new LtsAtTestResultVo();
                BeanUtils.copyProperties(ltsAtTestConfigModel, ltsAtTestResultVo);
                ltsAtTestResultVoList.add(ltsAtTestResultVo);
            }
            return new MultiResponse().code(200).message("success").result(ltsAtTestResultVoList);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 查询构建健康度列表
     *
     * @param roundId 轮次名称
     * @param userId  用户Id
     * @return 构建健康度列表
     */
    @Override
    public MultiResponse queryBuildingHealthResultList(String roundId, String userId) {
        try {
            // 1.横向鉴权
            if (releaseconfigurationDelegate.verifyPermissions(userId, "openEuler")) {
                throw new BusinessException("no permission", 400);
            }
            // 2.先去查询该轮次的下的结果列表
            Criteria criteria = new Criteria();
            criteria.and("roundId").is(roundId);
            List<LtsBuildingHealthResultModel> ltsBuildingHealthResultModels = ltsReviewItemOperation.queryBuildingHealthResultList(Query.query(criteria));
            if (!CollectionUtils.isEmpty(ltsBuildingHealthResultModels)) {
                return new MultiResponse().code(200).message("success").result(ltsBuildingHealthResultModels);
            }
            // 3.如果轮次下没有结果，则去获取轮次的发布件信息
            LtsReviewRoundModel ltsReviewRoundModel = ltsRoundOperation.queryRoundById(roundId);
            if (ltsReviewRoundModel == null) {
                throw new BusinessException("round is not exist", 400);
            }
            LtsReviewItems ltsReviewItems = ltsBaseInfoOperation.queryLtsReviewItemByReviewId(ltsReviewRoundModel.getReviewId());
            if (ltsReviewItems == null) {
                throw new BusinessException("review is not exist", 400);
            }
            String reviewName = ltsReviewItems.getReviewName().trim();
            String roundName = ltsReviewRoundModel.getRoundName();
            Query query = new Query();
            query.with(Sort.by(Sort.Direction.ASC, "sortFlag"));
            List<LtsBuildingHealthConfigModel> ltsBuildingHealthConfigModelList = ltsReviewItemOperation.queryBuildingHealthConfigList(query);
            String roundPath = null;
            try {
                String baseUrl = ltsBuildingHealthConfigModelList.get(0).getBaseUrl();
                String ebsPath = baseUrl + "EBS-" + reviewName + "/";
                Document doc = Jsoup.connect(ebsPath).get();
                Elements links = doc.select("a[href]");
                for (Element link : links) {
                    String href = link.attr("href");
                    if (href.startsWith(roundName)) {
                        roundPath = ebsPath + href;
                        break;
                    }
                }
                if (StringUtils.isBlank(roundPath)) {
                    throw new BusinessException("该轮次下未查询到对应发布件", 400);
                }
                List<String> deliverableNameList = getDeliverableNameList(reviewName, ltsBuildingHealthConfigModelList);
                List<LtsBuildingHealthResultModel> deliverableInfoList = getDeliverableInfoList(deliverableNameList, roundPath);
                for (LtsBuildingHealthConfigModel ltsBuildingHealthConfigModel : ltsBuildingHealthConfigModelList) {
                    ltsBuildingHealthConfigModel.setDeliverableName(reviewName + ltsBuildingHealthConfigModel.getDeliverableName());
                    for (LtsBuildingHealthResultModel ltsBuildingHealthResultModel : deliverableInfoList) {
                        if (ltsBuildingHealthConfigModel.getDeliverableName().equals(ltsBuildingHealthResultModel.getDeliverableName())) {
                            ltsBuildingHealthConfigModel.setDeliverableSize(ltsBuildingHealthResultModel.getDeliverableSize());
                        }
                    }
                }
                List<LtsBuildingHealthResultModel> ltsBuildingHealthResultList = new ArrayList<>();
                for (LtsBuildingHealthConfigModel ltsBuildingHealthConfigModel : ltsBuildingHealthConfigModelList) {
                    LtsBuildingHealthResultModel ltsBuildingHealthResultModel = new LtsBuildingHealthResultModel();
                    ltsBuildingHealthResultModel.setRoundId(roundId);
                    BeanUtils.copyProperties(ltsBuildingHealthConfigModel, ltsBuildingHealthResultModel, "id");
                    ltsBuildingHealthResultList.add(ltsBuildingHealthResultModel);
                }
                ltsReviewItemOperation.addLtsBuildingHealthResultList(ltsBuildingHealthResultList);
                return new MultiResponse().code(200).message("success").result(ltsBuildingHealthResultList);
            } catch (IOException e) {
                throw new BusinessException("获取构建结果失败，请检查路径", 400);
            }
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 获取发布件名称列表
     *
     * @param reviewName                       评审名称
     * @param ltsBuildingHealthConfigModelList 构建健康度配置列表
     * @return 发布件名称列表
     */
    private List<String> getDeliverableNameList(String reviewName, List<LtsBuildingHealthConfigModel> ltsBuildingHealthConfigModelList) {
        List<String> deliverables = new ArrayList<>();
        for (LtsBuildingHealthConfigModel ltsBuildingHealthConfigModel : ltsBuildingHealthConfigModelList) {
            deliverables.add(reviewName + ltsBuildingHealthConfigModel.getDeliverableName());
        }
        return deliverables;
    }

    /**
     * 获取构建健康度信息
     *
     * @param deliverableList 发布件名称列表
     * @param roundPath       轮次路径
     * @return 构建健康度信息列表
     */
    private List<LtsBuildingHealthResultModel> getDeliverableInfoList(List<String> deliverableList, String roundPath) throws IOException {
        List<LtsBuildingHealthResultModel> resultModelList = new ArrayList<>();
        try {
            for (String isoPath : ISO_PATHS) {
                Document document = Jsoup.connect(roundPath + isoPath).get();
                Elements trElement = document.select("tr");
                for (Element element : trElement) {
                    Element nameElement = element.selectFirst("td.link > a");
                    Element sizeElement = element.selectFirst("td.size");
                    if (nameElement == null || sizeElement == null) {
                        continue;
                    }
                    String name = nameElement.text();
                    String size = sizeElement.text();
                    if (StringUtils.isNotBlank(name) && StringUtils.isNotBlank(size) && deliverableList.contains(nameElement.text())) {
                        LtsBuildingHealthResultModel ltsBuildingHealthResultModel = new LtsBuildingHealthResultModel();
                        ltsBuildingHealthResultModel.setDeliverableName(name);
                        ltsBuildingHealthResultModel.setDeliverableSize(size);
                        resultModelList.add(ltsBuildingHealthResultModel);
                    }
                }
            }
            return resultModelList;
        } catch (IOException e) {
            throw new IOException("获取发布件信息失败，请检查路径");
        }
    }

    /**
     * 提交构建健康度结果
     *
     * @param ltsBuildingHealthResultModels 构建健康度结果列表
     * @param userId                        用户id
     * @return 提交结果
     */
    @Override
    public MultiResponse submitBuildingHealthResultList(List<LtsBuildingHealthResultModel> ltsBuildingHealthResultModels, String userId) {
        try {
            // 1.横向鉴权
            if (releaseconfigurationDelegate.verifyPermissions(userId, "openEuler")) {
                throw new BusinessException("no permission", 400);
            }
            Set<String> roundIds = new HashSet<>();
            for (LtsBuildingHealthResultModel ltsBuildingHealthResultModel : ltsBuildingHealthResultModels) {
                if (StringUtils.isBlank(ltsBuildingHealthResultModel.getId()) || StringUtils.isBlank(ltsBuildingHealthResultModel.getBuildingResult())) {
                    throw new BusinessException("id or buildingResult is empty", 400);
                }
                if (!STATUS_LIST.contains(ltsBuildingHealthResultModel.getBuildingResult()) || ltsBuildingHealthResultModel.getId().length() != 24) {
                    throw new BusinessException("invalid data", 400);
                }
                LtsBuildingHealthResultModel buildingHealthResultModel = ltsReviewItemOperation.queryBuildingHealthResultById(ltsBuildingHealthResultModel.getId());
                if (StringUtils.isBlank(buildingHealthResultModel.getRoundId())) {
                    throw new BusinessException("roundId 为空，请检查传参", 400);
                }
                roundIds.add(buildingHealthResultModel.getRoundId());
            }
            if (roundIds.size() != 1) {
                throw new BusinessException("轮次不一致，请检查传参", 400);
            }
            ltsReviewItemOperation.bulkUpdate(ltsBuildingHealthResultModels);
            this.savaBuildingResultHistory(ltsBuildingHealthResultModels, userId);

            return new MultiResponse().code(200).message("success");

        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 保存构建健康度结果操作历史
     *
     * @param ltsBuildingHealthResultModels 构建健康度结果列表
     */
    private void savaBuildingResultHistory(List<LtsBuildingHealthResultModel> ltsBuildingHealthResultModels, String userId) {
        // 1.拼接操作历史数据
        StringBuilder contentSb = new StringBuilder();
        List<String> ids = ltsBuildingHealthResultModels.stream().
                map(ltsBuildingHealthResultModel -> ltsBuildingHealthResultModel.getId()).
                collect(Collectors.toList());
        Criteria criteria = Criteria.where("id").in(ids);
        List<LtsBuildingHealthResultModel> resultModels = ltsReviewItemOperation.queryBuildingHealthResultList(Query.query(criteria));
        Map<String, LtsBuildingHealthResultModel> resultModelMap = resultModels.stream().collect(Collectors.toMap(LtsBuildingHealthResultModel::getId, Function.identity()));

        String passContent = this.generateContent(resultModelMap, ltsBuildingHealthResultModels, "pass");
        String failContent = this.generateContent(resultModelMap, ltsBuildingHealthResultModels, "fail");
        contentSb.append(passContent).append("\n").append(failContent);

        // 2.查询itemRoundId
        String roundId = resultModels.get(0).getRoundId();
        this.saveItemHistoryById(roundId, userId, contentSb, "构建健康度");
    }

    /**
     * 拼接操作历史数据
     *
     * @param resultModelMap                结果map
     * @param ltsBuildingHealthResultModels 结果列表
     * @param result                        结果
     * @return 操作历史数据
     */
    private String generateContent(Map<String, LtsBuildingHealthResultModel> resultModelMap, List<LtsBuildingHealthResultModel> ltsBuildingHealthResultModels, String result) {
        List<String> resultIds = ltsBuildingHealthResultModels.stream().
                filter(ltsBuildingHealthResultModel -> result.equals(ltsBuildingHealthResultModel.getBuildingResult())).
                map(LtsBuildingHealthResultModel::getId).
                collect(Collectors.toList());
        String status = "pass".equals(result) ? "成功" : "失败";
        StringBuilder content = new StringBuilder(status + "：");
        for (int i = 0; i < resultIds.size(); i++) {
            String id = resultIds.get(i);
            if (i == resultIds.size() - 1) {
                content.append(resultModelMap.get(id).getDeliverableName() + "-" + resultModelMap.get(id).getDeliverableSize());
            } else {
                content.append(resultModelMap.get(id).getDeliverableName() + "-" + resultModelMap.get(id).getDeliverableSize()).append(", ");
            }
        }
        return content.toString();
    }

    /**
     * 获取构建健康度结果列表
     *
     * @param ltsFeatureModel 需求对象列表
     * @param userId          用户id
     * @return 构建健康度结果列表
     */
    @Override
    public MultiResponse queryFeatureList(LtsFeatureModel ltsFeatureModel, String userId) {
        try {
            // 1.横向鉴权
            if (releaseconfigurationDelegate.verifyPermissions(userId, "openEuler")) {
                throw new BusinessException("no permission", 400);
            }
            // 2.通过传进来的reviewId查询reviewName
            Criteria criteria = new Criteria();
            criteria.and("_id").is(ltsFeatureModel.getReviewId());
            List<LtsReviewItems> ltsReviewItemsList = ltsBaseInfoOperation.queryLtsReview(Query.query(criteria));
            if (CollectionUtils.isEmpty(ltsReviewItemsList)) {
                throw new BusinessException("review is not exist", 400);
            }
            String reviewName = ltsReviewItemsList.get(0).getReviewName().trim();
            // 3.通过jobName查询gitee地址前缀
            JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName("gitee-url-prefix-http");
            String giteeUrlPrefix = jenkinsJobConfig.getJenkinsUrl();
            String finalUrl = giteeUrlPrefix + "openeuler/release-management/raw/master/" + reviewName + "/release-plan.md";
            List<LtsFeatureVo> featureList = this.getFeatureList(finalUrl);
            // 手动分页
            int totalNum = featureList.size();
            int startIndex = (ltsFeatureModel.getCurrentPage() - 1) * ltsFeatureModel.getPageSize();
            Map<String, Object> result = new LinkedHashMap<>();
            if (startIndex >= totalNum) {
                result.put("totalNumber", totalNum);
                result.put("featureList", Collections.emptyList());
                return new MultiResponse().code(200).message("success").result(result);
            }
            int endIndex = Math.min(startIndex + ltsFeatureModel.getPageSize(), totalNum);
            result.put("totalNumber", totalNum);
            result.put("featureList", featureList.subList(startIndex, endIndex));
            return new MultiResponse().code(200).message("success").result(result);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        } catch (IOException e) {
            return new MultiResponse().message(e.getMessage()).code(400);
        }
    }

    /**
     * 获取feature列表
     *
     * @param finalUrl 获取feature列表的url
     * @return feature列表
     */
    private List<LtsFeatureVo> getFeatureList(String finalUrl) throws IOException {
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder().url(finalUrl).build();
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new BusinessException("获取feature列表失败，请检查路径", 400);
            }
            // 获取网页内容并解析
            String content = response.body().string();
            Document doc = Jsoup.parse(content);
            Elements body = doc.select("body");
            String bodyHtml = body.first().html();
            String featureListHtml = bodyHtml.substring(bodyHtml.indexOf("Accepted(已验收)"));
            int startIndex = -1;
            for (int i = 0; i < 12; i++) {
                startIndex = featureListHtml.indexOf('|', startIndex + 1);
                if (startIndex == -1) {
                    break;
                }
            }
            int endIndex = featureListHtml.lastIndexOf('|');
            String featureList = featureListHtml.substring(startIndex + 1, endIndex).replace(" ", "");
            String[] rows = featureList.split("\\|\\|");
            List<LtsFeatureVo> resultList = new ArrayList<>();
            for (String row : rows) {
                String trim = row.replace("|", " ").trim();
                String[] cols = trim.split(" ");
                if (cols.length < 5) {
                    continue;
                }
                LtsFeatureVo ltsFeatureModel = new LtsFeatureVo();
                ltsFeatureModel.setIssue(cols[0].substring(1, 7));
                ltsFeatureModel.setIssueLink(cols[0].substring(9, cols[0].indexOf(')')));
                ltsFeatureModel.setFeature(cols[1]);
                ltsFeatureModel.setStatus(cols[2]);
                ltsFeatureModel.setSig(cols[3]);
                ltsFeatureModel.setOwner(cols[4].substring(1, cols[4].indexOf(']')));
                ltsFeatureModel.setOwnerLink(cols[4].substring(cols[4].indexOf('(') + 1, cols[4].indexOf(')')));
                resultList.add(ltsFeatureModel);
            }
            return resultList;
        } catch (Exception e) {
            LOGGER.error("获取feature列表失败", e);
            return Collections.emptyList();
        }
    }

    /**
     * 查询开源合规详情
     *
     * @param queryOpenSourceComplianceModel 查询参数
     * @param userId                         用户id
     * @return 结果
     */
    @Override
    public MultiResponse queryOpenSourceComplianceDetails(QueryOpenSourceComplianceModel queryOpenSourceComplianceModel, String userId) {
        try {
            // 1.横向鉴权
            if (releaseconfigurationDelegate.verifyPermissions(userId, "openEuler")) {
                throw new BusinessException("no permission", 400);
            }
            List<LtsOpenSourceComplianceModel> ltsOpenSourceComplianceModelList = this.getLtsOpenSourceComplianceModelList(queryOpenSourceComplianceModel);
            if (ltsOpenSourceComplianceModelList == null) {
                throw new BusinessException("数据获取异常", 400);
            }
            List<LtsOpenSourceComplianceModel> resultList = ltsOpenSourceComplianceModelList.stream()
                    .sorted(Comparator.comparing(LtsOpenSourceComplianceModel::getRepository))
                    .collect(Collectors.toList());
            Map<String, Object> result = new LinkedHashMap<>();
            // 手动分页
            int totalNum = resultList.size();
            int startIndex = (queryOpenSourceComplianceModel.getCurrentPage() - 1) * queryOpenSourceComplianceModel.getPageSize();
            if (startIndex >= totalNum) {
                result.put("totalNumber", totalNum);
                result.put("list", Collections.emptyList());
                return new MultiResponse().code(200).message("success").result(result);
            }
            int endIndex = Math.min(startIndex + queryOpenSourceComplianceModel.getPageSize(), totalNum);
            result.put("totalNumber", totalNum);
            result.put("list", resultList.subList(startIndex, endIndex));
            return new MultiResponse().code(200).message("success").result(result);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }


    /**
     * 查询开源合规统计数据
     *
     * @param userId 用户id
     * @return 结果
     */
    @Override
    public MultiResponse queryOpenSourceComplianceStatisticalData(QueryOpenSourceComplianceModel queryOpenSourceComplianceModel, String userId) {
        try {
            // 1.横向鉴权
            if (releaseconfigurationDelegate.verifyPermissions(userId, "openEuler")) {
                throw new BusinessException("no permission", 400);
            }
            List<LtsOpenSourceComplianceModel> ltsOpenSourceComplianceModelList = this.getLtsOpenSourceComplianceModelList(queryOpenSourceComplianceModel);
            if (ltsOpenSourceComplianceModelList == null) {
                throw new BusinessException("数据获取异常", 400);
            }
            List<LtsOpenSourceComplianceModel> resultList = ltsOpenSourceComplianceModelList.stream()
                    .sorted(Comparator.comparing(LtsOpenSourceComplianceModel::getRepository))
                    .collect(Collectors.toList());
            List<LtsOpenSourceComplianceModel> unConfirmedRepoList = resultList.stream().filter(model -> model.getUnConfirmedFileNum() != 0).collect(Collectors.toList());
            Integer totalRiskFileNum = resultList.stream()
                    .mapToInt(LtsOpenSourceComplianceModel::getRiskFileNum)
                    .sum();
            Integer totalUnConfirmedFileNum = resultList.stream()
                    .mapToInt(LtsOpenSourceComplianceModel::getUnConfirmedFileNum)
                    .sum();
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("repoData", this.calculateConfirmedStatisticalData(resultList.size(), unConfirmedRepoList.size()));
            result.put("fileData", this.calculateConfirmedStatisticalData(totalRiskFileNum, totalUnConfirmedFileNum));
            return new MultiResponse().code(200).message("success").result(result);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 计算已确认文件数占比
     *
     * @param totalNum         总文件数
     * @param unUnConfirmedNum 未确认文件数
     * @return 结果
     */
    private LinkedHashMap<String, Object> calculateConfirmedStatisticalData(Integer totalNum, Integer unUnConfirmedNum) {
        int confirmedNum = totalNum - unUnConfirmedNum;
        double rate = totalNum > 0 ? (double) confirmedNum / totalNum * 100 : 100;
        BigDecimal rateBD = new BigDecimal(Double.toString(rate));
        // 进行四舍五入到小数点后一位
        BigDecimal roundedRate = rateBD.multiply(new BigDecimal("10"))
                .setScale(0, RoundingMode.HALF_UP)
                .divide(new BigDecimal("10"), 1, RoundingMode.HALF_UP);
        LinkedHashMap<String, Object> summary = new LinkedHashMap<>();
        summary.put("total", totalNum);
        summary.put("complete", confirmedNum);
        summary.put("incomplete", unUnConfirmedNum);
        summary.put("rate", roundedRate + "%");
        return summary;
    }

    /**
     * 查询开源合规详情
     *
     * @param queryOpenSourceComplianceModel 查询参数
     * @return 结果
     */
    private List<LtsOpenSourceComplianceModel> getLtsOpenSourceComplianceModelList(QueryOpenSourceComplianceModel queryOpenSourceComplianceModel) {
        try {
            JenkinsJobConfig jenkinsJobConfig = "prod".equals(environment) ?
                    openEulerJenkinsOperation.queryJobConfigByJobName("open-source-compliance-prod") : openEulerJenkinsOperation.queryJobConfigByJobName("open-source-compliance-beta");
            int perPage = 200;
            // 获取第一页数据
            UriComponentsBuilder firstBuilder = UriComponentsBuilder.fromHttpUrl(jenkinsJobConfig.getJenkinsUrl())
                    .queryParam("community", "openeuler")
                    .queryParam("pageNo", 1)
                    .queryParam("pageSize", perPage);
            String firstPageUrl = firstBuilder.toUriString();
            Map<String, String> verifySignHeaderMap = getVerifySignHeaderMap();
            Response firstResponse = HttpRequestUtil.sendGet(firstPageUrl, verifySignHeaderMap);
            if (firstResponse.body() == null) {
                throw new BusinessException("首页数据请求异常", 400);
            }
            String firstPageResponse = firstResponse.body().string();
            Map<String, Object> firstPageMap = JSON.parseObject(firstPageResponse, new TypeReference<Map<String, Object>>() {
            });
            if (!Objects.equals(firstPageMap.get("code"), 200)) {
                throw new BusinessException("首页数据请求异常", 400);
            }
            // 检查 data 是否为 Map<String, Object> 类型
            Object dataObj = firstPageMap.get("data");
            if (!(dataObj instanceof Map)) {
                throw new BusinessException("响应数据格式错误", 400);
            }
            Map<String, Object> dataMap = (Map<String, Object>) dataObj;
            int total = (int) dataMap.get("total");
            List<LtsOpenSourceComplianceModel> firstPageData = JSON.parseArray(dataMap.get("list").toString(), LtsOpenSourceComplianceModel.class);
            List<LtsOpenSourceComplianceModel> resultList = new ArrayList<>(firstPageData);
            // 获取剩余页数据
            if (total > perPage) {
                int totalPage = (total + perPage - 1) / perPage;
                List<CompletableFuture<List<LtsOpenSourceComplianceModel>>> futures = new ArrayList<>();
                for (int i = 2; i <= totalPage; i++) {
                    CompletableFuture<List<LtsOpenSourceComplianceModel>> future = getCurrentPageData(queryOpenSourceComplianceModel, jenkinsJobConfig, i);
                    futures.add(future);
                }
                // 使用CompletableFuture.allOf等待所有任务完成
                CompletableFuture<Void> allFutures = CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
                allFutures.join(); // 阻塞直到所有CompletableFuture完成
                // 合并结果
                for (CompletableFuture<List<LtsOpenSourceComplianceModel>> future : futures) {
                    resultList.addAll(future.get()); // 获取并添加每个CompletableFuture的结果
                }
            }
            return resultList;
        } catch (Exception e) {
            LOGGER.error("查询版本开源合规扫描结果列表失败: ", e);
            return null;
        }
    }

    /**
     * 并发获取当前页数据
     *
     * @param queryOpenSourceComplianceModel 查询参数
     * @param jenkinsJobConfig               jenkinsJobConfig
     * @param i                              页数
     * @return 结果
     */
    private CompletableFuture<List<LtsOpenSourceComplianceModel>> getCurrentPageData(
            QueryOpenSourceComplianceModel queryOpenSourceComplianceModel,
            JenkinsJobConfig jenkinsJobConfig,
            int i) {
        int perPage = 200;
        return CompletableFuture.supplyAsync(() -> getPageData(queryOpenSourceComplianceModel, jenkinsJobConfig, i, perPage));
    }

    /**
     * 获取当前页数据
     *
     * @param queryOpenSourceComplianceModel 查询参数
     * @param jenkinsJobConfig               jenkinsJobConfig
     * @param currentPage                    页数
     * @param perPage                        每页数量
     * @return 结果
     */
    private List<LtsOpenSourceComplianceModel> getPageData(
            QueryOpenSourceComplianceModel queryOpenSourceComplianceModel,
            JenkinsJobConfig jenkinsJobConfig,
            int currentPage,
            int perPage) {

        try {
            UriComponentsBuilder currentBuilder = UriComponentsBuilder.fromHttpUrl(jenkinsJobConfig.getJenkinsUrl())
                    .queryParam("community", "openeuler")
                    .queryParam("pageNo", currentPage)
                    .queryParam("pageSize", perPage);

            String currentPageUrl = currentBuilder.toUriString();
            Map<String, String> verifySignHeaderMap = getVerifySignHeaderMap();
            Response currentPageResponse = HttpRequestUtil.sendGet(currentPageUrl, verifySignHeaderMap);
            if (currentPageResponse.body() == null) {
                throw new BusinessException("后续页数据请求异常", 400);
            }
            String currentPageResponseBody = currentPageResponse.body().string();
            Map<String, Object> currentPageMap = JSON.parseObject(currentPageResponseBody, new TypeReference<Map<String, Object>>() {
            });
            if (!Objects.equals(currentPageMap.get("code"), 200)) {
                throw new BusinessException("后续页数据请求异常", 400);
            }
            // 检查 data 是否为 Map<String, Object> 类型
            Object currentDataObj = currentPageMap.get("data");
            if (!(currentDataObj instanceof Map)) {
                throw new BusinessException("响应数据格式错误", 400);
            }
            Map<String, Object> currentDataMap = (Map<String, Object>) currentDataObj;
            return JSON.parseArray(currentDataMap.get("list").toString(), LtsOpenSourceComplianceModel.class);
        } catch (Exception e) {
            LOGGER.error("查询版本开源合规扫描结果列表失败: ", e);
            return null;
        }
    }

    public Map<String, String> getVerifySignHeaderMap() {
        Map<String, String> headerMap = new HashMap<>();
        try {
            String verifySignHeaderDecrypt = SecurityManagerUtil.decrypt(scaVerifySignHeader);
            Map<String, String> verifySignHeaderMap = JSONObject.parseObject(verifySignHeaderDecrypt, Map.class);
            String timestamp = String.valueOf(System.currentTimeMillis());
            String appId = verifySignHeaderMap.get("appId");
            String secretKey = verifySignHeaderMap.get("secretKey");
            String sign = HmacUtil.getBase64HmacSHA256(secretKey, appId + timestamp);

            headerMap.put("timestamp", timestamp);
            headerMap.put("appId", appId);
            headerMap.put("sign", sign);
        } catch (Exception e) {
            LOGGER.error("verifySign generate error");
        }
        return headerMap;
    }
}