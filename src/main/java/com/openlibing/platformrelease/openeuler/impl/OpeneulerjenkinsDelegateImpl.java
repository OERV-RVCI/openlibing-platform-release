package com.openlibing.platformrelease.openeuler.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.TypeReference;
import com.google.gson.Gson;
import com.openlibing.platformrelease.common.exception.BusinessException;
import com.openlibing.platformrelease.common.utils.GiteeUtil;
import com.openlibing.platformrelease.common.utils.HttpRequestUtil;
import com.openlibing.platformrelease.common.utils.SecurityManagerUtil;
import com.openlibing.platformrelease.openeuler.delegate.OpeneulerjenkinsDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.*;
import com.openlibing.platformrelease.openeuler.entity.po.*;
import com.openlibing.platformrelease.openeuler.entity.po.virusscan.VirusScanDetail;
import com.openlibing.platformrelease.openeuler.entity.po.virusscan.VirusScanPO;
import com.openlibing.platformrelease.openeuler.entity.po.virusscan.VirusScanResultPO;
import com.openlibing.platformrelease.openeuler.entity.vo.ReleaseVo;
import com.openlibing.platformrelease.openeuler.entity.vo.vulnerability.BinaryVulnerabilityResultVo;
import com.openlibing.platformrelease.openeuler.enums.*;
import com.openlibing.platformrelease.openeuler.operation.OpenEulerJenkinsOperation;
import com.openlibing.platformrelease.openeuler.operation.PublishReviewOperation;
import com.openlibing.platformrelease.openeuler.operation.ReleaseConfigurationOperation;
import com.openlibing.platformrelease.openeuler.service.OpenEulerPublishService;
import com.openlibing.platformrelease.openeuler.service.PublishService;
import com.openlibing.platformrelease.openeuler.taskhandler.CVSSCalculator;
import lombok.extern.log4j.Log4j2;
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
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * openEuler发布前置任务触发相关
 *
 * @author jrsgxtc
 * @since 2022/10/31
 */
@Log4j2
@Component
public class OpeneulerjenkinsDelegateImpl implements OpeneulerjenkinsDelegate {
    private static final Logger LOGGER = LoggerFactory.getLogger(OpeneulerjenkinsDelegateImpl.class);
    public static final String[] ARCH_LIST = {"aarch64", "x86_64", "source"};
    @Autowired
    private OpenEulerJenkinsOperation openEulerJenkinsOperation;

    @Autowired
    private PublishReviewOperation publishReviewOperation;

    @Autowired
    private PublishreviewDelegateImpl publishreviewDelegateImpl;

    @Autowired
    private FileDownloadDelegateImpl fileDownloadDelegate;

    @Autowired
    @Qualifier("publishTaskExecutor")
    private ThreadPoolTaskExecutor publishTaskExecutor;

    @Autowired
    private PlatformreleaseDelegateImpl platformreleaseDelegateImpl;

    @Autowired
    VssDelegateImpl vssDelegate;

    @Autowired
    private ReleaseConfigurationOperation releaseConfigurationOperation;

    @Value("${platform.release.verification.service.token}")
    private String verificationServiceToken;

    @Value("${platform.release.archive.info}")
    private String archiveInfo;

