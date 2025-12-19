package com.openlibing.platformrelease.openeuler.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.TypeReference;
import com.google.common.collect.Lists;
import com.google.gson.Gson;
import com.openlibing.common.security.security.SecurityUtil;
import com.openlibing.platformrelease.common.aop.headertoken.HeaderTokenApi;
import com.openlibing.platformrelease.common.aop.ratelimiter.RequestLimiter;
import com.openlibing.platformrelease.common.exception.BusinessException;
import com.openlibing.platformrelease.common.utils.*;
import com.openlibing.platformrelease.openeuler.delegate.PlatformreleaseDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.bo.EmailBO;
import com.openlibing.platformrelease.openeuler.entity.model.*;
import com.openlibing.platformrelease.openeuler.entity.po.*;
import com.openlibing.platformrelease.openeuler.entity.vo.CveModelVo;
import com.openlibing.platformrelease.openeuler.entity.vo.OverdueCveVo;
import com.openlibing.platformrelease.openeuler.entity.vo.ProblemTableVo;
import com.openlibing.platformrelease.openeuler.entity.vo.TriggerQueryBugfixVo;
import com.openlibing.platformrelease.openeuler.enums.*;
import com.openlibing.platformrelease.openeuler.feign.VulnerabilityClient;
import com.openlibing.platformrelease.openeuler.operation.OpenEulerJenkinsOperation;
import com.openlibing.platformrelease.openeuler.operation.PlatformReleaseOperation;
import com.openlibing.platformrelease.openeuler.operation.PublishReviewOperation;
import com.openlibing.platformrelease.openeuler.operation.ReleaseConfigurationOperation;
import com.openlibing.platformrelease.openeuler.taskhandler.PublishVerifyTask;

import lombok.extern.log4j.Log4j2;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Log4j2
@Component
public class PlatformreleaseDelegateImpl implements PlatformreleaseDelegate {

    @Autowired
    private PlatformReleaseOperation platformReleaseOperation;

    @Autowired
    private ExportDelegateImpl exportDelegate;

    @Autowired
    private PublishReviewOperation publishReviewOperation;

    @Autowired
    private OpenEulerJenkinsOperation openEulerJenkinsOperation;

    @Autowired
    private PublishreviewDelegateImpl publishreviewDelegateImpl;

    @Autowired
    private OpeneulerjenkinsDelegateImpl openeulerjenkinsDelegateImpl;

    @Autowired
    private ReleaseConfigurationOperation releaseConfigurationOperation;

    @Autowired
    private PublishVerifyTask publishVerifyTask;

    @Value("${spring.profiles.active}")
    private String environment;

    @Value("${transfer_test_email_account}")
    private String transferTestEmailAccount;

    @Value("${platform.release.verification.service.token.production}")
    private String verificationServiceProductionToken;

    @Value("${platform.release.email.count}")
    private String releaseEmailCount;

    @Autowired
    @Qualifier("publishTaskExecutor")
    private ThreadPoolTaskExecutor publishTaskExecutor;

    @Autowired
    private RedisOperateUtils redisOperateUtils;

    @Autowired
    private VulnerabilityClient vulnerabilityClient;

    @Autowired
    private ApplicationContext applicationContext;

    @Value("${openeuler.release.update.platform}")
    private String updatePlatform;

    @Value("${openlibing.ci.gitcode.token}")
    private String openlibingCIGitCodeToken;

    @Value("${openlibing.bot.gitee.token}")
    private String openlibingBotGiteeToken;

    @Value("${security.part1}")
    private String part1;

    /**
     * update发布流程-收集CVE
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse startModule(String reviewId, String userId) {
        ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
        if (!userId.equals(reviewInfo.getCreatorId())) {
            return new MultiResponse().code(400).message("Modification failed, no permission");
        }
        JenkinsJobExecStatusModel jobExecStatus = openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId);
        // 执行中 不继续执行
        if (JobStatus.EXECUTING.equals(jobExecStatus.getStartModule())) {
            return new MultiResponse().message("success").code(200).result(jobExecStatus.getStartModule());
        }
        String content = "获取待发布cve列表";
        try {
            Map<String, Object> requestBodyMap = new HashMap<>();
            String versionNum = reviewInfo.getVersionNum();
            // 截取openEuler-22.03-LTS
            int index = versionNum.indexOf("_update");
            String firstPart = versionNum.substring(0, index);
            requestBodyMap.put("branch", firstPart);
            // 截取20220205
            String secondPart = versionNum.substring(index + 7); // 7为"_update"的长度
            requestBodyMap.put("date", secondPart);
            String uuid = UUID.randomUUID().toString();
            requestBodyMap.put("callback_id", uuid);
            String requestBodyString = JSON.toJSONString(requestBodyMap);
            JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName("trigger-query-cve");
            try (Response response = HttpRequestUtil.postResponse(jenkinsJobConfig.getJenkinsUrl(),
                requestBodyString)) {
                if (response.code() != 200) {
                    throw new BusinessException("请求异常", 400);
                }
            }
            // 保存job uuid和评审单关系
            JenkinsJobReviewRelation relation = new JenkinsJobReviewRelation();
            relation.setJobUuid(uuid);
            relation.setJobName(JenkinsJobName.START_MODULE);
            relation.setReviewId(reviewId);
            openEulerJenkinsOperation.saveJobReviewRelation(relation);
            // 更新jenkins job执行状态为执行中
            openEulerJenkinsOperation.updateJenkinsJobExecStatus(JenkinsJobName.START_MODULE, reviewId, null,
                JobStatus.EXECUTING);
            // 保存记录
            publishreviewDelegateImpl.saveReviewHistoryForJenkins(reviewId, content, userId, uuid);
            return new MultiResponse().code(200).message("success").result(JobStatus.EXECUTING);
        } catch (BusinessException e) {
            openEulerJenkinsOperation.updateJenkinsJobExecStatus(JenkinsJobName.START_MODULE, reviewId, null,
                JobStatus.EXECUTE_FAILED);
            publishreviewDelegateImpl.saveReviewHistory(reviewId, content, userId, JobStatus.EXECUTE_FAILED);
            log.error("Failed to get the list of CVEs to be released: ", e);
            return new MultiResponse().code(e.getCode()).message(e.getErrorMessage()).result(JobStatus.EXECUTE_FAILED);
        }
    }

    /**
     * 收集bugfix列表
     *
     * @param reviewId
     * @param userId
     * @return
     */
    @Override
    public MultiResponse collectBugfix(String reviewId, String userId) {
        ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
        if (!userId.equals(reviewInfo.getCreatorId())) {
            return new MultiResponse().code(400).message("Modification failed, no permission");
        }
        JenkinsJobExecStatusModel jobExecStatus = openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId);
        // 执行中 不继续执行
        if (JobStatus.EXECUTING.equals(jobExecStatus.getCollectBugfixResult())) {
            return new MultiResponse().message("success").code(200).result(jobExecStatus.getCollectBugfixResult());
        }
        // 更新jenkins job执行状态
        openEulerJenkinsOperation.updateCollectBugfixResult(reviewId, JobStatus.EXECUTING);
        // 保存操作记录
        publishreviewDelegateImpl.saveReviewHistory(reviewId, "执行收集bugfix列表", userId, JobStatus.EXECUTE_SUCCESS);