    /**
     * 开发者反馈cve/bugfix
     *
     * @param userId 用户id
     * @param operateType 操作类型
     * @param reviewId  评审单id
     * @param issuePr issuePr
     * @param issueId issueId
     * @return MultiResponse
     */
    @Override
    public MultiResponse addCveOrBugfix(String userId, String operateType, String reviewId, String issuePr, String issueId) {
        String operateId = getOperateId(userId, operateType);
        try {
            List<String> issueIdList;
            if (issueId.contains(",")) {
                issueIdList = Arrays.asList(issueId.split(","));
            } else {
                issueIdList = new ArrayList<>();
                issueIdList.add(issueId);
            }
            List<CveAndBugfixModel> cveAndBugfixModelList = new ArrayList<>();
            for (String issueIdString : issueIdList) {
                isCreatorId(userId, "", reviewId);
                CveAndBugfixModel cveAndBugfixModel = openEulerJenkinsOperation.queryCveOrBugfix(issueIdString, reviewId);
                if (Objects.nonNull(cveAndBugfixModel)) {
                    continue;
                }
                String url = GiteeUtil.getPublicNetworkAddress(SundryConstantName.GITEE_KEY)
                        + "api/v5/enterprises/open_euler/issues/{number}";
                url = url.replace("{number}", issueIdString);
                String accessToken = GiteeUtil.getAccessToken();
                url += "?access_token=" + accessToken;
                Response response = HttpRequestUtil.getResponse(url);
                switch (response.code()) {
                    case (404):
                        throw new BusinessException("解析失败,找不到目标issue", 404);
                    case (401):
                        throw new BusinessException("解析失败,无权限连接目标仓", 401);
                    default:
                }
                if (Objects.isNull(response.body())) {
                    throw new BusinessException("response body is empty", 401);
                }
                String responseStr;
                try {
                    responseStr = response.body().string();
                } catch (IOException e) {
                    throw new BusinessException("解析失败", 400);
                }
                Map<String, Object> resultMap = JSONObject.parseObject(responseStr, HashMap.class);
                ReviewInfoModel info = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
                CveAndBugfixModel model = getCveOrBugfixInfo(issueIdString, issuePr, reviewId, resultMap, "手动添加", info.getVersionNum(), null);
                cveAndBugfixModelList.add(model);
            }
            if (!CollectionUtils.isEmpty(cveAndBugfixModelList)) {
                openEulerJenkinsOperation.insertCveOrBugfix(cveAndBugfixModelList);
            }
            // 保存记录
            String content = "添加issue：" + issueId;
            if (StringUtils.isNotBlank(issuePr)) {
                content = content +  "，PR:" + issuePr;
            }
            publishreviewDelegateImpl.saveReviewHistory(reviewId, content, operateId, JobStatus.EXECUTE_SUCCESS);
            return new MultiResponse().message("success").code(200).result(cveAndBugfixModelList);
        } catch (BusinessException e) {
            // 保存记录
            String content = "添加issue：" + issueId + "，PR:" + issuePr;
            publishreviewDelegateImpl.saveReviewHistory(reviewId, content, operateId, JobStatus.EXECUTE_FAILED);
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 封装issue信息
     *
     * @param issueId  issueId
     * @param issuePr  issue合入链接
     * @param reviewId 评审单id
     * @param map      issue信息map
     * @return CveAndBugfixModel
     */
    public CveAndBugfixModel getCveOrBugfixInfo(String issueId, String issuePr,
                                                 String reviewId, Map<String, Object> map, String sourceType, String versionNum, Set<String> kernelIssueId) {
        // 解析issue信息
        String issueType = map.get("issue_type").toString();
        String htmlUrl = map.get("html_url").toString();
        String issueState = map.get("issue_state").toString();
        String repository = map.get("repository").toString();
        String title = map.get("title") != null ? map.get("title").toString() : "null";
        String body = map.get("body") != null ? map.get("body").toString() : null;
        // 封装issue信息
        CveAndBugfixModel model = new CveAndBugfixModel();
        model.setIsDelete(0);
        model.setIssuePr(issuePr);
        model.setIssueId(issueId);
        model.setSourceType(sourceType);
        model.setIssueUrl(htmlUrl);
        model.setReviewId(reviewId);
        model.setOperations("unresolved");
        model.setStatus(issueState);
        HashMap<String, Object> repoMap = JSONObject.parseObject(repository, HashMap.class);
        model.setSoftware(repoMap.get("name").toString());
        model.setIssueTitle(title);
        model.setNoticeStatus("未发布");

        // 标题为cve格式则设置为 可通过cve-manager生成安全公告
        Pattern pattern = SundryConstantName.CVE_FORMAT;
        Matcher matcher = pattern.matcher(title);
        boolean titleMatches = matcher.matches();
        if (titleMatches) {
            model.setIsGenerateNotice(YesOrNoEnum.YES.getCode());
        } else {
            model.setIsGenerateNotice(YesOrNoEnum.NO.getCode());
        }

        boolean cveOrBugfix = "CVE和安全问题".equals(issueType) || titleMatches;
        String failMsg = null;
        if (cveOrBugfix) {
            model.setType("cve");
            model.setCve(issueId + ":" + title);
            if (body != null) {
                Map<String, String> versionImpactMap = getVersionImpactMap(body);
                String versionNumSub = versionNum.substring(0, versionNum.indexOf("_"));
                if (versionImpactMap.isEmpty()) {
                    // 错误信息1-未评论
                    failMsg = "未评论";
                    // 错误信息2-不受影响
                } else if (!versionImpactMap.containsKey(versionNumSub) || !"受影响".equals(versionImpactMap.get(versionNumSub))) {
                    failMsg = "不受影响";
                } else {
                    // 错误信息3-未合入PR
                    failMsg = queryIsJoinPr(versionNumSub, issueId, model.getSoftware());
                }
                model.setFailMsg(failMsg);

                // 错误信息4-已发布公告（不影响“是否发布安全公告”的）
                String cveReleaseFailMsg = getCVEProductPackageList(versionNum, model.getIssueTitle(), model.getSoftware());
                if (StringUtils.isNotBlank(cveReleaseFailMsg)) {
                    model.setFailMsg(StringUtils.isBlank(model.getFailMsg()) ? cveReleaseFailMsg : model.getFailMsg() + "," + cveReleaseFailMsg);
                }

                String score = "";
                int scoreIdx = body.indexOf("openEuler评分");
                if (scoreIdx != -1) {
                    int endIdx = Math.min(scoreIdx + 19, body.length());
                    int startIdx = Math.max(scoreIdx + 12, 0);
                    if (endIdx > startIdx) {
                        score = body.substring(startIdx, endIdx).trim();
                    }
                }
                model.setScore(score);

                if (StringUtils.isBlank(model.getFailMsg()) || !model.getFailMsg().contains("未评论")) {
                    // 错误信息5-与nvd评分不一致
                    String CVSSScoreFailMsg = queryCVSSScore(body, score);
                    if (StringUtils.isNotBlank(CVSSScoreFailMsg)) {
                        model.setFailMsg(StringUtils.isBlank(model.getFailMsg()) ? CVSSScoreFailMsg : model.getFailMsg() + "," + CVSSScoreFailMsg);
                    }

                    // 错误信息6-评分向量不一致
                    String vectorScoreFailMsg = queryVectorScore(body, score);
                    if (StringUtils.isNotBlank(vectorScoreFailMsg)) {
                        model.setFailMsg(StringUtils.isBlank(model.getFailMsg()) ? vectorScoreFailMsg : model.getFailMsg() + "," + vectorScoreFailMsg);
                    }
                }
                // 错误信息7-评分异常
                if ("0.0".equals(model.getScore()) || "受".equals(model.getScore())) {
                    String scoreFailMsg = "评分异常";
                    model.setFailMsg(StringUtils.isBlank(model.getFailMsg()) ? scoreFailMsg : model.getFailMsg() + "," + scoreFailMsg);
                }

                String version = "";
                int startIndex = body.indexOf("漏洞归属的版本");
                int endIndex = body.indexOf("CVSS");
                if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
                    if (endIndex - startIndex - 8 > 0) {
                        version = body.substring(startIndex + 8, endIndex).trim();
                    }
                }
                model.setVersion(version);

                String abiStr = "";
                String searchStr = "修复是否涉及abi变化(是/否)";
                int searchStrIndex = body.indexOf(searchStr);
                if (searchStrIndex != -1) {
                    if (searchStrIndex + searchStr.length() + 17 <= body.length()) {
                        abiStr = body.substring(searchStrIndex + searchStr.length() + 17);
                    }
                }
                model.setAbiChange(abiStr.contains(SundryConstantName.YES_TAG) ? "是" : "否");
            }
        } else {
            model.setType("bugfix");
        }
        // 错误信息8-issue类型异常
        if (!"CVE和安全问题".equals(issueType) && titleMatches) {
            model.setFailMsg(StringUtils.isBlank(model.getFailMsg()) ? "issue类型异常" : model.getFailMsg() + ",issue类型异常");
        }

        // kernel评论PR关联issue设置仓库为kernel，添加 错误信息9-仓库错误
        if (!CollectionUtils.isEmpty(kernelIssueId) && kernelIssueId.contains(issueId) && !"kernel".equals(model.getSoftware())) {
            String errorMsg = "仓库错误：" + model.getSoftware();
            model.setFailMsg(StringUtils.isBlank(model.getFailMsg()) ? errorMsg : model.getFailMsg() + "," + errorMsg);
            model.setSoftware("kernel");
        }
        return model;
    }

    public Map<String, String> getVersionImpactMap(String body) {
        Map<String, String> versionImpactMap = new LinkedHashMap<>();
        try {
            Pattern pattern = SundryConstantName.VERSION_IMPACT;
            Matcher matcher = pattern.matcher(body);
            if (matcher.find()) {
                String impactSection = matcher.group(1).trim();
                String[] lines = impactSection.split("\n");

                for (String line : lines) {
                    if (line.contains(":")) {
                        // 使用正则表达式移除版本前的数字和括号内的版本号
                        String[] parts = line.split(":");
                        if (parts.length >= 2) { // 确保数组至少有两个元素
                            String cleanVersion = parts[0].replaceAll("^[ \\d]+[^a-zA-Z0-9]+|\\(.*\\)", "").trim();
                            String impact = parts[1].trim();
                            versionImpactMap.put(cleanVersion, impact);
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("解析影响分支失败", e);
        }
        return versionImpactMap;
    }

    // 查询与nvd评分不一致
    public String queryCVSSScore(String body, String score) {
        String failMsg = null;
        try {
            Pattern pattern = SundryConstantName.BASE_SCORE_REGEX;
            Matcher matcher = pattern.matcher(body);

            if (matcher.find()) {
                // 提取分数并输出
                String CVSSScore = matcher.group(1);
                if (StringUtils.isNotBlank(score) && !score.equals(CVSSScore) && !CVSSScore.contains("0.0")) {
                    failMsg = "与nvd评分不一致：" + CVSSScore;
                }
            }
        } catch (Exception e) {
            log.error("查询与nvd评分不一致失败", e);
        }
        return failMsg;
    }

    // 查询评分向量不一致
    public String queryVectorScore(String body, String score) {
        String failMsg = null;
        try {
            String keyword = "漏洞分析结构反馈";
            int index = body.indexOf(keyword);
            if (index != -1) {
                // 获取“漏洞分析结构反馈”之后的字符串
                String result = body.substring(index + keyword.length());
                Pattern pattern = SundryConstantName.VECTOR_SCORE_REGEX;
                Matcher matcher = pattern.matcher(result);

                if (matcher.find()) {
                    // 获取 CVSS 向量
                    String vector = matcher.group(2);
                    // vector = AV:N/AC:L/PR:N/UI:N/S:C/C:N/I:L/A:H
                    double vectorScore = CVSSCalculator.calculateCVSSV3BaseScore(vector);
                    if (StringUtils.isNotBlank(score) && !score.equals(String.valueOf(vectorScore))) {
                        failMsg = "评分向量不一致：" + vectorScore;
                    }
                }
            }
        } catch (Exception e) {
            log.error("查询评分向量不一致失败", e);
        }
        return failMsg;
    }

    public String queryIsJoinPr(String versionNumSub, String issueId, String repo) {
        String failMsg = null;
        try {
            String url = GiteeUtil.getPublicNetworkAddress(SundryConstantName.GITEE_KEY)
                    + "api/v5/repos/src-openeuler/issues/{number}/pull_requests?repo={repo}";
            url = url.replace("{number}", issueId);
            url = url.replace("{repo}", repo);
            String accessToken = GiteeUtil.getAccessToken();
            url += "&access_token=" + accessToken;
            Response response = HttpRequestUtil.getResponse(url);
            if (response.body() == null) {
                throw new BusinessException("请求异常", 400);
            }
            String responseString = response.body().string();
            JSONArray jsonArray = JSON.parseArray(responseString);
            List<String> list = new ArrayList<>();
            for (Object object : jsonArray) {
                Map<String, Object> responseMap = JSON.parseObject(object.toString(), new TypeReference<Map<String, Object>>() {
                });
                String base = JSON.toJSONString(responseMap.get("base"));
                Map<String, Object> baseMap = JSON.parseObject(base, new TypeReference<Map<String, Object>>() {
                });
                String ref = baseMap.get("ref").toString();
                list.add(ref);
            }
            if (!list.contains(versionNumSub)) {
                failMsg = "未合入PR";
            }
        } catch (Exception e) {
            log.error("查询未合入PR失败", e);
        }
        return failMsg;
    }

    // 查询cve是否已发布公告
    public String getCVEProductPackageList(String versionNum, String issueTitle, String software) {
        String failMsg = null;
        try {
            String versionNumSub = versionNum.substring(0, versionNum.indexOf("_"));
            JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName("cve-manager-getCVEProductPackageList");
            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(jenkinsJobConfig.getJenkinsUrl())
                    .queryParam("cveId", issueTitle)
                    .queryParam("packageName", software);
            String jenkinsUrl = builder.toUriString();

            Response response = HttpRequestUtil.getResponse(jenkinsUrl);
            if (response.body() == null) {
                throw new BusinessException("请求异常", 400);
            }
            String responseString = response.body().string();
            Map<String, Object> responseMap = JSON.parseObject(responseString, new TypeReference<Map<String, Object>>() {
            });
            Object resultObject = responseMap.get("result");
            if (!ObjectUtils.isEmpty(resultObject)) {
                Map<String, String> map = new HashMap<>();
                JSONArray jsonArray = JSON.parseArray(resultObject.toString());
                for (Object object : jsonArray) {
                    JSONObject jsonObject = JSON.parseObject(object.toString());
                    map.put(jsonObject.getString("productName"), jsonObject.getString("status"));
                }
                String status = map.get(versionNumSub);
                if ("Fixed".equals(status)) {
                    failMsg = "已发布公告";
                }
            }
        } catch (Exception e) {
            log.error("查询是否已发布公告失败", e);
        }
        return failMsg;
    }

    /**
     * 批量接纳or拒绝cve和bugfix
     *
     * @return MultiResponse
     */
    @Override
    public MultiResponse batchModifyCveOrBugfixOperations(BatchModifyCveOrBugfixOperationsModel queryInfo, String userId) {
        String ids = queryInfo.getIds();
        String reviewId = queryInfo.getReviewId();
        String operations = queryInfo.getOperations();
        String operateType = queryInfo.getOperateType();
        String operateId = getOperateId(userId, operateType);
        try {
            isCreatorId(userId, "", reviewId);
            if (StringUtils.isEmpty(ids)) {
                throw new BusinessException("id is empty", 400);
            }
            if (StringUtils.isEmpty(reviewId)) {
                throw new BusinessException("reviewId is empty", 400);
            }
            if (StringUtils.isEmpty(operations)) {
                throw new BusinessException("operation is empty", 400);
            }
            List<String> idList = Arrays.asList(ids.split(","));
            openEulerJenkinsOperation.batchModifyCveOrBugfixOperations(idList, reviewId, operations);
            // 保存记录
            List<CveAndBugfixModel> models = openEulerJenkinsOperation.queryCveOrBugfixById(idList, reviewId);
            List<String> issueIds = models.stream().map(CveAndBugfixModel::getIssueId).collect(Collectors.toList());
            String issueIdsStr = String.join("，", issueIds);
            String content;
            if (SundryConstantName.CVE_OPERATIONS_ACCEPT.equals(operations)) {
                content = "批量接纳issue：" + issueIdsStr;
            } else {
                content = "批量拒绝issue：" + issueIdsStr;
            }
            publishreviewDelegateImpl.saveReviewHistory(reviewId, content, operateId, JobStatus.EXECUTE_SUCCESS);
            return new MultiResponse().message("success").code(200);
        } catch (BusinessException e) {
            String content = "批量接纳or拒绝issue";
            publishreviewDelegateImpl.saveReviewHistory(reviewId, content, operateId, JobStatus.EXECUTE_FAILED);
            return new MultiResponse().message(e.getMessage()).code(e.getCode());
        }
    }

    /**
     *
     * 启动二进制漏洞扫描
     * @param reviewId
     * @param userId
     * @param userName
     * @return
     */
    @Override
    public MultiResponse binaryVulnerabilityScanning(String reviewId, String userId, String userName) {
        ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
        if (!userId.equals(reviewInfo.getCreatorId())) {
            return new MultiResponse().code(200).message("Modification failed, no permission");
        }
        JenkinsJobExecStatusModel jenkinsJobExecStatusModel = openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId);
        if (JobStatus.EXECUTING.equals(jenkinsJobExecStatusModel.getBinaryVulnerabilityScan())
                || JobStatus.EXECUTE_SUCCESS.equals(jenkinsJobExecStatusModel.getBinaryVulnerabilityScan())) {
            return new MultiResponse().message("binaryVulnerabilityScan is " + jenkinsJobExecStatusModel.getBinaryVulnerabilityScan()).code(200).result(null);
        }
        String projectId = reviewInfo.getProjectId();
        if (ProjectName.OPEN_EULER.equals(projectId)) {
            List<TestingRepoModel> testingRepoModels = openEulerJenkinsOperation.queryTestingRepoInfo(reviewInfo.getId());
            if (CollectionUtils.isEmpty(testingRepoModels)) {
                return new MultiResponse().result(null).message("failed").code(400);
            }
            List<String> rpmUrls = new ArrayList<>();
            for (TestingRepoModel testingRepoModel : testingRepoModels) {
                String publishPath = testingRepoModel.getRepoUrl();
                JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName("operate-repo-url-prefix");
                if (publishPath.contains(jenkinsJobConfig.getJenkinsUrl())) {
                    publishPath = publishPath.replace(jenkinsJobConfig.getJenkinsUrl(), jenkinsJobConfig.getJenkinsMateUrl());
                }
                if (StringUtils.isBlank(publishPath)) {
                    return new MultiResponse().result(null).message("failed").code(400);
                }
                for (String arch : ARCH_LIST) {
                    String rpmUrl = publishPath + arch + "/Packages";
                    Document doc = null;
                    try {
                        doc = Jsoup.connect(rpmUrl).get();
                        Elements links = doc.select("a[href]");
                        for (Element link : links) {
                            String url = link.attr("href");
                            if (url.endsWith(".rpm")) {
                                rpmUrls.add(rpmUrl + "/" + url);
                            }
                        }
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
            if (CollectionUtils.isEmpty(rpmUrls)){
                return new MultiResponse().result(null).message("failed").code(400);
            }
            ReleaseVo releaseVo = new ReleaseVo();
            releaseVo.setRpmUrl(rpmUrls);
            releaseVo.setUserId(userId);
            releaseVo.setUserName(userName);
            releaseVo.setVersion(reviewInfo.getVersionNum());
            MultiResponse multiResponse = vssDelegate.creatVssTaskByRelease(releaseVo);
            if (multiResponse.getCode() == 500) {
                // 执行状态更新为执行失败
                openEulerJenkinsOperation.updateBinaryVulnerabilityScanStatus(reviewId, JobStatus.EXECUTE_FAILED);
                // 保存操作记录
                publishreviewDelegateImpl.saveReviewHistory(reviewId, "启动二进制漏洞扫描",
                        userId, JobStatus.EXECUTE_FAILED);
                return multiResponse;
            }
            // 执行状态更新为执行中
            openEulerJenkinsOperation.updateBinaryVulnerabilityScanStatus(reviewId, JobStatus.EXECUTING);
            String id = (String) multiResponse.getResult();
            openEulerJenkinsOperation.updateBinaryVulnerabilityScanResult(reviewId, id);
            // 保存操作记录
            publishreviewDelegateImpl.saveReviewHistory(reviewId, "启动二进制漏洞扫描",
                    userId, JobStatus.EXECUTE_SUCCESS);
            return new MultiResponse().message("success").code(200).result(id);
        }
        return new MultiResponse().message("failed").code(500).result(null);
    }
    /**
     * 基线确认：
     * 1.修改确认基线job状态为”执行成功”（非jenkins job）
     * 2.根据reviewId拒绝此次未处理的cve/bugfix
     *
     * @param reviewId  reviewId
     * @return MultiResponse
     */
    @Override
    public MultiResponse checkBaseline(String reviewId, String userId) {
        try {
            isCreatorId(userId, "", reviewId);
            if (StringUtils.isEmpty(reviewId)) {
                throw new BusinessException("reviewId is empty", 400);
            }
            List<CveAndBugfixModel> acceptModels = openEulerJenkinsOperation.queryAcceptCveAndBugfix(reviewId);
            if (CollectionUtils.isEmpty(acceptModels)) {
                throw new BusinessException("请先接受待发布cve或bugfix", 400);
            }
            List<CveAndBugfixModel> unresolvedModels = openEulerJenkinsOperation.queryUnresolvedCveAndBugfix(reviewId);
            String content = "确认需求基线";
            if (!CollectionUtils.isEmpty(unresolvedModels)) {
                List<String> list = unresolvedModels.stream().map(CveAndBugfixModel::getIssueId).collect(Collectors.toList());
                content = content + "，拒绝未处理的issue：" + String.join("，", list);
            }
            // 保存记录
            publishreviewDelegateImpl.saveReviewHistory(reviewId, content, userId, JobStatus.EXECUTE_SUCCESS);
            // 更新结果，拒绝未处理的cve
            openEulerJenkinsOperation.updateCheckBaselineStatus(reviewId);
            openEulerJenkinsOperation.refuseUnresolvedCveAndBugfix(reviewId);
            return new MultiResponse().message("success").code(200)
                    .result(openEulerJenkinsOperation.queryAllCveAndBugfix(reviewId));
        } catch (BusinessException e) {
            // 保存记录
            publishreviewDelegateImpl.saveReviewHistory(reviewId, "确认需求基线",
                    userId, JobStatus.EXECUTE_FAILED);
            return new MultiResponse().message(e.getMessage()).code(e.getCode());
        }
    }

    /**
     * 版本检查
     *
     * @param jenkinsParamQuery 查询参数
     * @return MultiResponse
     */
    @Override
    public MultiResponse checkVersions(JenkinsParamQuery jenkinsParamQuery, String userId) {
        String reviewId = jenkinsParamQuery.getReviewId();
        List<String> ids = jenkinsParamQuery.getIds();

        ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
        if (!userId.equals(reviewInfo.getCreatorId())) {
            return new MultiResponse().code(400).message("Modification failed, no permission");
        }
        JenkinsJobExecStatusModel jobExecStatus =
                openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId);
        // 执行中 不继续执行
        if (JobStatus.EXECUTING.equals(jobExecStatus.getCheckVersion())) {
            return new MultiResponse().message("success").code(200).result(jobExecStatus.getStartModule());
        }
        List<CveAndBugfixModel> cveAndBugfixModelList = openEulerJenkinsOperation.querySoftwareListByIdAndReviewId(ids, reviewId);
        if (CollectionUtils.isEmpty(cveAndBugfixModelList)) {
            return new MultiResponse().code(400).message("请选择需要操作的、已接受的cve或bugfix");
        }
        List<String> currentPkg = cveAndBugfixModelList.stream().map(CveAndBugfixModel::getSoftware).distinct().collect(Collectors.toList());
        String pkgList = String.join(" ", currentPkg);
        String content = "执行版本检查，软件包为：" + pkgList;
        // 更新状态
        openEulerJenkinsOperation.updateJenkinsJobExecStatus(JenkinsJobName.CHECK_VERSIONS, reviewId, null, JobStatus.EXECUTING);

        CompletableFuture.runAsync(() -> {
            try {
                List<String> buildIdList = getBuildIdList(reviewInfo.getVersionNumSub());
                Set<String> failSoftwareSet = getFailSoftwareSet(buildIdList);
                setReviewFailSoftware(reviewId, failSoftwareSet, cveAndBugfixModelList);

                // 保存记录
                publishreviewDelegateImpl.saveReviewHistory(reviewId, content, userId, JobStatus.EXECUTE_SUCCESS);
                // 更新状态
                openEulerJenkinsOperation.updateJenkinsJobExecStatus(JenkinsJobName.CHECK_VERSIONS, reviewId, null, JobStatus.EXECUTE_SUCCESS);
            } catch (Exception e) {
                log.error("版本检查异常", e);
                // 保存记录
                publishreviewDelegateImpl.saveReviewHistory(reviewId, content, userId, JobStatus.EXECUTE_FAILED);
                // 更新状态
                openEulerJenkinsOperation.updateJenkinsJobExecStatus(JenkinsJobName.CHECK_VERSIONS, reviewId, null, JobStatus.EXECUTE_FAILED);
            }
        });

        return new MultiResponse().code(200).message("success").result(JobStatus.EXECUTING);
    }

    public List<String> getBuildIdList(String versionNumSub) throws BusinessException, IOException {
        List<String> buildIdList = new ArrayList<>();

        // 请求两种类型的数据: everything 和 epol
        String[] projectTypes = {":everything", ":epol"};
        JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName("eulermaker-url");

        for (String projectType : projectTypes) {
            Map<String, Object> requestBodyMap = new HashMap<>();

            // 构造查询参数
            requestBodyMap.put("index", "builds");

            Map<String, Object> queryMap = new HashMap<>();
            queryMap.put("size", 2);
            queryMap.put("_source", Arrays.asList(
                    "build_id", "create_time", "status", "build_type",
                    "build_target", "published_status"
            ));

            Map<String, Object> queryCondition = new HashMap<>();
            Map<String, String> matchCondition = new HashMap<>();
            matchCondition.put("os_project", versionNumSub + projectType);
            queryCondition.put("match", matchCondition);
            queryMap.put("query", queryCondition);

            Map<String, Object> sortCondition = new HashMap<>();
            Map<String, String> createTimeSort = new HashMap<>();
            createTimeSort.put("order", "desc");
            sortCondition.put("create_time", createTimeSort);
            queryMap.put("sort", Arrays.asList(sortCondition));

            requestBodyMap.put("query", queryMap);

            String requestBodyString = JSON.toJSONString(requestBodyMap);

            try (Response response = HttpRequestUtil.postResponse(jenkinsJobConfig.getJenkinsUrl(), requestBodyString)) {
                if (response.code() != 200) {
                    throw new BusinessException("请求异常", 400);
                }
                String responseString = response.body().string();

                // 解析响应JSON并提取build_id
                JSONObject responseObject = JSON.parseObject(responseString);
                JSONObject hitsObject = responseObject.getJSONObject("hits");
                JSONArray hitsArray = hitsObject.getJSONArray("hits");

                // 遍历hits数组，提取每个元素中的build_id
                for (int i = 0; i < hitsArray.size(); i++) {
                    JSONObject hitObject = hitsArray.getJSONObject(i);
                    JSONObject sourceObject = hitObject.getJSONObject("_source");
                    String buildId = sourceObject.getString("build_id");
                    if (StringUtils.isNotBlank(buildId)) {
                        buildIdList.add(buildId);
                    }
                }
            }
        }

        return buildIdList;
    }

    public Set<String> getFailSoftwareSet(List<String> buildIdList) throws BusinessException, IOException {
        Set<String> failSoftwareSet = new HashSet<>();
        JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName("eulermaker-url");

        for (String buildId : buildIdList) {
            Map<String, Object> requestBodyMap = new HashMap<>();
            requestBodyMap.put("index", "builds");

            Map<String, Object> queryMap = new HashMap<>();
            queryMap.put("size", 1);
            queryMap.put("_source", Arrays.asList("build_packages", "packages", "status", "build_type"));

            Map<String, Object> queryCondition = new HashMap<>();
            queryCondition.put("match", Collections.singletonMap("build_id", buildId));
            queryMap.put("query", queryCondition);

            requestBodyMap.put("query", queryMap);
            String requestBodyString = JSON.toJSONString(requestBodyMap);

            try (Response response = HttpRequestUtil.postResponse(jenkinsJobConfig.getJenkinsUrl(), requestBodyString)) {
                if (response.code() != 200) {
                    throw new BusinessException("请求异常", 400);
                }

                JSONObject responseObject = JSON.parseObject(response.body().string());
                JSONObject hitsObject = responseObject.getJSONObject("hits");

                if (hitsObject != null) {
                    JSONArray hitsArray = hitsObject.getJSONArray("hits");
                    if (hitsArray != null && !hitsArray.isEmpty()) {
                        JSONObject hitObject = hitsArray.getJSONObject(0);
                        JSONObject sourceObject = hitObject.getJSONObject("_source");

                        if (sourceObject != null) {
                            JSONObject buildPackagesObject = sourceObject.getJSONObject("build_packages");

                            if (buildPackagesObject != null) {
                                buildPackagesObject.forEach((softwareName, softwareObject) -> {
                                    if (softwareObject instanceof JSONObject) {
                                        JSONObject buildObject = ((JSONObject) softwareObject).getJSONObject("build");
                                        if (buildObject != null && buildObject.getInteger("status") == 104) {
                                            failSoftwareSet.add(softwareName);
                                        }
                                    }
                                });
                            }
                        }
                    }
                }
            }
        }
        return failSoftwareSet;
    }

    public void setReviewFailSoftware(String reviewId, Set<String> failSoftwareSet, List<CveAndBugfixModel> cveAndBugfixModelList) {
        Set<String> successSoftware = new HashSet<>();
        Set<String> failSameSoftware = new HashSet<>();

        // 获取软件关系并构建specName映射
        List<SoftwareRelationModel> softwareRelationList = releaseConfigurationOperation.querySoftwareRelation(new Query());
        Map<String, String> softwareToSpecMap = softwareRelationList.stream()
                .filter(srm -> srm.getSpecName() != null)
                .collect(Collectors.toMap(SoftwareRelationModel::getSoftware, SoftwareRelationModel::getSpecName));

        for (CveAndBugfixModel cveAndBugfixModel : cveAndBugfixModelList) {
            String software = cveAndBugfixModel.getSoftware();
            String specName = softwareToSpecMap.get(software);

            // 分类处理
            if (failSoftwareSet.isEmpty() || failSoftwareSet.contains(software) || failSameSoftware.contains(specName)) {
                failSameSoftware.add(software);
            } else {
                successSoftware.add(software);
            }
        }

        // 批量更新状态
        if (!successSoftware.isEmpty()) {
            openEulerJenkinsOperation.batchUpdateVersionStatus(new ArrayList<>(successSoftware), reviewId, "成功");
        }
        if (!failSameSoftware.isEmpty()) {
            openEulerJenkinsOperation.batchUpdateVersionStatus(new ArrayList<>(failSameSoftware), reviewId, "失败");
        }
    }

    /**
     * 执行病毒扫描
     * @param reviewId 评审单id
     * @param userId  用户id
     * @return MultiResponse
     */
    @Override
    public MultiResponse executeVirusScanning(String reviewId, String userId) {

        ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
        if (!userId.equals(reviewInfo.getCreatorId())) {
            return new MultiResponse().code(400).message("execute failed, no permission");
        }
        PublishService publishService = new OpenEulerPublishService();
        String projectId = reviewInfo.getProjectId();
        List<ReviewFileItemModel> files = publishReviewOperation.queryReviewFiles(reviewId);
        PublishConfig config = publishReviewOperation.queryPublishConfigByProjectId(projectId);
        if (config == null) {
            return new MultiResponse().code(400).message("execute failed, lack config");
        }
        PublishPO publish = new PublishPO();
        config.setPublishPath(reviewInfo.getPublishPath());
        publish = publishService.getPublish(files, config);
        VirusScanPO virusScan = new VirusScanPO();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmss", Locale.ROOT);
        virusScan.setTempDir(SundryConstantName.VIRUS_SCAN_TEMP + dateFormat.format(new Date())
                + SundryConstantName.URL_SPLIT);
        virusScan.setRemoteRepoIp(publish.getRemoteRepoIp());
        virusScan.setScanId(reviewId);
        virusScan.setFiles(publish.getFiles());
        virusScan.setConflict(publish.getConflict());
        String json = new Gson().toJson(virusScan);
        Map<String, String> headerMap = new HashMap<>(2);
        headerMap.put("accessToken", SecurityManagerUtil.decrypt(verificationServiceToken));
        try {
            Response response = HttpRequestUtil.sendPost(config.getVirusScanUrl(), json, headerMap);
            log.info("执行病毒扫描接口调用:"+ JSON.toJSONString(response));
            if (Objects.isNull(response) || response.code() != ResponseEnum.RESPONSE_SUCCESS_CODE.getCode()
                    || response.body() == null) {
                throw new BusinessException("请求异常", 400);
            }
            String sbomResultStr = response.body().string();
            if (StringUtils.isEmpty(sbomResultStr)) {
                throw new BusinessException("病毒扫描失败", 400);
            }
            openEulerJenkinsOperation.updateVirusScanStatus(reviewId, JobStatus.EXECUTING);
            // 保存操作记录
            publishreviewDelegateImpl.saveReviewHistory(reviewId, "执行病毒扫描",
                    userId, JobStatus.EXECUTE_SUCCESS);
            return new MultiResponse().message("success").code(200)
                    .result(openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId));
        } catch (Exception e) {
            // 保存操作记录
            publishreviewDelegateImpl.saveReviewHistory(reviewId, "执行病毒扫描",
                    userId, JobStatus.EXECUTE_FAILED);
            return new MultiResponse().code(400).message("解析response body失败:" + e.getMessage());
        }
    }

    /**
     * jenkins job 操作测试repo
     *
     * @param jenkinsParamQuery 查询参数
     * @return MultiResponse
     */
    @Override
    public MultiResponse operateTestingRepo(JenkinsParamQuery jenkinsParamQuery, String userId) {
        ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(jenkinsParamQuery.getReviewId());
        if (!userId.equals(reviewInfo.getCreatorId())) {
            return new MultiResponse().code(400).message("Modification failed, no permission");
        }
        if (!"operate-repo".equals(jenkinsParamQuery.getJobName())) {
            return new MultiResponse().code(400).message("不支持的操作类型");
        }
        if(CollectionUtils.isEmpty(jenkinsParamQuery.getIds())) {
            return new MultiResponse().code(400).message("请选择需要操作的、已接受的cve或bugfix");
        }
        JenkinsJobExecStatusModel jobExecStatus =
                openEulerJenkinsOperation.queryJenkinsJobExecStatus(jenkinsParamQuery.getReviewId());
        // 执行中 不继续执行
        if (JobStatus.EXECUTING.equals(jobExecStatus.getCreateOrUpdateRepo())) {
            return new MultiResponse().message("success").code(200).result(jobExecStatus.getCreateOrUpdateRepo());
        }
        List<String> softwareList = openEulerJenkinsOperation.querySoftwareListById(jenkinsParamQuery.getIds(), jenkinsParamQuery.getReviewId());
        if (CollectionUtils.isEmpty(softwareList)) {
            return new MultiResponse().code(400).message("请选择需要操作的、已接受的cve或bugfix");
        }
        String jobName = jenkinsParamQuery.getJobName();
        String reviewId = jenkinsParamQuery.getReviewId();
        // 更新jenkins job执行状态为执行中
        openEulerJenkinsOperation.updateJenkinsJobExecStatus(jobName,
                reviewId, jenkinsParamQuery.getAction(), JobStatus.EXECUTING);
        // 保存job uuid和评审单关系
        JenkinsJobReviewRelation relation = new JenkinsJobReviewRelation();
        String uuid = UUID.randomUUID().toString();
        relation.setJobUuid(uuid);
        relation.setJobName(jobName);
        relation.setReviewId(reviewId);
        relation.setAction(jenkinsParamQuery.getAction());
        openEulerJenkinsOperation.saveJobReviewRelation(relation);
        CompletableFuture.runAsync(() -> {
            try {
                // 匹配仓库名与源码包名称不一致的名称,返回源码包名
                Set<String> sourceCodeSet = getSourceCodeSet(softwareList);
                // 区分出everything还是epol的软件包-本次
                Map<String, String> softWareTypeMap = this.getSoftWareTypeMap(reviewId + "-one", reviewInfo.getVersionNum(), sourceCodeSet);


                List<String> softwareAllList = openEulerJenkinsOperation.querySoftwareListById(null, jenkinsParamQuery.getReviewId());
                boolean isEqual = new HashSet<>(softwareList).equals(new HashSet<>(softwareAllList));
                Map<String, String> softWareTypeAllMap;
                if (isEqual) {
                    softWareTypeAllMap = softWareTypeMap;
                } else {
                    // 匹配仓库名与源码包名称不一致的名称,返回源码包名-全部
                    Set<String> sourceCodeAllSet = getSourceCodeSet(softwareAllList);
                    // 区分出everything还是epol的软件包-全部
                    softWareTypeAllMap = this.getSoftWareTypeMap(reviewId + "-all", reviewInfo.getVersionNum(), sourceCodeAllSet);
                }

                // 获取操作类型
                Map<String, String> actionMap = getAction(jenkinsParamQuery, softWareTypeAllMap, softWareTypeMap);
                String actionStandard = actionMap.get("actionStandard");
                String actionEpol = actionMap.get("actionEpol");

                // 触发工程Jenkins
                Map<String, String> map = triggerJenkins(jenkinsParamQuery.getAction(), actionStandard, actionEpol, reviewInfo.getVersionNum(), softWareTypeMap);

                // 保存记录
                publishreviewDelegateImpl.saveReviewHistoryForJenkins(reviewId, map.get("content"), userId, uuid);

                // 更新jenkins job执行状态
                openEulerJenkinsOperation.updateJenkinsJobExecStatus(jobName,
                        reviewId, jenkinsParamQuery.getAction(), JobStatus.EXECUTE_SUCCESS);
                publishReviewOperation.updateReviewHistoryStatus(reviewId, uuid, JobStatus.EXECUTE_SUCCESS);

                // 处理repo结果
                updateRepoResult(map, jenkinsParamQuery.getAction(), actionStandard, actionEpol, reviewId, softwareList);
            } catch (BusinessException e) {
                // 更新jenkins job执行状态
                openEulerJenkinsOperation.updateJenkinsJobExecStatus(jobName,
                        reviewId, jenkinsParamQuery.getAction(), JobStatus.EXECUTE_FAILED);
                // 保存记录
                publishreviewDelegateImpl.saveReviewHistory(jenkinsParamQuery.getReviewId(), "操作测试repo",
                        userId, JobStatus.EXECUTE_FAILED);
            }
        });
        return new MultiResponse().code(200).message("success").result(JobStatus.EXECUTING);
    }

    public void updateRepoResult(Map<String, String> map, String action, String actionStandard, String actionEpol, String reviewId, List<String> softwareList) {
        if (OperateRepoAction.CREATE_OR_UPDATE.equals(action)) {
            if (OperateRepoAction.CREATE.equals(actionStandard)) {
                // 保存测试repo信息
                TestingRepoModel testRepoModel =  getTestingRepo(map, "standard", reviewId);
                if (!ObjectUtils.isEmpty(testRepoModel)) {
                    openEulerJenkinsOperation.deleteTestingRepoInfoByType(reviewId, "standard");
                    openEulerJenkinsOperation.insertTestingRepoInfo(testRepoModel);
                    // 保存待发布文件
                    ReviewFileItemModel fileItemModel =  getPublishFile(map, "standard", reviewId);
                    openEulerJenkinsOperation.removePublishFileByType(reviewId, "standard");
                    openEulerJenkinsOperation.savePublishFileModel(fileItemModel);
                }
            }
            if (OperateRepoAction.CREATE.equals(actionEpol)) {
                // 保存测试repo信息
                TestingRepoModel testRepoModel = getTestingRepo(map, "epol", reviewId);
                if (!ObjectUtils.isEmpty(testRepoModel)) {
                    openEulerJenkinsOperation.deleteTestingRepoInfoByType(reviewId, "epol");
                    openEulerJenkinsOperation.insertTestingRepoInfo(testRepoModel);
                    // 保存待发布文件
                    ReviewFileItemModel fileItemModel =  getPublishFile(map, "epol", reviewId);
                    openEulerJenkinsOperation.removePublishFileByType(reviewId, "epol");
                    openEulerJenkinsOperation.savePublishFileModel(fileItemModel);
                }
            }
        }
        if (OperateRepoAction.DELETE.equals(action)) {
            // 拒绝pkglist包下的cve/bugfix
            openEulerJenkinsOperation.refuseCveAndBugfixByPkgList(softwareList, reviewId);
            if (OperateRepoAction.DEL_UPDATE_DIR.equals(actionStandard)) {
                // del_update_dir：删除对应repo_type和repo_url
                openEulerJenkinsOperation.deleteTestingRepoInfoByType(reviewId, "standard");
                openEulerJenkinsOperation.removePublishFileByType(reviewId, "standard");
            }
            if (OperateRepoAction.DEL_UPDATE_DIR.equals(actionEpol)) {
                // del_update_dir：删除对应repo_type和repo_url
                openEulerJenkinsOperation.deleteTestingRepoInfoByType(reviewId, "epol");
                openEulerJenkinsOperation.removePublishFileByType(reviewId, "epol");
            }
            if (OperateRepoAction.DEL_UPDATE_DIR.equals(actionStandard) && OperateRepoAction.DEL_UPDATE_DIR.equals(actionEpol)) {
                // 拒绝所有cve和bugfix
                openEulerJenkinsOperation.refuseAllCveAndBugfix(reviewId);
                // 重置jenkins任务状态
                initJenkinsJobExecStatus(reviewId);
            }
        }
        //导入测试repo create执行成功成功后，自动执行4个步骤
        ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
        // 1.同步到公示链接
        platformreleaseDelegateImpl.publicityIssueAddress(reviewId, reviewInfo.getCreatorId());
        // 2.线下评审
        JenkinsJobExecStatusModel jenkinsJobExecStatusModel = openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId);
        boolean canExecute = jenkinsJobExecStatusModel != null && JobStatus.CAN_EXECUTE.equals(jenkinsJobExecStatusModel.getReviewCommentResult());
        boolean isOfflineReview = "线下评审".equals(reviewInfo.getReviewType());
        if (canExecute && isOfflineReview) {
            // 评审总状态通过，发布决策置为执行中
            openEulerJenkinsOperation.updateReviewCommentResult(reviewId, JobStatus.EXECUTE_SUCCESS);
            openEulerJenkinsOperation.updateIssueStatus(reviewId, JobStatus.EXECUTING);
        }
    }

    private TestingRepoModel getTestingRepo(Map<String, String> map, String repoType, String reviewId) {
        if (map.containsKey(repoType) && StringUtils.isNotBlank(map.get(repoType))) {
            TestingRepoModel repoModel = new TestingRepoModel();
            repoModel.setRepoType(repoType);
            repoModel.setRepoUrl(map.get(repoType));
            repoModel.setReviewId(reviewId);
            repoModel.setIsDelete(0);
            return repoModel;
        }
        return null;
    }

    /**
     * 保存待发布文件
     *
     * @param map      repo信息
     * @param reviewId 评审单id
     */
    public ReviewFileItemModel getPublishFile(Map<String, String> map, String repoType, String reviewId) {
        if (map.containsKey(repoType) && StringUtils.isNotBlank(map.get(repoType))) {
            ReviewFileItemModel file = new ReviewFileItemModel();
            String url = map.get(repoType);
            url = url.substring(url.indexOf("repo.openeuler.org/"));
            if (url.endsWith("/")) {
                url = url.substring(0, url.lastIndexOf("/"));
            }
            String fileName = url.substring(url.lastIndexOf("/"));
            String parentDir = url.substring(0, url.lastIndexOf("/"));
            file.setFileName(fileName);
            file.setParentDir(parentDir);
            file.setReviewId(reviewId);
            file.setRepoType(repoType);
            return file;
        }
        return null;
    }

    // 触发工程Jenkins
    public Map<String, String> triggerJenkins(String action, String actionStandard, String actionEpol, String versionNum, Map<String, String> softWareTypeMap) throws BusinessException {
        Map<String, String> resultMap = new HashMap<>();
        StringBuilder content = new StringBuilder();

        // 处理版本号
        String[] parts = versionNum.split("_");
        String versionNumSub = parts[0]; // openEuler-22.03-LTS-SP4
        String versionNumUpdate = parts[1]; // update20240701
        // 提取日期部分 "20240701"
        String datePart = versionNumUpdate.substring("update".length());
        // 将日期字符串解析为 LocalDate 对象
        LocalDate date = LocalDate.parse(datePart, DateTimeFormatter.BASIC_ISO_DATE);
        // 日期加两天
        LocalDate newDate = date.plusDays(2);
        // 格式化新日期为所需格式 "update_20240703"
        String formattedDate = "update_" + newDate.format(DateTimeFormatter.BASIC_ISO_DATE);

        // 触发工程Jenkins
        if (softWareTypeMap.containsKey("everythingSetString") && StringUtils.isNotBlank(softWareTypeMap.get("everythingSetString"))) {
            String everythingSetString = softWareTypeMap.get("everythingSetString");
            // 将源码包名转化为仓库名
            String softwareString = getSoftwareSet(everythingSetString);
            content.append("测试repo操作类型:").append(actionStandard).append("，包含standard软件包:").append(softwareString);
            String jenkinsUrl = this.buildJenkinsUrl(actionStandard, versionNumSub , formattedDate , "everything" , softwareString);
            this.executeJenkinsJob(jenkinsUrl);
            this.handleJenkinsJobResult(resultMap, "standard", versionNumSub, formattedDate, action);
        }
        if (softWareTypeMap.containsKey("epolSetString") && StringUtils.isNotBlank(softWareTypeMap.get("epolSetString"))) {
            String epolSetString = softWareTypeMap.get("epolSetString");
            // 将源码包名转化为仓库名
            String softwareString = getSoftwareSet(epolSetString);
            content.append("；测试repo操作类型:").append(actionEpol).append("，包含epol软件包:").append(softwareString);
            String jenkinsUrl = this.buildJenkinsUrl(actionEpol, versionNumSub , formattedDate , "epol" , softwareString);
            this.executeJenkinsJob(jenkinsUrl);
            this.handleJenkinsJobResult(resultMap, "epol", versionNumSub, formattedDate, action);
        }
        if (softWareTypeMap.containsKey("othersSetString") && StringUtils.isNotBlank(softWareTypeMap.get("othersSetString"))) {
            String othersSetString = softWareTypeMap.get("othersSetString");
            // 将源码包名转化为仓库名
            String softwareString = getSoftwareSet(othersSetString);
            content.append("；查询异常软件包:").append(softwareString);
        }
        resultMap.put("content", content.toString());
        return resultMap;
    }
    private String buildJenkinsUrl(String action, String versionNumSub, String formattedDate, String packageFamily, String pkgnamelist) {
        JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName("operate-repo-jenkins");
        String jenkinsUrl = jenkinsJobConfig.getJenkinsUrl()
                + "buildWithParameters?token=" + SecurityManagerUtil.decrypt(jenkinsJobConfig.getTokenName())
                + "&action=" + action
                + "&update_dir=" + formattedDate;

        if ("everything".equals(packageFamily)) {
            jenkinsUrl += "&project=" + versionNumSub + ":everything";
        } else if ("epol".equals(packageFamily)) {
            jenkinsUrl += "&project=" + versionNumSub + ":epol";
        }

        if (!"release".equals(action)) {
            jenkinsUrl += "&pkglist=" + pkgnamelist;
        }

        return jenkinsUrl;
    }

    public void executeJenkinsJob(String jenkinsUrl) throws BusinessException {
        Response response = HttpRequestUtil.getResponse(jenkinsUrl);
        if (response.code() != ResponseEnum.JENKINS_HTTP_OK.getCode()) {
            log.error("jenkins任务调用失败，调用状态码为{}", response.code());
            throw new BusinessException("jenkins任务调用失败，请核对jenkins任务相关配置", response.code());
        }
    }

    public void handleJenkinsJobResult(Map<String, String> resultMap, String key, String versionNumSub, String formattedDate, String action) {
        // repo地址前缀
        JenkinsJobConfig jenkinsJobConfigOperate = openEulerJenkinsOperation.queryJobConfigByJobName("operate-repo-url-prefix");
        JenkinsJobConfig jenkinsJobConfigRelease = openEulerJenkinsOperation.queryJobConfigByJobName("release-repo-url-prefix");
        List<String> operateRepoActionList = OperateRepoAction.getOperateRepoActionList();
        if (operateRepoActionList.contains(action)) {
            if ("standard".equals(key)) {
                resultMap.put("standard", jenkinsJobConfigOperate.getJenkinsUrl() + versionNumSub + "/" + formattedDate + "/");
            } else if ("epol".equals(key)) {
                resultMap.put("epol", jenkinsJobConfigOperate.getJenkinsUrl() + versionNumSub + "/EPOL/" + formattedDate + "/main/");
            }
        } else {
            if ("standard".equals(key)) {
                resultMap.put("standard", jenkinsJobConfigRelease.getJenkinsUrl() + versionNumSub + "/update");
            } else if ("epol".equals(key)) {
                resultMap.put("epol", jenkinsJobConfigRelease.getJenkinsUrl() + versionNumSub + "/EPOL/update/main");
            }
        }
    }

    // 匹配仓库名与源码包名称不一致的名称,返回源码包名
    public Set<String> getSourceCodeSet(List<String> softwareList) {
        List<SoftwareRelationModel> softwareRelationList = releaseConfigurationOperation.querySoftwareRelation(new Query());
        Set<String> sourceCodeSet = new HashSet<>();
        for (String software : softwareList) {
            Optional<SoftwareRelationModel> matchingSoftware = softwareRelationList.stream()
                    .filter(srm -> srm.getSoftware().equals(software))
                    .findFirst();

            if (matchingSoftware.isPresent() && matchingSoftware.get().getSourceCode() != null) {
                sourceCodeSet.add(matchingSoftware.get().getSourceCode());
            } else {
                sourceCodeSet.add(software);
            }
        }
        return sourceCodeSet;
    }

    // 匹配仓库名与源码包名称不一致的名称,返回仓库名
    public String getSoftwareSet(String sourceCodeString) {
        if (StringUtils.isBlank(sourceCodeString)) {
            return null;
        }
        List<String> sourceCodeList = Arrays.asList(sourceCodeString.split(","));
        List<SoftwareRelationModel> softwareRelationList = releaseConfigurationOperation.querySoftwareRelation(new Query());
        Set<String> softwareSet = new HashSet<>();
        for (String sourceCode : sourceCodeList) {
            Optional<SoftwareRelationModel> matchingSoftware = softwareRelationList.stream()
                    .filter(srm -> srm.getSourceCode().equals(sourceCode))
                    .findFirst();

            if (matchingSoftware.isPresent() && matchingSoftware.get().getSoftware() != null) {
                softwareSet.add(matchingSoftware.get().getSoftware());
            } else {
                softwareSet.add(sourceCode);
            }
        }
        return String.join(",", softwareSet);
    }

    // 区分出everything还是epol的软件包
    public Map<String, String> getSoftWareTypeMap(String dataId, String versionNum, Set<String> sourceCodeSet) throws BusinessException {
        String versionNumSub = versionNum.substring(0, versionNum.indexOf("_"));
        Map<String, String> resultMap = new HashMap<>();
        //请求地址
        JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName("query-software-type");
        String url = jenkinsJobConfig.getJenkinsUrl();
        //构建请求参数
        Map<String, Object> paramGenerateMap = new HashMap<>();
        paramGenerateMap.put("dataId", dataId);
        paramGenerateMap.put("versionNum", versionNumSub);
        paramGenerateMap.put("softwareList", sourceCodeSet);
        String paramGenerateJson = JSON.toJSONString(paramGenerateMap);
        String token =  SecurityManagerUtil.decrypt(verificationServiceToken);
        Map<String, String> headerMap = Collections.singletonMap("accessToken", token);

        int requestNum = 0;
        int maxRequestNum = 10;
        boolean success = false;
        while (requestNum < maxRequestNum && !success) {
            try (Response response = HttpRequestUtil.sendPost(url, paramGenerateJson, headerMap)) {
                if (response.code() != 200 || response.body() == null) {
                    log.error("查询软件包类型调用response.code(){}，response.body(){}", response.code(),response.body());
                    throw new BusinessException("查询软件包类型调用请求失败", 400);
                }
                String responseString = response.body().string();
                Map<String, String> responseMap = JSON.parseObject(responseString, new TypeReference<Map<String, String>>() {
                });
                log.info("查询软件包类型调用结果: {}", responseMap);
                if ("success".equals(responseMap.get("taskStatus"))) {
                    success = true;
                    resultMap = responseMap;
                } else if ("executing".equals(responseMap.get("taskStatus"))) {
                    // Wait and retry
                    Thread.sleep(30000);
                } else {
                    throw new BusinessException("查询软件包类型调用异常", 400);
                }
            } catch (Exception e) {
                log.error("查询软件包类型调用请求异常: ", e);
                throw new BusinessException("查询软件包类型调用请求异常", 400);
            } finally {
                requestNum++;
            }
        }
        if (!success) {
            log.warn("已达到最大请求次数({}), 但未成功查询软件包类型调用结果", maxRequestNum);
            throw new BusinessException("已达到最大请求次数(" + maxRequestNum + "), 但未成功查询软件包类型调用结果", 400);
        }

        setSoftwareRepoManage(resultMap, sourceCodeSet, versionNumSub);
        return resultMap;
    }

    public void setSoftwareRepoManage(Map<String, String> resultMap, Set<String> sourceCodeSet, String versionNumSub) {
        // 获取初始化结果集
        Set<String> everythingSet = new HashSet<>(Arrays.asList(resultMap.getOrDefault("everythingSetString", "").split(",")));
        Set<String> epolSet = new HashSet<>(Arrays.asList(resultMap.getOrDefault("epolSetString", "").split(",")));
        Set<String> othersSet = new HashSet<>(Arrays.asList(resultMap.getOrDefault("othersSetString", "").split(",")));

        for (String sourceCode : sourceCodeSet) {
            String software = sourceCode;
            SoftwareRelationModel softwareRelationModel = releaseConfigurationOperation.querySoftwareRelationBySourceCode(sourceCode);
            if (softwareRelationModel != null) {
                software = softwareRelationModel.getSoftware();
            }

            SoftwareRepoManageModel softwareRepoManageModel = releaseConfigurationOperation.queryOneSoftwareRepoManage(software, versionNumSub);
            if (softwareRepoManageModel != null) {
                String repoType = softwareRepoManageModel.getRepoType();
                // 先从所有集合中移除当前sourceCode
                everythingSet.remove(sourceCode);
                epolSet.remove(sourceCode);
                othersSet.remove(sourceCode);
                // 根据类型添加到相应集合
                if ("standard".equals(repoType)) {
                    everythingSet.add(sourceCode);
                } else if ("epol".equals(repoType)) {
                    epolSet.add(sourceCode);
                }
            }
        }

        // 更新结果集，将集合转回为逗号分隔的字符串
        resultMap.put("everythingSetString", String.join(",", everythingSet));
        resultMap.put("epolSetString", String.join(",", epolSet));
        resultMap.put("othersSetString", String.join(",", othersSet));
    }

    // 获取操作测试repo源操作类型
    public Map<String, String> getAction(JenkinsParamQuery jenkinsParamQuery, Map<String, String> softWareTypeAllMap, Map<String, String> softWareTypeMap) throws BusinessException {
        Map<String, String> actionMap = new HashMap<>();
        String actionStandard = null;
        String actionEpol = null;
        String primaryAction = jenkinsParamQuery.getAction();
        String reviewId = jenkinsParamQuery.getReviewId();
        if (OperateRepoAction.CREATE_OR_UPDATE.equals(primaryAction)) {
            List<TestingRepoModel> repoInfoStandard = openEulerJenkinsOperation.queryTestingRepoInfoByReviewIdAndType(reviewId, "standard");
            actionStandard = (!CollectionUtils.isEmpty(repoInfoStandard)) ? OperateRepoAction.UPDATE : OperateRepoAction.CREATE;
            List<TestingRepoModel> repoInfoEpol = openEulerJenkinsOperation.queryTestingRepoInfoByReviewIdAndType(reviewId, "epol");
            actionEpol = (!CollectionUtils.isEmpty(repoInfoEpol)) ? OperateRepoAction.UPDATE : OperateRepoAction.CREATE;
        } else if (OperateRepoAction.DELETE.equals(primaryAction)) {
            // standard
            // 查询所有standard软件包
            Set<String> softwareStandardAllSet = null;
            if (softWareTypeAllMap.containsKey("everythingSetString") && StringUtils.isNotBlank(softWareTypeAllMap.get("everythingSetString"))) {
                List<String> pkgStandardList = Arrays.asList(softWareTypeAllMap.get("everythingSetString").split(","));
                softwareStandardAllSet = new HashSet<>(pkgStandardList);
            }
            // 查询本次standard软件包
            Set<String> softwareStandardSet = null;
            if (softWareTypeMap.containsKey("everythingSetString") && StringUtils.isNotBlank(softWareTypeMap.get("everythingSetString"))) {
                List<String> pkgStandardList = Arrays.asList(softWareTypeMap.get("everythingSetString").split(","));
                softwareStandardSet = new HashSet<>(pkgStandardList);
            }
            if (!CollectionUtils.isEmpty(softwareStandardSet)
                    && !CollectionUtils.isEmpty(softwareStandardAllSet)
                    && softwareStandardAllSet.containsAll(softwareStandardSet)
                    && softwareStandardSet.containsAll(softwareStandardAllSet)) {
                actionStandard = OperateRepoAction.DEL_UPDATE_DIR;
            } else if (CollectionUtils.isEmpty(softwareStandardAllSet)
                    && CollectionUtils.isEmpty(softwareStandardSet)) {
                actionStandard = OperateRepoAction.DEL_UPDATE_DIR;
            } else {
                actionStandard = OperateRepoAction.DEL_PKG_RPM;
            }

            // epol
            // 查询所有epol软件包
            Set<String> softwareEpolAllSet = null;
            if (softWareTypeAllMap.containsKey("epolSetString") && StringUtils.isNotBlank(softWareTypeAllMap.get("epolSetString"))) {
                List<String> pkgEpolList = Arrays.asList(softWareTypeAllMap.get("epolSetString").split(","));
                // 匹配仓库名与源码包名称不一致的名称,返回仓库名
                softwareEpolAllSet = new HashSet<>(pkgEpolList);
            }
            // 查询本次epol软件包
            Set<String> softwareEpolSet = null;
            if (softWareTypeMap.containsKey("epolSetString") && StringUtils.isNotBlank(softWareTypeMap.get("epolSetString"))) {
                List<String> pkgEpolList = Arrays.asList(softWareTypeMap.get("epolSetString").split(","));
                // 匹配仓库名与源码包名称不一致的名称,返回仓库名
                softwareEpolSet = new HashSet<>(pkgEpolList);
            }
            if (!CollectionUtils.isEmpty(softwareEpolSet)
                    && !CollectionUtils.isEmpty(softwareEpolAllSet)
                    && new HashSet<>(softwareEpolAllSet).containsAll(softwareEpolSet)
                    && new HashSet<>(softwareEpolSet).containsAll(softwareEpolAllSet)) {
                actionEpol = OperateRepoAction.DEL_UPDATE_DIR;
            } else if (CollectionUtils.isEmpty(softwareEpolSet)
                    && CollectionUtils.isEmpty(softwareEpolAllSet)) {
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

    /**
     * 发布详情及发布公告自动归档至发布仓
     *
     * @param reviewId  评审单id
     * @param operateType 操作类型（空为手动，非空为自动）
     * @return MultiResponse
     */
    public MultiResponse pushPublishBulletin(String reviewId, String userId, String operateType) {
        String operateId = getOperateId(userId, operateType);
        try {
            isCreatorId(userId, operateType, reviewId);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }

        try {
            openEulerJenkinsOperation.updatePushPublishBulletinStatus(reviewId, JobStatus.EXECUTING);
            ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
            String versionNum = reviewInfo.getVersionNum();
            // 封装请求body
            PublishConfig config = publishReviewOperation
                    .queryPublishConfigByProjectId(reviewInfo.getProjectId());
            Map<String, Object> archiveConfigInfoMap = JSONObject.parseObject(archiveInfo, Map.class);
            String requestBody = buildPushPublishBulletinBody(reviewInfo, archiveConfigInfoMap);
            // 调用app-publish归档
            String token =  SecurityManagerUtil.decrypt(verificationServiceToken);
            if (StringUtils.isEmpty(token)) {
                throw new BusinessException("platform.release.verification.service.token is null", 400);
            }
            Map<String, String> headerMap = new HashMap<>(1);
            headerMap.put("accessToken", token);
            Response response = HttpRequestUtil.sendPost(config.getPushBulletinUrl(), requestBody, headerMap);
            if (Objects.isNull(response) || response.code() != ResponseEnum.RESPONSE_SUCCESS_CODE.getCode()
                    || response.body() == null) {
                throw new BusinessException("请求异常", 400);
            }
            String bulletinResultStr = response.body().string();
            if (StringUtils.isEmpty(bulletinResultStr)) {
                // 记录保存
                publishreviewDelegateImpl.saveReviewHistory(reviewId, "发布详情及发布公告归档",
                        operateId, JobStatus.EXECUTE_FAILED);
                throw new BusinessException("归档失败", 400);
            }
            String archiveAddress = GiteeUtil.getPublicNetworkAddress(SundryConstantName.GITEE_KEY)
                    + archiveConfigInfoMap.get("owner").toString().trim() + "/"
                    + archiveConfigInfoMap.get("repoName").toString().trim() + "/tree/"
                    + archiveConfigInfoMap.get("branch").toString().trim() + "/"
                    + versionNum.split("_")[0] + "/upload/" + versionNum.split("_")[1];
            // 归档发布地址
            openEulerJenkinsOperation.updateArchiveAddress(reviewId, archiveAddress);
            openEulerJenkinsOperation.updatePushPublishBulletinStatus(reviewId, JobStatus.EXECUTE_SUCCESS);
            //评审单发布结果改为完成
            Query queryCheck = Query.query(Criteria.where("_id").is(reviewId));
            Update update = new Update().set("status", "完成");
            publishReviewOperation.updateReviewInfo(queryCheck, update);
            // 记录保存
            publishreviewDelegateImpl.saveReviewHistory(reviewId, "发布详情及发布公告归档",
                    operateId, JobStatus.EXECUTE_SUCCESS);
        } catch (BusinessException | IOException e) {
            LOGGER.error(e.getMessage());
            openEulerJenkinsOperation.updatePushPublishBulletinStatus(reviewId, JobStatus.EXECUTE_FAILED);
            // 记录保存
            publishreviewDelegateImpl.saveReviewHistory(reviewId, "发布详情及发布公告归档",
                    operateId, JobStatus.EXECUTE_FAILED);
            return new MultiResponse().code(e instanceof BusinessException ? ((BusinessException) e).getCode() : 400)
                    .message(e.getMessage());
        }

        return new MultiResponse().code(200).message("success");
    }

    /**
     * 查询二进制漏洞扫描结果
     * @param reviewId
     * @param userId
     * @return
     */
    @Override
    public MultiResponse queryBinaryVulnerabilityScanResult(String reviewId, String userId) {
        JenkinsJobExecStatusModel jenkinsJobExecStatusModel = openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId);
        // 根据reviewId查询评审单信息
        ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
        if (JobStatus.EXECUTE_SUCCESS.equals(jenkinsJobExecStatusModel.getBinaryVulnerabilityScan())) {
            String binaryVulnerabilityScanDetailsString = reviewInfo.getBinaryVulnerabilityScanDetails();
            return new MultiResponse().message("success").code(200).result(binaryVulnerabilityScanDetailsString);
        }
        String binaryVulnerabilityScanResult = reviewInfo.getBinaryVulnerabilityScanResult();
        if (StringUtils.isEmpty(binaryVulnerabilityScanResult)) {
            return new MultiResponse().message("failed").code(400).result(null);
        }
        MultiResponse multiResponse = vssDelegate.creatVssTaskByReleaseStatus(binaryVulnerabilityScanResult);
        log.info("查询二进制漏洞扫描结果" + JSON.toJSONString(multiResponse));
        if (Objects.isNull(multiResponse) || multiResponse.getCode() != 200 || Objects.isNull(multiResponse.getResult())){
            openEulerJenkinsOperation.updateBinaryVulnerabilityScanStatus(reviewId, JobStatus.EXECUTE_FAILED);
            return new MultiResponse().message("binaryVulnerabilityScan is failed").code(400).result(null);
        }
        Object resultObject = multiResponse.getResult();
        BinaryVulnerabilityResultVo binaryVulnerabilityResultVo = JSONObject.parseObject(JSON.toJSONString(resultObject), BinaryVulnerabilityResultVo.class);
        if ("R".equals(binaryVulnerabilityResultVo.getStatus())) {
            openEulerJenkinsOperation.updateBinaryVulnerabilityScanDetails(reviewId, binaryVulnerabilityResultVo.getChildScanResult());
            openEulerJenkinsOperation.updateBinaryVulnerabilityScanStatus(reviewId, JobStatus.EXECUTE_SUCCESS);
            return new MultiResponse().message("success").code(200).result(binaryVulnerabilityResultVo.getChildScanResult());
        }
        if ("F".equals(binaryVulnerabilityResultVo.getStatus()) || "S".equals(binaryVulnerabilityResultVo.getStatus())) {
            openEulerJenkinsOperation.updateBinaryVulnerabilityScanStatus(reviewId, JobStatus.EXECUTE_FAILED);
            return new MultiResponse().message("failed").code(500).result(null);
        }
        if ("W".equals(binaryVulnerabilityResultVo.getStatus()) || "B".equals(binaryVulnerabilityResultVo.getStatus())) {
            openEulerJenkinsOperation.updateBinaryVulnerabilityScanDetails(reviewId, binaryVulnerabilityResultVo.getChildScanResult());
            openEulerJenkinsOperation.updateBinaryVulnerabilityScanStatus(reviewId, JobStatus.EXECUTING);
            return new MultiResponse().message("binaryVulnerabilityScan is executing").code(200).result(null);
        }
        return new MultiResponse().message("failed").code(500).result(null);
    }

    /**
     * 发布详情及发布公告归档请求app-publish接口，封装请求body
     *
     * @param reviewInfo 评审详情
     * @return String
     */
    private String buildPushPublishBulletinBody(ReviewInfoModel reviewInfo, Map params) {
        // 发布公告内容
        byte[] bulletin = fileDownloadDelegate.buildOpenEulerPublishBulletin(reviewInfo);
        // 版本发布评审详情
        byte[] reviewDetail = fileDownloadDelegate.buildOpenEulerReviewDetail(reviewInfo);
        ArchiveInfoPO archiveInfo = new ArchiveInfoPO();
        archiveInfo.setArchiveId(reviewInfo.getId());
        String versionNum = reviewInfo.getVersionNum();
        archiveInfo.setVersionNum(versionNum);
        archiveInfo.setReviewDetail(reviewDetail);
        archiveInfo.setBulletin(bulletin);
        archiveInfo.setBranch(params.get("branch").toString().trim());
        archiveInfo.setOwner(params.get("owner").toString().trim());
        String GiteeUploadAccessToken = SecurityManagerUtil.decrypt(params.get("giteeUploadAccessToken").toString().trim());
        archiveInfo.setGiteeUploadAccessToken(GiteeUploadAccessToken);
        archiveInfo.setRepoName(params.get("repoName").toString().trim());
        String basePath = params.get("filePath")
                + versionNum.split("_")[0] + "/upload/" + versionNum.split("_")[1];
        archiveInfo.setBulletinArchivePath(basePath + "/announcement/");
        archiveInfo.setReviewArchivePath(basePath + "/release/");
        return JSONObject.toJSONString(archiveInfo);
    }

    /**
     * 查询待发布的软件包列表
     *
     * @param reviewId reviewId
     * @return MultiResponse
     */
    @Override
    public MultiResponse querySoftwareList(String reviewId) {
        if (StringUtils.isEmpty(reviewId)) {
            return new MultiResponse().code(400).message("reviewId is empty");
        }
        List<String> softwareList = openEulerJenkinsOperation.querySoftwareList(reviewId);
        return new MultiResponse().message("success").code(200).result(softwareList);
    }

    /**
     * 查询病毒扫描明细
     * @param reviewId
     * @param type
     * @return
     */
    @Override
    public MultiResponse queryVirusScanDetails(String reviewId, String type) {
        return new MultiResponse().message("success").code(200)
                .result(openEulerJenkinsOperation.queryVirusScanDetails(reviewId, type));
    }

    /**
     * 查询病毒扫描结果
     * @param reviewId
     * @param userId
     * @return
     */
    @Override
    public MultiResponse queryVirusScanningResult(String reviewId, String userId) {
        ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
        PublishConfig config = publishReviewOperation.queryPublishConfigByProjectId(reviewInfo.getProjectId());
        if (config == null) {
            return new MultiResponse().code(400).message("execute failed, lack config");
        }
        String token = SecurityManagerUtil.decrypt(verificationServiceToken);
        if (StringUtils.isEmpty(token)) {
            return new MultiResponse().code(400).message("execute failed, lack config");
        }
        Map<String, String> headerMap = new HashMap<>(1);
        headerMap.put("accessToken", token);
        Response response = HttpRequestUtil.sendGet(config.getQueryVirusScanResultUrl() + "?scanId="
                + reviewId, headerMap);
        if (Objects.isNull(response) || response.code() != 200 || response.body() == null) {
            return new MultiResponse().code(400).message("query virus scan result fail");
        }
        String scanResultString = null;
        try {
            scanResultString = response.body().string();
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
        VirusScanResultPO virusScanResult = new Gson().fromJson(scanResultString, VirusScanResultPO.class);
        List<VirusScanDetail> details = virusScanResult.getDetails();
        // 保存病毒扫描明细信息
        if (CollectionUtils.isEmpty(details)) {
            return new MultiResponse().code(200).message("virusScanning is executing");
        }
        openEulerJenkinsOperation.saveVirusScanDetails(reviewId, details);
        HashMap<String, Object> virusScanData = new HashMap<>(5);
        virusScanData.put("total", details.size());
        virusScanData.put("reuslt", virusScanResult.getResult());
        Integer success = 0;
        Integer fail = 0;
        for (VirusScanDetail detail : details) {
            if (!"success".equals(detail.getVirusScanResult())) {
                fail = fail + 1;
                continue;
            }
            success = success + 1 ;
        }
        virusScanData.put("pass", success);
        virusScanData.put("fail",fail);
        // 使用Gson将Map转换为JSON字符串
        Gson gson = new Gson();
        // 保存virusScanData
        openEulerJenkinsOperation.updateVirusScanResult(reviewId, gson.toJson(virusScanData));
        if ("success".equals(virusScanResult.getResult())) {
            openEulerJenkinsOperation.updateVirusScanStatus(reviewId, JobStatus.EXECUTE_SUCCESS);
        } else {
            openEulerJenkinsOperation.updateVirusScanStatus(reviewId, JobStatus.EXECUTE_FAILED);
        }
        JenkinsJobExecStatusModel statusModel = openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId);

        HashMap<String, Object> dataMap = new HashMap<>(5);
        dataMap.put("status", statusModel);
        dataMap.put("virusScanResult", gson.toJson(virusScanData));
        String json = gson.toJson(dataMap);
        return new MultiResponse().message("success").code(200).result(json);
    }

    /**
     * 管理员核对版本后，可手动修改版本状态
     *
     * @param issueId   issueId
     * @param reviewId  reviewId
     * @param status    same/not same
     * @param operateType 操作类型
     * @return MultiResponse
     */
    @Override
    public MultiResponse updateVersionStatus(String issueId, String reviewId, String status, String userId
            , String operateType) {
        String operateId = getOperateId(userId, operateType);
        try {
            isCreatorId(userId, operateType, reviewId);
            if (StringUtils.isEmpty(reviewId)) {
                throw new BusinessException("reviewId is empty", 400);
            }
            if (StringUtils.isEmpty(issueId)) {
                throw new BusinessException("issueId is empty", 400);
            }
            if (StringUtils.isEmpty(status)) {
                throw new BusinessException("status is empty", 400);
            }
            CveAndBugfixModel model = openEulerJenkinsOperation.queryCveOrBugfix(issueId, reviewId);
            openEulerJenkinsOperation.updateVersionStatus(issueId, reviewId, status);
            // 保存记录
            String content = "修改issue:" + issueId + "的版本状态,由\"" + model.getVersionStatus() + "\"变为\"" + status
                    + "\"";
            publishreviewDelegateImpl.saveReviewHistory(reviewId, content, operateId, JobStatus.EXECUTE_SUCCESS);
            return new MultiResponse().message("success").code(200);
        } catch (BusinessException e) {
            publishreviewDelegateImpl.saveReviewHistory(reviewId, "修改版本状态",
                    operateId, JobStatus.EXECUTE_FAILED);
            return new MultiResponse().code(e.getCode()).message(e.getMessage());
        }
    }

    /**
     * 保存回调结果,更新jenkins job执行状态
     *
     * @param callbackResultModel 回调结果model
     */
    @Override
    public MultiResponse saveJenkinsCallbackResult(CallbackResultModel callbackResultModel) {
        try {
            if (Objects.isNull(callbackResultModel)) {
                throw new BusinessException("jenkins服务出错，任务执行失败", 400);
            }
            String code = callbackResultModel.getCode();
            String jobUuid = callbackResultModel.getId();
            log.info("callbackResultModel回调结果:" + JSON.toJSONString(callbackResultModel));
            JenkinsJobReviewRelation relation = openEulerJenkinsOperation.queryJobReviewRelationByUuid(jobUuid);
            String jobName = relation.getJobName();
            String reviewId = relation.getReviewId();
            String action = relation.getAction();
            if (!ResponseEnum.RESPONSE_SUCCESS_CODE.getCode().toString().equals(code)) {
                // 修改jenkins job状态为”执行失败”
                openEulerJenkinsOperation.updateJenkinsJobExecStatus(jobName,
                        reviewId, action, JobStatus.EXECUTE_FAILED);
                updateRadiaTestResult(reviewId, jobName);
                publishReviewOperation.updateReviewHistoryStatus(reviewId, jobUuid, JobStatus.EXECUTE_FAILED);
                sendStatus(reviewId);
                throw new BusinessException("jenkins服务出错，任务执行失败", 400);
            }
            // 修改jenkins job状态为”执行成功”
            openEulerJenkinsOperation.updateJenkinsJobExecStatus(jobName,
                    reviewId, action, JobStatus.EXECUTE_SUCCESS);
            publishReviewOperation.updateReviewHistoryStatus(reviewId, jobUuid, JobStatus.EXECUTE_SUCCESS);
            // 保存cve_list
            if (JenkinsJobName.START_MODULE.equals(jobName)) {
                saveCveAndBugfixList(callbackResultModel, reviewId);
                sendCveAndStatus(reviewId);
            }
            // 根据check-versions结果更新cve/bugfix版本检查状态
            if (JenkinsJobName.CHECK_VERSIONS.equals(jobName)) {
                saveCheckVersionResult(callbackResultModel, reviewId);
                sendCveAndStatus(reviewId);
            }
            // 保存RadiaTest版本测试的查询参数
            if (JenkinsJobName.SEND_DATA.equals(jobName)) {
                saveRadiaVersionTestParam(callbackResultModel);
            }
            // 处理operate-repo操作
            if (JenkinsJobName.OPERATE_REPO.equals(jobName)) {
                handleResultByAction(callbackResultModel, action, reviewId);
            }
            // 保存RadiaTest AT测试的查询参数
            if (JenkinsJobName.AT_TEST_ISO.equals(jobName)) {
                saveRadiaAtTestParam(callbackResultModel);
                sendStatus(reviewId);
            }
            // 同步cvrf和updateinfo实时返回状态
            if (JenkinsJobName.CVRF_UPDATEINFO.equals(jobName)) {
                sendStatus(reviewId);
            }
            //查询发布软件包结果-queryReleaseToolsSoftware
            if (JenkinsJobName.RELEASE_TOOLS_SOFTWARE.equals(jobName)) {
                queryReleaseToolsSoftware(reviewId);
            }

        } catch (BusinessException e) {
            return new MultiResponse().code(e.getCode()).message(e.getErrorMessage());
        }
        return new MultiResponse().message("success").code(200);
    }

    /**
     * 发布软件包结果-通过ReleaseTools
     */
    public void queryReleaseToolsSoftware(String reviewId) {
        ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
        Map<String, PublishConfig> publishConfigMap = publishReviewOperation.queryAllCommunityPublishConfig();
        PublishConfig config = publishConfigMap.get(reviewInfo.getProjectId());
        Query queryCheck = Query.query(Criteria.where("_id").is(reviewId));
        Update update = new Update();
        if (ProjectName.OPEN_EULER.equals(reviewInfo.getProjectId())) {
            // 保存发布件正式地址
            List<TestingRepoModel> testingRepos = openEulerJenkinsOperation.queryTestingRepoInfo(reviewId);
            Map<String, Object> map = new HashMap();
            String versionNum = reviewInfo.getVersionNum();
            for (TestingRepoModel testingRepo : testingRepos) {
                if ("standard".equals(testingRepo.getRepoType())) {
                    map.put(testingRepo.getRepoType(), config.getOfficialRepoAddress() +
                                    versionNum.substring(0, versionNum.indexOf("_")) + "/update");
                } else if ("epol".equals(testingRepo.getRepoType())) {
                    if (versionNum.contains("openEuler-20.03-LTS-SP1")) {
                        map.put(testingRepo.getRepoType(), config.getOfficialRepoAddress() +
                                versionNum.substring(0, versionNum.indexOf("_")) + "/EPOL/update");
                    } else {
                        map.put(testingRepo.getRepoType(), config.getOfficialRepoAddress() +
                                versionNum.substring(0, versionNum.indexOf("_")) + "/EPOL/update/main");
                    }
                }
            }
            update.set("warehouseAddress",  JSON.toJSONString(map));
        }
        //更新发布详情状态
        update.set("publishResult", "成功");
        publishReviewOperation.updateReviewInfo(queryCheck, update);
        // 更新jenkins job执行状态
        openEulerJenkinsOperation.updateJenkinsJobExecStatus(JenkinsJobName.RELEASE_TOOLS_SOFTWARE,
                reviewId, "", JobStatus.EXECUTE_SUCCESS);
    }

    /**
     * 定时查询版本检查结果
     * @param reviewId
     * @return
     */
    @Override
    public MultiResponse scheduledQueryCheckVersionsResult(String reviewId) {
        JenkinsJobExecStatusModel status = openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId);
        Map<String, List<CveAndBugfixModel>> cveAndBugfixMap = openEulerJenkinsOperation.queryAllCveAndBugfix(reviewId);
        HashMap<String, Object> dataMap = new HashMap<>(5);
        if (!cveAndBugfixMap.isEmpty()) {
            dataMap.put("cve", cveAndBugfixMap.get("cve"));
            dataMap.put("bugfix", cveAndBugfixMap.get("bugfix"));
        }
        dataMap.put("status", status);
        return new MultiResponse().message("success").code(200).result(JSON.toJSONString(dataMap));
    }

    /**
     * 定时查询cve列表
     * @param reviewId
     * @return
     */
    @Override
    public MultiResponse scheduledQueryCveList(String reviewId) {
        // 结果实时返回前端
        JenkinsJobExecStatusModel status = openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId);
        Map<String, List<CveAndBugfixModel>> cveAndBugfixMap = openEulerJenkinsOperation.queryAllCveAndBugfix(reviewId);
        HashMap<String, Object> dataMap = new HashMap<>(5);
        if (!cveAndBugfixMap.isEmpty()) {
            dataMap.put("cve", cveAndBugfixMap.get("cve"));
            dataMap.put("bugfix", cveAndBugfixMap.get("bugfix"));
        }
        dataMap.put("status", status);
        return new MultiResponse().message("success").code(200).result(JSON.toJSONString(dataMap));
    }

    /**
     * 定时查询测试repo结果
     *
     * @param reviewId
     * @return
     */
    @Override
    public MultiResponse scheduledTestRepoResult(String reviewId) {
        JenkinsJobExecStatusModel status = openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId);
        HashMap<String, Object> dataMap = new HashMap<>(5);
        dataMap.put("status", status);
        List<TestingRepoModel> repoInfo = openEulerJenkinsOperation.queryTestingRepoInfo(reviewId);
        if (!CollectionUtils.isEmpty(repoInfo)) {
            dataMap.put("repo", repoInfo);
        }
        List<RadiaTestPO> radiaTests = openEulerJenkinsOperation.queryRadiaTestResult(reviewId);
        if (!CollectionUtils.isEmpty(radiaTests)) {
            ArrayList<RadiaTestModel> radiaTestModels = new ArrayList<>();
            for (RadiaTestPO radiaTest : radiaTests) {
                RadiaTestModel radiaTestModel = new RadiaTestModel();
                BeanUtils.copyProperties(radiaTest, radiaTestModel);
                radiaTestModels.add(radiaTestModel);
            }
            dataMap.put("radiaTest", radiaTestModels);
        }
        return new MultiResponse().message("success").code(200).result(JSON.toJSONString(dataMap));
    }

    /**
     * 修改radiaTest查询结果
     *
     * @param reviewId 评审单id
     * @param jobName  jenkins job名称
     */
    private void updateRadiaTestResult(String reviewId, String jobName) {
        if (JenkinsJobName.AT_TEST_ISO.equals(jobName)) {
            openEulerJenkinsOperation.updateRadiaTestUrl(reviewId, SundryConstantName.AT_TEST,
                    "", "构建iso镜像任务执行失败");
            openEulerJenkinsOperation.updateRadiaAtTestStatus(reviewId, JobStatus.EXECUTE_FAILED);
        }
        if (JenkinsJobName.SEND_DATA.equals(jobName)) {
            openEulerJenkinsOperation.updateRadiaTestUrl(reviewId, SundryConstantName.VERSION_TEST,
                    "", "radiaTest版本测试触发失败");
            openEulerJenkinsOperation.updateRadiaVersionTestStatus(reviewId, JobStatus.EXECUTE_FAILED);
        }
    }

    /**
     * 保存RadiaTest AT测试的查询参数
     *
     * @param callbackResultModel 回调结果
     */
    private void saveRadiaAtTestParam(CallbackResultModel callbackResultModel) {
        String jobUuid = callbackResultModel.getId();
        if (StringUtils.isEmpty(jobUuid)) {
            return;
        }
        JenkinsJobReviewRelation relation = openEulerJenkinsOperation.queryJobReviewRelationByUuid(jobUuid);
        String reviewId = relation.getReviewId();
        Object data = callbackResultModel.getData();
        if (Objects.isNull(data)) {
            return;
        }
        openEulerJenkinsOperation.updateIsoUrl(reviewId, data.toString());
        // 更新at测试为执行中
        openEulerJenkinsOperation.updateRadiaAtTestStatus(reviewId, JobStatus.EXECUTING);
    }

    /**
     * 根据action处理回调结果
     *
     * @param callbackResultModel 回调结果
     * @param action              action
     * @param reviewId            评审单id
     */
    private void handleResultByAction(CallbackResultModel callbackResultModel, String action, String reviewId) {
        if (OperateRepoAction.CREATE.equals(action)) {
            // create执行成功,保存返回的repo_type和repo_url
            saveTestingRepoInfo(callbackResultModel, reviewId);
            // 构建iso镜像，获取at测试参数iso_url
            // 暂时不在触发构建镜像相关 getAtTestIsoUrl(reviewId, SundryConstantName.RELEASE_BOT);
            sendRepoAndStatus(reviewId);
            //导入测试repo create执行成功成功后，自动执行4个步骤
            ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
            // 1.同步到公示链接
            platformreleaseDelegateImpl.publicityIssueAddress(reviewId, reviewInfo.getCreatorId());
            // 2.病毒扫描
            this.executeVirusScanning(reviewId, reviewInfo.getCreatorId());
            // 3.漏洞二进制扫描
            this.binaryVulnerabilityScanning(reviewId, reviewInfo.getCreatorId(), reviewInfo.getCreatorName());
            // 4.验签
            platformreleaseDelegateImpl.verifySignature(reviewId, reviewInfo.getCreatorId());
            // 5.执行sbom
            platformreleaseDelegateImpl.executeSbom(reviewId, reviewInfo.getCreatorId());
        }
        if (OperateRepoAction.UPDATE.equals(action)) {
            // 更新版本测试结果为空（at测试只做一次）
            openEulerJenkinsOperation.updateRadiaTestUrl(reviewId, SundryConstantName.VERSION_TEST, "", "");
            // 重置radiaTest版本测试,生成安全公告任务状态
            openEulerJenkinsOperation.resetRadiaTestStatus(reviewId);
            sendRepoAndStatus(reviewId);
        }
        if (OperateRepoAction.DEL_UPDATE_DIR.equals(action)) {
            // del_update_dir：删除对应repo_type和repo_url
            openEulerJenkinsOperation.deleteTestingRepoInfo(reviewId);
            // 拒绝所有cve和bugfix
            openEulerJenkinsOperation.refuseAllCveAndBugfix(reviewId);
            // 重置jenkins任务状态
            initJenkinsJobExecStatus(reviewId);
            // 更新at测试和版本测试结果
            openEulerJenkinsOperation.updateRadiaTestUrl(reviewId, SundryConstantName.AT_TEST, "", "");
            openEulerJenkinsOperation.updateRadiaTestUrl(reviewId, SundryConstantName.VERSION_TEST, "", "");
            sendCveAndStatus(reviewId);
        }
        // del_pkg_rpm：删除对应pkglist包下的cve/bugfix
        if (OperateRepoAction.DEL_PKG_RPM.equals(action)) {
            refuseCveAndBugfixByPkgList(callbackResultModel, reviewId);
            sendCveAndStatus(reviewId);
        }
    }

    /**
     * 保存radiaTest测试结果为空
     *
     * @param reviewId 评审单id
     */
    private void saveRadiaTestResult(String reviewId) {
        RadiaTestPO radiaTestAt = new RadiaTestPO();
        radiaTestAt.setReviewId(reviewId);
        radiaTestAt.setTestType(SundryConstantName.AT_TEST);
        radiaTestAt.setTestResultUrl("");
        radiaTestAt.setTestMsg("");
        openEulerJenkinsOperation.saveRadiaTestResult(radiaTestAt);
        RadiaTestPO radiaTestVersion = new RadiaTestPO();
        radiaTestVersion.setReviewId(reviewId);
        radiaTestVersion.setTestType(SundryConstantName.VERSION_TEST);
        radiaTestVersion.setTestResultUrl("");
        radiaTestVersion.setTestMsg("");
        openEulerJenkinsOperation.saveRadiaTestResult(radiaTestVersion);
    }

    /**
     * 保存RadiaTest版本测试的查询参数
     *
     * @param callbackResultModel 回调结果
     */
    private void saveRadiaVersionTestParam(CallbackResultModel callbackResultModel) {
        String jobUuid = callbackResultModel.getId();
        if (StringUtils.isEmpty(jobUuid)) {
            return;
        }
        JenkinsJobReviewRelation relation = openEulerJenkinsOperation.queryJobReviewRelationByUuid(jobUuid);
        String reviewId = relation.getReviewId();
        Object data = callbackResultModel.getData();
        if (Objects.isNull(data)) {
            return;
        }
        LOGGER.info("版本测试回调结果信息：{}" ,data.toString());
        openEulerJenkinsOperation.updateMilestoneName(reviewId, data.toString());
    }

    /**
     * 删除对应pkglist包下的cve/bugfix
     *
     * @param callbackResultModel 回调结果
     * @param reviewId            评审单id
     */
    private void refuseCveAndBugfixByPkgList(CallbackResultModel callbackResultModel, String reviewId) {
        Object data = callbackResultModel.getData();
        List<String> list = Arrays.asList(data.toString().split(","));
        openEulerJenkinsOperation.refuseCveAndBugfixByPkgList(list, reviewId);
    }

    /**
     * 保存create repo回调结果
     *
     * @param callbackResultModel 回调结果
     * @param reviewId            评审单id
     */
    private void saveTestingRepoInfo(CallbackResultModel callbackResultModel, String reviewId) {
        Object data = callbackResultModel.getData();
        if (Objects.isNull(data)) {
            return;
        }
        String json = new Gson().toJson(data);
        Map<String, Object> map = JSONObject.parseObject(json, Map.class);
        List<TestingRepoModel> list = new ArrayList<>();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            TestingRepoModel repoModel = new TestingRepoModel();
            repoModel.setRepoType(entry.getKey());
            repoModel.setRepoUrl(entry.getValue().toString());
            repoModel.setReviewId(reviewId);
            repoModel.setIsDelete(0);
            list.add(repoModel);
        }
        openEulerJenkinsOperation.saveTestingRepoInfo(list);
        // 保存待发布文件
        savePublishFileByRepoUrl(map, reviewId);
    }

    /**
     * 保存待发布文件
     *
     * @param map      repo信息
     * @param reviewId 评审单id
     */
    public void savePublishFileByRepoUrl(Map<String, Object> map, String reviewId) {
        List<String> repoSources = new ArrayList<>();
        if (map.isEmpty()) {
            LOGGER.error("repo url is empty");
            return;
        }
        for (String s : map.keySet()) {
            repoSources.add(map.get(s).toString());
        }
        if (repoSources.isEmpty()) {
            LOGGER.error("repo url is empty");
            return;
        }
        List<ReviewFileItemModel> files = new ArrayList<>();
        for (String repoSource : repoSources) {
            String url = repoSource;
            url = url.substring(url.indexOf("repo.openeuler.org/"));
            if (url.endsWith("/")) {
                url = url.substring(0, url.lastIndexOf("/"));
            }
            String fileName = url.substring(url.lastIndexOf("/"));
            String parentDir = url.substring(0, url.lastIndexOf("/"));
            ReviewFileItemModel file = new ReviewFileItemModel();
            file.setFileName(fileName);
            file.setParentDir(parentDir);
            file.setReviewId(reviewId);
            files.add(file);
        }
        if (!files.isEmpty()) {
            openEulerJenkinsOperation.removePublishFile(reviewId);
            openEulerJenkinsOperation.savePublishFile(files);
        }
    }

    /**
     * 保存版本检查回调结果
     *
     * @param callbackResultModel 回调结果
     * @param reviewId            评审单id
     */
    private void saveCheckVersionResult(CallbackResultModel callbackResultModel, String reviewId) {
        Object data = callbackResultModel.getData();
        if (Objects.isNull(data)) {
            return;
        }
        List<String> sameSoftware = new ArrayList<>();
        List<String> notSameSoftware = new ArrayList<>();
        List<String> unknowSoftware = new ArrayList<>();
        String json = new Gson().toJson(data);
        LOGGER.error("JSON= " + json);
        Map<String, Object> map = JSONObject.parseObject(json, LinkedHashMap.class);
        Set<Map.Entry<String, Object>> entries = map.entrySet();
        for (Map.Entry<String, Object> entry : entries) {
            String key = entry.getKey();
            String value = entry.getValue().toString();
            if ("unknow".equals(value)) {
                unknowSoftware.add(key);
            } else if ("same".equals(value)) {
                sameSoftware.add(key);
            } else if ("not same".equals(value)) {
                notSameSoftware.add(key);
            }
        }
        if (!CollectionUtils.isEmpty(sameSoftware)) {
            openEulerJenkinsOperation.batchUpdateVersionStatus(sameSoftware, reviewId, "same");
        }
        if (!CollectionUtils.isEmpty(notSameSoftware)) {
            openEulerJenkinsOperation.batchUpdateVersionStatus(notSameSoftware, reviewId, "not same");
        }
        if (!CollectionUtils.isEmpty(unknowSoftware)) {
            openEulerJenkinsOperation.batchUpdateVersionStatus(unknowSoftware, reviewId, "unknow");
        }
        // 保存at测试和版本测试结果为空
        List<RadiaTestPO> radiaTestPOS = openEulerJenkinsOperation.queryRadiaTestResult(reviewId);
        if (CollectionUtils.isEmpty(radiaTestPOS)) {
            saveRadiaTestResult(reviewId);
        }
    }

    /**
     * 保存待发布cve回调结果
     *
     * @param callbackResultModel 回调结果
     * @param reviewId            评审单id
     */
    private void saveCveAndBugfixList(CallbackResultModel callbackResultModel, String reviewId) {
        Object data = callbackResultModel.getData();
        if (Objects.isNull(data)) {
            return;
        }
        String json = new Gson().toJson(data);
        JSONArray objects = JSON.parseArray(json);
        List<CveAndBugfixModel> list = new ArrayList<>();
        String issueUrl =
                GiteeUtil.getPublicNetworkAddress(SundryConstantName.GITEE_KEY) + "src-openeuler/{repo}/issues/{number}";
        for (Object object : objects) {
            CveAndBugfixModel dataEntity = JSONObject.parseObject(object.toString(), CveAndBugfixModel.class);
            dataEntity.setReviewId(reviewId);
            dataEntity.setCve(dataEntity.getCve().substring(1));
            dataEntity.setIsDelete(0);
            dataEntity.setType("cve");
            dataEntity.setOperations("unresolved");
            dataEntity.setIssueId(dataEntity.getCve().split(":")[0]);
            dataEntity.setIssueTitle(dataEntity.getCve().split(":")[1]);
            dataEntity.setIssueUrl(issueUrl.replace("{repo}", dataEntity.getSoftware())
                    .replace("{number}", dataEntity.getIssueId()));
            list.add(dataEntity);
        }
        if (list.isEmpty()) {
            // 返回cve列表为空，置为失败。用户再次发起
            openEulerJenkinsOperation.
                    updateJenkinsJobExecStatus(JenkinsJobName.START_MODULE, reviewId, "", JobStatus.EXECUTE_FAILED);
            return;
        }
        openEulerJenkinsOperation.saveCveAndBugfixList(list);
    }

    /**
     * 实时返回任务执行状态，cve列表信息
     *
     * @param reviewId reviewId
     */
    private void sendCveAndStatus(String reviewId) {
        // 结果实时返回前端
        JenkinsJobExecStatusModel status = openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId);
        if (Objects.isNull(status)) {
            return;
        }
        Map<String, List<CveAndBugfixModel>> cveAndBugfixMap = openEulerJenkinsOperation.queryAllCveAndBugfix(reviewId);
        HashMap<String, Object> dataMap = new HashMap<>(5);

        if (!cveAndBugfixMap.isEmpty()) {
            dataMap.put("cve", cveAndBugfixMap.get("cve"));
            dataMap.put("bugfix", cveAndBugfixMap.get("bugfix"));
        }
        dataMap.put("status", status);
    }

    /**
     * 实时返回任务执行状态，测试repo源信息,radiaTest测试信息
     *
     * @param reviewId reviewId
     */
    private void sendRepoAndStatus(String reviewId) {
        JenkinsJobExecStatusModel status = openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId);
        if (Objects.isNull(status)) {
            return;
        }
        HashMap<String, Object> dataMap = new HashMap<>(5);
        dataMap.put("status", status);
        List<TestingRepoModel> repoInfo = openEulerJenkinsOperation.queryTestingRepoInfo(reviewId);
        if (!CollectionUtils.isEmpty(repoInfo)) {
            dataMap.put("repo", repoInfo);
        }
        List<RadiaTestPO> radiaTests = openEulerJenkinsOperation.queryRadiaTestResult(reviewId);
        if (!CollectionUtils.isEmpty(radiaTests)) {
            ArrayList<RadiaTestModel> radiaTestModels = new ArrayList<>();
            for (RadiaTestPO radiaTest : radiaTests) {
                RadiaTestModel radiaTestModel = new RadiaTestModel();
                BeanUtils.copyProperties(radiaTest, radiaTestModel);
                radiaTestModels.add(radiaTestModel);
            }
            dataMap.put("radiaTest", radiaTestModels);
        }
    }

    /**
     * 实时返回任务执行状态
     *
     * @param reviewId reviewId
     */
    private void sendStatus(String reviewId) {
        JenkinsJobExecStatusModel status = openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId);
        if (Objects.isNull(status)) {
            return;
        }
        HashMap<String, Object> dataMap = new HashMap<>(2);
        dataMap.put("status", status);
    }

    /**
     * 批量删除评审单各项数据
     *
     * @param reviewIds 评审单id列表
     */
    public void deleteReviewByReviewId(List<String> reviewIds) {
        // 删除评审单
        publishReviewOperation.batchDeletionReviewByReviewId(reviewIds);
        // 删除评审单中软件包文件信息
        publishReviewOperation.batchDeletionPublishFiles(reviewIds);
        // 删除评审项历史信息
        publishReviewOperation.deletedReviewHistory(reviewIds);
        // 删除评审项当前评审信息
        publishReviewOperation.deletedReviewFieldItemInReview(reviewIds);
        // 删除cve和bugfix信息
        openEulerJenkinsOperation.deleteAllCveAndBugfix(reviewIds);
        // 删除测试repo的信息
        openEulerJenkinsOperation.deleteTestingRepoInfo(reviewIds);
        // 删除radiaTest测试结果
        publishReviewOperation.deleteRadiaTestInfo(reviewIds);
        // 删除jenkins job的执行状态
        openEulerJenkinsOperation.deleteJenkinsJobExecStatus(reviewIds);
    }

    /**
     * 初始化jenkins job执行状态
     *
     * @param reviewId 评审单id
     */
    public void initJenkinsJobExecStatus(String reviewId) {
        JenkinsJobExecStatusModel statusModel = new JenkinsJobExecStatusModel();
        statusModel.setReviewId(reviewId);
        statusModel.setCheckVersion(JobStatus.CAN_EXECUTE);
        statusModel.setRadiaAtTest(JobStatus.CAN_EXECUTE);
        statusModel.setCheckBaseline(JobStatus.CAN_EXECUTE);
        statusModel.setRadiaVersionTest(JobStatus.CAN_EXECUTE);
        statusModel.setCreateOrUpdateRepo(JobStatus.CAN_EXECUTE);
        statusModel.setDelPkgOrRepo(JobStatus.CAN_EXECUTE);
        statusModel.setGenerateSecurityAnnouncement(JobStatus.CAN_EXECUTE);
        statusModel.setCvrfAndUpdateInfo(JobStatus.CAN_EXECUTE);
        statusModel.setGetAtTestIsoUrl(JobStatus.CAN_EXECUTE);
        statusModel.setPublishCvrfData(JobStatus.CAN_EXECUTE);
        statusModel.setSendData(JobStatus.CAN_EXECUTE);
        statusModel.setPushPublishBulletin(JobStatus.CAN_EXECUTE);
        statusModel.setQueryRadiaAtResult(JobStatus.CAN_EXECUTE);
        statusModel.setVirusScan(JobStatus.CAN_EXECUTE);
        statusModel.setBinaryVulnerabilityScan(JobStatus.CAN_EXECUTE);
        statusModel.setVerifySignatureResult(JobStatus.CAN_EXECUTE);//验签状态
        statusModel.setReleaseToolsSoftwareResult(JobStatus.CAN_EXECUTE);//发布软件包状态
        statusModel.setArbitrateResult(JobStatus.CAN_EXECUTE);//仲裁人意见填写状态
        statusModel.setSignAndIssueResult(JobStatus.CAN_EXECUTE);//签发人签发状态
        statusModel.setReviewCommentResult(JobStatus.CAN_EXECUTE);//评审状态
        statusModel.setGenerateSafeNoticeResult(JobStatus.CAN_EXECUTE);//生成安全公告状态
        statusModel.setGenerateBugfixSafeNoticeResult(JobStatus.CAN_EXECUTE);//生成Bugfix安全公告状态
        statusModel.setReleaseSafeNoticeResult(JobStatus.CAN_EXECUTE);//发布安全公告状态
        statusModel.setStartModule(JobStatus.CAN_EXECUTE);//收集cve列表状态
        statusModel.setCollectBugfixResult(JobStatus.CAN_EXECUTE);//收集bugfix列表状态
        statusModel.setPublicityIssueAddressResult(JobStatus.CAN_EXECUTE);//同步到公示链接状态
        statusModel.setExecuteSbomResult(JobStatus.CAN_EXECUTE);//sbom结果状态
        statusModel.setFileArchiveStatus(JobStatus.CAN_EXECUTE);//文件归档结果状态
        ReviewInfoModel reviewInfoModel = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
        String versionNumSub = reviewInfoModel.getVersionNum().substring(0, reviewInfoModel.getVersionNum().indexOf("_"));
        ReleaseVersionInfoPO releaseVersionInfoPO = releaseConfigurationOperation.queryReleaseVersionById(versionNumSub);
        if (!ObjectUtils.isEmpty(releaseVersionInfoPO) && YesOrNoEnum.YES.getCode().equals(releaseVersionInfoPO.getHasTag())) {
            statusModel.setTagStatus(JobStatus.CAN_EXECUTE);//执行tag状态
        } else {
            statusModel.setTagStatus(JobStatus.EXECUTE_SUCCESS);//执行tag状态
        }
        statusModel.setExecuteFileArchiveStatus(JobStatus.CAN_EXECUTE);//执行文件归档结果状态
        statusModel.setConfirmCveNoticeStatus(JobStatus.CAN_EXECUTE);//确认cve公告结果状态
        openEulerJenkinsOperation.initJenkinsJobExecStatus(statusModel);
    }

    /**
     * 查询评审单信息
     *
     * @param reviewInfo 评审单信息
     * @return ReviewItemModel
     */
    public ReviewItemModel getReviewByReviewId(ReviewInfoModel reviewInfo) {
        String reviewId = reviewInfo.getId();
        ReviewItemModel reviewItem = new ReviewItemModel();
        reviewItem.setReviewInfo(reviewInfo);
        // 发布评审文件信息
        reviewItem.setFiles(publishReviewOperation.queryReviewFiles(reviewId));
        // 发布评审cve和bugfix信息
        reviewItem.setCveAndBugfixes(openEulerJenkinsOperation.queryAllCveAndBugfix(reviewId));
        // 测试repo的信息
        reviewItem.setTestingRepos(openEulerJenkinsOperation.queryTestingRepoInfo(reviewId));
        // jenkins job的执行状态
        reviewItem.setJenkinsJobExecStatusInfo(openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId));
        return reviewItem;
    }

    /**
     *
     * 获取操作人员
     *
     * @param userId 用户id
     * @param operateType 操作类型
     * @return operateId
     */
    private String getOperateId(String userId, String operateType) {
        String operateId = userId;
        if (StringUtils.isNotBlank(operateType)) {
            operateId = operateType;
        }
        return operateId;
    }

    /**
     * 判断任务触发是否为创建人
     */
    public void isCreatorId(String userId, String operateType, String reviewId) throws BusinessException {
        // 自动触发
        if (StringUtils.isNotBlank(operateType) && operateType.equals(SundryConstantName.RELEASE_BOT)) {
            return;
        }
        ReviewInfoModel info = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
        if (Objects.isNull(info)) {
            return;
        }
        if (!userId.equals(info.getCreatorId())) {
            throw new BusinessException("Modification failed, no permission", 400);
        }
    }
}