        CompletableFuture.runAsync(() -> {
            try {
                // 1.收集defect-manger中bugfix-触发外部接口
                triggerQueryBugfix(reviewId, reviewInfo.getVersionNum(), userId);
                // 2.收集issue下bugfix
                String publicityIssueAddress = reviewInfo.getPublicityIssueAddress();
                int lastSlashIndex = publicityIssueAddress.lastIndexOf('/');
                String number = publicityIssueAddress.substring(lastSlashIndex + 1);
                PublishConfig publishConfig = openEulerJenkinsOperation.queryPublishConfigByProjectId(
                    reviewInfo.getProjectId());
                String publicityIssueOwner = publishConfig.getPublicityIssueOwner();
                String publicityIssueRepo = publishConfig.getPublicityIssueRepo();
                String accessToken = null;
                // 获取第一页数据
                String firstPageUrl = null;
                int perPage = 100;
                List<String> resultList = new ArrayList<>();
                if (SundryConstantName.GITEE_KEY.equals(updatePlatform)) {
                    accessToken = SecurityUtil.decrypt(openlibingBotGiteeToken, part1);
                    firstPageUrl = GitPlatformUtil.getGitPlatformAddress(SundryConstantName.GITEE_KEY) + "api/v5/repos/"
                        + publicityIssueOwner + "/" + publicityIssueRepo + "/issues/" + number + "/comments"
                        + "?access_token=" + accessToken + "&page=1&per_page=" + perPage;
                } else {
                    accessToken = SecurityUtil.decrypt(openlibingCIGitCodeToken, part1);
                    firstPageUrl = GitPlatformUtil.getGitPlatformAddress(SundryConstantName.GITCODE_KEY)
                        + "api/v5/repos/" + publicityIssueOwner + "/" + publicityIssueRepo + "/issues/" + number
                        + "/comments" + "?access_token=" + accessToken + "&page=1&per_page=" + perPage;
                }

                Response firstResponse = HttpRequestUtil.getResponse(firstPageUrl);
                if (firstResponse.body() == null) {
                    throw new BusinessException("请求异常", 400);
                }
                String firstPageResponse = firstResponse.body().string();
                com.alibaba.fastjson2.JSONArray firstJSONArray = JSON.parseArray(firstPageResponse);
                int total = firstJSONArray.size();
                if (0 != total) {
                    for (int i = 0; i < firstJSONArray.size(); i++) {
                        JSONObject firstJSONObject = firstJSONArray.getJSONObject(i);
                        String firstBodyValue = firstJSONObject.getString("body");
                        resultList.add(firstBodyValue);
                    }

                    // 获取剩余页数据
                    if (total > perPage) {
                        int totalPages = (total + perPage - 1) / perPage;
                        for (int i = 2; i <= totalPages; i++) {
                            String pageUrl = null;
                            if (SundryConstantName.GITEE_KEY.equals(updatePlatform)) {
                                accessToken = SecurityUtil.decrypt(openlibingBotGiteeToken, part1);
                                pageUrl = GitPlatformUtil.getGitPlatformAddress(SundryConstantName.GITEE_KEY)
                                    + "api/v5/repos/" + publicityIssueOwner + "/" + publicityIssueRepo + "/issues/"
                                    + number + "/comments" + "?access_token=" + accessToken + "&page=" + i
                                    + "&per_page=" + perPage;
                            } else {
                                accessToken = SecurityUtil.decrypt(openlibingCIGitCodeToken, part1);
                                pageUrl = GitPlatformUtil.getGitPlatformAddress(SundryConstantName.GITCODE_KEY)
                                    + "api/v5/repos/" + publicityIssueOwner + "/" + publicityIssueRepo + "/issues/"
                                    + number + "/comments" + "?access_token=" + accessToken + "&page=" + i
                                    + "&per_page=" + perPage;
                            }
                            Response nextResponse = HttpRequestUtil.getResponse(pageUrl);
                            if (nextResponse.body() == null) {
                                throw new BusinessException("请求异常", 400);
                            }
                            String nextPageResponse = nextResponse.body().string();
                            com.alibaba.fastjson2.JSONArray nextJSONArray = JSON.parseArray(nextPageResponse);
                            for (int j = 0; j < nextJSONArray.size(); j++) {
                                JSONObject nextJSONObject = nextJSONArray.getJSONObject(j);
                                String nextBodyValue = nextJSONObject.getString("body");
                                resultList.add(nextBodyValue);
                            }
                        }
                    }

                    if (SundryConstantName.GITEE_KEY.equals(updatePlatform)) {
                        StringJoiner issueId = new StringJoiner(",");
                        Set<String> kernelIssueId = new HashSet<>();
                        for (String result : resultList) {
                            // 匹配样式一:issue：#I91IBE:[20.03-LTS-SP4]avahi-autoipd安装时显示安装的包为avahi

                            Pattern patternOne = SundryConstantName.ISSUE_STYLE_ONE;
                            Matcher matcherOne = patternOne.matcher(result);
                            while (matcherOne.find()) {
                                issueId.add(matcherOne.group().substring(1, matcherOne.group().length() - 1));
                            }
                            // 匹配样式二:/issues/I91IBE

                            Pattern patternTwo = SundryConstantName.ISSUE_STYLE_TWO;
                            Matcher matcherTwo = patternTwo.matcher(result);
                            while (matcherTwo.find()) {
                                issueId.add(matcherTwo.group(1));
                            }
                            // 匹配样式三:/src-openeuler/kernel/pulls/1447

                            Pattern patternThree = SundryConstantName.ISSUE_STYLE_THREE;
                            Matcher matcherThree = patternThree.matcher(result);
                            JenkinsJobConfig jenkinsJobConfigGitee = openEulerJenkinsOperation.queryJobConfigByJobName(
                                "gitee-url-prefix");
                            while (matcherThree.find()) {
                                String url = null;
                                if (SundryConstantName.GITEE_KEY.equals(updatePlatform)) {
                                    url = jenkinsJobConfigGitee.getJenkinsUrl() + matcherThree.group();
                                } else {
                                    url = "https//gitcode.com/" + matcherThree.group();
                                }
                                MultiResponse multiResponse = this.generateIssueByPr(url, userId);
                                if (org.apache.commons.lang3.ObjectUtils.isNotEmpty(multiResponse.getResult())) {
                                    String prIssueIds = multiResponse.getResult().toString();
                                    issueId.add(prIssueIds);
                                    kernelIssueId.addAll(Arrays.stream(prIssueIds.split(","))
                                        .collect(Collectors.toCollection(HashSet::new)));
                                }
                            }
                            // 匹配样式四:issue:#I9HCQ7

                            Pattern patternFour = SundryConstantName.ISSUE_STYLE_FOUR;
                            Matcher matcherFour = patternFour.matcher(result);
                            while (matcherFour.find()) {
                                issueId.add(matcherFour.group(1));
                            }
                            // 匹配样式五:issue：#I9HCQ7

                            Pattern patternFive = SundryConstantName.ISSUE_STYLE_FIVE;
                            Matcher matcherFive = patternFive.matcher(result);
                            while (matcherFive.find()) {
                                issueId.add(matcherFive.group(1));
                            }
                            // 匹配样式六:issue=IA8HJQ

                            Pattern patternSix = SundryConstantName.ISSUE_STYLE_SIX;
                            Matcher matcherSix = patternSix.matcher(result);
                            while (matcherSix.find()) {
                                issueId.add(matcherSix.group(1));
                            }
                        }
                        if (issueId.length() > 0) {
                            this.addCveOrBugfix(userId, reviewId, issueId.toString(), reviewInfo.getVersionNum(),
                                kernelIssueId, accessToken);
                        }
                    } else if (SundryConstantName.GITCODE_KEY.equals(updatePlatform)) {

                        // gitcode场景
                        List<String> issueUrl = new ArrayList<>();
                        Set<String> kernelIssueUrl = new HashSet<>();
                        for (String result : resultList) {

                            Pattern patternIssue = SundryConstantName.GITCODE_ISSUE_FORMAT;
                            Matcher matcherIssue = patternIssue.matcher(result);
                            while (matcherIssue.find()) {
                                issueUrl.add(matcherIssue.group());
                            }

                            Pattern patternIssueAtomGit = SundryConstantName.ATOMGIT_ISSUE_FORMAT;
                            Matcher matcherIssueAtomGit = patternIssueAtomGit.matcher(result);
                            while (matcherIssueAtomGit.find()) {
                                issueUrl.add(matcherIssueAtomGit.group());
                            }
                            Pattern patternThree = SundryConstantName.ISSUE_STYLE_THREE_GITCODE;
                            Matcher matcherThree = patternThree.matcher(result);
                            while (matcherThree.find()) {
                                String url = "https//gitcode.com/" + matcherThree.group();

                                MultiResponse multiResponse = this.generateIssueByPr(url, userId);
                                if (org.apache.commons.lang3.ObjectUtils.isNotEmpty(multiResponse.getResult())) {
                                    String prIssueUrl = multiResponse.getResult().toString();
                                    String[] split = prIssueUrl.split(",");
                                    issueUrl.addAll(Arrays.asList(split));
                                    kernelIssueUrl.addAll(Arrays.stream(prIssueUrl.split(",")).toList());
                                }
                            }
                        }
                        if (issueUrl.size() > 0) {
                            this.addCveOrBugfixGitcode(userId, reviewId, issueUrl, reviewInfo.getVersionNum(),
                                kernelIssueUrl, accessToken);
                        }
                    }

                    // 更新jenkins job执行状态
                    openEulerJenkinsOperation.updateCollectBugfixResult(reviewId, JobStatus.EXECUTE_SUCCESS);
                }

            } catch (Exception e) {
                // 更新jenkins job执行状态
                openEulerJenkinsOperation.updateCollectBugfixResult(reviewId, JobStatus.EXECUTE_FAILED);
                log.error("Failed to collect bugfix list: ", e);
            }
        });
        return new MultiResponse().code(200).message("success").result(JobStatus.EXECUTING);
    }

    /**
     * 添加cve或者bugfix-发布issue评论下的cve或者bugfix
     *
     * @param userId
     * @param reviewId
     * @param issueId
     * @param versionNum
     * @param kernelIssueId
     * @param accessToken
     */
    public void addCveOrBugfix(String userId, String reviewId, String issueId, String versionNum,
        Set<String> kernelIssueId, String accessToken) {
        try {
            Set<String> issueIdSet = Arrays.stream(issueId.split(",")).collect(Collectors.toSet());
            List<CveAndBugfixModel> cveAndBugfixModelList = new ArrayList<>();
            Set<String> addIssueSet = new HashSet<>();
            for (String issueIdString : issueIdSet) {
                CveAndBugfixModel cveAndBugfixModel = openEulerJenkinsOperation.queryCveOrBugfix(issueIdString,
                    reviewId);
                String url = GitPlatformUtil.getGitPlatformAddress(SundryConstantName.GITEE_KEY)
                    + "api/v5/enterprises/open_euler/issues/{number}";
                url = url.replace("{number}", issueIdString);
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
                CveAndBugfixModel model = openeulerjenkinsDelegateImpl.getCveOrBugfixInfo(issueIdString, null, reviewId,
                    resultMap, "公示链接", versionNum, kernelIssueId);
                // 判断是否已经存在,已经存在则更新字段
                if (Objects.nonNull(cveAndBugfixModel)) {
                    if ("cve".equals(model.getType())) {
                        // 更新错误信息
                        openEulerJenkinsOperation.updateFailMsgByIssueId(issueIdString, reviewId, model.getFailMsg());
                        // 更新是否生成安全公告
                        openEulerJenkinsOperation.updateIsGenerateNoticeByIssueId(issueIdString, reviewId,
                            model.getIsGenerateNotice());
                        // 更新评分
                        openEulerJenkinsOperation.updateScoreByIssueId(issueIdString, reviewId, model.getScore());
                        // 更新状态
                        openEulerJenkinsOperation.updateStatusByIssueId(issueIdString, reviewId, model.getStatus());
                    }
                    continue;
                }
                addIssueSet.add(issueIdString);
                cveAndBugfixModelList.add(model);
            }
            if (!org.springframework.util.CollectionUtils.isEmpty(cveAndBugfixModelList)) {
                openEulerJenkinsOperation.insertCveOrBugfix(cveAndBugfixModelList);
            }
            // 保存记录
            String content = "收集公示链接下bugfix";
            if (addIssueSet.size() > 0) {
                content += "，添加issue：" + String.join(",", addIssueSet);
            }
            publishreviewDelegateImpl.saveReviewHistory(reviewId, content, userId, JobStatus.EXECUTE_SUCCESS);
        } catch (BusinessException e) {
            // 保存记录
            String content = "收集公示链接下bugfix，添加issue失败：" + issueId;
            publishreviewDelegateImpl.saveReviewHistory(reviewId, content, userId, JobStatus.EXECUTE_FAILED);
        }
    }

    /**
     * 添加cve或者bugfix-gitcode
     *
     * @param userId
     * @param reviewId
     * @param issueUrlList
     * @param versionNum
     * @param kernelIssueId
     * @param accessToken
     */
    public void addCveOrBugfixGitcode(String userId, String reviewId, List<String> issueUrlList, String versionNum,
        Set<String> kernelIssueId, String accessToken) {
        try {
            Set<String> issueUrlSet = new HashSet<>(issueUrlList);
            List<CveAndBugfixModel> cveAndBugfixModelList = new ArrayList<>();
            Set<String> addIssueSet = new HashSet<>();
            for (String issueUrlString : issueUrlSet) {
                CveAndBugfixModel cveAndBugfixModel = openEulerJenkinsOperation.queryCveOrBugfixGitcode(issueUrlString,
                    reviewId);
                String issueIdString = issueUrlString.split("//")[1].split("/")[4];
                String issueUrlStringNew = issueUrlString.replace("gitcode.com", "api.gitcode.com/api/v5/repos");
                String url = issueUrlStringNew + "?access_token=" + accessToken;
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
                CveAndBugfixModel model = openeulerjenkinsDelegateImpl.getCveOrBugfixInfo(issueIdString, null, reviewId,
                    resultMap, "公示链接", versionNum, kernelIssueId);
                // 判断是否已经存在,已经存在则更新字段
                if (Objects.nonNull(cveAndBugfixModel)) {
                    if ("cve".equals(model.getType())) {
                        // 更新错误信息
                        openEulerJenkinsOperation.updateFailMsgByIssueUrlGitcode(issueUrlString, reviewId,
                            model.getFailMsg());
                        // 更新是否生成安全公告
                        openEulerJenkinsOperation.updateIsGenerateNoticeByIssueUrlGitcode(issueUrlString, reviewId,
                            model.getIsGenerateNotice());
                        // 更新评分
                        openEulerJenkinsOperation.updateScoreByIssueUrlGitcode(issueUrlString, reviewId,
                            model.getScore());
                        // 更新状态
                        openEulerJenkinsOperation.updateStatusByIssueUrlGitcode(issueUrlString, reviewId,
                            model.getStatus());
                    }
                    continue;
                }
                addIssueSet.add(issueUrlString);
                cveAndBugfixModelList.add(model);
            }
            if (!org.springframework.util.CollectionUtils.isEmpty(cveAndBugfixModelList)) {
                openEulerJenkinsOperation.insertCveOrBugfix(cveAndBugfixModelList);
            }
            // 保存记录
            String content = "收集公示链接下bugfix";
            if (addIssueSet.size() > 0) {
                content += "，添加issue：" + String.join(",", addIssueSet);
            }
            publishreviewDelegateImpl.saveReviewHistory(reviewId, content, userId, JobStatus.EXECUTE_SUCCESS);
        } catch (BusinessException e) {
            // 保存记录
            String content = "收集公示链接下bugfix，添加issue失败：" + issueUrlList.toString();
            publishreviewDelegateImpl.saveReviewHistory(reviewId, content, userId, JobStatus.EXECUTE_FAILED);
        }
    }

    /**
     * 收集defect-manger中bugfix
     *
     * @param reviewId
     * @param versionNum
     */
    public void triggerQueryBugfix(String reviewId, String versionNum, String userId) {
        try {
            JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName(
                "trigger-query-bugfix");
            String jenkinsNewUrl = jenkinsJobConfig.getJenkinsUrl()
                .replace("robot-defect.openeuler.org", "robot-defect.openeuler.openatom.cn");
            String versionNumSub = versionNum.substring(0, versionNum.indexOf("_"));
            String url = jenkinsNewUrl + versionNumSub;
            Response response = HttpRequestUtil.getResponse(url);
            if (response.body() == null) {
                throw new BusinessException("请求异常", 400);
            }
            String responseString = response.body().string();
            Map<String, Object> responseMap = JSON.parseObject(responseString,
                new TypeReference<Map<String, Object>>() { });
            String data = JSON.toJSONString(responseMap.get("data"));
            if (StringUtils.isBlank(data)) {
                return;
            }
            log.info("TriggerQueryBugfix result:" + LogInjection.commonEncodeForLog(data));
            List<TriggerQueryBugfixVo> bugfixVoList = JSON.parseArray(data, TriggerQueryBugfixVo.class);
            List<CveAndBugfixModel> bugfixModelList = new ArrayList<>();
            StringJoiner issueIdJoiner = new StringJoiner(",");
            if (CollectionUtils.isNotEmpty(bugfixVoList)) {
                for (TriggerQueryBugfixVo bugfixVo : bugfixVoList) {
                    CveAndBugfixModel cveAndBugfixModel = openEulerJenkinsOperation.queryCveOrBugfixGitcode(
                        bugfixVo.getIssue_url(), reviewId);
                    if (Objects.nonNull(cveAndBugfixModel)) {
                        continue;
                    }
                    CveAndBugfixModel bugfixModel = new CveAndBugfixModel();
                    bugfixModel.setIssueId(bugfixVo.getIssue_id());//issueId
                    issueIdJoiner.add(bugfixVo.getIssue_id());
                    bugfixModel.setSoftware(bugfixVo.getComponent());//软件包
                    bugfixModel.setStatus(bugfixVo.getStatus());//状态
                    bugfixModel.setVersion(bugfixVo.getVersion());//软件包
                    bugfixModel.setScore(bugfixVo.getScore());//评分
                    bugfixModel.setIssueUrl(bugfixVo.getIssue_url());//issue_url
                    bugfixModel.setIssueTitle(bugfixVo.getTitle());//标题
                    bugfixModel.setReviewId(reviewId);
                    bugfixModel.setIsDelete(0);
                    bugfixModel.setType("bugfix");//类型
                    bugfixModel.setOperations("unresolved");
                    bugfixModel.setSourceType("defect-manger");
                    bugfixModel.setNoticeStatus("未发布");
                    bugfixModelList.add(bugfixModel);
                }
            }
            openEulerJenkinsOperation.insertCveOrBugfix(bugfixModelList);
            // 保存记录
            String content = "收集defect-manger中bugfix，添加issue：" + issueIdJoiner;
            publishreviewDelegateImpl.saveReviewHistory(reviewId, content, userId, JobStatus.EXECUTE_SUCCESS);
        } catch (Exception e) {
            publishreviewDelegateImpl.saveReviewHistory(reviewId, "收集公示链接下bugfix，添加issue失败", userId,
                JobStatus.EXECUTE_FAILED);
        }
    }

    /**
     * update发布流程-通过PR生成Issue
     *
     * @param prUrl PR地址
     * @return issueID
     */
    @Override
    public MultiResponse generateIssueByPr(String prUrl, String userId) {
        Pattern pattern = SundryConstantName.GITEE_KEY.equals(updatePlatform)
            ? SundryConstantName.PR_FORMAT
            : SundryConstantName.GITCODE_PR_FORMAT;
        Matcher matcher = pattern.matcher(prUrl);
        try {
            if (matcher.find()) {
                String owner = matcher.group(1);
                String repo = matcher.group(2);
                String number = matcher.group(3);
                String accessToken = SundryConstantName.GITEE_KEY.equals(updatePlatform) ? SecurityUtil.decrypt(
                    openlibingBotGiteeToken, part1) : SecurityUtil.decrypt(openlibingCIGitCodeToken, part1);

                StringJoiner result = new StringJoiner(",");
                int page = 1;
                while (true) {
                    String urlTemplate = SundryConstantName.GITEE_KEY.equals(updatePlatform)
                        ? GitPlatformUtil.getGitPlatformAddress(SundryConstantName.GITEE_KEY)
                        + "api/v5/repos/%s/%s/pulls/%s/issues?access_token=%s" + "&page=" + page++ + "&per_page=100"
                        : GitPlatformUtil.getGitPlatformAddress(SundryConstantName.GITCODE_KEY)
                            + "api/v5/repos/%s/%s/pulls/%s/issues?access_token=%s" + "&page=" + page++
                            + "&per_page=100";

                    String url = String.format(urlTemplate, owner, repo, number, accessToken);
                    Response response = HttpRequestUtil.getResponse(url);
                    if (response.body() == null) {
                        throw new BusinessException("请求异常", 400);
                    }
                    String responseString = response.body().string();
                    List<Map<String, Object>> list = JSON.parseObject(responseString,
                        new TypeReference<List<Map<String, Object>>>() { });
                    if (CollectionUtils.isEmpty(list)) {
                        break;
                    }
                    if (SundryConstantName.GITEE_KEY.equals(updatePlatform)) {
                        list.forEach(map -> {
                            if (map.get("number") != null) {
                                result.add(map.get("number").toString());
                            }
                        });
                    } else {
                        list.forEach(map -> {
                            if (map.get("html_url") != null) {
                                result.add(map.get("html_url").toString());
                            }
                        });
                    }

                }
                return new MultiResponse().code(200).message("success").result(result.toString());

            }
            return new MultiResponse().code(400).message("未关联issue");
        } catch (IOException | BusinessException e) {
            log.error("Error processing PR URL: ", e);
            return new MultiResponse().code(400).message("prUrl解析失败");
        }
    }

    /**
     * update发布流程-同步到公示链接
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse publicityIssueAddress(String reviewId, String userId) {
        ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
        if (!userId.equals(reviewInfo.getCreatorId())) {
            return new MultiResponse().code(400).message("Modification failed, no permission");
        }
        JenkinsJobExecStatusModel jobExecStatus = openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId);
        // 执行中 不继续执行
        if (JobStatus.EXECUTING.equals(jobExecStatus.getPublicityIssueAddressResult())) {
            return new MultiResponse().message("success")
                .code(200)
                .result(jobExecStatus.getPublicityIssueAddressResult());
        }
        // 获取公示链接
        String publicityIssueAddress = reviewInfo.getPublicityIssueAddress();
        if (StringUtils.isBlank(publicityIssueAddress)) {
            return new MultiResponse().code(400).message("no issue address");
        }
        openEulerJenkinsOperation.updatePublicityIssueAddressResult(reviewId, JobStatus.EXECUTING);
        CompletableFuture.runAsync(() -> {
            try {
                // 更新cve&bugfix列表数据
                if (SundryConstantName.GITEE_KEY.equals(updatePlatform)) {
                    // GITEE

                    updateCveAndBugfixData(reviewId, reviewInfo.getVersionNum(), reviewInfo.getProjectId());
                } else {
                    // GITCODE

                    updateCveAndBugfixDataGitcode(reviewId, reviewInfo.getVersionNum(), reviewInfo.getProjectId());
                }

                // 同步到公示链接
                int startIndex = publicityIssueAddress.lastIndexOf("/") + 1;
                String issueNumber = publicityIssueAddress.substring(startIndex);
                // 获取发布配置
                PublishConfig publishConfig = openEulerJenkinsOperation.queryPublishConfigByProjectId(
                    reviewInfo.getProjectId());
                String publicityIssueOwner = publishConfig.getPublicityIssueOwner();
                String publicityIssueRepo = publishConfig.getPublicityIssueRepo();

                String accessToken = null;
                String url = null;
                Map<String, Object> requestBodyMap = new HashMap<>();
                if (SundryConstantName.GITEE_KEY.equals(updatePlatform)) {
                    accessToken = SecurityUtil.decrypt(openlibingBotGiteeToken, part1);
                    requestBodyMap.put("access_token", accessToken);
                    requestBodyMap.put("labels", "sig/sig-release-mana");
                    url = GitPlatformUtil.getGitPlatformAddress(SundryConstantName.GITEE_KEY) + "api/v5/repos/"
                        + publicityIssueOwner + "/issues/" + issueNumber;
                } else {
                    accessToken = SecurityUtil.decrypt(openlibingCIGitCodeToken, part1);
                    url = GitPlatformUtil.getGitPlatformAddress(SundryConstantName.GITCODE_KEY) + "api/v5/repos/"
                        + publicityIssueOwner + "/issues/" + issueNumber + "?access_token=" + accessToken;
                }

                requestBodyMap.put("repo", publicityIssueRepo);
                StringBuilder body = new StringBuilder();
                body.append(publishreviewDelegateImpl.getVersionTarget(reviewInfo.getVersionNum()))
                    .append("<br/>")
                    .append(publishreviewDelegateImpl.getResponsiblePerson())
                    // 1.发布范围

                    .append(this.getReleaseRange(reviewId))
                    // 2.测试repo源

                    .append(this.getTestRepo(reviewId))
                    // 3.安装、自编译问题

                    .append(this.getInstallProblem())
                    // 4.遗留问题

                    .append(this.getLegacyProblem());
                requestBodyMap.put("body", body.toString());
                String requestBodyString = JSON.toJSONString(requestBodyMap);
                Response response = HttpRequestUtil.patchResponse(url, requestBodyString);
                if (response.code() != 200) {
                    throw new BusinessException("请求异常", 400);
                }
                // 更新jenkins job执行状态
                openEulerJenkinsOperation.updatePublicityIssueAddressResult(reviewId, JobStatus.EXECUTE_SUCCESS);
                // 保存操作记录
                publishreviewDelegateImpl.saveReviewHistory(reviewId, "同步到公示链接", userId,
                    JobStatus.EXECUTE_SUCCESS);
            } catch (BusinessException e) {
                log.error("Failed to update Issue: ", e);
                // 更新jenkins job执行状态
                openEulerJenkinsOperation.updatePublicityIssueAddressResult(reviewId, JobStatus.EXECUTE_FAILED);
                // 保存操作记录
                publishreviewDelegateImpl.saveReviewHistory(reviewId, "同步到公示链接", userId,
                    JobStatus.EXECUTE_FAILED);
            }
        });
        return new MultiResponse().code(200).message("success").result(JobStatus.EXECUTING);
    }

    /**
     * 更新cve&bugfix列表数据
     *
     * @param reviewId 评审单ID
     * @param versionNum 版本号
     * @param projectName 项目名称
     */
    public void updateCveAndBugfixData(String reviewId, String versionNum, String projectName) {
        try {
            List<CveAndBugfixModel> cveAndBugfixModelList = openEulerJenkinsOperation.queryCveAndBugfixByReviewId(
                reviewId);
            if (!CollectionUtils.isEmpty(cveAndBugfixModelList)) {
                for (CveAndBugfixModel cveAndBugfixModel : cveAndBugfixModelList) {
                    String issueId = cveAndBugfixModel.getIssueId();
                    String url = GitPlatformUtil.getGitPlatformAddress(SundryConstantName.OPEN_EULER_GIT_PLATFORM)
                        + "api/v5/enterprises/open_euler/issues/{number}";
                    url = url.replace("{number}", issueId);
                    String accessToken = GitPlatformUtil.getGitPlatformToken(null, projectName,
                        SundryConstantName.OPEN_EULER_GIT_PLATFORM);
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
                    CveAndBugfixModel model = openeulerjenkinsDelegateImpl.getCveOrBugfixInfo(issueId, null, reviewId,
                        resultMap, null, versionNum, null);
                    if ("cve".equals(cveAndBugfixModel.getType())) {
                        // 更新错误信息
                        openEulerJenkinsOperation.updateFailMsgByIssueId(issueId, reviewId, model.getFailMsg());
                        // 更新是否生成安全公告
                        openEulerJenkinsOperation.updateIsGenerateNoticeByIssueId(issueId, reviewId,
                            model.getIsGenerateNotice());
                        // 更新评分
                        openEulerJenkinsOperation.updateScoreByIssueId(issueId, reviewId, model.getScore());
                        openEulerJenkinsOperation.updateScoreNumberByIssueId(issueId, reviewId,
                            parseScore(cveAndBugfixModel.getScore()));
                    }
                    // 更新状态
                    openEulerJenkinsOperation.updateStatusByIssueId(issueId, reviewId, model.getStatus());
                    // 更新SIG
                    openEulerJenkinsOperation.updateSigNameByIssueId(issueId, reviewId, getSigName(resultMap));
                }
            }
        } catch (Exception e) {
            log.error("Failed to update Issue while syncing to public link: ", e);
        }
    }

    /**
     * 更新cve&bugfix列表数据
     *
     * @param reviewId 评审单ID
     * @param versionNum 版本号
     * @param projectName 项目名称
     */
    public void updateCveAndBugfixDataGitcode(String reviewId, String versionNum, String projectName) {
        try {
            List<CveAndBugfixModel> cveAndBugfixModelList = openEulerJenkinsOperation.queryCveAndBugfixByReviewId(
                reviewId);
            if (!CollectionUtils.isEmpty(cveAndBugfixModelList)) {
                for (CveAndBugfixModel cveAndBugfixModel : cveAndBugfixModelList) {

                    String issueUrlString = cveAndBugfixModel.getIssueUrl();
                    String issueId = cveAndBugfixModel.getIssueId();
                    String issueUrlStringNew = issueUrlString.replace("gitcode.com", "api.gitcode.com/api/v5/repos");
                    String accessToken = SecurityUtil.decrypt(openlibingCIGitCodeToken, part1);
                    String url = issueUrlStringNew + "?access_token=" + accessToken;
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
                    CveAndBugfixModel model = openeulerjenkinsDelegateImpl.getCveOrBugfixInfo(issueId, null, reviewId,
                        resultMap, null, versionNum, null);
                    if ("cve".equals(cveAndBugfixModel.getType())) {
                        // 更新错误信息
                        openEulerJenkinsOperation.updateFailMsgByIssueUrlGitcode(issueUrlString, reviewId,
                            model.getFailMsg());
                        // 更新是否生成安全公告
                        openEulerJenkinsOperation.updateIsGenerateNoticeByIssueUrlGitcode(issueUrlString, reviewId,
                            model.getIsGenerateNotice());
                        // 更新评分
                        openEulerJenkinsOperation.updateScoreByIssueUrlGitcode(issueUrlString, reviewId,
                            model.getScore());
                        openEulerJenkinsOperation.updateScoreNumberByIssueUrlGitcode(issueUrlString, reviewId,
                            parseScore(cveAndBugfixModel.getScore()));
                    }
                    // 更新状态
                    openEulerJenkinsOperation.updateStatusByIssueUrlGitcode(issueUrlString, reviewId,
                        model.getStatus());
                    // 更新SIG
                    openEulerJenkinsOperation.updateSigNameByIssueUrlGitcode(issueUrlString, reviewId,
                        getSigName(resultMap));
                }
            }
        } catch (Exception e) {
            log.error("Failed to update Issue while syncing to public link: ", e);
        }
    }

    private double parseScore(String score) {
        try {
            return Double.parseDouble(score);
        } catch (Exception e) {
            // 返回一个特殊值表示解析失败
            return 0;
        }
    }

    private String getSigName(Map<String, Object> resultMap) {
        try {
            Map<String, Object> repository = (Map<String, Object>) resultMap.get("repository");
            List<Map<String, Object>> projectLabels = (List<Map<String, Object>>) repository.get("project_labels");
            Map<String, Object> firstLabel = projectLabels.get(0);
            return (String) firstLabel.get("name");
        } catch (Exception e) {
            return null;
        }
    }

    //1.发布范围
    public String getReleaseRange(String reviewId) {
        StringBuilder releaseRange = new StringBuilder();
        releaseRange.append("<h2>1.发布范围</h2>");
        releaseRange.append("<h3>(1) cve</h3>");
        Map<String, List<CveAndBugfixModel>> cveAndBugfixMap = openEulerJenkinsOperation.queryAllCveAndBugfixListByType(
            reviewId, "accept");
        if (!ObjectUtils.isEmpty(cveAndBugfixMap) && CollectionUtils.isNotEmpty(cveAndBugfixMap.get("cve"))) {
            List<CveAndBugfixModel> cveModelList = cveAndBugfixMap.get("cve");
            // 按评分降序排序，评分大于等于7加粗
            sortByScoreDesc(cveModelList);

            releaseRange.append("<p>修复CVE ").append(cveModelList.size()).append("个</p>");
            releaseRange.append("<table>");
            releaseRange.append(
                "<tr bgcolor=\"#FFCA28\" align=\"center\">" + "<td><b>序号</b></td>" + "<td><b>CVE</b></td>"
                    + "<td><b>仓库</b></td>" + "<td><b>status</b></td>" + "<td><b>score</b></td>"
                    + "<td><b>abi是否变化</b></td>" + "</tr>");
            int num = 1;
            for (CveAndBugfixModel cveAndBugfixModel : cveModelList) {
                String scoreHtml;
                Boolean boldStatus = cveAndBugfixModel.getBoldStatus();
                if (boldStatus == null || !boldStatus) {
                    scoreHtml = ">" + cveAndBugfixModel.getScore();
                } else {
                    scoreHtml = "><font color=\"red\"><b>" + cveAndBugfixModel.getScore() + "</b></font>";
                }

                releaseRange.append(
                    "<tr bgcolor=\"#FFFFFF\" align=\"center\">" + "<td>" + num++ + "</td>" + "<td><a href= "
                        + cveAndBugfixModel.getIssueUrl() + ">" + cveAndBugfixModel.getCve() + "</a></td>" + "<td>"
                        + cveAndBugfixModel.getSoftware() + "</td>" + "<td>" + cveAndBugfixModel.getStatus() + "</td>"
                        + "<td" + scoreHtml + "</td>" + "<td>" + cveAndBugfixModel.getAbiChange() + "</td>" + "</tr>");
            }
            releaseRange.append("</table>");
        }
        releaseRange.append("<h3>(2) bugfix</h3>");
        if (!ObjectUtils.isEmpty(cveAndBugfixMap) && CollectionUtils.isNotEmpty(cveAndBugfixMap.get("bugfix"))) {
            List<CveAndBugfixModel> bugfixModelList = cveAndBugfixMap.get("bugfix");
            releaseRange.append("<p>修复bugfix ").append(bugfixModelList.size()).append("个</p>");
            releaseRange.append("<table>");
            releaseRange.append(
                "<tr bgcolor=\"#FFCA28\" align=\"center\">" + "<td><b>序号</b></td>" + "<td><b>issue</b></td>"
                    + "<td><b>仓库</b></td>" + "<td><b>status</b></td>" + "</tr>");
            int num = 1;
            for (CveAndBugfixModel cveAndBugfixModel : bugfixModelList) {
                releaseRange.append(
                    "<tr bgcolor=\"#FFFFFF\" align=\"center\">" + "<td>" + num++ + "</td>" + "<td><a href= "
                        + cveAndBugfixModel.getIssueUrl() + ">" + cveAndBugfixModel.getIssueId() + "："
                        + cveAndBugfixModel.getIssueTitle() + "</a></td>" + "<td>" + cveAndBugfixModel.getSoftware()
                        + "</td>" + "<td>" + cveAndBugfixModel.getStatus() + "</td>" + "</tr>");
            }
            releaseRange.append("</table>");
        }
        releaseRange.append("<h3>(3) requires</h3>");
        releaseRange.append("<table>");
        releaseRange.append(
            "<tr bgcolor=\"#FFCA28\" align=\"center\">" + "<td><b>仓库</b></td>" + "<td><b>引入原因</b></td>"
                + "</tr>");
        releaseRange.append("</table>");
        return releaseRange.toString();
    }

    public void sortByScoreDesc(List<CveAndBugfixModel> list) {
        list.sort(new Comparator<CveAndBugfixModel>() {
            @Override
            public int compare(CveAndBugfixModel o1, CveAndBugfixModel o2) {
                double score1 = parseScore(o1.getScore());
                double score2 = parseScore(o2.getScore());

                // 设置 isBold 属性
                o1.setBoldStatus(score1 >= 7);
                o2.setBoldStatus(score2 >= 7);

                // 如果两个 score 都无法解析，保持原有顺序
                if (score1 == Double.MIN_VALUE && score2 == Double.MIN_VALUE) {
                    return 0;
                }
                // 如果 o1 的 score 无法解析，排在后面
                if (score1 == Double.MIN_VALUE) {
                    return 1;
                }
                // 如果 o2 的 score 无法解析，排在后面
                if (score2 == Double.MIN_VALUE) {
                    return -1;
                }
                // 倒序排序
                return Double.compare(score2, score1);
            }

            private double parseScore(String score) {
                try {
                    return Double.parseDouble(score);
                } catch (Exception e) {
                    // 返回一个特殊值表示解析失败
                    return Double.MIN_VALUE;
                }
            }
        });
    }

    //2.测试repo源
    public String getTestRepo(String reviewId) {
        StringBuilder testRepo = new StringBuilder();
        testRepo.append("<h2>2.测试repo源</h2>");
        testRepo.append("<table>");
        testRepo.append(
            "<tr bgcolor=\"#FFCA28\" align=\"center\">" + "<td><b>repo_type</b></td>" + "<td><b>url</b></td>"
                + "</tr>");
        List<TestingRepoModel> testingRepoModelList = openEulerJenkinsOperation.queryTestingRepoInfo(reviewId);
        if (CollectionUtils.isNotEmpty(testingRepoModelList)) {
            for (TestingRepoModel testingRepoModel : testingRepoModelList) {
                testRepo.append(
                    "<tr bgcolor=\"#FFFFFF\" align=\"center\">" + "<td>" + testingRepoModel.getRepoType() + "</td>"
                        + "<td>" + testingRepoModel.getRepoUrl() + "</td>" + "</tr>");
            }
        }
        testRepo.append("</table>");
        return testRepo.toString();
    }

    //3.安装、自编译问题
    public String getInstallProblem() {
        StringBuilder installProblem = new StringBuilder();
        installProblem.append("<h2>3.安装、自编译问题</h2>");
        installProblem.append("<table>");
        installProblem.append(
            "<tr bgcolor=\"#FFCA28\" align=\"center\">" + "<td><b>issue</b></td>" + "<td><b>仓库</b></td>"
                + "<td><b>status</b></td>" + "</tr>");
        installProblem.append("</table>");
        return installProblem.toString();
    }

    //4.遗留问题
    public String getLegacyProblem() {
        StringBuilder legacyProblem = new StringBuilder();
        legacyProblem.append("<h2>4.遗留问题</h2>");
        legacyProblem.append("<table>");
        legacyProblem.append(
            "<tr bgcolor=\"#FFCA28\" align=\"center\">" + "<td><b>issue</b></td>" + "<td><b>仓库</b></td>"
                + "<td><b>status</b></td>" + "<td><b>type</b></td>" + "</tr>");
        legacyProblem.append("</table>");
        return legacyProblem.toString();
    }

    /**
     * update发布流程-获取转测邮件
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse getTransferTestEmail(String reviewId, String userId) {
        try {
            TransferTestEmailModel emailModel = new TransferTestEmailModel();
            emailModel.setReviewId(reviewId);
            //获取邮件内容
            List<String> reviewIdList;
            if (reviewId.contains(",")) {
                reviewIdList = Arrays.asList(reviewId.split(","));
            } else {
                reviewIdList = new ArrayList<>();
                reviewIdList.add(reviewId);
            }
            if (reviewIdList.size() > 10) {
                return new MultiResponse().code(400).message("评审单数据量过大，请减少勾选");
            }
            for (String reviewIdString : reviewIdList) {
                ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewIdString);
                if (!userId.equals(reviewInfo.getCreatorId())) {
                    return new MultiResponse().code(400)
                        .message(reviewInfo.getVersionNum() + "Modification failed, no permission");
                }

                updateRepoInfo(reviewIdString);
            }
            List<ReviewInfoModel> reviewInfoList = publishReviewOperation.queryReviewInfoByReviewIdList(reviewIdList);
            EmailBO emailVo = this.getTransferTestEmailBO(reviewId, reviewInfoList, false, userId);
            if (!ObjectUtils.isEmpty(emailVo)) {
                emailModel.setContent(emailVo.getContent().toString());
                emailModel.setRecipientList(emailVo.getRecipientTo());
                emailModel.setCarBonCopyList(emailVo.getRecipientCc());
            }
            return new MultiResponse().code(200).message("success").result(emailModel);
        } catch (Exception e) {
            log.error("Error processing : ", e);
            return new MultiResponse().code(400).message("查询失败");
        }
    }

    // 更新转测仓库信息
    public void updateRepoInfo(String reviewId) {
        List<TestingRepoModel> testingRepoModelList = openEulerJenkinsOperation.queryTestingRepoInfoByReviewIdAndType(
            reviewId, "epol");
        List<String> repoIdsToDelete = new ArrayList<>();

        OkHttpClient client = new OkHttpClient();
        for (TestingRepoModel repoModel : testingRepoModelList) {
            Request request = new Request.Builder().url(repoModel.getRepoUrl() + "source/Packages/").build();
            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    repoIdsToDelete.add(repoModel.getId());
                    continue;
                }

                String content = response.body().string();
                Document doc = Jsoup.parse(content);
                Elements trElements = doc.select("tr");
                if (trElements.size() <= 2) {
                    repoIdsToDelete.add(repoModel.getId());
                }
            } catch (Exception e) {
                repoIdsToDelete.add(repoModel.getId());
            }
        }

        if (!repoIdsToDelete.isEmpty()) {
            platformReleaseOperation.deleteRepoInfo(repoIdsToDelete);
        }
    }

    public EmailBO getTransferTestEmailBO(String reviewId, List<ReviewInfoModel> reviewInfoList,
        Boolean haveAttachments, String userId) {
        EmailBO emailVo = new EmailBO();
        ConcurrentHashMap<String, String> emailContentMap = new ConcurrentHashMap<>();
        CountDownLatch countDownLatch = new CountDownLatch(reviewInfoList.size());
        for (ReviewInfoModel reviewInfoModel : reviewInfoList) {
            publishTaskExecutor.execute(() -> {
                try {
                    String versionNum = reviewInfoModel.getVersionNum();
                    String versionNumSub = versionNum.substring(0, versionNum.indexOf("_"));
                    String emailContentString = this.getEmailContent(reviewInfoModel, versionNumSub);
                    emailContentMap.put(versionNumSub, emailContentString);
                } finally {
                    countDownLatch.countDown();
                }
            });
        }
        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            log.error("Thread pool exception: {}", e.getMessage());
        }
        AtomicInteger contentNum = new AtomicInteger(1);
        StringBuilder emailTitle = new StringBuilder();
        StringBuilder emailContent = new StringBuilder();
        Map<String, String> sortedMap = new TreeMap<>(emailContentMap);
        for (String key : sortedMap.keySet()) {
            emailTitle.append(key).append("/");
            emailContent.append(
                sortedMap.get(key).replace("{contentNum}", String.valueOf(contentNum.getAndIncrement())));
        }
        String substring = emailTitle.substring(0, emailTitle.lastIndexOf("/"));
        //标题
        emailVo.setTitle(substring + " update版本转测");
        //内容
        StringBuilder content = new StringBuilder("<html><head></head><body>");
        String start = "本周update版本转测，转测软件包见附件（" + "转测软件包" + new SimpleDateFormat(
            "yyyy-MM-dd").format(new Date()) + ".xlsx" + "），请安排验证";
        content.append("<p>" + start + "</p>");
        content.append("<hr />");
        content.append(emailContent);
        content.append("</body></html>");
        emailVo.setContent(content.toString());
        //转测软件包
        if (haveAttachments) {
            List<Map<String, byte[]>> list = new ArrayList<>();
            Map<String, byte[]> map = new HashMap<>();
            byte[] bytes = exportDelegate.exportAllCveAndBugfixAll(reviewId, userId, false);
            map.put("转测软件包" + new SimpleDateFormat("yyyy-MM-dd").format(new Date()) + ".xlsx", bytes);
            list.add(map);
            emailVo.setAttachments(list);
        }
        //收件人地址
        List<String> recipientEmailAddress = platformReleaseOperation.queryEmailAddressByType("recipient", "update");
        emailVo.setRecipientTo(recipientEmailAddress);
        //抄送人地址
        List<String> carBonCopyEmailAddress = platformReleaseOperation.queryEmailAddressByType("carBonCopy", "update");
        emailVo.setRecipientCc(carBonCopyEmailAddress);
        return emailVo;
    }

    public String getEmailContent(ReviewInfoModel reviewInfoModel, String versionNumSub) {
        StringBuilder content = new StringBuilder();
        content.append("<h2>{contentNum}" + "." + versionNumSub + " update版本</h2>");
        //内容-1.公示issue
        content.append("<h3>①本周" + versionNumSub + "版本，详情请见issue:</h3>");
        if (StringUtils.isNotBlank(reviewInfoModel.getPublicityIssueAddress())) {
            content.append("<p>" + reviewInfoModel.getPublicityIssueAddress() + "</p>");
        }
        //内容-2.测试repo
        content.append("<h3>②测试repo:</h3>");
        List<TestingRepoModel> testingRepoModelList = openEulerJenkinsOperation.queryTestingRepoInfo(
            reviewInfoModel.getId());
        for (TestingRepoModel testingRepoModel : testingRepoModelList) {
            String epolUrl = testingRepoModel.getRepoUrl();
            String epol = versionNumSub + "-" + testingRepoModel.getRepoType() + ": " + "<a href=" + epolUrl + ">"
                + epolUrl + "</a>";
            content.append("<p>" + epol + "</p>");
        }
        //内容-3.请测试同时挂载发布源everything和update repo
        JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName(
            "openeuler-transfer-test-email");
        String prefixUrl = jenkinsJobConfig.getJenkinsUrl();
        //everything
        content.append("<h3>③请测试同时挂载发布源everything和update repo:</h3>");
        String everythingUrl = prefixUrl + versionNumSub + "/everything/";
        String everything = "everything: " + "<a href=" + everythingUrl + ">" + everythingUrl + "</a>";
        content.append("<p>" + everything + "</p>");
        //update
        String updateUrl = prefixUrl + versionNumSub + "/update/";
        String update = "update: " + "<a href=" + updateUrl + ">" + updateUrl + "</a>";
        content.append("<p>" + update + "</p>");
        //epol
        String epolRepoUrl = prefixUrl + versionNumSub + "/EPOL/";
        String epolRepo = "EPOL: " + "<a href=" + epolRepoUrl + ">" + epolRepoUrl + "</a>";
        content.append("<p>" + epolRepo + "</p>");
        //epol Update
        String epolRepoUpdateUrl = prefixUrl + versionNumSub + "/EPOL/update/";
        String epolRepoUpdate = "EPOL update: " + "<a href=" + epolRepoUpdateUrl + ">" + epolRepoUpdateUrl + "</a>";
        content.append("<p>" + epolRepoUpdate + "</p>");
        if (versionNumSub.contains("22.03") || versionNumSub.contains("24.03-LTS-SP1")) {
            if (versionNumSub.contains("24.03-LTS-SP1")) {
                //Multi-Version:OpenStack:Antelope
                String antelopeUrl = prefixUrl + versionNumSub + "/EPOL/multi_version/OpenStack/Antelope/";
                String antelope = "Multi-Version:OpenStack:Antelope: " + "<a href=" + antelopeUrl + ">" + antelopeUrl
                    + "</a>";
                content.append("<p>" + antelope + "</p>");
                //Multi-Version:OpenStack:Antelope update
                String antelopeUpdateUrl = prefixUrl + versionNumSub + "/EPOL/update/multi_version/OpenStack/Antelope/";
                String antelopeUpdate = "Multi-Version:OpenStack:Antelope update: " + "<a href=" + antelopeUpdateUrl
                    + ">" + antelopeUpdateUrl + "</a>";
                content.append("<p>" + antelopeUpdate + "</p>");
            } else {
                //Multi-Version:OpenStack:Train
                String trainUrl = prefixUrl + versionNumSub + "/EPOL/multi_version/OpenStack/Train/";
                String train = "Multi-Version:OpenStack:Train: " + "<a href=" + trainUrl + ">" + trainUrl + "</a>";
                content.append("<p>" + train + "</p>");
                //Multi-Version:OpenStack:Train update
                String trainUpdateUrl = prefixUrl + versionNumSub + "/EPOL/update/multi_version/OpenStack/Train/";
                String trainUpdate = "Multi-Version:OpenStack:Train update: " + "<a href=" + trainUpdateUrl + ">"
                    + trainUpdateUrl + "</a>";
                content.append("<p>" + trainUpdate + "</p>");
            }
            //Multi-Version:OpenStack:Wallaby
            String wallabyUrl = prefixUrl + versionNumSub + "/EPOL/update/multi_version/OpenStack/Wallaby/";
            String wallaby = "Multi-Version:OpenStack:Wallaby: " + "<a href=" + wallabyUrl + ">" + wallabyUrl + "</a>";
            content.append("<p>" + wallaby + "</p>");
            //Multi-Version:OpenStack:Wallaby update
            String wallabyUpdateUrl = prefixUrl + versionNumSub + "/EPOL/update/multi_version/OpenStack/Wallaby/";
            String wallabyUpdate = "Multi-Version:OpenStack:Wallaby update: " + "<a href=" + wallabyUpdateUrl + ">"
                + wallabyUpdateUrl + "</a>";
            content.append("<p>" + wallabyUpdate + "</p>");
            if (versionNumSub.contains("SP4")) {
                //Multi-Version:ray:ray update
                String rayUrl = prefixUrl + versionNumSub + "/EPOL/update/multi_version/ray/ray/";
                String ray = "Multi-Version:ray:ray update: " + "<a href=" + rayUrl + ">" + rayUrl + "</a>";
                content.append("<p>" + ray + "</p>");
            }
        }
        //内容-4.update版本待修复问题清单
        String problemTable = this.getProblemTableString(versionNumSub);
        if (StringUtils.isNotBlank(problemTable)) {
            content.append("<h3>④" + versionNumSub + " update版本待修复问题清单:</h3>");
            content.append(problemTable);
        }

        return content.toString();
    }

    public String getProblemTableString(String versionNumSub) {
        try {
            StringBuilder problemTable = new StringBuilder();
            List<String> milestoneList = getMilestoneByVersionNumSub(versionNumSub);
            if (CollectionUtils.isNotEmpty(milestoneList)) {
                List<List<String>> lists = Lists.partition(milestoneList, 5);
                List<ProblemTableVo> problemTableVoList = new ArrayList<>();
                for (List<String> list : lists) {
                    String milestone = String.join(",", list);
                    List<ProblemTableVo> problemTableByMilestone = getProblemTableByMilestone(milestone, null, null,
                        "待办的,已确认,修复中");
                    problemTableVoList.addAll(problemTableByMilestone);
                }
                if (CollectionUtils.isNotEmpty(problemTableVoList)) {
                    problemTable.append(
                        "<table style=\"width: 100%; overflow-x: scroll; "
                            + "font-size: 14px;\" border=\"1\" cellspacing=\"0\">");
                    problemTable.append(
                        "<tr bgcolor=\"#FFCA28\" align=\"center\">" + "<td><b>序号</b></td>" + "<td><b>里程碑</b></td>"
                            + "<td><b>任务ID</b></td>" + "<td><b>任务标题</b></td>" + "<td><b>优先级</b></td>"
                            + "<td><b>sig组</b></td>" + "<td><b>关联仓库</b></td>" + "<td><b>任务路径</b></td>"
                            + "</tr>");
                    int num = 1;
                    for (ProblemTableVo problemTableVo : problemTableVoList) {
                        problemTable.append(
                            "<tr bgcolor=\"#FFFFFF\" align=\"center\">" + "<td>" + num++ + "</td>" + "<td>"
                                + problemTableVo.getMilestone() + "</td>" + "<td");
                        if ("主要".equals(problemTableVo.getPriority())) {
                            problemTable.append(" style=\"color:red; font-weight:bold;\"");
                        }
                        problemTable.append(
                            ">" + problemTableVo.getNumber() + "</td>" + "<td>" + problemTableVo.getTitle() + "</td>"
                                + "<td>" + problemTableVo.getPriority() + "</td>" + "<td>" + problemTableVo.getSig()
                                + "</td>" + "<td>" + problemTableVo.getRepo() + "</td>" + "<td><a href= "
                                + problemTableVo.getLink() + ">" + problemTableVo.getLink() + "</a></td>" + "</tr>");
                    }
                    problemTable.append("</table>");
                }
                return problemTable.toString();
            }
            return null;
        } catch (Exception e) {
            log.error("Failed to get update version pending issue list", e);
            return null;
        }
    }

    //根据版本号获取里程碑
    public List<String> getMilestoneByVersionNumSub(String versionNumSub) {
        ReleaseVersionInfoPO versionInfo = releaseConfigurationOperation.queryReleaseVersionById(versionNumSub);
        if (versionInfo == null) {
            return Collections.emptyList();
        }

        List<ReviewVersionMilestoneModel> milestones = releaseConfigurationOperation.queryReleaseVersionMilestoneList(
            Collections.singletonList(versionInfo.getId()));

        return Optional.ofNullable(milestones)
            .orElse(Collections.emptyList())
            .stream()
            .map(ReviewVersionMilestoneModel::getMilestoneName)
            .collect(Collectors.toList());
    }

    //根据里程碑获取版本待修复问题清单
    public List<ProblemTableVo> getProblemTableByMilestone(String milestone, String type, String priority,
        String state) {
        List<String> keyParts = Arrays.asList("get-problem-table", milestone, type, priority, state);
        String key = keyParts.stream().filter(StringUtils::isNotBlank).collect(Collectors.joining("_"));

        if (redisOperateUtils.hasKey(key)) {
            String jsonString = (String) redisOperateUtils.get(key);
            return JSON.parseArray(jsonString, ProblemTableVo.class);
        }

        try {
            JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName("get-problem-table");
            int perPage = 100;
            // 获取第一页数据
            UriComponentsBuilder firstBuilder = UriComponentsBuilder.fromHttpUrl(jenkinsJobConfig.getJenkinsUrl())
                .queryParam("page", 1)
                .queryParam("per_page", perPage)
                .queryParam("milestone", milestone)
                .queryParam("issue_type", type)
                .queryParam("priority", priority)
                .queryParam("issue_state", state);

            String firstPageUrl = firstBuilder.toUriString();
            Response firstResponse = HttpRequestUtil.getResponse(firstPageUrl);
            if (firstResponse.body() == null) {
                throw new BusinessException("请求异常", 400);
            }
            String firstPageResponse = firstResponse.body().string();
            Map<String, Object> firstPageMap = JSON.parseObject(firstPageResponse,
                new TypeReference<Map<String, Object>>() { });
            int total = (int) firstPageMap.get("total");
            List<ProblemTableVo> firstPageData = JSON.parseArray(firstPageMap.get("data").toString(),
                ProblemTableVo.class);
            List<ProblemTableVo> resultList = new ArrayList<>(firstPageData);
            // 获取剩余页数据
            if (total > perPage) {
                int totalPages = (total + perPage - 1) / perPage;
                for (int i = 2; i <= totalPages; i++) {
                    UriComponentsBuilder nextBuilder = UriComponentsBuilder.fromHttpUrl(
                            jenkinsJobConfig.getJenkinsUrl())
                        .queryParam("page", i)
                        .queryParam("per_page", perPage)
                        .queryParam("milestone", milestone)
                        .queryParam("issue_type", type)
                        .queryParam("priority", priority)
                        .queryParam("issue_state", state);

                    String nextPageUrl = nextBuilder.toUriString();
                    Response nextResponse = HttpRequestUtil.getResponse(nextPageUrl);
                    if (nextResponse.body() == null) {
                        throw new BusinessException("请求异常", 400);
                    }
                    String nextPageResponse = nextResponse.body().string();
                    Map<String, Object> nextPageMap = JSON.parseObject(nextPageResponse,
                        new TypeReference<Map<String, Object>>() { });
                    List<ProblemTableVo> nextPageData = JSON.parseArray(nextPageMap.get("data").toString(),
                        ProblemTableVo.class);

                    resultList.addAll(nextPageData);
                }
            }
            String jsonString = JSON.toJSONString(resultList);
            redisOperateUtils.set(key, jsonString, 5 * 60, TimeUnit.SECONDS);
            return resultList;
        } catch (Exception e) {
            log.error("Failed to query the list of issues to be fixed in the version: ", e);
            return null;
        }
    }

    /**
     * 发送转测邮件
     *
     * @param transferTestEmailModel
     * @return
     */
    @HeaderTokenApi(headerName = "Sendtransfertestemail-Header", returnCode = 400,
        returnMessage = "请阅读并同意《免责声明》")
    @Override
    public MultiResponse sendTransferTestEmail(TransferTestEmailModel transferTestEmailModel, String userId) {
        JSONObject jsonObject = JSON.parseObject(releaseEmailCount);
        String countString = jsonObject.getString("transfer");
        int count = Integer.parseInt(countString);
        if (!CollectionUtils.isEmpty(transferTestEmailModel.getRecipientList())) {
            List<String> recipientList = transferTestEmailModel.getRecipientList();
            Set<String> recipientSet = new HashSet<>(recipientList);
            transferTestEmailModel.setRecipientList(new ArrayList<>(recipientSet));
            if (recipientSet.size() > count) {
                return new MultiResponse().message("收件人列表不能超过" + count + "个").code(400);
            }
        } else {
            return new MultiResponse().message("收件人不能为空").code(400);
        }
        if (!CollectionUtils.isEmpty(transferTestEmailModel.getCarBonCopyList())) {
            List<String> carBonCopyList = transferTestEmailModel.getCarBonCopyList();
            Set<String> carBonCopySet = new HashSet<>(carBonCopyList);
            transferTestEmailModel.setCarBonCopyList(new ArrayList<>(carBonCopySet));
            if (carBonCopySet.size() > count) {
                return new MultiResponse().message("抄送人列表不能超过" + count + "个").code(400);
            }
        }
        //邮箱格式校验
        List<String> emailAddressList = new ArrayList<>();
        Optional.ofNullable(transferTestEmailModel.getRecipientList()).ifPresent(emailAddressList::addAll);
        Optional.ofNullable(transferTestEmailModel.getCarBonCopyList()).ifPresent(emailAddressList::addAll);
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
        List<String> reviewIdList = Arrays.stream(transferTestEmailModel.getReviewId().split(",")).toList();
        if (reviewIdList.size() > 10) {
            return new MultiResponse().code(400).message("评审单数据量过大，请减少勾选");
        }
        String content = "已阅读并同意《免责声明》，并发送转测邮件";
        for (String reviewIdString : reviewIdList) {
            ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewIdString);
            if (!userId.equals(reviewInfo.getCreatorId())) {
                return new MultiResponse().code(400)
                    .message(reviewInfo.getVersionNum() + "Modification failed, no permission");
            }
        }

        // 从Spring容器中获取bean对象
        PlatformreleaseDelegateImpl platformreleaseDelegate = applicationContext.getBean(
            PlatformreleaseDelegateImpl.class);
        MultiResponse multiResponse = platformreleaseDelegate.sendTransferTestEmailAsync(reviewIdList,
            transferTestEmailModel, content, userId);
        if (!ObjectUtils.isEmpty(multiResponse)) {
            return multiResponse;
        }

        return new MultiResponse().code(200).message("success");
    }

    @RequestLimiter(timeRangeKey = "transferTimeRange", limitKey = "transferLimit")
    public MultiResponse sendTransferTestEmailAsync(List<String> reviewIdList,
        TransferTestEmailModel transferTestEmailModel, String content, String userId) {
        CompletableFuture.runAsync(() -> {
            try {
                //获取邮件内容
                List<ReviewInfoModel> reviewInfoList = new ArrayList<>();
                for (String reviewIdString : reviewIdList) {
                    ReviewInfoModel reviewInfoModel = publishReviewOperation.queryReviewInfoByReviewId(reviewIdString);
                    if (ObjectUtils.isEmpty(reviewInfoModel)) {
                        throw new BusinessException("reviewId is empty", 400);
                    }
                    reviewInfoList.add(reviewInfoModel);
                    // 保存操作记录
                    StringBuilder contentBuilder = new StringBuilder();
                    contentBuilder.append(content);
                    if (!CollectionUtils.isEmpty(transferTestEmailModel.getRecipientList())) {
                        List<String> recipientList = transferTestEmailModel.getRecipientList();
                        List<String> recipientAnonymousList = new ArrayList<>();
                        for (String recipient : recipientList) {
                            recipientAnonymousList.add(maskEmail(recipient));
                        }
                        contentBuilder.append("，收件人：").append(String.join(",", recipientAnonymousList));
                    }
                    if (!CollectionUtils.isEmpty(transferTestEmailModel.getCarBonCopyList())) {
                        List<String> carBonCopyList = transferTestEmailModel.getCarBonCopyList();
                        List<String> carBonCopyAnonymousList = new ArrayList<>();
                        for (String carBonCopy : carBonCopyList) {
                            carBonCopyAnonymousList.add(maskEmail(carBonCopy));
                        }
                        contentBuilder.append("，抄送人：").append(String.join(",", carBonCopyAnonymousList));
                    }
                    publishreviewDelegateImpl.saveReviewHistory(reviewIdString, contentBuilder.toString(), userId,
                        JobStatus.EXECUTE_SUCCESS);
                }
                EmailBO emailVo = this.getTransferTestEmailBO(transferTestEmailModel.getReviewId(), reviewInfoList,
                    true, userId);
                emailVo.setContent(emailVo.getContent());//邮件内容
                List<String> recipientList = transferTestEmailModel.getRecipientList();//收件人地址
                if (CollectionUtils.isEmpty(recipientList)) {
                    throw new BusinessException("recipientList is empty", 400);
                }
                emailVo.setRecipientTo(recipientList);
                platformReleaseOperation.insertEmailAddress(recipientList, "recipient", "update");//修改收件人地址
                List<String> carBonCopyList = transferTestEmailModel.getCarBonCopyList();//抄送人地址
                if (!CollectionUtils.isEmpty(carBonCopyList)) {
                    emailVo.setRecipientCc(carBonCopyList);
                    platformReleaseOperation.insertEmailAddress(carBonCopyList, "carBonCopy", "update");//修改抄送人地址
                } else {
                    emailVo.setRecipientCc(null);
                    platformReleaseOperation.removeEmailAddress("carBonCopy", "update");//删除抄送人地址
                }
                //获取发件人信息
                this.setAccountInfo(emailVo);
                EmailUtil.sendEmailCustomUser(emailVo);

                //新增邮件发送历史
                TransferTestEmailHistoryModel emailHistoryModel = new TransferTestEmailHistoryModel();
                emailHistoryModel.setReviewId(transferTestEmailModel.getReviewId());
                emailHistoryModel.setTitle(emailVo.getTitle());
                emailHistoryModel.setContent(emailVo.getContent().toString());
                emailHistoryModel.setRecipientList(String.join(",", emailVo.getRecipientTo()));
                emailHistoryModel.setCarBonCopyList(String.join(",", emailVo.getRecipientCc()));
                platformReleaseOperation.insertTransferTestEmailHistory(emailHistoryModel);

                executeSafeTest(reviewInfoList, userId);
            } catch (Exception e) {
                log.error(e.getMessage());
            }
        });
        return null;
    }

    //批量执行安全扫描
    public void executeSafeTest(List<ReviewInfoModel> reviewInfoList, String userId) {
        for (ReviewInfoModel reviewInfo : reviewInfoList) {
            String reviewId = reviewInfo.getId();
            JenkinsJobExecStatusModel jenkinsJobExecStatusModel = openEulerJenkinsOperation.queryJenkinsJobExecStatus(
                reviewId);
            if (JobStatus.EXECUTE_SUCCESS.equals(jenkinsJobExecStatusModel.getCreateOrUpdateRepo())) {
                // 病毒扫描
                try {
                    if (JobStatus.CAN_EXECUTE.equals(jenkinsJobExecStatusModel.getVirusScan())) {
                        openeulerjenkinsDelegateImpl.executeVirusScanning(reviewId, userId);
                    }
                } catch (Exception e) {
                    log.error("Virus scanning failed for reviewId: {}", reviewId, e);
                }

                // 漏洞二进制扫描
                try {
                    if (JobStatus.CAN_EXECUTE.equals(jenkinsJobExecStatusModel.getBinaryVulnerabilityScan())) {
                        openeulerjenkinsDelegateImpl.binaryVulnerabilityScanning(reviewId, userId,
                            reviewInfo.getCreatorName());
                    }
                } catch (Exception e) {
                    log.error("Verify signature failed for reviewId: {}", reviewId, e);
                }

                // 验签
                try {
                    if (JobStatus.CAN_EXECUTE.equals(jenkinsJobExecStatusModel.getVerifySignatureResult())) {
                        this.verifySignature(reviewId, userId);
                    }
                } catch (Exception e) {
                    log.error("Verify signature failed for reviewId: {}", reviewId, e);
                }
            }
        }
    }

    /**
     * 掩码邮件
     *
     * @param input 邮箱地址
     * @return 匿名邮箱地址
     */
    private String maskEmail(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        // 邮箱不符合标准格式直接返回
        if (!input.contains("@")) {
            return input;
        }
        String precendString = input.substring(0, input.indexOf("@"));
        String maskString;
        if (precendString.matches("\\d+") && precendString.length() > 8) {
            maskString = anonymizeString(precendString, precendString.length() - 8, 4);
        } else if (precendString.length() > 8) {
            maskString = anonymizeString(precendString, precendString.length() - 4, 4);
        } else {
            maskString = anonymizeString(precendString, precendString.length() - 2, 2);
        }
        return maskString + input.substring(input.indexOf("@"));
    }

    /**
     * 匿名化工具函数
     *
     * @param input 字符串
     * @param start 匿名化起始索引
     * @param length 匿名长度
     * @return 匿名化字符串
     */
    private String anonymizeString(String input, int start, int length) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        if (start < 0 || length <= 0 || start >= input.length()) {
            return input;
        }
        StringBuilder anonymized = new StringBuilder(input);
        int end = Math.min(start + length, input.length());
        for (int i = start; i < end; i++) {
            anonymized.setCharAt(i, '*');
        }

        return anonymized.toString();
    }

    public void setAccountInfo(EmailBO emailVo) {
        Map<String, Object> emailAccountMap = JSONObject.parseObject(transferTestEmailAccount);
        // 邮箱软件
        String sendHost = Objects.nonNull(emailAccountMap.get("host"))
            ? emailAccountMap.get("host").toString().trim()
            : null;
        emailVo.setHost(sendHost);
        // 邮箱软件端口
        String sendPort = Objects.nonNull(emailAccountMap.get("port"))
            ? emailAccountMap.get("port").toString().trim()
            : null;
        emailVo.setPort(sendPort);
        // 发件人地址
        String sendAddress = Objects.nonNull(emailAccountMap.get("address")) ? emailAccountMap.get("address")
            .toString()
            .trim() : null;
        emailVo.setSenderAddress(sendAddress);
        // 发件人账户
        String sendAccount = Objects.nonNull(emailAccountMap.get("account")) ? emailAccountMap.get("account")
            .toString()
            .trim() : null;
        emailVo.setSenderAccount(sendAccount);
        // 发件人邮件密码--（授权密码）
        String sendPassword = Objects.nonNull(emailAccountMap.get("password")) ? SecurityManagerUtil.decrypt(
            emailAccountMap.get("password").toString().trim()) : null;
        emailVo.setSenderPassword(sendPassword);
    }

    /**
     * update发布流程-验签
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse verifySignature(String reviewId, String userId) {
        ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
        if (!userId.equals(reviewInfo.getCreatorId())) {
            return new MultiResponse().code(400).message("execute failed, no permission");
        }
        JenkinsJobExecStatusModel jobExecStatus = openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId);
        // 执行中 不继续执行
        if (JobStatus.EXECUTING.equals(jobExecStatus.getVerifySignatureResult())) {
            return new MultiResponse().message("success").code(200).result(jobExecStatus.getVerifySignatureResult());
        }
        List<TestingRepoModel> testingRepoModelList = openEulerJenkinsOperation.queryTestingRepoInfo(reviewId);
        if (org.springframework.util.CollectionUtils.isEmpty(testingRepoModelList)) {
            return new MultiResponse().code(400).message("execute failed, lack testing repo");
        }

        openEulerJenkinsOperation.updateVerifySignatureResult(reviewId, JobStatus.EXECUTING);
        CompletableFuture.runAsync(() -> {
            try {
                List<PublishFilePO> files = new ArrayList<>();
                JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName(
                    "operate-repo-url-prefix");
                String jenkinsUrl = jenkinsJobConfig.getJenkinsUrl();
                String jenkinsMateUrl = jenkinsJobConfig.getJenkinsMateUrl();

                for (TestingRepoModel testingRepoModel : testingRepoModelList) {
                    String repoUrl = testingRepoModel.getRepoUrl();
                    String url = repoUrl + "source/Packages/";
                    // 替换URL前缀
                    if (url.contains(jenkinsUrl)) {
                        url = url.replace(jenkinsUrl, jenkinsMateUrl);
                    }

                    files.addAll(FileFromRepoUtil.getFiles(url));
                }
                if (CollectionUtils.isEmpty(files)) {
                    return;
                }
                // 下载软件包、执行验签
                PublishResultPO resultPO = publishVerifyTask.executeVerifySignature(reviewId, files);
                // 计算验证签名结果的统计
                List<PublishFilePO> filesList = resultPO.getFiles();
                int total = filesList.size();
                long success = filesList.stream().filter(file -> "success".equals(file.getVerifyResult())).count();
                int fail = total - (int) success;
                Map<String, Object> verifySignatureResultMap = new HashMap<>();
                verifySignatureResultMap.put("total", total);
                verifySignatureResultMap.put("success", success);
                verifySignatureResultMap.put("fail", fail);
                // 更新数据库
                Query queryCheck = Query.query(Criteria.where("_id").is(reviewId));
                Update update = new Update();
                update.set("publishResultDetail", JSON.toJSONString(resultPO));
                update.set("verifySignatureResult", JSON.toJSONString(verifySignatureResultMap));
                publishReviewOperation.updateReviewInfo(queryCheck, update);

                openEulerJenkinsOperation.updateVerifySignatureResult(reviewId, JobStatus.EXECUTE_SUCCESS);
                // 保存操作记录
                publishreviewDelegateImpl.saveReviewHistory(reviewId, "执行验签", userId, JobStatus.EXECUTE_SUCCESS);
            } catch (Exception e) {
                openEulerJenkinsOperation.updateVerifySignatureResult(reviewId, JobStatus.EXECUTE_FAILED);
                // 保存操作记录
                publishreviewDelegateImpl.saveReviewHistory(reviewId, "执行验签", userId, JobStatus.EXECUTE_FAILED);
                log.error("Failed to verify signature: ", e);
            }
        });
        return new MultiResponse().code(200).message("success").result(JobStatus.EXECUTING);
    }

    /**
     * update发布流程-查询验签
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @param status 状态
     * @return MultiResponse
     */
    @Override
    public MultiResponse verifySignatureResult(String reviewId, String userId, String status) {
        ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
        JenkinsJobExecStatusModel jobExecStatus = openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId);
        // 若验签未成功完成，直接返回当前状态
        if (!JobStatus.EXECUTE_SUCCESS.equals(jobExecStatus.getVerifySignatureResult())) {
            return new MultiResponse().code(200)
                .message("success")
                .result(getResultMap(JobStatus.EXECUTING, null, status, reviewInfo.getVerifySignatureResult()));
        }
        //查询数据库结果
        Map<String, Object> info = publishReviewOperation.getPublishResultDetailByReviewId(reviewId);
        List<PublishFilePO> files = null;
        if (info != null && info.containsKey(SundryConstantName.FIELD_PUBLISH_RESULT_DETAIL) && !ObjectUtils.isEmpty(
            info.get(SundryConstantName.FIELD_PUBLISH_RESULT_DETAIL))) {
            PublishResultPO publishResult = new Gson().fromJson(
                info.get(SundryConstantName.FIELD_PUBLISH_RESULT_DETAIL).toString(), PublishResultPO.class);
            files = Optional.ofNullable(publishResult).map(PublishResultPO::getFiles).orElse(null);
        }

        return new MultiResponse().message("success")
            .code(200)
            .result(getResultMap(jobExecStatus.getVerifySignatureResult(), files, status,
                reviewInfo.getVerifySignatureResult()));
    }

    private Map<String, Object> getResultMap(String verifySignatureResult, List<PublishFilePO> files, String status,
        String verifySignature) {
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("verifySignature", verifySignature);
        resultMap.put("verifySignatureResult", verifySignatureResult);
        if (StringUtils.isNotBlank(status) && CollectionUtils.isNotEmpty(files)) {
            Map<Boolean, List<PublishFilePO>> partitionedFiles = files.stream()
                .collect(Collectors.partitioningBy(file -> "success".equals(file.getVerifyResult())));
            List<PublishFilePO> filteredFiles = partitionedFiles.get("success".equals(status));
            resultMap.put("files", filteredFiles);
        } else {
            resultMap.put("files", files);
        }
        return resultMap;
    }

    /**
     * update发布流程-sbom扫描
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse executeSbom(String reviewId, String userId) {
        ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
        if (!userId.equals(reviewInfo.getCreatorId())) {
            return new MultiResponse().code(400).message("Modification failed, no permission");
        }
        JenkinsJobExecStatusModel jobExecStatus = openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId);
        // 执行中/执行成功 不继续执行
        if (JobStatus.EXECUTING.equals(jobExecStatus.getExecuteSbomResult()) || JobStatus.EXECUTE_SUCCESS.equals(
            jobExecStatus.getExecuteSbomResult())) {
            return new MultiResponse().message("success").code(200).result(jobExecStatus.getExecuteSbomResult());
        }
        openEulerJenkinsOperation.updateExecuteSbomResult(reviewId, JobStatus.EXECUTING);
        CompletableFuture.runAsync(() -> {
            try {
                // sbom添加制品
                addProduct(reviewInfo);
            } catch (Exception e) {
                log.error("Failed to add SBOM product", e);
                openEulerJenkinsOperation.updateExecuteSbomResult(reviewId, JobStatus.EXECUTE_FAILED);
            }
        });
        // 保存操作记录
        publishreviewDelegateImpl.saveReviewHistory(reviewId, "执行sbom", userId, JobStatus.EXECUTE_SUCCESS);
        return new MultiResponse().code(200).message("success").result(JobStatus.EXECUTING);
    }

    //sbom添加制品
    public void addProduct(ReviewInfoModel reviewInfo) throws BusinessException, IOException {
        Map<String, String> taskMap = new HashMap<>();
        JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName("sbom-addProduct");
        String url = jenkinsJobConfig.getJenkinsUrl();
        // 请求参数
        List<Map<String, Object>> list = new ArrayList();
        String versionNum = reviewInfo.getVersionNum();
        list.add(getRequestBodyMapUpdate(versionNum, "x86_64", "ISO"));
        list.add(getRequestBodyMapUpdate(versionNum, "aarch64", "ISO"));
        List<TestingRepoModel> testingRepoModelList = openEulerJenkinsOperation.queryTestingRepoInfo(
            reviewInfo.getId());
        if (CollectionUtils.isNotEmpty(testingRepoModelList) && testingRepoModelList.stream()
            .anyMatch(repo -> "epol".equalsIgnoreCase(repo.getRepoType()))) {
            list.add(getRequestBodyMapUpdate(versionNum, "x86_64", "EPOL"));
            list.add(getRequestBodyMapUpdate(versionNum, "aarch64", "EPOL"));
        }
        String sbomAddProductTask = reviewInfo.getSbomAddProductTask();
        Map<String, String> sbomAddProductTaskMap = null;
        if (StringUtils.isNotBlank(sbomAddProductTask)) {
            sbomAddProductTaskMap = JSON.parseObject(sbomAddProductTask, new TypeReference<Map<String, String>>() { });
        }
        for (Map<String, Object> requestBodyMap : list) {
            if (!ObjectUtils.isEmpty(sbomAddProductTaskMap) && sbomAddProductTaskMap.containsKey(
                requestBodyMap.get("productName").toString()) && "true".equals(
                sbomAddProductTaskMap.get(requestBodyMap.get("productName").toString()))) {
                continue;
            }
            String requestBodyString = JSON.toJSONString(requestBodyMap);
            try (Response response = HttpRequestUtil.postResponse(url, requestBodyString)) {
                if (response.code() != 200) {
                    taskMap.put(requestBodyMap.get("productName").toString(), "false");
                    String taskMapString = new Gson().toJson(taskMap);
                    openEulerJenkinsOperation.updateReviewInfoModelById(reviewInfo.getId(), "sbomAddProductTask",
                        taskMapString);
                    throw new BusinessException("请求异常", 400);
                }
                taskMap.put(requestBodyMap.get("productName").toString(), "true");
                String taskMapString = new Gson().toJson(taskMap);
                openEulerJenkinsOperation.updateReviewInfoModelById(reviewInfo.getId(), "sbomAddProductTask",
                    taskMapString);
                if (response.body() != null) {
                    log.info("SBOM product addition result: {}", response.body().string());
                }
            }
        }
    }

    public Map<String, Object> getRequestBodyMapUpdate(String versionNum, String arch, String imageFormat) {
        Map<String, Object> requestBodyMap = new HashMap<>();
        requestBodyMap.put("productType", "openEuler");
        requestBodyMap.put("productName", versionNum + "-" + arch + "." + imageFormat.toLowerCase(Locale.ENGLISH));
        Map<String, Object> attributeMap = new HashMap<>();
        Map<String, Object> archMap = new HashMap<>();
        archMap.put("value", arch);
        archMap.put("label", arch);
        attributeMap.put("arch", archMap);
        Map<String, Object> versionMap = new HashMap<>();
        versionMap.put("value", versionNum);
        versionMap.put("label", versionNum);
        attributeMap.put("version", versionMap);
        Map<String, Object> imageTypeMap = new HashMap<>();
        imageTypeMap.put("value", "Update");
        imageTypeMap.put("label", "Update");
        attributeMap.put("imageType", imageTypeMap);
        Map<String, Object> imageFormatMap = new HashMap<>();
        imageFormatMap.put("value", imageFormat);
        imageFormatMap.put("label", imageFormat);
        attributeMap.put("imageFormat", imageFormatMap);
        requestBodyMap.put("attribute", attributeMap);
        return requestBodyMap;
    }

    //生成和发布SBOM
    public String generateAndReleaseSbom(ReviewInfoModel reviewInfo) throws BusinessException, IOException {
        JenkinsJobConfig jenkinsJobConfigGenerate = openEulerJenkinsOperation.queryJobConfigByJobName(
            "sbom-generate-app-publish");
        String urlGenerate = jenkinsJobConfigGenerate.getJenkinsUrl();
        JenkinsJobConfig jenkinsJobConfigRelease = openEulerJenkinsOperation.queryJobConfigByJobName("sbom-release");
        String urlRelease = jenkinsJobConfigRelease.getJenkinsUrl();

        String versionNum = reviewInfo.getVersionNum();
        int underscoreIndex = versionNum.lastIndexOf("update");
        String openEulerBranch = versionNum.substring(0, underscoreIndex - 1);
        Set<String> targetPaths = getArtifactPaths(reviewInfo, openEulerBranch);
        PublishConfig publishConfig = openEulerJenkinsOperation.queryPublishConfigByProjectId(
            reviewInfo.getProjectId());

        Map<String, Object> paramGenerateMap = new HashMap<>();
        paramGenerateMap.put("generateOpenEulerSbomUrl", publishConfig.getGenerateSbomUrl());
        paramGenerateMap.put("releaseSbomUrl", urlRelease);
        paramGenerateMap.put("versionNum", versionNum);
        paramGenerateMap.put("targetPaths", targetPaths);
        String paramGenerateJson = JSON.toJSONString(paramGenerateMap);
        Map<String, String> headerMap = Collections.singletonMap("accessToken",
            SecurityManagerUtil.decrypt(verificationServiceProductionToken));
        try (Response response = HttpRequestUtil.sendPost(urlGenerate, paramGenerateJson, headerMap)) {
            if (response.code() != 200 || response.body() == null) {
                log.error("Generate and release SBOM call response.code() {}, response.body() {}", response.code(),
                    response.body());
                throw new BusinessException("请求异常", 400);
            }
            String responseString = response.body().string();
            Map<String, Object> responseMap = JSON.parseObject(responseString,
                new TypeReference<Map<String, Object>>() { });
            log.info("Triggered generateSbom generation responseMap result: {}", responseMap);
            if ("fail".equals(responseMap.get("sbomTaskStatus"))) {
                throw new BusinessException("触发生成和发布SBOM异常", 400);
            } else if ("executing".equals(responseMap.get("sbomTaskStatus"))) {
                return null;
            } else if ("success".equals(responseMap.get("sbomTaskStatus"))) {
                return responseMap.get("sbomTaskMap").toString();
            }
        }
        return null;
    }

    private Set<String> getArtifactPaths(ReviewInfoModel reviewInfo, String openEulerBranch) {
        Set<String> set = new HashSet<>();
        List<TestingRepoModel> testingRepoModelList = openEulerJenkinsOperation.queryTestingRepoInfo(
            reviewInfo.getId());
        for (TestingRepoModel testingRepoModel : testingRepoModelList) {
            if ("standard".equalsIgnoreCase(testingRepoModel.getRepoType())) {
                set.add("/repo/openeuler/" + openEulerBranch + "/update/aarch64/");
                set.add("/repo/openeuler/" + openEulerBranch + "/update/x86_64/");
            } else if ("epol".equalsIgnoreCase(testingRepoModel.getRepoType())) {
                set.add("/repo/openeuler/" + openEulerBranch + "/EPOL/update/main/aarch64/");
                set.add("/repo/openeuler/" + openEulerBranch + "/EPOL/update/main/x86_64/");
            }
        }
        return set;
    }

    /**
     * update发布流程-查询sbom扫描
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse executeSbomResult(String reviewId, String userId) {
        Map<String, String> sbomResultMap = new HashMap<>();
        ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
        // 执行成功/执行失败 查询数据库结果
        JenkinsJobExecStatusModel jobExecStatus = openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId);
        if (JobStatus.EXECUTE_SUCCESS.equals(jobExecStatus.getExecuteSbomResult()) || JobStatus.EXECUTE_FAILED.equals(
            jobExecStatus.getExecuteSbomResult())) {
            return buildResponse(jobExecStatus.getExecuteSbomResult(), reviewInfo.getSbomReleaseDetails());
        }
        try {
            //生成和发布SBOM-获取taskId
            String sbomReleaseTask = generateAndReleaseSbom(reviewInfo);
            if (StringUtils.isBlank(sbomReleaseTask)) {
                return buildResponse(JobStatus.EXECUTING, null);
            }
            openEulerJenkinsOperation.updateReviewInfoModelById(reviewInfo.getId(), "sbomReleaseTask", sbomReleaseTask);
            //查询发布结果
            JenkinsJobConfig jenkinsJobConfigGenerate = openEulerJenkinsOperation.queryJobConfigByJobName(
                "sbom-query-result");
            String url = jenkinsJobConfigGenerate.getJenkinsUrl();
            Map<String, String> sbomReleaseTaskMap = JSON.parseObject(sbomReleaseTask,
                new TypeReference<Map<String, String>>() { });
            boolean allFinished = true;
            for (String productName : sbomReleaseTaskMap.keySet()) {
                String taskId = sbomReleaseTaskMap.get(productName);
                try (Response response = HttpRequestUtil.getResponse(url + "/" + taskId)) {
                    if (response.body() == null) {
                        throw new BusinessException("请求异常", 400);
                    }

                    String responseString = response.body().string();
                    Map<String, Object> responseMap = JSON.parseObject(responseString,
                        new TypeReference<Map<String, Object>>() { });
                    log.info("Trigger SBOM query result: {}", responseMap);

                    if (!Boolean.parseBoolean(responseMap.get("success").toString())) {
                        updateExecutionResult(reviewId, JobStatus.EXECUTE_FAILED, null);
                        return buildResponse(JobStatus.EXECUTE_FAILED, null);
                    }

                    if (Boolean.parseBoolean(responseMap.get("finish").toString())
                        && org.apache.commons.lang3.ObjectUtils.isNotEmpty(responseMap.get("sbomRef"))) {
                        sbomResultMap.put(productName, responseMap.get("sbomRef").toString());
                    } else {
                        allFinished = false;
                        break; // 如果有任务未完成，则直接退出循环
                    }
                }
            }
            if (allFinished) {
                String sbomReleaseDetails = new Gson().toJson(sbomResultMap);
                updateExecutionResult(reviewId, JobStatus.EXECUTE_SUCCESS, sbomReleaseDetails);
                return buildResponse(JobStatus.EXECUTE_SUCCESS, sbomReleaseDetails);
            } else {
                return buildResponse(JobStatus.EXECUTING, null);
            }
        } catch (Exception e) {
            log.error("Failed to query SBOM result", e);
            updateExecutionResult(reviewId, JobStatus.EXECUTE_FAILED, null);
            return buildResponse(JobStatus.EXECUTE_FAILED, null);
        }
    }

    private void updateExecutionResult(String reviewId, String status, String sbomReleaseDetails) {
        //更新任务状态
        openEulerJenkinsOperation.updateExecuteSbomResult(reviewId, status);
        if (status.equals(JobStatus.EXECUTE_SUCCESS)) {
            //更新sbom结果数据
            openEulerJenkinsOperation.updateReviewInfoModelById(reviewId, "sbomReleaseDetails", sbomReleaseDetails);
        }
    }

    private MultiResponse buildResponse(String status, String sbomReleaseDetails) {
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("executeSbomResult", status);
        resultMap.put("sbomReleaseDetails", sbomReleaseDetails);
        return new MultiResponse().message("success").code(200).result(resultMap);
    }

    /**
     * update发布流程-评审
     *
     * @param commentAndHistoryModel 评审参数
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse updateReviewComment(CommentAndHistoryModel commentAndHistoryModel, String userId) {
        //更新评审内容
        ReviewCommentModel reviewCommentModel = commentAndHistoryModel.getReviewCommentModel();
        if (ObjectUtils.isEmpty(reviewCommentModel)) {
            return new MultiResponse().code(400).message("reviewCommentModel is null");
        }
        if (StringUtils.isBlank(reviewCommentModel.getReviewId())) {
            return new MultiResponse().code(400).message("reviewId is null");
        }
        if (StringUtils.isBlank(reviewCommentModel.getFieldItemId())) {
            return new MultiResponse().code(400).message("fieldItemId is null");
        }
        ReviewFieldInReviewItemModel item = publishReviewOperation.queryReviewFieldInReviewItems(
            reviewCommentModel.getReviewId(), reviewCommentModel.getFieldItemId());
        if (!item.getReviewers().contains(userId)) {
            return new MultiResponse().code(400).message("userId not a reviewer");
        }
        publishReviewOperation.updateReviewComment(reviewCommentModel.getReviewId(), reviewCommentModel);
        //更新评审项状态
        List<ReviewCommentModel> reviewCommentModels = publishReviewOperation.queryReviewCommentByFieldItemId(
            reviewCommentModel.getReviewId(), reviewCommentModel.getFieldItemId());
        if (!ObjectUtils.isEmpty(item) && CollectionUtils.isNotEmpty(reviewCommentModels)) {
            item.setStatus(publishreviewDelegateImpl.judgeReviewStatus(reviewCommentModels));
            item.setComment(reviewCommentModels);
            publishReviewOperation.saveReviewFieldInReviewItem(item);
        }
        //更新评审总状态
        List<ReviewCommentModel> reviewCommentModelsAll = publishReviewOperation.queryReviewCommentByReviewId(
            reviewCommentModel.getReviewId());
        Set<String> statusSet = reviewCommentModelsAll.stream()
            .map(ReviewCommentModel::getStatus)
            .collect(Collectors.toSet());
        if (statusSet.size() == 1 && statusSet.contains(SundryConstantName.REVIEW_ITEMS_PASSED)) {
            openEulerJenkinsOperation.updateReviewCommentResult(reviewCommentModel.getReviewId(),
                JobStatus.EXECUTE_SUCCESS);
            //评审总状态通过 发布决策置为执行中
            openEulerJenkinsOperation.updateIssueStatus(reviewCommentModel.getReviewId(), JobStatus.EXECUTING);
        } else {
            openEulerJenkinsOperation.updateReviewCommentResult(reviewCommentModel.getReviewId(), JobStatus.EXECUTING);
        }

        //保存历史评审记录
        ReviewHistoryModel reviewHistoryModel = commentAndHistoryModel.getReviewHistoryModel();
        if (!ObjectUtils.isEmpty(reviewHistoryModel)) {
            reviewHistoryModel.setOperateId(userId);
            reviewHistoryModel.setOperateTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            publishReviewOperation.saveReviewHistory(reviewHistoryModel);
        }
        return new MultiResponse().code(200).message("success").result(item);
    }

    /**
     * update发布流程-发布软件包
     *
     * @param jenkinsParamQuery 参数
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse releaseToolsSoftware(JenkinsParamQuery jenkinsParamQuery, String userId) {
        ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(jenkinsParamQuery.getReviewId());
        if (!userId.equals(reviewInfo.getCreatorId())) {
            return new MultiResponse().code(400).message("Modification failed, no permission");
        }
        JenkinsJobExecStatusModel jobExecStatus = openEulerJenkinsOperation.queryJenkinsJobExecStatus(
            jenkinsParamQuery.getReviewId());
        // 执行中 不继续执行
        if (JobStatus.EXECUTING.equals(jobExecStatus.getReleaseToolsSoftwareResult())) {
            return new MultiResponse().message("success")
                .code(200)
                .result(jobExecStatus.getReleaseToolsSoftwareResult());
        }
        List<String> softwareList = openEulerJenkinsOperation.queryAcceptSoftwareList(jenkinsParamQuery.getReviewId());
        if (org.springframework.util.CollectionUtils.isEmpty(softwareList)) {
            return new MultiResponse().code(400).message("没有可发布的软件包");
        }
        String action = "release";
        String jobName = JenkinsJobName.RELEASE_TOOLS_SOFTWARE;
        String reviewId = jenkinsParamQuery.getReviewId();
        // 更新jenkins job执行状态为执行中
        openEulerJenkinsOperation.updateJenkinsJobExecStatus(jobName, reviewId, action, JobStatus.EXECUTING);
        //更新发布详情状态
        Query queryCheck = Query.query(Criteria.where("_id").is(jenkinsParamQuery.getReviewId()));
        Update update = new Update();
        update.set("publishResult", "发布中");
        publishReviewOperation.updateReviewInfo(queryCheck, update);
        CompletableFuture.runAsync(() -> {
            try {
                // 查询repo信息
                List<TestingRepoModel> repoInfoEpol = openEulerJenkinsOperation.queryTestingRepoInfoByReviewIdAndType(
                    reviewId, "epol");
                String actionStandard = ("prod".equals(environment)) ? "release" : "update";
                String actionEpol = (CollectionUtils.isEmpty(repoInfoEpol)) ? null : actionStandard;

                // 触发工程Jenkins
                Map<String, String> map = triggerJenkins(action, actionStandard, actionEpol,
                    reviewInfo.getVersionNum());
                // 处理结果
                updateReleaseResult(map, reviewInfo);

                // 更新jenkins job执行状态
                openEulerJenkinsOperation.updateJenkinsJobExecStatus(jobName, reviewId, action,
                    JobStatus.EXECUTE_SUCCESS);
                // 保存记录
                publishreviewDelegateImpl.saveReviewHistory(jenkinsParamQuery.getReviewId(), map.get("content"), userId,
                    JobStatus.EXECUTE_SUCCESS);
                this.autoUpdateSourceCode(reviewId, userId);
            } catch (BusinessException e) {
                // 更新jenkins job执行状态
                openEulerJenkinsOperation.updateJenkinsJobExecStatus(jobName, reviewId, action,
                    JobStatus.EXECUTE_FAILED);
                // 保存记录
                publishreviewDelegateImpl.saveReviewHistory(jenkinsParamQuery.getReviewId(), "发布软件包", userId,
                    JobStatus.EXECUTE_FAILED);
            }
        });
        return new MultiResponse().code(200).message("success").result(JobStatus.EXECUTING);
    }

    // 触发工程Jenkins
    public Map<String, String> triggerJenkins(String action, String actionStandard, String actionEpol,
        String versionNum) throws BusinessException {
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
        if (StringUtils.isNotBlank(actionStandard)) {
            String jenkinsUrl = openeulerjenkinsDelegateImpl.buildJenkinsUrl(actionStandard, versionNumSub,
                formattedDate, "everything", null);
            openeulerjenkinsDelegateImpl.executeJenkinsJob(jenkinsUrl);
            openeulerjenkinsDelegateImpl.handleJenkinsJobResult(resultMap, "standard", versionNumSub, formattedDate,
                action);
        }
        if (StringUtils.isNotBlank(actionEpol)) {
            String jenkinsUrl = openeulerjenkinsDelegateImpl.buildJenkinsUrl(actionEpol, versionNumSub, formattedDate,
                "epol", null);
            openeulerjenkinsDelegateImpl.executeJenkinsJob(jenkinsUrl);
            openeulerjenkinsDelegateImpl.handleJenkinsJobResult(resultMap, "epol", versionNumSub, formattedDate,
                action);
        }
        content.append("测试repo操作类型:").append(action);
        resultMap.put("content", content.toString());
        return resultMap;
    }

    public void updateReleaseResult(Map<String, String> map, ReviewInfoModel reviewInfo) {
        String reviewId = reviewInfo.getId();
        Map<String, String> warehouseAddressMap = new HashMap<>();
        // 遍历map，只添加key为"standard"或"epol"的数据
        map.forEach((key, value) -> {
            if (("standard".equals(key) || "epol".equals(key)) && StringUtils.isNotBlank(value)) {
                warehouseAddressMap.put(key, value);
            }
        });
        //更新发布详情状态
        Query queryCheck = Query.query(Criteria.where("_id").is(reviewId));
        Update update = new Update().set("warehouseAddress", JSON.toJSONString(warehouseAddressMap))
            .set("publishResult", "成功");
        publishReviewOperation.updateReviewInfo(queryCheck, update);
    }

    public void autoUpdateSourceCode(String reviewId, String userId) {
        try {
            this.updateSourceCode(reviewId, userId);
        } catch (Exception e) {
            log.error("Failed to automatically update source packages", e);
        }
    }

    /**
     * update发布流程-执行Tag
     *
     * @param executeTagModel 参数
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse executeTag(ExecuteTagModel executeTagModel, String userId) {
        ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(executeTagModel.getReviewId());
        if (!userId.equals(reviewInfo.getCreatorId())) {
            return new MultiResponse().code(400).message("Modification failed, no permission");
        }
        if (!YesOrNoEnum.YES.getCode().equals(reviewInfo.getHasTag())) {
            return new MultiResponse().code(400).message("tag status error");
        }
        if (!"add-everything".equals(executeTagModel.getTagType()) && !"add-epol".equals(
            executeTagModel.getTagType())) {
            return new MultiResponse().code(400).message("tagType error");
        }
        JenkinsJobExecStatusModel jobExecStatus = openEulerJenkinsOperation.queryJenkinsJobExecStatus(
            executeTagModel.getReviewId());
        if (JobStatus.EXECUTING.equals(jobExecStatus.getTagStatus())) {
            return new MultiResponse().message("success").code(200).result(jobExecStatus.getTagStatus());
        }

        String operateTime = platformReleaseOperation.queryReleaseOperateTime(executeTagModel.getReviewId());
        if (StringUtils.isEmpty(operateTime)) {
            return new MultiResponse().code(400).message("release operate time is null");
        }
        DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        LocalDateTime dateTime = LocalDateTime.parse(operateTime, inputFormatter);
        String formattedDate = dateTime.format(outputFormatter);

        String versionNumSub = reviewInfo.getVersionNumSub();
        String tagName = versionNumSub + "-update-" + formattedDate;
        String project = versionNumSub.replace("-", ":");
        TestingRepoModel repoModel;
        if ("add-everything".equals(executeTagModel.getTagType())) {
            repoModel = openEulerJenkinsOperation.queryTestingRepoByReviewIdAndType(executeTagModel.getReviewId(),
                "standard");
        } else {
            project += ":Epol";
            repoModel = openEulerJenkinsOperation.queryTestingRepoByReviewIdAndType(executeTagModel.getReviewId(),
                "epol");
        }
        if (ObjectUtils.isEmpty(repoModel)) {
            return new MultiResponse().code(400).message("测试repo源不存在");
        }
        String file = repoModel.getRepoUrl() + versionNumSub + "-package-commit.txt";

        try {

            JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName(
                "execute-tag-jenkins-url");

            String jenkinsNewUrl = jenkinsJobConfig.getJenkinsUrl()
                .replace("openeulerjenkins.osinfra.cn", "ci.openeuler.openatom.cn");

            if (!"prod".equals(environment)) {
                executeTagModel.setTagPackage("perl-Mojolicious");
            }

            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(jenkinsNewUrl + "buildWithParameters")
                .queryParam("token", SecurityManagerUtil.decrypt(jenkinsJobConfig.getTokenName()))
                .queryParam("tag_manage_type", "add")
                .queryParam("tag_name", tagName)
                .queryParam("project", project)
                .queryParam("branch", versionNumSub)
                .queryParam("pkgs", executeTagModel.getTagPackage())
                .queryParam("source", "commitid")
                .queryParam("file", file);
            String jenkinsUrl = builder.toUriString();

            Response response = HttpRequestUtil.getResponse(jenkinsUrl);
            if (response.code() != ResponseEnum.JENKINS_HTTP_OK.getCode()) {
                throw new BusinessException("jenkins任务调用失败，请核对jenkins任务相关配置", response.code());
            }
            Map<String, Object> tagDetailByReviewId = openEulerJenkinsOperation.getTagDetailByReviewId(
                executeTagModel.getReviewId());
            Object tagDetails = tagDetailByReviewId.get("tagDetails");
            JSONObject jsonObject = new JSONObject();
            if (tagDetails != null) {
                jsonObject = JSON.parseObject(tagDetails.toString());
            }
            int index = executeTagModel.getTagType().indexOf("-");
            String key = executeTagModel.getTagType().substring(index + 1);
            jsonObject.put(key, tagName);
            openEulerJenkinsOperation.updateTagDetail(executeTagModel.getReviewId(), JSON.toJSONString(jsonObject));
            openEulerJenkinsOperation.updateTagStatus(executeTagModel.getReviewId(), JobStatus.EXECUTE_SUCCESS);
            publishreviewDelegateImpl.saveReviewHistory(executeTagModel.getReviewId(),
                "执行tag：" + executeTagModel.getTagType(), userId, JobStatus.EXECUTE_SUCCESS);
            return new MultiResponse().message("success").code(200).result(JobStatus.EXECUTE_SUCCESS);
        } catch (Exception e) {
            openEulerJenkinsOperation.updateTagStatus(executeTagModel.getReviewId(), JobStatus.EXECUTE_FAILED);
            publishreviewDelegateImpl.saveReviewHistory(executeTagModel.getReviewId(),
                "执行tag：" + executeTagModel.getTagType(), userId, JobStatus.EXECUTE_FAILED);
            return new MultiResponse().message("fail").code(500).result(JobStatus.EXECUTE_FAILED);
        }
    }

    /**
     * 生成公告
     *
     * @param reviewId
     * @param userId
     * @return
     */
    @Override
    public MultiResponse generateNotice(String reviewId, String userId) {
        List<String> reviewIdList = Arrays.stream(reviewId.split(",")).toList();
        List<CveModelVo> cveModelAllList = new ArrayList<>();
        String date = null;
        Map<String, Set<String>> productMap = new HashMap<>();
        for (String reviewIdString : reviewIdList) {
            ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewIdString);
            if (!userId.equals(reviewInfo.getCreatorId())) {
                return new MultiResponse().code(400)
                    .message(reviewInfo.getVersionNum() + "Modification failed, no permission");
            }
            List<CveModelVo> cveModelVoList = openEulerJenkinsOperation.queryIsGenerateNoticeCveList(reviewIdString);
            if (CollectionUtils.isEmpty(cveModelVoList)) {
                return new MultiResponse().code(400).message(reviewInfo.getVersionNum() + "无可发布CVE");
            }
            productMap.put(reviewIdString,
                cveModelVoList.stream().map(CveModelVo::getIssueTitle).collect(Collectors.toSet()));

            cveModelVoList.forEach(cveModelVo -> cveModelVo.setVersionNumSub(reviewInfo.getVersionNumSub()));
            cveModelAllList.addAll(cveModelVoList);

            List<TestingRepoModel> testingRepoModelList = openEulerJenkinsOperation.queryTestingRepoInfo(
                reviewIdString);
            if (CollectionUtils.isNotEmpty(testingRepoModelList)) {
                TestingRepoModel testingRepoModel = testingRepoModelList.get(0);
                String repoUrl = testingRepoModel.getRepoUrl();
                Pattern pattern = SundryConstantName.UPDATE_FORMAT;
                Matcher matcher = pattern.matcher(repoUrl);
                if (matcher.find()) {
                    date = matcher.group();
                }
            }
            if (StringUtils.isBlank(date)) {
                return new MultiResponse().code(400).message(reviewInfo.getVersionNum() + "无可用测试repo源地址");
            }
        }
        String finalDate = date;
        CompletableFuture.runAsync(() -> {
            try {
                Map<String, Set<String>> cveNumMap = cveModelAllList.stream()
                    .collect(Collectors.groupingBy(CveModelVo::getIssueTitle,
                        Collectors.mapping(CveModelVo::getVersionNumSub, Collectors.toSet())));
                //触发cve生成公告
                this.triggerCveSecurityBulletin(cveNumMap, finalDate);
                for (String reviewIdString : reviewIdList) {
                    updateNoticeResult(reviewIdString, JobStatus.EXECUTE_SUCCESS, userId, productMap);
                }
            } catch (Exception e) {
                for (String reviewIdString : reviewIdList) {
                    updateNoticeResult(reviewIdString, JobStatus.EXECUTE_FAILED, userId, productMap);
                }
            }
        });
        return new MultiResponse().message("success").code(200).result(JobStatus.EXECUTE_SUCCESS);
    }

    private void updateNoticeResult(String reviewIdString, String status, String userId,
        Map<String, Set<String>> productMap) {
        // 更新生成公告结果
        openEulerJenkinsOperation.updateGenerateSafeNoticeResult(reviewIdString, status);
        // 记录操作历史
        Set<String> issueSet = productMap.getOrDefault(reviewIdString, Collections.emptySet());
        String message = "执行生成cve公告,包含cve：" + (issueSet.isEmpty() ? "无" : String.join(",", issueSet));
        publishreviewDelegateImpl.saveReviewHistory(reviewIdString, message, userId, status);
    }

    /**
     * 触发cve生成安全公告
     */
    public void triggerCveSecurityBulletin(Map<String, Set<String>> cveNumMap, String date)
        throws BusinessException, IOException {
        Map<String, Object> requestBodyMap = new HashMap<>();
        requestBodyMap.put("cve_num", cveNumMap);
        requestBodyMap.put("date", date);
        String requestBodyString = JSON.toJSONString(requestBodyMap);
        log.info("Trigger CVE to generate security announcement request parameters: {}", requestBodyString);
        JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName(
            "trigger-query-cve-security-bulletin");
        try (Response response = HttpRequestUtil.postResponse(jenkinsJobConfig.getJenkinsUrl(), requestBodyString)) {
            if (response.code() != 200) {
                throw new BusinessException("请求异常", 400);
            }
            String responseString = response.body().string();
            Map<String, Object> responseMap = JSON.parseObject(responseString,
                new TypeReference<Map<String, Object>>() { });
            log.info("Trigger CVE to generate security announcement response result: {}", responseMap);
            String code = responseMap.get("code").toString();
            String message = responseMap.get("message").toString();
            if (!code.equals("200") || !message.equals("success")) {
                throw new BusinessException("请求异常", 400);
            }
        }
    }

    /**
     * update发布流程-生成缺陷公告
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse generateBugfixNotice(String reviewId, String userId) {
        List<String> reviewIdList = Arrays.stream(reviewId.split(",")).collect(Collectors.toList());
        for (String reviewIdString : reviewIdList) {
            ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewIdString);
            if (!userId.equals(reviewInfo.getCreatorId())) {
                return new MultiResponse().code(400)
                    .message(reviewInfo.getVersionNum() + "Modification failed, no permission");
            }
        }
        List<CveAndBugfixModel> bugfixModelList = openEulerJenkinsOperation.queryFromInterfaceBugfixListByReviewIdList(
            reviewIdList, "defect-manger");
        if (CollectionUtils.isEmpty(bugfixModelList)) {
            return new MultiResponse().code(400).message("无可发布缺陷公告");
        }
        Map<String, List<CveAndBugfixModel>> productMap = bugfixModelList.stream()
            .collect(Collectors.groupingBy(CveAndBugfixModel::getReviewId));
        Set<String> issueSet = bugfixModelList.stream().map(CveAndBugfixModel::getIssueUrl).collect(Collectors.toSet());
        CompletableFuture.runAsync(() -> {
            try {
                for (String reviewIdString : reviewIdList) {
                    updateBugfixNoticeResult(reviewIdString, JobStatus.EXECUTE_SUCCESS, userId, productMap);
                }
                //触发Bugfix生成公告
                this.triggerBugfixSecurityBulletin(issueSet);
            } catch (Exception e) {
                for (String reviewIdString : reviewIdList) {
                    updateBugfixNoticeResult(reviewIdString, JobStatus.EXECUTE_FAILED, userId, productMap);
                }
            }
        });
        return new MultiResponse().message("success").code(200).result(JobStatus.EXECUTE_SUCCESS);
    }

    private void updateBugfixNoticeResult(String reviewIdString, String status, String userId,
        Map<String, List<CveAndBugfixModel>> productMap) {
        // 更新生成公告结果
        openEulerJenkinsOperation.generateBugfixSafeNoticeResult(reviewIdString, status);
        // 记录操作历史
        List<CveAndBugfixModel> cveAndBugfixModelList = productMap.get(reviewIdString);
        Set<String> issueSet = cveAndBugfixModelList != null && !cveAndBugfixModelList.isEmpty()
            ? cveAndBugfixModelList.stream().map(CveAndBugfixModel::getIssueId).collect(Collectors.toSet())
            : Collections.emptySet();
        String message = "执行生成缺陷公告,包含缺陷：" + (issueSet.isEmpty() ? "无" : String.join(",", issueSet));
        publishreviewDelegateImpl.saveReviewHistory(reviewIdString, message, userId, status);
    }

    /**
     * 调用接口触发Bugfix生成安全公告
     */
    public void triggerBugfixSecurityBulletin(Set<String> issueSet) throws BusinessException, IOException {
        JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName(
            "trigger-query-bugfix-security-bulletin");

        String jenkinsNewUrl = jenkinsJobConfig.getJenkinsUrl()
            .replace("robot-defect.openeuler.org", "robot-defect.openeuler.openatom.cn");
        Map<String, Object> requestBodyMap = new HashMap<>();
        requestBodyMap.put("issue_url", issueSet);
        String requestBodyString = JSON.toJSONString(requestBodyMap);
        Response response = HttpRequestUtil.postResponse(jenkinsNewUrl, requestBodyString);
        if (response.body() == null) {
            throw new BusinessException("请求异常", 400);
        }
        String responseString = response.body().string();
        Map<String, Object> responseMap = JSON.parseObject(responseString,
            new TypeReference<Map<String, Object>>() { });
        String data = JSON.toJSONString(responseMap.get("data"));
        log.info("Trigger defect-manger Bugfix to generate security announcement response result: {}", data);
        if (StringUtils.isBlank(data)) {
            throw new BusinessException("请求异常", 400);
        }
    }

    /**
     * update发布流程-确认CVE公告
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse confirmCveNotice(String reviewId, String userId) {
        List<String> reviewIdList = Arrays.stream(reviewId.split(",")).toList();
        for (String reviewIdString : reviewIdList) {
            ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewIdString);
            if (!userId.equals(reviewInfo.getCreatorId())) {
                return new MultiResponse().code(400)
                    .message(reviewInfo.getVersionNum() + "Modification failed, no permission");
            }
            JenkinsJobExecStatusModel jobExecStatus = openEulerJenkinsOperation.queryJenkinsJobExecStatus(
                reviewIdString);
            // 生成cve公告未执行成功 不继续执行
            if (!JobStatus.EXECUTE_SUCCESS.equals(jobExecStatus.getGenerateSafeNoticeResult())) {
                return new MultiResponse().code(400)
                    .message(
                        reviewInfo.getVersionNum() + "生成cve公告未执行成功，请执行生成cve公告操作执行成功后再进行操作");
            }
            // 执行中 不继续执行
            if (JobStatus.EXECUTING.equals(jobExecStatus.getConfirmCveNoticeStatus())) {
                return new MultiResponse().message("success")
                    .code(200)
                    .result(jobExecStatus.getConfirmCveNoticeStatus());
            }
        }

        CompletableFuture.runAsync(() -> {
            try {
                //触发确认cve公告
                if ("prod".equals(environment)) {
                    this.triggerConfirmCveNotice();
                }

                for (String reviewIdString : reviewIdList) {
                    updateConfirmCveNotice(reviewIdString, JobStatus.EXECUTE_SUCCESS, userId);
                }
            } catch (Exception e) {
                for (String reviewIdString : reviewIdList) {
                    updateConfirmCveNotice(reviewIdString, JobStatus.EXECUTE_FAILED, userId);
                }
            }
        });
        return new MultiResponse().message("success").code(200).result(JobStatus.EXECUTE_SUCCESS);
    }

    private void updateConfirmCveNotice(String reviewIdString, String status, String userId) {
        // 更新确认cve公告结果
        openEulerJenkinsOperation.updateConfirmCveNoticeResult(reviewIdString, status);
        // 记录操作历史
        publishreviewDelegateImpl.saveReviewHistory(reviewIdString, "执行确认cve公告", userId, status);
    }

    /**
     * 触发确认cve公告
     */
    public void triggerConfirmCveNotice() throws Exception {
        Map<String, Object> requestBodyMap = new HashMap<>();
        String requestBodyString = JSON.toJSONString(requestBodyMap);
        JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName(
            "trigger-confirm-cve-notice");
        try (Response response = HttpRequestUtil.postResponse(jenkinsJobConfig.getJenkinsUrl(), requestBodyString)) {
            if (response.code() != 200 || response.body() == null) {
                throw new BusinessException("请求异常", 400);
            }
            String responseString = response.body().string();
            Map<String, Object> responseMap = JSON.parseObject(responseString,
                new TypeReference<Map<String, Object>>() { });
            log.info("Trigger CVE announcement confirmation response result: {}", responseMap);
        }
    }

    /**
     * update发布流程-发布公告
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse releaseNotice(String reviewId, String userId) {
        List<String> reviewIdList = Arrays.stream(reviewId.split(",")).toList();
        List<ReviewInfoModel> reviewInfoList = new ArrayList<>();
        for (String reviewIdString : reviewIdList) {
            ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewIdString);
            if (!userId.equals(reviewInfo.getCreatorId())) {
                return new MultiResponse().code(400)
                    .message(reviewInfo.getVersionNum() + "Modification failed, no permission");
            }
            reviewInfoList.add(reviewInfo);
        }

        try {
            //触发发布公告
            this.triggerReleaseCveSecurityBulletin();
            for (ReviewInfoModel reviewInfoModel : reviewInfoList) {
                updateReleaseCveSafeNoticeResult(reviewInfoModel.getId(), JobStatus.EXECUTE_SUCCESS, userId);
                // 版本公示链接 issue状态改为关闭
                this.closeIssue(reviewInfoModel);
            }
            return new MultiResponse().message("success").code(200).result(JobStatus.EXECUTE_SUCCESS);
        } catch (Exception e) {
            log.error("Trigger CVE to publish security announcement failed", e);
            for (ReviewInfoModel reviewInfoModel : reviewInfoList) {
                updateReleaseCveSafeNoticeResult(reviewInfoModel.getId(), JobStatus.EXECUTE_FAILED, userId);
            }
            return new MultiResponse().message("fail").code(500).result(JobStatus.EXECUTE_FAILED);
        }

    }

    /**
     * 关闭公示链接
     */
    public void closeIssue(ReviewInfoModel reviewInfo) {
        try {
            String publicityIssueAddress = reviewInfo.getPublicityIssueAddress();
            if (StringUtils.isBlank(publicityIssueAddress)) {
                throw new BusinessException("no issue address", 400);
            }
            int startIndex = publicityIssueAddress.lastIndexOf("/") + 1;
            String issueNumber = publicityIssueAddress.substring(startIndex);
            // 获取发布配置
            PublishConfig publishConfig = openEulerJenkinsOperation.queryPublishConfigByProjectId(
                reviewInfo.getProjectId());
            String publicityIssueOwner = publishConfig.getPublicityIssueOwner();
            String publicityIssueRepo = publishConfig.getPublicityIssueRepo();

            String accessToken = null;
            String url = null;
            Map<String, Object> requestBodyMap = new HashMap<>();
            if (SundryConstantName.GITEE_KEY.equals(updatePlatform)) {
                accessToken = SecurityUtil.decrypt(openlibingBotGiteeToken, part1);
                requestBodyMap.put("access_token", accessToken);
                requestBodyMap.put("state", "closed");
                url = GitPlatformUtil.getGitPlatformAddress(SundryConstantName.GITEE_KEY) + "api/v5/repos/"
                    + publicityIssueOwner + "/issues/" + issueNumber;
            } else {
                accessToken = SecurityUtil.decrypt(openlibingCIGitCodeToken, part1);
                url = GitPlatformUtil.getGitPlatformAddress(SundryConstantName.GITCODE_KEY) + "api/v5/repos/"
                    + publicityIssueOwner + "/issues/" + issueNumber + "?access_token=" + accessToken;
                requestBodyMap.put("state", "close");
            }
            requestBodyMap.put("repo", publicityIssueRepo);
            String requestBodyString = JSON.toJSONString(requestBodyMap);
            Response response = HttpRequestUtil.patchResponse(url, requestBodyString);
            if (response.code() != 200) {
                throw new BusinessException("请求异常", 400);
            }
        } catch (BusinessException e) {
            log.error("Failed to close public issue: ", e);
        }
    }

    private void updateReleaseCveSafeNoticeResult(String reviewIdString, String status, String userId) {
        // 发布公告地址
        Map<String, Object> releaseSafeNoticeAddressMap = new HashMap();
        JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName(
            "release-email-url-prefix");
        releaseSafeNoticeAddressMap.put("cve", jenkinsJobConfig.getJenkinsUrl() + "zh/security/security-bulletins/");
        releaseSafeNoticeAddressMap.put("bugfix", jenkinsJobConfig.getJenkinsUrl() + "zh/security/bug-bulletins/");
        openEulerJenkinsOperation.updateReleaseSafeNoticeResultDetails(reviewIdString,
            JSON.toJSONString(releaseSafeNoticeAddressMap));
        // 更新生成公告结果
        openEulerJenkinsOperation.updateReleaseSafeNoticeResult(reviewIdString, status);
        // 记录操作历史
        publishreviewDelegateImpl.saveReviewHistory(reviewIdString, "执行发布公告", userId, status);
    }

    /**
     * 触发cve发布安全公告
     */
    public void triggerReleaseCveSecurityBulletin() throws Exception {
        Map<String, String> requestBodyMap = new HashMap<>();
        PublishConfig publishConfig = openEulerJenkinsOperation.queryPublishConfigByProjectId("openeuler");
        requestBodyMap.put("username", publishConfig.getReleaseCveSecurityBulletinKey());
        requestBodyMap.put("password", SecurityManagerUtil.decrypt(publishConfig.getReleaseCveSecurityBulletinValue()));
        JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName(
            "trigger-release-cve-security-bulletin");
        try (Response response = HttpRequestUtil.postResponse(jenkinsJobConfig.getJenkinsUrl(), requestBodyMap)) {
            if (response.code() != 200) {
                throw new BusinessException("请求异常", 400);
            }
            String responseString = response.body().string();
            Map<String, Object> responseMap = JSON.parseObject(responseString,
                new TypeReference<Map<String, Object>>() { });
            log.info("Trigger CVE to publish security announcement response result: {}", responseMap);
            String success = responseMap.get("success").toString();
            if (!success.equals("true")) {
                throw new BusinessException("请求异常", 400);
            }
        }
    }

    /**
     * cvrf转化csaf
     *
     * @param reviewId
     * @param userId
     * @return
     */
    @Override
    public MultiResponse fileArchive(String reviewId, String userId) {
        List<String> reviewIdList = Arrays.stream(reviewId.split(",")).collect(Collectors.toList());
        for (String reviewIdString : reviewIdList) {
            ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewIdString);
            if (!userId.equals(reviewInfo.getCreatorId())) {
                return new MultiResponse().code(400)
                    .message(reviewInfo.getVersionNum() + "Modification failed, no permission");
            }
            JenkinsJobExecStatusModel jobExecStatus = openEulerJenkinsOperation.queryJenkinsJobExecStatus(
                reviewIdString);
            // 执行中 不继续执行
            if (JobStatus.EXECUTING.equals(jobExecStatus.getFileArchiveStatus())) {
                return new MultiResponse().code(400)
                    .message(reviewInfo.getVersionNum() + jobExecStatus.getFileArchiveStatus());
            }
            openEulerJenkinsOperation.updateFileArchiveStatus(reviewIdString, JobStatus.EXECUTING);
        }

        CompletableFuture.runAsync(() -> {
            try {
                // 触发执行cvrf转化csaf
                this.triggerFileArchive();
                for (String reviewIdString : reviewIdList) {
                    updateFileArchiveDetails(reviewIdString, JobStatus.EXECUTE_SUCCESS, userId);
                }
            } catch (Exception e) {
                log.error("Exception occurred while triggering CVRF to CSAF conversion: ", e);
                for (String reviewIdString : reviewIdList) {
                    updateFileArchiveDetails(reviewIdString, JobStatus.EXECUTE_FAILED, userId);
                }
            }
        });
        return new MultiResponse().code(200).message("success").result(JobStatus.EXECUTING);
    }

    private void updateFileArchiveDetails(String reviewIdString, String status, String userId) {
        // 更新文件归档结果状态
        openEulerJenkinsOperation.updateFileArchiveStatus(reviewIdString, status);
        // 记录操作历史
        publishreviewDelegateImpl.saveReviewHistory(reviewIdString, "cvrf转化csaf", userId, status);
    }

    /**
     * 触发执行cvrf转化csaf
     */
    public void triggerFileArchive() throws Exception {
        MultiResponse multiResponse = vulnerabilityClient.downloadUpdateFile();
        if (Objects.isNull(multiResponse) || multiResponse.getCode() != 200) {
            throw new BusinessException("请求异常", 400);
        }
    }

    /**
     * update发布流程-文件归档
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse executeFileArchive(String reviewId, String userId) {
        List<String> reviewIdList = Arrays.stream(reviewId.split(",")).toList();
        for (String reviewIdString : reviewIdList) {
            ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewIdString);
            if (!userId.equals(reviewInfo.getCreatorId())) {
                return new MultiResponse().code(400)
                    .message(reviewInfo.getVersionNum() + "Modification failed, no permission");
            }
            JenkinsJobExecStatusModel jobExecStatus = openEulerJenkinsOperation.queryJenkinsJobExecStatus(
                reviewIdString);
            // 执行中 不继续执行
            if (JobStatus.EXECUTING.equals(jobExecStatus.getExecuteFileArchiveStatus())) {
                return new MultiResponse().code(400)
                    .message(reviewInfo.getVersionNum() + jobExecStatus.getExecuteFileArchiveStatus());
            }
            openEulerJenkinsOperation.updateExecuteFileArchiveStatus(reviewIdString, JobStatus.EXECUTING);
        }

        CompletableFuture.runAsync(() -> {
            try {
                if ("prod".equals(environment)) {
                    triggerFileArchiveInProduction();
                }
                reviewIdList.forEach(
                    reviewIdString -> updateExecuteFileArchiveDetails(reviewIdString, JobStatus.EXECUTE_SUCCESS,
                        userId));
            } catch (Exception e) {
                log.error("Exception occurred while triggering file archiving: ", e);
                reviewIdList.forEach(
                    reviewIdString -> updateExecuteFileArchiveDetails(reviewIdString, JobStatus.EXECUTE_FAILED,
                        userId));
            }

            // 执行发布归档
            for (String reviewIdString : reviewIdList) {
                try {
                    this.publishArchive(reviewIdString, userId);
                } catch (Exception e) {
                    log.error("Exception occurred while executing publish archive: {}", e.getMessage());
                }
            }
        });
        return new MultiResponse().code(200).message("success").result(JobStatus.EXECUTING);
    }

    public void triggerFileArchiveInProduction() {
        try {
            this.triggerExecuteFileArchiveCvrf();
        } catch (Exception e) {
            log.error("Exception occurred while executing file archiving - CVRF: {}", e.getMessage());
        }
        try {
            this.triggerExecuteFileArchiveOsv();
        } catch (Exception e) {
            log.error("Exception occurred while executing file archiving - OSV: {}", e.getMessage());
        }
    }

    // 触发执行文件归档-cvrf
    public void triggerExecuteFileArchiveCvrf() throws Exception {
        JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName(
            "execute-file-archive-cvrf");

        String jenkinsNewUrl = jenkinsJobConfig.getJenkinsUrl()
            .replace("openeulerjenkins.osinfra.cn", "ci.openeuler.openatom.cn");

        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(jenkinsNewUrl + "buildWithParameters")
            .queryParam("token", SecurityManagerUtil.decrypt(jenkinsJobConfig.getTokenName()))
            .queryParam("server", jenkinsJobConfig.getJenkinsMateUrl())
            .queryParam("bucketname", "openeuler-cve-cvrf")
            .queryParam("filename", "index.txt,update_fixed.txt")
            .queryParam("ipaddr", jenkinsJobConfig.getJenkinsMateAddr());
        String jenkinsUrl = builder.toUriString();

        Response response = HttpRequestUtil.getResponse(jenkinsUrl);
        if (response.code() != ResponseEnum.JENKINS_HTTP_OK.getCode()) {
            throw new BusinessException("jenkins任务调用失败，请核对jenkins任务相关配置", response.code());
        }
    }

    // 触发执行文件归档-csaf
    public void triggerExecuteFileArchiveCsaf() throws Exception {
        JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName(
            "execute-file-archive-csaf");
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(
                jenkinsJobConfig.getJenkinsUrl() + "buildWithParameters")
            .queryParam("token", SecurityManagerUtil.decrypt(jenkinsJobConfig.getTokenName()))
            .queryParam("server", jenkinsJobConfig.getJenkinsMateUrl())
            .queryParam("bucketname", "openeuler-cve-csaf")
            .queryParam("filename", "index.txt,update_fixed.txt")
            .queryParam("ipaddr", jenkinsJobConfig.getJenkinsMateAddr());
        String jenkinsUrl = builder.toUriString();

        Response response = HttpRequestUtil.getResponse(jenkinsUrl);
        if (response.code() != ResponseEnum.JENKINS_HTTP_OK.getCode()) {
            throw new BusinessException("jenkins任务调用失败，请核对jenkins任务相关配置", response.code());
        }
    }

    /**
     * 触发执行文件归档-osv-jenkins任务* @throws Exception
     */
    public void triggerExecuteFileArchiveOsv() throws Exception {
        JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName(
            "execute-file-archive-osv");
        String jenkinsNewUrl = jenkinsJobConfig.getJenkinsUrl()
            .replace("openeulerjenkins.osinfra.cn", "ci.openeuler.openatom.cn");
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(jenkinsNewUrl + "buildWithParameters")
            .queryParam("token", SecurityManagerUtil.decrypt(jenkinsJobConfig.getTokenName()))
            .queryParam("server", jenkinsJobConfig.getJenkinsMateUrl())
            .queryParam("bucketname", "openeuler-cve-cvrf")
            .queryParam("filename", "all.json,update_osv.txt")
            .queryParam("ipaddr", jenkinsJobConfig.getJenkinsMateAddr());
        String jenkinsUrl = builder.toUriString();

        Response response = HttpRequestUtil.getResponse(jenkinsUrl);
        if (response.code() != ResponseEnum.JENKINS_HTTP_OK.getCode()) {
            throw new BusinessException("jenkins任务调用失败，请核对jenkins任务相关配置", response.code());
        }
    }

    private void updateExecuteFileArchiveDetails(String reviewIdString, String status, String userId) {
        // 文件归档地址
        Map<String, Object> fileArchiveMap = new HashMap();
        JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName(
            "release-repo-url-prefix");
        fileArchiveMap.put("CVRF", jenkinsJobConfig.getJenkinsUrl() + "security/data/cvrf/");
        fileArchiveMap.put("CSAF", jenkinsJobConfig.getJenkinsUrl() + "security/data/csaf/");
        fileArchiveMap.put("OSV", jenkinsJobConfig.getJenkinsUrl() + "security/data/osv/");
        openEulerJenkinsOperation.updateFileArchiveDetails(reviewIdString, JSON.toJSONString(fileArchiveMap));
        // 更新执行文件归档结果状态
        openEulerJenkinsOperation.updateExecuteFileArchiveStatus(reviewIdString, status);
        // 记录操作历史
        publishreviewDelegateImpl.saveReviewHistory(reviewIdString, "执行文件归档", userId, status);
    }

    /**
     * update发布流程-发布归档
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse publishArchive(String reviewId, String userId) {
        ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
        if (!userId.equals(reviewInfo.getCreatorId())) {
            return new MultiResponse().code(400).message("Modification failed, no permission");
        }
        JenkinsJobExecStatusModel jobExecStatus = openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId);
        // 执行中/执行成功 不继续执行
        if (JobStatus.EXECUTING.equals(jobExecStatus.getPushPublishBulletin()) || JobStatus.EXECUTE_SUCCESS.equals(
            jobExecStatus.getPushPublishBulletin())) {
            return new MultiResponse().message("success").code(200).result(jobExecStatus.getPushPublishBulletin());
        }
        return openeulerjenkinsDelegateImpl.pushPublishBulletin(reviewId, userId);
    }

    /**
     * update发布流程-查询发布归档
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse publishArchiveResult(String reviewId, String userId) {
        Map<String, Object> map = new HashMap();
        JenkinsJobExecStatusModel jobExecStatus = openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId);
        map.put("pushPublishBulletin", jobExecStatus.getPushPublishBulletin());
        ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
        map.put("archiveAddress", reviewInfo.getArchiveAddress());
        return new MultiResponse().message("success").code(200).result(map);
    }

    /**
     * update发布流程-更新发布公告状态
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse updateNoticeStatus(String reviewId, String userId) {
        ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
        if (!userId.equals(reviewInfo.getCreatorId())) {
            return new MultiResponse().code(400).message("Modification failed, no permission");
        }
        CompletableFuture.runAsync(() -> {
            List<CveAndBugfixModel> cveModels = openEulerJenkinsOperation.queryAllCveList(reviewId);
            List<String> issueIdList = new ArrayList<>();
            for (CveAndBugfixModel cveModel : cveModels) {
                String noticeStatus = openeulerjenkinsDelegateImpl.getCVEProductPackageList(reviewInfo.getVersionNum(),
                    cveModel.getIssueTitle(), cveModel.getSoftware());
                if (StringUtils.isNotBlank(noticeStatus) && "已发布公告".equals(noticeStatus)) {
                    issueIdList.add(cveModel.getIssueUrl());
                }
            }
            if (CollectionUtils.isNotEmpty(issueIdList)) {
                openEulerJenkinsOperation.updateNoticeStatusByIssueUrl(issueIdList, reviewId, "已发布");
            }
        });
        return new MultiResponse().code(200).message("success").result(JobStatus.EXECUTING);
    }

    /**
     * update发布流程-更新转测源码包
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse updateSourceCode(String reviewId, String userId) {
        ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
        if (!userId.equals(reviewInfo.getCreatorId())) {
            return new MultiResponse().code(400).message("Modification failed, no permission");
        }
        // 操作测试repo未执行成功 不继续执行
        JenkinsJobExecStatusModel jobExecStatus = openEulerJenkinsOperation.queryJenkinsJobExecStatus(reviewId);
        if (!JobStatus.EXECUTE_SUCCESS.equals(jobExecStatus.getCreateOrUpdateRepo())) {
            return new MultiResponse().code(400)
                .message("测试repo操作未执行成功，请等待测试repo操作执行成功后再进行操作");
        }
        // rpm源码包
        List<TestingRepoModel> testingRepoModelList = openEulerJenkinsOperation.queryTestingRepoInfo(reviewId);
        List<String> publishFileList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(testingRepoModelList)) {
            for (TestingRepoModel testingRepoModel : testingRepoModelList) {
                if (StringUtils.isNotBlank(testingRepoModel.getRepoUrl())) {
                    String url = testingRepoModel.getRepoUrl() + "source/Packages/";
                    JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName(
                        "operate-repo-url-prefix");
                    if (url.contains(jenkinsJobConfig.getJenkinsUrl())) {
                        url = url.replace(jenkinsJobConfig.getJenkinsUrl(), jenkinsJobConfig.getJenkinsMateUrl());
                    }
                    List<String> publishFiles = FileFromRepoUtil.getFilesByUrl(url);
                    publishFileList.addAll(publishFiles);
                }
            }
        }

        List<CveAndBugfixModel> cveAndBugfixModelList = openEulerJenkinsOperation.queryAcceptCveAndBugfix(reviewId);
        for (CveAndBugfixModel cveAndBugfixModel : cveAndBugfixModelList) {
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
                    platformReleaseOperation.updateSourceCode(cveAndBugfixModel.getId(), sourceCodeTestName);
                }
            }
        }

        return new MultiResponse().code(200).message("success");
    }

    /**
     * update发布流程-获取发布邮件
     *
     * @param reviewId 评审单ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @Override
    public MultiResponse getReleaseEmail(String reviewId, String userId) {
        try {
            // 创建  发布邮件内容  对象
            TransferTestEmailModel emailModel = new TransferTestEmailModel();
            emailModel.setReviewId(reviewId);
            // 获取邮件内容
            List<String> reviewIdList;
            if (reviewId.contains(",")) {
                reviewIdList = Arrays.asList(reviewId.split(","));
            } else {
                reviewIdList = new ArrayList<>();
                reviewIdList.add(reviewId);
            }
            if (reviewIdList.size() > 10) {
                return new MultiResponse().code(400).message("评审单数据量过大，请减少勾选");
            }
            for (String reviewIdString : reviewIdList) {
                ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewIdString);
                if (!userId.equals(reviewInfo.getCreatorId())) {
                    return new MultiResponse().code(400)
                        .message(reviewInfo.getVersionNum() + "Modification failed, no permission");
                }
            }
            List<ReviewInfoModel> reviewInfoList = publishReviewOperation.queryReviewInfoByReviewIdList(reviewIdList);
            EmailBO emailVO = this.getReleaseEmailBO(reviewId, reviewInfoList);
            if (!ObjectUtils.isEmpty(emailVO)) {
                emailModel.setContent(emailVO.getContent().toString());
                emailModel.setRecipientList(emailVO.getRecipientTo());
                emailModel.setCarBonCopyList(emailVO.getRecipientCc());
            }
            return new MultiResponse().code(200).message("success").result(emailModel);
        } catch (Exception e) {
            log.error("Error processing : ", e);
            return new MultiResponse().code(400).message("查询失败");
        }
    }

    /**
     * 生成发布邮件内容
     *
     * @param reviewId, reviewInfoList
     * @return emailVO
     */
    public EmailBO getReleaseEmailBO(String reviewId, List<ReviewInfoModel> reviewInfoList) {
        EmailBO emailVo = new EmailBO();

        ReviewInfoModel singleReviewInfoModel = reviewInfoList.get(0);
        String singleVersionNum = singleReviewInfoModel.getVersionNum();
        // 获取版本发布流程开始日期，一般为每周一
        String createDate = singleVersionNum.substring(singleVersionNum.lastIndexOf("e") + 1);
        // 将字符串解析为 LocalDate 对象
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        LocalDate createDateFormatter = LocalDate.parse(createDate, formatter);
        // 增加两天
        LocalDate versionDateFormatter = createDateFormatter.plusDays(2);
        // 将结果转换为字符串
        String versionDateString = versionDateFormatter.format(formatter);
        // 邮件主题(标题)
        emailVo.setTitle("[Release] openEuler update_" + versionDateString + "版本发布公告");
        // 邮件所有内容
        StringBuilder content = new StringBuilder("<html><head></head><body>");
        // 每个版本信息
        ConcurrentHashMap<String, String> emailContentMap = new ConcurrentHashMap<>();
        CountDownLatch countDownLatch = new CountDownLatch(reviewInfoList.size());
        for (ReviewInfoModel reviewInfoModel : reviewInfoList) {
            publishTaskExecutor.execute(() -> {
                try {
                    String versionNum = reviewInfoModel.getVersionNum();
                    String versionNumSub = versionNum.substring(0, versionNum.indexOf("_"));
                    String emailContentString = this.getReleaseEmailContent(reviewInfoModel, versionNumSub,
                        versionDateString);
                    emailContentMap.put(versionNumSub, emailContentString);
                } finally {
                    countDownLatch.countDown();
                }
            });
        }
        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            log.error("Thread pool exception: {}", e.getMessage());
        }
        AtomicInteger contentNum = new AtomicInteger(1);
        StringBuilder emailContent = new StringBuilder();
        List<String> versionNumSubList = new ArrayList<>();
        Map<String, String> sortedMap = new TreeMap<>(emailContentMap);
        for (String key : sortedMap.keySet()) {
            versionNumSubList.add(key);
            emailContent.append(
                sortedMap.get(key).replace("{contentNum}", String.valueOf(contentNum.getAndIncrement())));
        }
        // 获取邮件开头
        String head = this.getReleaseEmailHead(versionNumSubList, versionDateString);
        content.append(head);
        content.append(emailContent);

        JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName("gitee-url-prefix");
        // 获取超期cve清单
        content.append(this.getOverdueCve(contentNum.getAndIncrement(), jenkinsJobConfig.getJenkinsUrl()));
        // openEuler社区指导文档及开放平台链接（暂无openEuler关键组件修复缺陷清单 所以序号 ++contentNum）
        content.append(this.getGuidanceDocument(contentNum.getAndIncrement(), jenkinsJobConfig.getJenkinsUrl()));
        content.append("</body></html>");
        emailVo.setContent(content.toString());
        //收件人地址
        List<String> recipientEmailAddress = platformReleaseOperation.queryEmailAddressByType("recipient", "update");
        emailVo.setRecipientTo(recipientEmailAddress);
        //抄送人地址
        List<String> carBonCopyEmailAddress = platformReleaseOperation.queryEmailAddressByType("carBonCopy", "update");
        emailVo.setRecipientCc(carBonCopyEmailAddress);
        return emailVo;
    }

    //获取超期cve清单
    public String getOverdueCve(int contentNum, String giteeUrlPrefix) {
        StringBuilder overdueCve = new StringBuilder();
        overdueCve.append("<h2>" + contentNum + "." + "openEuler关键组件修复CVE清单</h2>");
        overdueCve.append("<h3>社区待修复漏洞：</h3>");
        overdueCve.append(
            "<p>openEuler社区根据漏洞严重等级采取差异化的修复策略，请各个SIG关注涉及CVE组件的修复情况。</p>");
        overdueCve.append(
            "<table style=\"width: 100%; overflow-x: scroll; font-size: 14px;\" border=\"1\" cellspacing=\"0\">");
        overdueCve.append("<tr bgcolor=\"#FFCA28\" align=\"center\">" + "<td><b>严重等级（Severity Rating）</b></td>"
            + "<td><b>漏洞修复时长</b></td>" + "</tr>");
        overdueCve.append(
            "<tr bgcolor=\"#FFFFFF\" align=\"center\">" + "<td>致命（Critical）</td>" + "<td>7天</td>" + "</tr>");
        overdueCve.append(
            "<tr bgcolor=\"#FFFFFF\" align=\"center\">" + "<td>高（High）</td>" + "<td>14天</td>" + "</tr>");
        overdueCve.append(
            "<tr bgcolor=\"#FFFFFF\" align=\"center\">" + "<td>中（Medium）</td>" + "<td>30天</td>" + "</tr>");
        overdueCve.append("<tr bgcolor=\"#FFFFFF\" align=\"center\">" + "<td>低（Low）</td>" + "<td>30天</td>" + "</tr>");
        overdueCve.append("</table>");
        String committee = "可参考社区安全委员会漏洞: " + "<a href=" + giteeUrlPrefix
            + "openeuler/security-committee/wikis/%E7%A4%BE%E5%8C%BA%E6%BC%8F%E6%B4%9E%E7%AE%A1%E7%90%86>"
            + giteeUrlPrefix + "security-committee/wikis/%E7%A4%BE%E5%8C%BA%E6%BC%8F%E6%B4%9E%E7%AE%A1%E7%90%86</a>";
        overdueCve.append("<p>" + committee + "</p>");
        overdueCve.append(
            "<h3>近14天将超期CVE（" + new SimpleDateFormat("yyyy-MM-dd").format(new Date()) + "）日数据</h3>");
        // 获取超期cve清单表格
        overdueCve.append(this.getOverdueCveTable());
        return overdueCve.toString();
    }

    //获取超期cve清单表格
    public String getOverdueCveTable() {
        try {
            Map<String, Object> map = new HashMap<>();
            List<String> repositoryType = new ArrayList<>();
            repositoryType.add("baseOS");
            map.put("repositoryType", repositoryType);
            Query query = new Query();
            query.addCriteria(Criteria.where("project_id").is("openeuler"));
            List<ReleaseVersionInfoPO> infoPOList = releaseConfigurationOperation.queryReleaseVersionInfo(query);
            List<String> branchesName = infoPOList.stream()
                .map(ReleaseVersionInfoPO::getVersionNumber)
                .collect(Collectors.toList());
            map.put("branchesName", branchesName);
            MultiResponse multiResponse = vulnerabilityClient.getOverdueInfoToRelease(map);
            if (Objects.isNull(multiResponse) || multiResponse.getCode() != 200 || Objects.isNull(
                multiResponse.getResult())) {
                return "";
            }
            Object dataObject = multiResponse.getResult();
            List<OverdueCveVo> overdueCveVoList = JSON.parseArray(JSON.toJSONString(dataObject), OverdueCveVo.class);
            Collections.reverse(overdueCveVoList);

            StringBuilder overdueCveTable = new StringBuilder();
            if (CollectionUtils.isNotEmpty(overdueCveVoList)) {
                overdueCveTable.append(
                    "<table style=\"width: 100%; overflow-x: scroll; "
                        + "font-size: 14px;\" border=\"1\" cellspacing=\"0\">");
                overdueCveTable.append(
                    "<tr bgcolor=\"#FFCA28\" align=\"center\">" + "<td><b>序号</b></td>" + "<td><b>漏洞编号</b></td>"
                        + "<td><b>Issue ID</b></td>" + "<td><b>剩余天数</b></td>" + "<td><b>cvss评分</b></td>"
                        + "<td><b>软件包</b></td>" + "<td><b>责任SIG</b></td>" + "</tr>");
                int num = 1;
                for (OverdueCveVo overdueCveVo : overdueCveVoList) {
                    overdueCveTable.append(
                        "<tr bgcolor=\"#FFFFFF\" align=\"center\">" + "<td>" + num++ + "</td>" + "<td>"
                            + overdueCveVo.getCveNum() + "</td>" + "<td><a href= " + overdueCveVo.getIssueUrl() + ">"
                            + overdueCveVo.getIssueId() + "</a></td>" + "<td>" + overdueCveVo.getOverdueWarningTime()
                            + "</td>" + "<td>" + overdueCveVo.getCvssScore() + "</td>" + "<td>"
                            + overdueCveVo.getAffectedSoftware() + "</td>" + "<td>" + overdueCveVo.getSig() + "</td>"
                            + "</tr>");
                }
                overdueCveTable.append("</table>");
            }
            return overdueCveTable.toString();
        } catch (Exception e) {
            log.error("Failed to retrieve overdue CVE list table", e);
            return null;
        }
    }

    //openEuler社区指导文档及开放平台链接
    public String getGuidanceDocument(int contentNum, String giteeUrlPrefix) {
        StringBuilder guidanceDocument = new StringBuilder();
        guidanceDocument.append("<h2>" + contentNum + "." + "openEuler社区指导文档及开放平台链接</h2>");
        guidanceDocument.append("<h3>openEuler版本分支维护规范：</h3>");
        String master = "<a href=" + giteeUrlPrefix
            + "openeuler/release-management/blob/master/openEuler%E7%89%88%E6%9C"
            + "%AC%E5%88%86%E6%94%AF%E7%BB%B4%E6%8A%A4%E8%A7%84%E8%8C%83.md>"
            + giteeUrlPrefix
            + "openeuler/release-management/blob/master/openEuler%E7%89%88%E6%9"
            + ""
            + "C%AC%E5%88%86%E6%94%AF%E7%BB%B4%E6%8A%A4%E8%A7%84%E8%8C%83.md</a>";
        guidanceDocument.append("<p>" + master + "</p>");
        guidanceDocument.append("<h3>openEuler release-management版本分支PR指导：</h3>");
        String blob = "<a href=" + giteeUrlPrefix
            + "openeuler/release-management/blob/master/openEuler%E5%BC%80%E5"
            + "%8F%91%E8%80%85%E6%8F%90%E4%BA%A4PR%E6%8C%87%E5%AF%BC%E6%96%87%E6%A1%A3.md>"
            + giteeUrlPrefix
            + "openeuler/release-management/blob/master/openEuler%E5%BC%80%"
            + "E5%8F%91%E8%80%85%E6%8F%90%E4%BA%A4PR%E6%8C%87%E5%AF%BC%E6%96%87%E6%A1%A3.md</a>";
        guidanceDocument.append("<p>" + blob + "</p>");
        guidanceDocument.append("<h3>社区QA 版本测试提单规范：</h3>");
        String qa = "<a href=" + giteeUrlPrefix
            + "openeuler/QA/blob/master/"
            + "%E7%A4%BE%E5%8C%BA%E7%89%88%E6%9C%AC"
            + "issue%E5%88%9B%E5%BB%BA%E5%A4%84%E7%90%86%E6%B5%81%E7%A8%8"
            + "B%E4%B8%8E%E8%A7%84%E8%8C%83/%E7%A4%BE%E5%8C%BA%E7%89%88%E6%9C%AC"
            + "issue%E5%88%9B%E5%BB%BA%E5%A4%84%E7%90%86%E6%B5%81%E7%A8%8B%E4%B8%8E%E8%A7%84%E8%8C%83.md>"
            + giteeUrlPrefix
            + "openeuler/QA/blob/master/%E7%A4%BE%E5%8C%BA%E7%89%88%E6%9C%AC"
            + "issue%E5%88%9B%E5%BB%BA%E5%A4%84%E7%90%86%E6%B5%81%E7%A8%8B%E4%B8%8E%E8%"
            + "A7%84%E8%8C%83/%E7%A4%BE%E5%8C%BA%E7%89%88%E6%9C%AC"
            + "issue%E5%88%9B%E5%BB%BA%E5%A4%84%E7%90%86%E6%B5%81%E7%A8%8B%E4%B8%8E%E8%A7%84%E8%8C%83.md</a>";
        guidanceDocument.append("<p>" + qa + "</p>");
        JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName("radiatest-openeule-url");
        guidanceDocument.append("<h3>社区QA 测试平台 radiates：</h3>");
        String org = "<a href=" + jenkinsJobConfig.getJenkinsUrl() + ">" + jenkinsJobConfig.getJenkinsUrl() + "</a>";
        guidanceDocument.append("<p>" + org + "</p>");
        return guidanceDocument.toString();
    }

    /**
     * 生成发布邮件内容--发布邮件的目录
     *
     * @param versionNumSubList
     * @param versionDateString
     * @return
     */
    public String getReleaseEmailHead(List<String> versionNumSubList, String versionDateString) {
        // 使用 StringBuilder 来构建内容
        StringBuilder start = new StringBuilder("&nbsp;&nbsp;&nbsp;&nbsp;经社区Release SIG、QA SIG及CICD SIG评估，");
        String versionNumbers = String.join("、", versionNumSubList);
        start.append(versionNumbers).append("版本满足出口质量，现进行发布公示");

        int partCount = versionNumSubList.size() + 3;
        StringBuilder contentHead = new StringBuilder();
        String pTagStart = "<p>";
        String pTagEnd = "</p>";

        contentHead.append(pTagStart).append("Dear all：").append(pTagEnd);
        contentHead.append(pTagStart).append(start).append(pTagEnd);
        contentHead.append(pTagStart).append("本公示分为" + partCount + "部分：").append(pTagEnd);

        // 拼接版本发布情况
        for (int index = 0; index < versionNumSubList.size(); index++) {
            contentHead.append(pTagStart)
                .append(index + 1)
                .append(".")
                .append(versionNumSubList.get(index))
                .append(" Update ")
                .append(versionDateString)
                .append(" 发布情况及待修复缺陷")
                .append(pTagEnd);
        }

        // 拼接CVE清单、缺陷清单和指导文档链接
        contentHead.append(pTagStart)
            .append(versionNumSubList.size() + 1)
            .append(".openEuler关键组件修复CVE清单")
            .append(pTagEnd);
        contentHead.append(pTagStart)
            .append(versionNumSubList.size() + 2)
            .append(".openEuler关键组件修复缺陷清单")
            .append(pTagEnd);
        contentHead.append(pTagStart)
            .append(versionNumSubList.size() + 3)
            .append(".openEuler社区指导文档及开放平台链接")
            .append(pTagEnd);

        // 设置日期格式
        DateTimeFormatter versionDateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        DateTimeFormatter releaseDateFormatter = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        LocalDate versionDate = LocalDate.parse(versionDateString, versionDateFormatter);

        // 计算下周三和下周五
        LocalDate thisMonday = versionDate.with(TemporalAdjusters.nextOrSame(DayOfWeek.WEDNESDAY));
        LocalDate thisFriday = versionDate.with(TemporalAdjusters.nextOrSame(DayOfWeek.FRIDAY));
        LocalDate nextMonday = thisMonday.plusWeeks(1);
        LocalDate nextFriday = thisFriday.plusWeeks(1);

        // 格式化日期
        String nextMondayString = nextMonday.format(versionDateFormatter);
        String nextFridayString = nextFriday.format(releaseDateFormatter);

        contentHead.append(pTagStart)
            .append(
                "本次update版本发布后，下个版本里程碑点（预计在" + nextFridayString + "）提供update_" + nextMondayString
                    + "版本")
            .append(pTagEnd);

        return contentHead.toString();
    }

    /**
     * 生成发布邮件内容--每个版本的发布信息
     *
     * @param reviewInfoModel, reviewInfoList, haveAttachments
     * @return content
     */
    public String getReleaseEmailContent(ReviewInfoModel reviewInfoModel, String versionNumSub,
        String versionDateString) {
        StringBuilder content = new StringBuilder();
        // 标题 - 设置每个版本信息标题
        content.append("<h2>{contentNum}" + "." + versionNumSub + " Update " + versionDateString + "</h2>");
        // 概览 - 生成cve和bugfix概览
        // 查询reviewId对应的cve和bugfix列表
        int cveCount = 0;
        int bugfixCount = 0;
        int underFixCount = 0;
        Map<String, List<CveAndBugfixModel>> cveAndBugfixModelListMap
            = openEulerJenkinsOperation.queryAllCveAndBugfixListByType(reviewInfoModel.getId(), "accept");
        List<CveAndBugfixModel> cveModelList = cveAndBugfixModelListMap.get("cve");
        List<CveAndBugfixModel> bugfixModelList = cveAndBugfixModelListMap.get("bugfix");
        if (CollectionUtils.isNotEmpty(cveModelList)) {
            cveCount = cveModelList.size();
        }
        if (CollectionUtils.isNotEmpty(bugfixModelList)) {
            bugfixCount = bugfixModelList.size();
        }
        //
        if (CollectionUtils.isNotEmpty(cveModelList) && CollectionUtils.isNotEmpty(bugfixModelList)) {
            content.append(
                "<p>" + "经各SIG及社区开发者贡献，本周" + versionNumSub + "修复版本已知问题" + bugfixCount + "个，"
                    + "已知漏洞" + cveCount + "个。" + "目前版本分支剩余待修复缺陷" + underFixCount + "个，"
                    + "缺陷/漏洞统计详见清单，缺陷/漏洞问题详见各软件源码仓库" + "</p>");
        }
        if (CollectionUtils.isNotEmpty(cveModelList) && CollectionUtils.isEmpty(bugfixModelList)) {
            content.append("<p>" + "经各SIG及社区开发者贡献，本周" + versionNumSub + "修复已知漏洞" + cveCount + "个。"
                + "目前版本分支剩余待修复缺陷" + underFixCount + "个，" + "缺陷/漏洞统计详见清单，缺陷/漏洞问题详见各软件源码仓库"
                + "</p>");
        }

        // 1.cve和bugfix公示链接
        //内容-1.公示issue
        content.append("<h3>本周" + versionNumSub + "版本，详情请见issue:</h3>");
        if (StringUtils.isNotBlank(reviewInfoModel.getPublicityIssueAddress())) {
            content.append("<p>" + reviewInfoModel.getPublicityIssueAddress() + "</p>");
        }

        // 2.cve列表
        if (CollectionUtils.isNotEmpty(cveModelList)) {
            // 按评分降序排序，评分大于等于7加粗
            sortByScoreDesc(cveModelList);
            // 表格标题
            content.append("<h3>CVE列表：</h3>");
            content.append(
                "<table style=\"width: auto; overflow-x: scroll; font-size: 14px;\" border=\"1\" cellspacing=\"0\">");
            content.append(
                "<tr bgcolor = \"#FFCA28\" align=\"center\">" + "<th><b>ISSUE</b></th>" + "<th><b>CVE</b></th>"
                    + "<th><b>仓库</b></th>" + "<th><b>SCORE</b></th>" + "</tr>");
            for (CveAndBugfixModel cveAndBugfixModel : cveModelList) {
                String scoreHtml;
                Boolean boldStatus = cveAndBugfixModel.getBoldStatus();
                if (boldStatus == null || !boldStatus) {
                    scoreHtml = ">" + cveAndBugfixModel.getScore();
                } else {
                    scoreHtml = "><font color=\"red\"><b>" + cveAndBugfixModel.getScore() + "</b></font>";
                }

                content.append(
                    "<tr bgcolor = \"#FFFFFF\" align=\"center\">" + "<td><a href = " + cveAndBugfixModel.getIssueUrl()
                        + ">" + cveAndBugfixModel.getIssueId() + "</a></td>" + "<td>"
                        + cveAndBugfixModel.getIssueTitle() + "</td>" + "<td>" + cveAndBugfixModel.getSoftware()
                        + "</td>" + "<td" + scoreHtml + "</td>" + "</tr>");
            }
            content.append("</table>");
        }
        // 3.bugfix列表
        if (CollectionUtils.isNotEmpty(bugfixModelList)) {
            content.append("<h3>Bugfix列表：</h3>");
            content.append(
                "<table style=\"width: auto; overflow-x: scroll; font-size: 14px;\" border=\"1\" cellspacing=\"0\">");
            content.append(
                "<tr bgcolor = \"#FFCA28\" align=\"center\">" + "<th><b>ISSUE</b></th>" + "<th><b>Bugfix</b></th>"
                    + "<th><b>仓库</b></th>" + "</tr>");
            for (CveAndBugfixModel cveAndBugfixModel : bugfixModelList) {
                content.append(
                    "<tr bgcolor = \"#FFFFFF\" align=\"center\">" + "<td><a href = " + cveAndBugfixModel.getIssueUrl()
                        + ">" + cveAndBugfixModel.getIssueId() + "</a></td>" + "<td>"
                        + cveAndBugfixModel.getIssueTitle() + "</td>" + "<td>" + cveAndBugfixModel.getSoftware()
                        + "</td>" + "</tr>");
            }
            content.append("</table>");
        }

        // 4.版本编译构建信息查询链接：
        JenkinsJobConfig jenkinsJobConfigBuild = openEulerJenkinsOperation.queryJobConfigByJobName(
            "release-email-build-url-prefix");
        String prefixUrlBuild = jenkinsJobConfigBuild.getJenkinsUrl();
        JenkinsJobConfig jenkinsJobConfigEulermaker = openEulerJenkinsOperation.queryJobConfigByJobName(
            "release-email-eulermaker-url-prefix");
        String prefixUrlEulermaker = jenkinsJobConfigEulermaker.getJenkinsUrl();
        content.append("<h3>" + versionNumSub + "版本编译构建信息查询链接：</h3>");
        if ("openEuler-20.03-LTS-SP1".equals(versionNumSub) || "openEuler-22.03-LTS".equals(versionNumSub)) {
            String versionNum = versionNumSub.replace("-", ":");
            String url = prefixUrlBuild + "project/show/" + versionNum;
            String EpolUrl = prefixUrlBuild + "project/show/" + versionNum + ":Epol";
            content.append("<p><a href = " + url + ">" + url + "</a></p>");
            content.append("<p><a href = " + EpolUrl + ">" + EpolUrl + "</a></p>");
        } else {
            String everythingUrl = prefixUrlEulermaker + "project/overview?osProject=" + versionNumSub + ":everything";
            String epolUrl = prefixUrlEulermaker + "project/overview?osProject=" + versionNumSub + ":epol";
            content.append("<p><a href = " + everythingUrl + ">" + everythingUrl + "</a></p>");
            content.append("<p><a href = " + epolUrl + ">" + epolUrl + "</a></p>");
        }

        //5.版本发布链接
        JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName(
            "openeuler-transfer-test-email");
        String prefixUrl = jenkinsJobConfig.getJenkinsUrl();
        content.append("<h3>" + versionNumSub + " Update版本发布源链接：</h3>");
        String standardUrl = prefixUrl + versionNumSub + "/update/";
        String epolUrl = prefixUrl + versionNumSub + "/EPOL/update/";
        String dockerImgUrl = prefixUrl + versionNumSub + "/docker_img/update/";
        String trainUrl = prefixUrl + versionNumSub + "/EPOL/update/multi_version/OpenStack/Train/";
        String wallabyUrl = prefixUrl + versionNumSub + "/EPOL/update/multi_version/OpenStack/Wallaby/";
        String hotpatchUrl = prefixUrl + versionNumSub + "/hotpatch_update/";

        // 根据不同版本处理 URL 拼接
        content.append("<p><a href = " + standardUrl + ">" + standardUrl + "</a></p>");
        content.append("<p><a href = " + epolUrl + ">" + epolUrl + "</a></p>");
        content.append("<p><a href = " + dockerImgUrl + ">" + dockerImgUrl + "</a></p>");
        if ("openEuler-22.03-LTS".equals(versionNumSub) || "openEuler-22.03-LTS-SP1".equals(versionNumSub)) {
            content.append("<p><a href = " + trainUrl + ">" + trainUrl + "</a></p>");
            content.append("<p><a href = " + wallabyUrl + ">" + wallabyUrl + "</a></p>");
        } else if ("openEuler-22.03-LTS-SP2".equals(versionNumSub)) {
            content.append("<p><a href = " + hotpatchUrl + ">" + hotpatchUrl + "</a></p>");
            content.append("<p><a href = " + trainUrl + ">" + trainUrl + "</a></p>");
            content.append("<p><a href = " + wallabyUrl + ">" + wallabyUrl + "</a></p>");
        }

        // 6.openEuler CVE及安全公告公示链接
        JenkinsJobConfig jenkinsJobConfigCve = openEulerJenkinsOperation.queryJobConfigByJobName(
            "release-email-url-prefix");
        String prefixUrlCve = jenkinsJobConfigCve.getJenkinsUrl();
        content.append("<h3>openEuler CVE 及安全公告公示链接：</h3>");
        String cveUrl = prefixUrlCve + "security/cve/";
        String bulletinUrl = prefixUrlCve + "zh/security/safety-bulletin/";
        String cvrfUrl = prefixUrlCve + "security/data/cvrf/";
        content.append("<p><a href = " + cveUrl + ">" + cveUrl + "</a></p>");
        content.append("<p><a href = " + bulletinUrl + ">" + bulletinUrl + "</a></p>");
        content.append("<p><a href = " + cvrfUrl + ">" + cvrfUrl + "</a></p>");
        if ("openEuler-20.03-LTS-SP4".equals(versionNumSub) || "openEuler-22.03-LTS-SP2".equals(versionNumSub)) {
            String hotpatchCvrfUrl = prefixUrlCve + "security/data/hotpatch_cvrf/";
            content.append("<p><a href = " + hotpatchCvrfUrl + ">" + hotpatchCvrfUrl + "</a></p>");
        }

        // 7.版本待修复问题清单
        String problemTable = this.getProblemTableString(versionNumSub);
        if (StringUtils.isNotBlank(problemTable)) {
            content.append("<h3>" + versionNumSub + " update版本待修复问题清单(任务ID标注红色的问题单优先级高):</h3>");
            content.append(problemTable);
        }
        return content.toString();
    }

    /**
     * update发布流程-发送发布邮件
     *
     * @param transferTestEmailModel 发送邮件参数
     * @param userId 用户ID
     * @return MultiResponse
     */
    @HeaderTokenApi(headerName = "Sendreleaseemail-Header", returnCode = 400, returnMessage = "请阅读并同意《免责声明》")
    @Override
    public MultiResponse sendReleaseEmail(TransferTestEmailModel transferTestEmailModel, String userId) {
        JSONObject jsonObject = JSON.parseObject(releaseEmailCount);
        String countString = jsonObject.getString("release");
        int count = Integer.parseInt(countString);
        if (!CollectionUtils.isEmpty(transferTestEmailModel.getRecipientList())) {
            List<String> recipientList = transferTestEmailModel.getRecipientList();
            Set<String> recipientSet = new HashSet<>(recipientList);
            transferTestEmailModel.setRecipientList(new ArrayList<>(recipientSet));
            if (recipientSet.size() > count) {
                return new MultiResponse().message("收件人列表不能超过" + count + "个").code(400);
            }
        } else {
            return new MultiResponse().message("收件人不能为空").code(400);
        }
        if (!CollectionUtils.isEmpty(transferTestEmailModel.getCarBonCopyList())) {
            List<String> carBonCopyList = transferTestEmailModel.getCarBonCopyList();
            Set<String> carBonCopySet = new HashSet<>(carBonCopyList);
            transferTestEmailModel.setCarBonCopyList(new ArrayList<>(carBonCopySet));
            if (carBonCopySet.size() > count) {
                return new MultiResponse().message("抄送人列表不能超过" + count + "个").code(400);
            }
        }
        //邮箱格式校验
        List<String> emailAddressList = new ArrayList<>();
        Optional.ofNullable(transferTestEmailModel.getRecipientList()).ifPresent(emailAddressList::addAll);
        Optional.ofNullable(transferTestEmailModel.getCarBonCopyList()).ifPresent(emailAddressList::addAll);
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
        List<String> reviewIdList = Arrays.stream(transferTestEmailModel.getReviewId().split(",")).toList();
        if (reviewIdList.size() > 10) {
            return new MultiResponse().code(400).message("评审单数据量过大，请减少勾选");
        }
        String content = "已阅读并同意《免责声明》，并发送发布邮件";
        for (String reviewIdString : reviewIdList) {
            ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewIdString);
            if (!userId.equals(reviewInfo.getCreatorId())) {
                return new MultiResponse().code(400)
                    .message(reviewInfo.getVersionNum() + "Modification failed, no permission");
            }
        }

        // 从Spring容器中获取bean对象
        PlatformreleaseDelegateImpl platformreleaseDelegate = applicationContext.getBean(
            PlatformreleaseDelegateImpl.class);
        MultiResponse multiResponse = platformreleaseDelegate.sendReleaseEmailAsync(reviewIdList,
            transferTestEmailModel, content, userId);
        if (!ObjectUtils.isEmpty(multiResponse)) {
            return multiResponse;
        }

        return new MultiResponse().code(200).message("success");
    }

    @RequestLimiter(timeRangeKey = "releaseTimeRange", limitKey = "releaseLimit")
    public MultiResponse sendReleaseEmailAsync(List<String> reviewIdList, TransferTestEmailModel transferTestEmailModel,
        String content, String userId) {
        CompletableFuture.runAsync(() -> {
            try {
                //获取邮件内容
                List<ReviewInfoModel> reviewInfoList = new ArrayList<>();
                for (String reviewIdString : reviewIdList) {
                    ReviewInfoModel reviewInfoModel = publishReviewOperation.queryReviewInfoByReviewId(reviewIdString);
                    if (ObjectUtils.isEmpty(reviewInfoModel)) {
                        throw new BusinessException("reviewId is empty", 400);
                    }
                    reviewInfoList.add(reviewInfoModel);
                    // 保存操作记录
                    StringBuilder contentBuilder = new StringBuilder();
                    contentBuilder.append(content);
                    if (!CollectionUtils.isEmpty(transferTestEmailModel.getRecipientList())) {
                        List<String> recipientList = transferTestEmailModel.getRecipientList();
                        List<String> recipientAnonymousList = new ArrayList<>();
                        for (String recipient : recipientList) {
                            recipientAnonymousList.add(maskEmail(recipient));
                        }
                        contentBuilder.append("，收件人：").append(String.join(",", recipientAnonymousList));
                    }
                    if (!CollectionUtils.isEmpty(transferTestEmailModel.getCarBonCopyList())) {
                        List<String> carBonCopyList = transferTestEmailModel.getCarBonCopyList();
                        List<String> carBonCopyAnonymousList = new ArrayList<>();
                        for (String carBonCopy : carBonCopyList) {
                            carBonCopyAnonymousList.add(maskEmail(carBonCopy));
                        }
                        contentBuilder.append("，抄送人：").append(String.join(",", carBonCopyAnonymousList));
                    }
                    publishreviewDelegateImpl.saveReviewHistory(reviewIdString, contentBuilder.toString(), userId,
                        JobStatus.EXECUTE_SUCCESS);
                }
                EmailBO emailVo = this.getReleaseEmailBO(transferTestEmailModel.getReviewId(), reviewInfoList);
                emailVo.setContent(emailVo.getContent());//邮件内容
                List<String> recipientList = transferTestEmailModel.getRecipientList();//收件人地址
                if (CollectionUtils.isEmpty(recipientList)) {
                    throw new BusinessException("recipientList is empty", 400);
                }
                emailVo.setRecipientTo(recipientList);
                platformReleaseOperation.insertEmailAddress(recipientList, "recipient", "update");//修改收件人地址
                List<String> carBonCopyList = transferTestEmailModel.getCarBonCopyList();//抄送人地址
                if (!CollectionUtils.isEmpty(carBonCopyList)) {
                    emailVo.setRecipientCc(carBonCopyList);
                    platformReleaseOperation.insertEmailAddress(carBonCopyList, "carBonCopy", "update");//修改抄送人地址
                } else {
                    emailVo.setRecipientCc(null);
                    platformReleaseOperation.removeEmailAddress("carBonCopy", "update");//删除抄送人地址
                }
                //获取发件人信息
                this.setAccountInfo(emailVo);
                EmailUtil.sendEmailCustomUser(emailVo);

                //新增邮件发送历史
                TransferTestEmailHistoryModel emailHistoryModel = new TransferTestEmailHistoryModel();
                emailHistoryModel.setReviewId(transferTestEmailModel.getReviewId());
                emailHistoryModel.setTitle(emailVo.getTitle());
                emailHistoryModel.setContent(emailVo.getContent().toString());
                emailHistoryModel.setRecipientList(String.join(",", emailVo.getRecipientTo()));
                emailHistoryModel.setCarBonCopyList(String.join(",", emailVo.getRecipientCc()));
                platformReleaseOperation.insertTransferTestEmailHistory(emailHistoryModel);
            } catch (Exception e) {
                log.error(e.getMessage());
            }
        });
        return null;
    }
}