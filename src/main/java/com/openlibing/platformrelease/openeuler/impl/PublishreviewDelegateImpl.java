package com.openlibing.platformrelease.openeuler.impl;

import com.alibaba.fastjson2.JSON;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.openlibing.common.security.security.SecurityUtil;
import com.openlibing.platformrelease.common.exception.BusinessException;
import com.openlibing.platformrelease.common.utils.*;
import com.openlibing.platformrelease.openeuler.delegate.PublishreviewDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.*;
import com.openlibing.platformrelease.openeuler.entity.po.GiteeRepoPermissionPO;
import com.openlibing.platformrelease.openeuler.entity.po.PublishConfig;
import com.openlibing.platformrelease.openeuler.entity.po.ReleaseVersionInfoPO;
import com.openlibing.platformrelease.openeuler.entity.vo.ReviewTaskToWorkingPlatformVo;
import com.openlibing.platformrelease.openeuler.enums.JobStatus;
import com.openlibing.platformrelease.openeuler.enums.PublishReviewCollectionName;
import com.openlibing.platformrelease.openeuler.enums.SundryConstantName;
import com.openlibing.platformrelease.openeuler.enums.YesOrNoEnum;
import com.openlibing.platformrelease.openeuler.operation.GiteeRepoOperation;
import com.openlibing.platformrelease.openeuler.operation.OpenEulerJenkinsOperation;
import com.openlibing.platformrelease.openeuler.operation.PublishReviewOperation;
import com.openlibing.platformrelease.openeuler.operation.ReleaseConfigurationOperation;
import lombok.extern.log4j.Log4j2;
import okhttp3.Response;
import org.apache.commons.collections4.map.HashedMap;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.safety.Safelist;
import org.springframework.beans.BeanUtils;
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
import java.util.stream.Collectors;

/**
 * 发布评审相关
 *
 * @author chentao
 * @since 2022/4/26 20:00
 */
@Log4j2
@Component
public class PublishreviewDelegateImpl implements PublishreviewDelegate {

    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private PublishReviewOperation publishReviewOperation;

    @Autowired
    private GiteeRepoOperation giteeRepoOperation;

    @Autowired
    private OpenEulerJenkinsOperation openEulerJenkinsOperation;

    @Autowired
    private OpeneulerjenkinsDelegateImpl openeulerjenkinsDelegateImpl;

    @Autowired
    private ReleaseConfigurationOperation releaseConfigurationOperation;

    @Autowired
    private PlatformreleaseDelegateImpl platformreleaseDelegateImpl;

    @Value("${openeuler.release.update.platform}")
    private String updatePlatform;

    @Value("${openlibing.ci.gitcode.token}")
    private String openlibingCIGitCodeToken;

    @Value("${openlibing.bot.gitee.token}")
    private String openlibingBotGiteeToken;

    @Value("${security.part1}")
    private String part1;

    /**
     * 评审领域-查询
     *
     * @param projectId 项目id
     * @return 评审领域
     */
    @Override
    public MultiResponse getPublishReviewField(String projectId) {
        return new MultiResponse().result(publishReviewOperation.getFieldByProjectId(projectId))
                .message("success").code(200);
    }

    /**
     * 评审领域-新增
     *
     * @param fieldModel
     * @return
     */
    @Override
    public MultiResponse addPublishReviewField(ReviewFieldWriteModel fieldModel) {
        ReviewFieldWriteModel reviewFieldWriteModel = publishReviewOperation.addField(fieldModel);
        return new MultiResponse().result(reviewFieldWriteModel.getId()).code(200).message("success");
    }

    /**
     * 评审领域-修改
     *
     * @param fieldModel 评审领域
     * @return ID
     */
    @Override
    public MultiResponse modifyPublishReviewField(ReviewFieldWriteModel fieldModel) {
        publishReviewOperation.modifyField(fieldModel);
        return new MultiResponse().message("success").code(200).result(fieldModel.getId());
    }

    /**
     * 评审领域-删除
     *
     * @param fieldId 领域id
     * @return ID
     */
    @Override
    public MultiResponse deletePublishReviewField(String fieldId) {
        publishReviewOperation.deleteField(fieldId);
        return new MultiResponse().message("success").code(200).result(fieldId);
    }

    /**
     * 评审项-查询
     *
     * @param queryInfo 查询条件
     * @return 评审项
     */
    @Override
    public MultiResponse getPublishReviewFieldItems(ReviewFieldItemWriteModel queryInfo) {
        Criteria criteria = new Criteria();
        if (queryInfo != null) {
            criteria.and("fieldId").is(queryInfo.getFieldId());
            criteria.and("deleted").ne(1);
        }
        if (queryInfo != null && StringUtils.isNotBlank(queryInfo.getContent())) {
            criteria.and("content").regex(RegexUtils.escapeRegExp(queryInfo.getContent()), "i");
        }
        Query query = Query.query(criteria);
        query.with(Sort.by(Sort.Direction.DESC, "_id"));
        long totalNumber = publishReviewOperation.queryReviewFieldItemTotalNum(query);
        if (queryInfo != null && queryInfo.getCurrentPage() != null && queryInfo.getPageSize() != null) {
            query.skip((queryInfo.getCurrentPage() - 1) * queryInfo.getPageSize()).limit(queryInfo.getPageSize());
        }
        List<ReviewFieldItemWriteModel> reviewFieldItemWrites = publishReviewOperation.queryReviewFieldItems(query);
        Map<String, Object> result = new HashedMap<>();
        result.put("reviewFieldItems", reviewFieldItemWrites);
        result.put("totalNumber", totalNumber);
        return new MultiResponse().result(result).message("success").code(200);
    }

    /**
     * 评审项-新增
     *
     * @param itemModel 领域评审项信息
     * @return ID
     */
    @Override
    public MultiResponse addPublishReviewFieldItem(ReviewFieldItemWriteModel itemModel) {
        // 校验版本类型
        if (!validateVersionType(itemModel.getVersionType())) {
            return new MultiResponse().code(400).message("version type not support");
        }
        ReviewFieldItemWriteModel reviewFieldItemWriteModel = publishReviewOperation.addFieldItem(itemModel);
        return new MultiResponse().result(reviewFieldItemWriteModel.getId()).code(200).message("success");
    }

    public static boolean validateVersionType(List<String> versionType) {
        for (String str : versionType) {
            if (!("补丁".equals(str) || "完整".equals(str))) {
                return false;
            }
        }
        return true;
    }

    /**
     * 评审项-修改
     *
     * @param itemModel 评审项
     * @return ID
     */
    @Override
    public MultiResponse modifyPublishReviewFieldItem(ReviewFieldItemWriteModel itemModel) {
        publishReviewOperation.modifyFieldItem(itemModel);
        return new MultiResponse().result(itemModel.getId()).message("success").code(200);
    }

    /**
     * 评审项-删除
     *
     * @param fieldItemId 评审项id
     * @return ID
     */
    @Override
    public MultiResponse deleteFieldItem(String fieldItemId) {
        publishReviewOperation.deleteFieldItemByFieldItemId(fieldItemId);
        return new MultiResponse().result(fieldItemId).message("success").code(200);
    }

    /**
     * update软件发布-列表
     *
     * @param userId 用户ID
     * @param queryInfo 列表参数
     * @return 列表
     */
    @Override
    public MultiResponse getReviews(String userId, ReviewInfoModel queryInfo) {
        try {
            Criteria criteria = new Criteria();
            criteria.and("deleted").ne(1);
            criteria.and("projectId").is(queryInfo.getProjectId());
            // 根据版本号模糊查询
            if (StringUtils.isNotBlank(queryInfo.getVersionNum())) {
                criteria.and("versionNum").regex(RegexUtils.escapeRegExp(queryInfo.getVersionNum()), "i");
            }
            if (StringUtils.isNotBlank(queryInfo.getStatus())) {
                criteria.and("status").is(queryInfo.getStatus());
            }
            // mainReviewer不为空表示我的评审单筛选，查询当前账户为创建人、评审专家、主评审人、签发人的评审单
            String currentId = queryInfo.getMainReviewer();
            if (StringUtils.isNotBlank(currentId)) {
                // 请求参数中不能出现userId，userId统一由网关从token中解析后重写请求放入
                currentId = userId;
                List<String> reviewIds = new ArrayList<>();
                // 当前账户为创建人
                reviewIds.addAll(publishReviewOperation.queryReviewIdsByCreatorId(currentId));
                // 当前账户为评审专家
                reviewIds.addAll(publishReviewOperation.queryReviewIdsByReviewer(currentId));
                // 当前账户为主评审人
                reviewIds.addAll(publishReviewOperation.queryReviewIdsByMainReviewer(currentId));
                // 当前账户为签发人
                reviewIds.addAll(publishReviewOperation.queryReviewIdsByDecisionMaker(currentId));
                criteria.and("_id").in(reviewIds.stream().distinct().collect(Collectors.toList()));
            }
            Query query = new Query().with(Sort.by(Sort.Direction.DESC, "createTime"));
            query.addCriteria(criteria);
            long totalNumber = publishReviewOperation.queryReviewTotalNum(query);
            // 分页信息
            int skipCount = (queryInfo.getCurrentPage() - 1) * queryInfo.getPageSize();
            query.skip(skipCount).limit(queryInfo.getPageSize());
            List<ReviewInfoModel> reviewInfos = publishReviewOperation.queryReviewInfos(query);
            Map<String, Object> result = new HashedMap<>();
            result.put("totalNumber", totalNumber);
            result.put("reviews", reviewInfos);
            return new MultiResponse().result(result).message("success").code(200);
        } catch (Exception e) {
            return new MultiResponse().code(500).message("查询失败");
        }
    }

    /**
     *  update软件发布-详情
     *
     * @param reviewId 评审单id
     * @param userId 用户ID
     * @return 详情
     */
    @Override
    public MultiResponse getReviewByReviewId(String reviewId, String userId) {
        ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
        ReviewItemModel reviewItem = openeulerjenkinsDelegateImpl.getReviewByReviewId(reviewInfo);
        // 发布评审领域信息
        reviewItem.setReviewFields(queryReviewFields(reviewId));
        return new MultiResponse().result(reviewItem).message("success").code(200);
    }

    /**
     * 查询评审领域
     *
     * @param reviewId 评审单id
     * @return List<ReviewFieldInReviewModel>
     */
    public List<ReviewFieldInReviewModel> queryReviewFields(String reviewId) {
        List<ReviewFieldInReviewItemModel> itemsInReviews = publishReviewOperation.queryReviewFieldItems(reviewId);
        Map<String, List<ReviewFieldInReviewItemModel>> resultMap = itemsInReviews.stream()
                .collect(Collectors.groupingBy(ReviewFieldInReviewItemModel::getFieldId));
        List<ReviewFieldInReviewModel> reviewFieldInReviews = new ArrayList<>();
        for (Map.Entry<String, List<ReviewFieldInReviewItemModel>> entry : resultMap.entrySet()) {
            ReviewFieldWriteModel reviewField = publishReviewOperation.getFieldByFieldId(entry.getKey());
            if (reviewField == null) {
                continue;
            }
            List<ReviewFieldInReviewItemModel> reviewFieldInReviewItems = entry.getValue();
            List<ReviewCommentModel> reviewCommentModels = publishReviewOperation.queryReviewCommentByReviewId(reviewId);
            Map<String, List<ReviewCommentModel>> fieldItemMap = reviewCommentModels.stream()
                    .collect(Collectors.groupingBy(ReviewCommentModel::getFieldItemId));
            for (ReviewFieldInReviewItemModel reviewFieldInReviewItem : reviewFieldInReviewItems) {
                reviewFieldInReviewItem.setComment(fieldItemMap.get(reviewFieldInReviewItem.getFieldItemId()));
            }
            ReviewFieldInReviewModel reviewFieldInReview = new ReviewFieldInReviewModel();
            reviewField.setReviewers(reviewFieldInReviewItems.get(0).getReviewers());
            reviewFieldInReview.setField(reviewField);
            reviewFieldInReview.setItems(reviewFieldInReviewItems);
            reviewFieldInReviews.add(reviewFieldInReview);
        }
        return reviewFieldInReviews;
    }

    /**
     * update软件发布-新增
     *
     * @param reviewItemModel 评审单详细信息
     * @return MultiResponse
     */
    @Override
    public MultiResponse addReview(ReviewItemModel reviewItemModel, String userId) {
        try {
            String versionNum = reviewItemModel.getReviewInfo().getVersionNum();
            List<String> versionNumList = Arrays.stream(versionNum.split(","))
                    .toList();
            List<String> errorVersionNumList = new ArrayList<>();
            List<ReviewItemModel> itemModelList = new ArrayList<>();
            for (String versionNumString : versionNumList) {
                if (!validateFormat(versionNumString)) {
                    errorVersionNumList.add(versionNumString);
                }
                ReviewItemModel reviewItemModelNew = new ReviewItemModel();
                BeanUtils.copyProperties(reviewItemModel, reviewItemModelNew);
                ReviewInfoModel reviewInfoModelNew = new ReviewInfoModel();
                BeanUtils.copyProperties(reviewItemModel.getReviewInfo(), reviewInfoModelNew);
                reviewInfoModelNew.setVersionNum(versionNumString);
                reviewItemModelNew.setReviewInfo(reviewInfoModelNew);
                itemModelList.add(reviewItemModelNew);
            }
            if (!errorVersionNumList.isEmpty()) {
                return new MultiResponse().code(400).message("版本号格式错误：" + String.join(",", errorVersionNumList));
            }
            List<String> reviewIds = new ArrayList<>();
            for (ReviewItemModel itemModel : itemModelList) {
                validateAddReview(itemModel);
                itemModel.getReviewInfo().setCreatorId(userId);
                ReviewInfoModel reviewInfoModel = itemModel.getReviewInfo();
                String[] parts = reviewInfoModel.getVersionNum().split("_");
                String versionNumSub = parts[0];
                String updateDateName = parts[1];
                reviewInfoModel.setVersionNumSub(versionNumSub);
                reviewInfoModel.setUpdateDateName(updateDateName);
                ReleaseVersionInfoPO releaseVersionInfoPO = releaseConfigurationOperation.queryReleaseVersionById(versionNumSub);
                if (!ObjectUtils.isEmpty(releaseVersionInfoPO) && YesOrNoEnum.YES.getCode().equals(releaseVersionInfoPO.getHasTag())) {
                    reviewInfoModel.setHasTag(YesOrNoEnum.YES.getCode());
                } else {
                    reviewInfoModel.setHasTag(YesOrNoEnum.NO.getCode());
                }
                // 保存评审单信息
                String reviewId = saveReviewInfo(reviewInfoModel);
                reviewIds.add(reviewId);
                String projectId = reviewInfoModel.getProjectId();
                // 保存评审领域
                saveReviewFields(itemModel.getReviewFields(), reviewInfoModel);
                // 保存评审单操作历史记录
                saveReviewHistory(reviewInfoModel.getId(), "新建评审单",
                        reviewInfoModel.getCreatorId(), JobStatus.EXECUTE_SUCCESS);
                // 初始化jenkins job执行状态
                openeulerjenkinsDelegateImpl.initJenkinsJobExecStatus(reviewInfoModel.getId());
                //创建公示issue链接
                this.creatIssue(reviewInfoModel.getId(), projectId, reviewInfoModel.getVersionNum());
            }

            return new MultiResponse().code(200).result(reviewIds);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    public boolean validateFormat(String versionNum) {
        // 校验版本号格式
        try {
            String[] parts = versionNum.split("_");
            String versionNumUpdate = parts[1];
            String datePart = versionNumUpdate.substring("update".length());
            // 尝试解析字符串为 LocalDate 对象
            LocalDate.parse(datePart, DateTimeFormatter.BASIC_ISO_DATE);
            return true; // 格式有效
        } catch (Exception e) {
            return false; // 格式无效
        }
    }

    /**
     * 校验新增发布评审单
     *
     * @param reviewItemModel 发布评审单信息
     * @throws BusinessException 异常信息
     */
    private void validateAddReview(ReviewItemModel reviewItemModel) throws BusinessException {
        ReviewInfoModel reviewInfo = reviewItemModel.getReviewInfo();
        if (reviewInfo == null) {
            throw new BusinessException("Review is null.", 400);
        }
        // 校验记录是否已经存在
        verifyIsExist(reviewInfo);

        List<ReviewFieldInReviewModel> reviewFields = reviewItemModel.getReviewFields();
        if (!CollectionUtils.isEmpty(reviewFields)) {
            for (ReviewFieldInReviewModel reviewField : reviewFields) {
                ReviewFieldWriteModel field = reviewField.getField();
                if (field == null || CollectionUtils.isEmpty(field.getReviewers())
                        || StringUtils.isEmpty(field.getId())) {
                    throw new BusinessException("Review field validate fail.", 400);
                }
                ReviewFieldWriteModel fieldByFieldId = publishReviewOperation.getFieldByFieldId(field.getId());
                if (ObjectUtils.isEmpty(fieldByFieldId)) {
                    throw new BusinessException("Review field validate fail.", 400);
                }
                List<ReviewFieldInReviewItemModel> items = reviewField.getItems();
                for (ReviewFieldInReviewItemModel item : items) {
                    ReviewFieldItemWriteModel fieldItemWriteModel = publishReviewOperation.queryReviewFieldItemId(item.getFieldItemId());
                    if (ObjectUtils.isEmpty(fieldItemWriteModel)) {
                        throw new BusinessException("Review field validate fail.", 400);
                    }
                }
            }
        } else {
            // 线下评审无领域
            if (!reviewInfo.getReviewType().equals(PublishReviewCollectionName.REVIEW_TYPE_OFFLINE)) {
                throw new BusinessException("Review field validate fail.", 400);
            }
        }
    }

    public void verifyIsExist(ReviewInfoModel reviewInfo) throws BusinessException {

        Criteria criteria = new Criteria();
        criteria.and("versionNum").is(reviewInfo.getVersionNum());
        //修改时校验重复排除当前ID
        if (StringUtils.isNotBlank(reviewInfo.getId())) {
            criteria.and("_id").ne(reviewInfo.getId());
        }
        List<ReviewInfoModel> reviews = publishReviewOperation.getReviews(criteria);
        if (!reviews.isEmpty()) {
            throw new BusinessException("Record already exists", 400);
        }
    }


    /**
     * 保存评审单信息
     *
     * @param reviewInfo 评审单信息
     */
    private String saveReviewInfo(ReviewInfoModel reviewInfo) {
        // 富文本防御xss攻击
        defenseXss(reviewInfo);
        reviewInfo.createTime(dateFormat.format(new Date()));
        reviewInfo.setDeleted(0);
        reviewInfo.setStatus("评审中");
        GiteeRepoPermissionPO creatorInfo = giteeRepoOperation.findGiteeById(reviewInfo.getCreatorId()).get(0);
        reviewInfo.setCreatorName(creatorInfo.getUserName());
        reviewInfo.setMainReviewer(reviewInfo.getDecisionMaker());
        reviewInfo.setId(publishReviewOperation.saveReviewInfo(reviewInfo).getId());
        return reviewInfo.getId();
    }

    /**
     * 富文本防御xss攻击
     *
     * @param reviewInfo 评审单信息
     */
    private void defenseXss(ReviewInfoModel reviewInfo) {
        String richText = reviewInfo.getRichText();
        // 对文本转义
        Safelist safelist = DefenseXssUtil.getSafeList();
        richText = DefenseXssUtil.htmlStr(richText, safelist);
        reviewInfo.setRichText(richText);
    }

    /**
     * 保存评审领域
     *
     * @param reviewFields    评审领域
     * @param reviewInfoModel 评审详情
     */
    private void saveReviewFields(List<ReviewFieldInReviewModel> reviewFields, ReviewInfoModel reviewInfoModel) {
        if (CollectionUtils.isEmpty(reviewFields)) {
            return;
        }
        for (ReviewFieldInReviewModel reviewField : reviewFields) {
            ReviewFieldWriteModel reviewFieldWrite = reviewField.getField();
            List<ReviewFieldInReviewItemModel> reviewFieldInReviewItems = reviewField.getItems();
            if (CollectionUtils.isEmpty(reviewFieldInReviewItems)) {
                continue;
            }
            String projectId = reviewInfoModel.getProjectId();
            List<String> reviewers = reviewFieldWrite.getReviewers();
            for (ReviewFieldInReviewItemModel item : reviewFieldInReviewItems) {
                item.setReviewId(reviewInfoModel.getId());
                item.setFieldId(reviewFieldWrite.getId());
                item.setReviewers(reviewers);
                item.setCreateTime(reviewInfoModel.getCreateTime());
                item.setStatus("00");
                item.setId(null);
                item.setId(publishReviewOperation.saveReviewFieldInReviewItem(item).getId());
                // 保存评审专家意见集合
                saveReviewComment(reviewInfoModel.getId(), reviewers, projectId, item.getFieldItemId());
            }
        }
    }

    /**
     * 添加评审单时，保存评审内容列表
     *
     * @param reviewId    评审单id
     * @param reviewers   评审专家id集合
     * @param projectId   社区名
     * @param fieldItemId 评审项id
     */
    private void saveReviewComment(String reviewId, List<String> reviewers, String projectId, String fieldItemId) {
        for (String reviewer : reviewers) {
            ReviewCommentModel reviewCommentModel = new ReviewCommentModel();
            reviewCommentModel.setReviewId(reviewId);
            reviewCommentModel.setFieldItemId(fieldItemId);
            reviewCommentModel.setUserId(reviewer);
            List<GiteeRepoPermissionPO> giteeUsers = giteeRepoOperation.findGiteeById(reviewer);
            reviewCommentModel.setUserName(giteeUsers.get(0).getUserName());
            reviewCommentModel.setStatus("00");
            publishReviewOperation.saveReviewComment(reviewCommentModel);
        }
    }

    /**
     * 保存评审单操作历史记录
     *
     * @param reviewId  评审单id
     * @param content   操作详情
     * @param operateId 操作者
     * @param status    操作结果
     */
    public void saveReviewHistory(String reviewId, String content, String operateId, String status) {
        ReviewHistoryModel reviewHistoryModel = new ReviewHistoryModel();
        reviewHistoryModel.setOperateId(operateId);
        reviewHistoryModel.setOperateTime(dateFormat.format(new Date()));
        reviewHistoryModel.setContent(content);
        reviewHistoryModel.setReviewId(reviewId);
        reviewHistoryModel.setStatus(status);
        publishReviewOperation.saveReviewHistory(reviewHistoryModel);
    }

    /**
     * 创建发布issue
     *
     * @param reviewId       评审单id
     * @param projectName    项目名
     * @param versionNum     版本号
     */
    public void creatIssue(String reviewId, String projectName, String versionNum) throws BusinessException {
        try {
            PublishConfig publishConfig = openEulerJenkinsOperation.queryPublishConfigByProjectId(projectName);
            String publicityIssueOwner = publishConfig.getPublicityIssueOwner();
            String publicityIssueRepo = publishConfig.getPublicityIssueRepo();
            String accessToken = null;
            String url = null;
            Map<String, Object> requestBodyMap = new HashMap<>();
            if (SundryConstantName.GITEE_KEY.equals(updatePlatform)) {
                accessToken = SecurityUtil.decrypt(openlibingBotGiteeToken, part1);
                requestBodyMap.put("access_token", accessToken);
                requestBodyMap.put("labels", "sig/sig-release-mana");
                url = GitPlatformUtil.getGitPlatformAddress(SundryConstantName.GITEE_KEY)
                    + "api/v5/repos/" + publicityIssueOwner + "/issues";
            } else {
                accessToken = SecurityUtil.decrypt(openlibingCIGitCodeToken, part1);
                url = GitPlatformUtil.getGitPlatformAddress(SundryConstantName.GITCODE_KEY)
                    + "api/v5/repos/" + publicityIssueOwner + "/issues" + "?access_token=" + accessToken;
            }

            requestBodyMap.put("repo", publicityIssueRepo);
            String title = versionNum + " release";
            requestBodyMap.put("title", title);
            StringBuilder body = new StringBuilder();
            body.append(this.getVersionTarget(versionNum))
                    .append("<br/>")
                    .append(this.getResponsiblePerson());
            requestBodyMap.put("body", body.toString());
            String requestBodyString = JSON.toJSONString(requestBodyMap);
            Response response = HttpRequestUtil.postResponse(url, requestBodyString);
            if (response.body() == null) {
                throw new BusinessException("请求异常", 400);
            }
            String responseString = response.body().string();
            JsonObject jsonObject = new Gson().fromJson(responseString, JsonObject.class);
            if (response.code() != 200) {
                String errorMessage = jsonObject.get("error_message").getAsString();
                throw new BusinessException("atomgit创建issue异常:" + errorMessage, 400);
            }
            // 提取 html_url 的值
            String issueHtmlUrl = jsonObject.get("html_url").getAsString();
            String replacedUrl = issueHtmlUrl.replace("gitcode", "atomgit");
            Query queryCheck = Query.query(Criteria.where("_id").is(reviewId));
            Update update = new Update();
            update.set("publicityIssueAddress", replacedUrl);
            publishReviewOperation.updateReviewInfo(queryCheck, update);
        } catch (IOException e) {
            log.error("创建Issue失败: ", e);
            throw new BusinessException(e.getMessage(), 400);
        } catch (BusinessException e) {
            log.error("创建Issue失败: ", e);
            throw new BusinessException(e.getErrorMessage(), 400);
        }
    }

    public String getVersionTarget(String versionNum) {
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
        // 格式化新日期为所需格式 "2024-07-03"
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String formattedDate = newDate.format(formatter) + " 12:00:00";

        StringBuilder versionTarget = new StringBuilder();
        versionTarget.append("版本目标: CVE、软件包引入升级和Bugfix修复").append("<br/>")
                .append("版本: ").append(versionNumSub).append("<br/>")
                .append("例行CVE冻结: ").append(formattedDate).append("<br/>")
                .append("代码冻结: ").append(formattedDate).append("<br/>")
                .append("需求收集截止到周三中午12点，（周三下午工程构建，周四上午生成转测repo；周四-周五测试验收；周五晚上发布）").append("<br/>")
                .append("issue收集评论规则（kernel除外）：").append("<br/>")
                .append("包名").append("<br/>")
                .append("issue: 必填，必须为转测软件包制品仓下的issue，issue所在仓库必须和包名称保持一致").append("<br/>")
                .append("pr:pr所在仓库必须和包名称保持一致").append("<br/>")
                .append("例如：").append("<br/>")
                .append("gazelle").append("<br/>")
                .append("issue:https://gitcode.com/src-openeuler/gazelle/issues/xxxx").append("<br/>")
                .append("pr:https://gitcode.com/src-openeuler/gazelle/pull/xxxx").append("<br/>");
        return versionTarget.toString();
    }

    public String getResponsiblePerson() {
        PublishConfig publishConfig = openEulerJenkinsOperation.queryPublishConfigByProjectId("openeuler");
        StringBuilder responsiblePerson = new StringBuilder();
        responsiblePerson .append("版本发布负责人").append("<br/>")
                .append("版本经理：").append(publishConfig.getIssueVersionManager()).append("<br/>")
                .append("开发人员：").append(publishConfig.getIssueDevelopers()).append("<br/>")
                .append("安全委员会：").append(publishConfig.getIssueSafetyCommittee()).append("<br/>")
                .append("测试人员：").append(publishConfig.getIssuesTesters()).append("<br/>");
        return responsiblePerson.toString();
    }

    /**
     * update软件发布-修改
     *
     * @param reviewItemModel 评审单详细信息
     * @param userId 用户ID
     * @return 评审单
     */
    @Override
    public MultiResponse modifyReview(ReviewItemModel reviewItemModel, String userId) {
        try {
            // 参数校验
            validateModifyReview(reviewItemModel, userId);
            ReviewInfoModel reviewInfoModel = reviewItemModel.getReviewInfo();
            reviewInfoModel.setUpdaterId(userId);
            String[] parts = reviewInfoModel.getVersionNum().split("_");
            String versionNumSub = parts[0];
            String updateDateName = parts[1];
            reviewInfoModel.setVersionNumSub(versionNumSub);
            reviewInfoModel.setUpdateDateName(updateDateName);
            // 富文本防御xss攻击
            defenseXss(reviewInfoModel);
            Query queryCheck = Query.query(Criteria.where("_id").is(reviewInfoModel.getId()));
            Update update = packageReviewUpdateInfo(reviewInfoModel);
            // 更新评审单信息
            publishReviewOperation.updateReviewInfo(queryCheck, update);
            // 更新评审领域
            updateReviewFields(reviewItemModel.getReviewFields(), reviewInfoModel);

            return new MultiResponse().message("success").code(200).result(reviewInfoModel.getId());
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 校验修改发布评审单
     *
     * @param reviewItemModel 发布评审单信息
     * @throws BusinessException 异常信息
     */
    private void validateModifyReview(ReviewItemModel reviewItemModel, String userId) throws BusinessException {
        ReviewInfoModel reviewInfo = reviewItemModel.getReviewInfo();
        if (reviewInfo == null || StringUtils.isEmpty(reviewInfo.getId())) {
            throw new BusinessException("Review is null.", 400);
        }
        // 校验修改人是否为评审单中人员
        validateUpdaterIdIsReviewer(reviewItemModel, userId);
        // 校验记录是否已经存在
        verifyIsExist(reviewInfo);

        if (!validateFormat(reviewInfo.getVersionNum())) {
            throw new BusinessException("版本号格式错误.", 400);
        }

        List<ReviewFieldInReviewModel> reviewFields = reviewItemModel.getReviewFields();
        if (!CollectionUtils.isEmpty(reviewFields)) {
            for (ReviewFieldInReviewModel reviewField : reviewFields) {
                ReviewFieldWriteModel field = reviewField.getField();
                if (field == null || CollectionUtils.isEmpty(field.getReviewers())
                        || StringUtils.isEmpty(field.getId())) {
                    throw new BusinessException("Review field validate fail.", 400);
                }
                ReviewFieldWriteModel fieldByFieldId = publishReviewOperation.getFieldByFieldId(field.getId());
                if (ObjectUtils.isEmpty(fieldByFieldId)) {
                    throw new BusinessException("Review field validate fail.", 400);
                }
                List<ReviewFieldInReviewItemModel> items = reviewField.getItems();
                for (ReviewFieldInReviewItemModel item : items) {
                    ReviewFieldItemWriteModel fieldItemWriteModel = publishReviewOperation.queryReviewFieldItemId(item.getFieldItemId());
                    if (ObjectUtils.isEmpty(fieldItemWriteModel)) {
                        throw new BusinessException("Review field validate fail.", 400);
                    }
                }
            }
        } else {
            // 线下评审无领域
            if (!reviewInfo.getReviewType().equals(PublishReviewCollectionName.REVIEW_TYPE_OFFLINE)) {
                throw new BusinessException("Review field validate fail.", 400);
            }
        }
    }

    /**
     * 校验修改人是否为评审单中人员
     *
     * @param reviewItemModel 修改信息
     * @param userId          用户id
     * @throws BusinessException 异常
     */
    private void validateUpdaterIdIsReviewer(ReviewItemModel reviewItemModel, String userId) throws BusinessException {
        ReviewInfoModel reviewInfo = reviewItemModel.getReviewInfo();
        List<String> idList = new ArrayList<String>();
        idList.add(reviewInfo.getCreatorId());
        idList.add(reviewInfo.getMainReviewer());
        idList.add(reviewInfo.getDecisionMaker());
        if (!idList.contains(userId)) {
            throw new BusinessException("Modification failed, no permission", 400);
        }
    }

    /**
     * 封装评审单更新信息
     *
     * @param reviewInfoModel 评审单信息
     * @return update 更新信息
     */
    private Update packageReviewUpdateInfo(ReviewInfoModel reviewInfoModel) {
        return Update.update("_id", reviewInfoModel.getId())
                .set("reviewType", reviewInfoModel.getReviewType())
                .set("versionType", reviewInfoModel.getVersionType())
                .set("richText", reviewInfoModel.getRichText())
                .set("status", reviewInfoModel.getStatus())
                .set("versionNum", reviewInfoModel.getVersionNum())
                .set("testReport", reviewInfoModel.getTestReport())
                .set("publishPath", reviewInfoModel.getPublishPath())
                .set("planIssue", reviewInfoModel.getPlanIssue())
                .set("mainReviewer", reviewInfoModel.getMainReviewer())
                .set("decisionMaker", reviewInfoModel.getDecisionMaker())
                .set("versionNumSub", reviewInfoModel.getVersionNumSub())
                .set("updateDateName", reviewInfoModel.getUpdateDateName());
    }

    /**
     * 修改评审领域
     *
     * @param reviewFields    评审领域
     * @param reviewInfoModel 评审详情
     */
    private void updateReviewFields(List<ReviewFieldInReviewModel> reviewFields, ReviewInfoModel reviewInfoModel) {
        if (CollectionUtils.isEmpty(reviewFields)) {
            return;
        }
        String reviewId = reviewInfoModel.getId();
        for (ReviewFieldInReviewModel reviewField : reviewFields) {
            ReviewFieldWriteModel reviewFieldWrite = reviewField.getField();
            List<ReviewFieldInReviewItemModel> reviewFieldInReviewItems = reviewField.getItems();
            if (CollectionUtils.isEmpty(reviewFieldInReviewItems)) {
                continue;
            }
            List<String> reviewers = reviewFieldWrite.getReviewers();
            for (ReviewFieldInReviewItemModel item : reviewFieldInReviewItems) {
                // 判断评审项是否为新增
                ReviewFieldInReviewItemModel fieldItemInDb =
                        publishReviewOperation.queryReviewFieldInReviewItems(reviewId, item.getFieldItemId());
                // 新增
                if (Objects.isNull(fieldItemInDb)) {
                    item.setReviewId(reviewId);
                    item.setFieldId(reviewFieldWrite.getId());
                    item.setReviewers(reviewers);
                    item.setCreateTime(reviewInfoModel.getCreateTime());
                    item.setStatus("00");
                    item.setId(publishReviewOperation.saveReviewFieldInReviewItem(item).getId());
                    // 保存评审专家意见集合
                    saveReviewComment(reviewId, reviewers, reviewInfoModel.getProjectId(), item.getFieldItemId());
                } else {
                    item.setReviewers(reviewers);
                    // 修改评审专家意见
                    updateReviewComment(reviewers, item.getComment(), reviewInfoModel);
                    List<ReviewCommentModel> reviewCommentModels =
                            publishReviewOperation.queryReviewCommentByFieldItemId(reviewId, item.getFieldItemId());
                    item.setStatus(judgeReviewStatus(reviewCommentModels));
                    publishReviewOperation.saveReviewFieldInReviewItem(item);
                }
            }
        }
    }



    /**
     * 根据各评审人的意见判断评审项的结果
     *
     * @param reviewComments 评审人的意见集合
     * @return 结果：00-评审中，01-通过，02-不通过，03-不涉及
     */
    public String judgeReviewStatus(List<ReviewCommentModel> reviewComments) {
        Set<String> statusSet = reviewComments.stream().map(ReviewCommentModel::getStatus).collect(Collectors.toSet());
        if (statusSet.contains(SundryConstantName.REVIEW_ITEMS_UNDER_REVIEW)) {
            return SundryConstantName.REVIEW_ITEMS_UNDER_REVIEW;
        }
        if (statusSet.contains(SundryConstantName.REVIEW_ITEMS_NOT_PASSED)) {
            return SundryConstantName.REVIEW_ITEMS_NOT_PASSED;
        }
        if (statusSet.contains(SundryConstantName.REVIEW_ITEMS_PASSED)) {
            return SundryConstantName.REVIEW_ITEMS_PASSED;
        }
        return SundryConstantName.REVIEW_ITEMS_NOT_INVOLVED;
    }

    /**
     * 修改评审单时，更新评审内容列表
     *
     * @param reviewers  评审专家id集合
     * @param comments   前端的评审内容列表
     * @param reviewInfo 评审单信息
     */
    private void updateReviewComment(List<String> reviewers, List<ReviewCommentModel> comments,
                                     ReviewInfoModel reviewInfo) {
        Set<String> reviewerSet = new HashSet<>(reviewers);
        String reviewId = reviewInfo.getId();
        String projectId = reviewInfo.getProjectId();
        for (ReviewCommentModel reviewComment : comments) {
            String userId = reviewComment.getUserId();
            // 评审专家不包含此人
            if (!reviewerSet.contains(userId)) {
                publishReviewOperation.deleteReviewComment(reviewId, reviewComment);
                continue;
            }
            reviewerSet.remove(userId);
            if (!userId.equals(reviewInfo.getUpdaterId())) {
                continue;
            }
            publishReviewOperation.updateReviewComment(reviewId, reviewComment);
        }
        String fieldItemId = comments.get(0).getFieldItemId();
        if (!CollectionUtils.isEmpty(reviewerSet)) {
            saveReviewComment(reviewId, new ArrayList<>(reviewerSet), projectId, fieldItemId);
        }
    }

    /**
     * update软件发布-删除
     *
     * @param reviewId 评审单id
     * @param projectId 项目id
     * @param userId 用户ID
     * @return 评审单
     */
    @Override
    public MultiResponse deleteReviewByReviewId(String reviewId, String projectId, String userId) {
        try {
            List<String> reviewIds = Arrays.asList(reviewId.split(","));
            for (String id : reviewIds) {
                ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(id);
                if (!userId.equals(reviewInfo.getCreatorId())) {
                    throw new BusinessException("Delete failed, no permission ！", 400);
                }
                platformreleaseDelegateImpl.closeIssue(reviewInfo);
            }
            deleteReviewByReviewId(reviewIds);
            return new MultiResponse().message("success").code(200);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 批量删除评审单各项数据
     *
     * @param reviewIds 评审单id列表
     */
    public void deleteReviewByReviewId(List<String> reviewIds) {
        // 删除评审单
        publishReviewOperation.batchDeletionReviewByReviewId(reviewIds);
        // 删除评审项历史信息
        publishReviewOperation.deletedReviewHistory(reviewIds);
        // 删除评审项当前评审信息
        publishReviewOperation.deletedReviewFieldItemInReview(reviewIds);
        // 删除cve和bugfix信息
        openEulerJenkinsOperation.deleteAllCveAndBugfix(reviewIds);
        // 删除测试repo的信息
        openEulerJenkinsOperation.deleteTestingRepoInfo(reviewIds);
        // 删除jenkins job的执行状态
        openEulerJenkinsOperation.deleteJenkinsJobExecStatus(reviewIds);
    }

    /**
     * update软件发布-查询发布领域、评审项
     *
     * @param versionType 版本类型
     * @param projectId 项目id
     * @return 发布领域、评审项
     */
    @Override
    public MultiResponse getFieldItemByVersionTypeAndProjectId(String versionType, String projectId) {
        // 查询项目下的所有领域
        List<ReviewFieldWriteModel> reviewFields = publishReviewOperation.queryReviewFieldsByProjectId(projectId);
        List<ReviewFieldInReviewModel> reviewFieldInReviews = new ArrayList<>();
        for (ReviewFieldWriteModel reviewField : reviewFields) {
            ReviewFieldInReviewModel reviewFieldInReview = new ReviewFieldInReviewModel();
            reviewFieldInReview.setField(reviewField);
            // 根据领域id和发布包版本类型查询领域评审项
            String fieldId = reviewField.getId();
            Criteria criteria = new Criteria();
            if (StringUtils.isNotBlank(versionType)) {
                criteria.and("fieldId").is(fieldId);
                criteria.and("versionType").regex(RegexUtils.escapeRegExp(versionType), "i");
                criteria.and("deleted").ne(1);
            }
            Query query = Query.query(criteria);
            // 查询评审项
            List<ReviewFieldItemWriteModel> itemWriteModels = publishReviewOperation.queryReviewFieldItems(query);
            if (CollectionUtils.isEmpty(itemWriteModels)) {
                continue;
            }
            List<ReviewFieldInReviewItemModel> reviewFieldInReviewItems = new ArrayList<>();
            for (ReviewFieldItemWriteModel itemWriteModel : itemWriteModels) {
                ReviewFieldInReviewItemModel itemsInReview =
                        toReviewFieldInReviewItemModel(fieldId, itemWriteModel);
                reviewFieldInReviewItems.add(itemsInReview);
            }
            reviewFieldInReview.setItems(reviewFieldInReviewItems);
            reviewFieldInReviews.add(reviewFieldInReview);
        }
        return new MultiResponse().result(reviewFieldInReviews).message("success").code(200);
    }

    /**
     * ReviewFieldItemWriteModel封装成ReviewFieldInReviewItemModel
     *
     * @param reviewFieldItem 配置的评审项
     * @param fieldId         领域id
     * @return List<ReviewFieldInReviewItemModel>
     */
    private ReviewFieldInReviewItemModel toReviewFieldInReviewItemModel(String fieldId,
                                                                        ReviewFieldItemWriteModel reviewFieldItem) {
        ReviewFieldInReviewItemModel reviewFieldInReviewItem = new ReviewFieldInReviewItemModel();
        reviewFieldInReviewItem.setFieldId(fieldId);
        reviewFieldInReviewItem.setFieldItemId(reviewFieldItem.getId());
        reviewFieldInReviewItem.setContent(reviewFieldItem.getContent());
        reviewFieldInReviewItem.setStatus("评审中");
        return reviewFieldInReviewItem;
    }

    /**
     * update软件发布-同步评审项
     * 根据 评审配置 添加 新增的评审领域、评审项到评审单中
     *
     * @param reviewItem 评审单
     * @return 评审领域、评审项
     */
    @Override
    public MultiResponse updateReviewFieldInReview(ReviewItemModel reviewItem) {
        try {
            validateModifyReviewFieldInReview(reviewItem);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
        ReviewInfoModel reviewInfo = reviewItem.getReviewInfo();
        String projectId = reviewInfo.getProjectId();
        String versionType = reviewInfo.getVersionType();
        // 当前评审领域、评审项
        List<ReviewFieldInReviewModel> reviewFields = reviewItem.getReviewFields();
        Set<String> fieldIdsInReview = reviewFields.stream().map(ReviewFieldInReviewModel::getField)
                .map(ReviewFieldWriteModel::getId).collect(Collectors.toSet());
        // 发布设置中的评审领域
        List<ReviewFieldWriteModel> fieldWriteModels = publishReviewOperation.queryReviewFieldsByProjectId(projectId);
        // 保存结果
        List<ReviewFieldInReviewModel> result = new ArrayList<>();
        // 对比是否有新增的评审领域
        for (ReviewFieldWriteModel fieldWriteModel : fieldWriteModels) {
            String fieldId = fieldWriteModel.getId();
            // 领域下的评审项
            Criteria criteria = new Criteria();
            criteria.and("fieldId").is(fieldId);
            criteria.and("versionType").is(versionType);
            criteria.and("deleted").ne(1);
            Query query = Query.query(criteria);
            List<ReviewFieldItemWriteModel> itemWriteModels = publishReviewOperation.queryReviewFieldItems(query);
            if (CollectionUtils.isEmpty(itemWriteModels)) {
                continue;
            }
            ReviewFieldInReviewModel reviewFieldInReviewModel;
            // 不是新增的评审领域
            if (fieldIdsInReview.contains(fieldId)) {
                // 对比是否有新增的评审项
                reviewFieldInReviewModel =
                        updateReviewFieldItemsInReview(fieldWriteModel, itemWriteModels, reviewFields);
            } else {
                // 是新增的评审领域
                reviewFieldInReviewModel = new ReviewFieldInReviewModel();
                reviewFieldInReviewModel.setField(fieldWriteModel);
                List<ReviewFieldInReviewItemModel> fieldItemInReviews = new ArrayList<>();
                for (ReviewFieldItemWriteModel reviewFieldItem : itemWriteModels) {
                    ReviewFieldInReviewItemModel fieldItemInReview =
                            toReviewFieldInReviewItemModel(fieldId, reviewFieldItem);
                    fieldItemInReviews.add(fieldItemInReview);
                }
                reviewFieldInReviewModel.setItems(fieldItemInReviews);
            }
            result.add(reviewFieldInReviewModel);
        }
        return new MultiResponse().message("success").code(200).result(result);
    }

    /**
     * 校验修改发布评审单
     *
     * @param reviewItemModel 发布评审单信息
     * @throws BusinessException 异常信息
     */
    private void validateModifyReviewFieldInReview(ReviewItemModel reviewItemModel) throws BusinessException {
        ReviewInfoModel reviewInfo = reviewItemModel.getReviewInfo();
        if (reviewInfo == null || StringUtils.isEmpty(reviewInfo.getId())) {
            throw new BusinessException("Review is null.", 400);
        }
        List<ReviewFieldInReviewModel> reviewFields = reviewItemModel.getReviewFields();
        if (!CollectionUtils.isEmpty(reviewFields)) {
            for (ReviewFieldInReviewModel reviewField : reviewFields) {
                ReviewFieldWriteModel field = reviewField.getField();
                if (field == null || CollectionUtils.isEmpty(field.getReviewers())
                        || StringUtils.isEmpty(field.getId())) {
                    throw new BusinessException("Review field validate fail.", 400);
                }
                ReviewFieldWriteModel fieldByFieldId = publishReviewOperation.getFieldByFieldId(field.getId());
                if (ObjectUtils.isEmpty(fieldByFieldId)) {
                    throw new BusinessException("Review field validate fail.", 400);
                }
                List<ReviewFieldInReviewItemModel> items = reviewField.getItems();
                for (ReviewFieldInReviewItemModel item : items) {
                    ReviewFieldItemWriteModel fieldItemWriteModel = publishReviewOperation.queryReviewFieldItemId(item.getFieldItemId());
                    if (ObjectUtils.isEmpty(fieldItemWriteModel)) {
                        throw new BusinessException("Review field validate fail.", 400);
                    }
                }
            }
        } else {
            // 线下评审无领域
            if (!reviewInfo.getReviewType().equals(PublishReviewCollectionName.REVIEW_TYPE_OFFLINE)) {
                throw new BusinessException("Review field validate fail.", 400);
            }
        }
    }

    /**
     * 判断是否有新增的评审项，有则更新
     *
     * @param fieldWriteModel 发布设置中的评审领域
     * @param itemWriteModels 发布设置中的评审项
     * @param reviewFields    当前评审领域、评审项信息
     * @return ReviewFieldInReviewModel
     */
    private ReviewFieldInReviewModel updateReviewFieldItemsInReview(ReviewFieldWriteModel fieldWriteModel,
                                                                    List<ReviewFieldItemWriteModel> itemWriteModels,
                                                                    List<ReviewFieldInReviewModel> reviewFields) {
        ReviewFieldInReviewModel reviewFieldInReviewModel = new ReviewFieldInReviewModel();
        // 评审领域id
        String fieldId = fieldWriteModel.getId();
        for (ReviewFieldInReviewModel reviewField : reviewFields) {
            if (!fieldId.equals(reviewField.getField().getId())) {
                continue;
            }
            fieldWriteModel.setReviewers(reviewField.getField().getReviewers());
            // 当前fieldId下的评审项
            List<ReviewFieldInReviewItemModel> itemsInReview = reviewField.getItems();
            Set<String> itemIdsInReview = itemsInReview.stream()
                    .map(ReviewFieldInReviewItemModel::getFieldItemId).collect(Collectors.toSet());
            for (ReviewFieldItemWriteModel itemWriteModel : itemWriteModels) {
                if (!itemIdsInReview.contains(itemWriteModel.getId())) {
                    ReviewFieldInReviewItemModel itemInReview = toReviewFieldInReviewItemModel(fieldId, itemWriteModel);
                    itemsInReview.add(itemInReview);
                }
            }
            reviewFieldInReviewModel.setField(fieldWriteModel);
            reviewFieldInReviewModel.setItems(itemsInReview);
            break;
        }
        return reviewFieldInReviewModel;
    }

    /**
     * update软件发布-查询版本号
     *
     * @param fileFromRepoModel 参数
     * @param projectId 项目ID
     * @return 版本号
     */
    @Override
    public MultiResponse getPublishFiles(FileFromRepoModel fileFromRepoModel, String projectId) {
        Criteria criteria = new Criteria();
        criteria.and("project_id").is(projectId);
        if (StringUtils.isNotBlank(fileFromRepoModel.getIsMultiVersion()) && YesOrNoEnum.YES.getCode().equals(fileFromRepoModel.getIsMultiVersion())) {
            criteria.and("is_multi_version").is(YesOrNoEnum.YES.getCode());
        }
        List<ReleaseVersionInfoPO> infoPOList = releaseConfigurationOperation.queryReleaseVersionInfo(Query.query(criteria));
        List<FileFromRepoModel> resultList = new ArrayList<>();
        for (ReleaseVersionInfoPO infoPO : infoPOList) {
            FileFromRepoModel repoModel = new FileFromRepoModel();
            repoModel.setName(infoPO.getVersionNumber());
            resultList.add(repoModel);
        }
        return new MultiResponse().result(resultList).message("success").code(200);
    }

    /**
     * update软件发布-查询历史
     *
     * @param reviewId 评审单id
     * @return 历史
     */
    @Override
    public MultiResponse queryReviewHistory(String reviewId) {
        List<ReviewHistoryModel> reviewHistory = publishReviewOperation.getReviewHistory(reviewId);
        // 邮箱匿名化
        reviewHistory.forEach(history -> {
            if (history != null && StringUtils.isNotBlank(history.getContent())) {
                history.setContent(CommonUtil.anonymousEmailsInText(history.getContent()));
            }
        });
        return new MultiResponse().result(reviewHistory)
                .message("success").code(200);
    }

    /**
     * update软件发布-查询CVE和Bugfix表头
     *
     * @param queryModel 查询参数
     * @param userId    用户ID
     * @return CVE和Bugfix表头
     */
    @Override
    public MultiResponse queryCveAndBugfixHeader(CveAndBugfixListHeaderModel queryModel, String userId) {
        String reviewId = queryModel.getReviewId();
        if (StringUtils.isBlank(reviewId)) {
            return new MultiResponse().code(400).message("请选择评审单");
        }

        String headerField = getHeaderField(queryModel.getHeaderType());
        if (headerField == null) {
            return new MultiResponse().code(400).message("Invalid headerType");
        }

        Query query = new Query();
        List<String> reviewIdList = Arrays.asList(reviewId.split(","));
        if (reviewIdList.size() > 10) {
            return new MultiResponse().code(400).message("评审单数量过多");
        }
        Criteria criteria = Criteria.where("reviewId").in(reviewIdList);
        criteria.and("isDelete").is(0);
        criteria.and("operations").is("accept");

        String headerName = queryModel.getHeaderName();
        if (StringUtils.isNotBlank(headerName)) {
            criteria.and(headerField).regex(RegexUtils.escapeRegExp(headerName), "i");
        }
        query.addCriteria(criteria);

        try {
            long totalNumber = publishReviewOperation.queryCveAndBugfixHeaderFieldCount(criteria, headerField);
            List<String> fieldList = publishReviewOperation.queryCveAndBugfixFieldHeader(query, headerField);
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
                return "noticeStatus";
            case "10":
                return "sourceCodeTestName";
            default:
                return null;
        }
    }

    /**
     * update软件发布-查询CVE和Bugfix列表
     *
     * @param cveAndBugfixModel 查询参数
     * @return CVE和Bugfix列表
     */
    @Override
    public MultiResponse queryCveAndBugfix(CveAndBugfixModel cveAndBugfixModel) {
        String reviewId = cveAndBugfixModel.getReviewId();
        if (StringUtils.isEmpty(reviewId)) {
            return new MultiResponse().code(400).message("请选择评审单");
        }
        List<String> reviewIdList = Arrays.asList(reviewId.split(","));
        if (reviewIdList.size() > 10) {
            return new MultiResponse().code(400).message("评审单数量过多");
        }
        Criteria criteria = new Criteria();
        criteria.and("reviewId").in(reviewIdList);
        criteria.and("isDelete").is(0);
        criteria.and("operations").is("accept");
        addCriteria(criteria, "issueTitle", cveAndBugfixModel.getIssueTitle());
        addCriteria(criteria, "issueId", cveAndBugfixModel.getIssueId());
        addCriteria(criteria, "type", cveAndBugfixModel.getType());
        addCriteria(criteria, "score", cveAndBugfixModel.getScore());
        addCriteria(criteria, "software", cveAndBugfixModel.getSoftware());
        addCriteria(criteria, "sourceType", cveAndBugfixModel.getSourceType());
        addCriteria(criteria, "failMsg", cveAndBugfixModel.getFailMsg());
        addCriteria(criteria, "operations", cveAndBugfixModel.getOperations());
        addCriteria(criteria, "noticeStatus", cveAndBugfixModel.getNoticeStatus());
        addCriteria(criteria, "sourceCodeTestName", cveAndBugfixModel.getSourceCodeTestName());

        Query query = new Query();
        query.addCriteria(criteria);
        long totalNumber = publishReviewOperation.queryCveAndBugfixHeaderCount(query);
        if (cveAndBugfixModel.getCurrentPage() != null && cveAndBugfixModel.getPageSize() != null) {
            int skipCount = (cveAndBugfixModel.getCurrentPage() - 1) * cveAndBugfixModel.getPageSize();
            query.skip(skipCount).limit(cveAndBugfixModel.getPageSize());
        }

        List<CveAndBugfixModel> cveAndBugfixModelList = publishReviewOperation.queryCveAndBugfixHeader(query);
        Map<String, Object> result = new HashMap<>();
        result.put("totalNumber", totalNumber);
        result.put("list", cveAndBugfixModelList);
        return new MultiResponse().code(200).message("success")
                .result(result);
    }

    private void addCriteria(Criteria criteria, String fieldName, String value) {
        if ("null".equals(value)) {
            criteria.and(fieldName).is(null);
        } else if ("notNull".equals(value)) {
            criteria.and(fieldName).exists(true);
        } else if (StringUtils.isNotBlank(value)) {
            criteria.and(fieldName).in(Arrays.asList(value.split(",")));
        }
    }

    /**
     * update发布流程-仲裁评审单
     *
     * @param userId 用户ID
     * @param reviewId 评审单id
     * @param arbitrationOpinion 内容
     * @return MultiResponse
     */
    @Override
    public MultiResponse arbitrateReview(String userId, String reviewId, String arbitrationOpinion) {
        try {
            // 校验签发人权限
            verifyTheAuthority(userId, reviewId);
            // 保存签发意见
            publishReviewOperation.saveArbitrationOpinion(reviewId, arbitrationOpinion);
            openEulerJenkinsOperation.updateArbitrateStatus(reviewId, JobStatus.EXECUTE_SUCCESS);
            return new MultiResponse().code(200).message("success");
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 校验当前操作人权限
     * @param userId 用户id
     * @param reviewId 评审单id
     * @throws BusinessException
     */
    private void verifyTheAuthority(String userId, String reviewId) throws BusinessException {
        ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
        if (!userId.equals(reviewInfo.getDecisionMaker())) {
            throw new BusinessException("no permission", 400);
        }
    }

    /**
     * update发布流程-签发评审单
     *
     * @param userId 用户ID
     * @param reviewId 评审单id
     * @param status 状态
     * @return  MultiResponse
     */
    @Override
    public MultiResponse issuanceReview(String userId, String reviewId, String status) {
        try {
            // 校验签发人权限
            verifyTheIssuer(userId, reviewId);
            // 更新签发任务状态
            if ("通过".equals(status)) {
                openEulerJenkinsOperation.updateIssueStatus(reviewId, JobStatus.EXECUTE_SUCCESS);
                this.updateJenkinsJobExecStatus(reviewId);
            } else {
                openEulerJenkinsOperation.updateIssueStatus(reviewId, JobStatus.EXECUTE_FAILED);
            }
            //更新评审单发布状态
            Query queryCheck = Query.query(Criteria.where("_id").is(reviewId));
            Update update = new Update().set("status", status);
            publishReviewOperation.updateReviewInfo(queryCheck, update);
            return new MultiResponse().code(200).message("success");
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 校验签发人
     * @param userId 用户id
     * @param reviewId 评审单id
     */
    private void verifyTheIssuer(String userId, String reviewId) throws BusinessException {
        ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
        if (!userId.equals(reviewInfo.getDecisionMaker())) {
            throw new BusinessException("no permission", 400);
        }
    }

    public void updateJenkinsJobExecStatus(String reviewId) {
        openEulerJenkinsOperation.updateVirusScanStatus(reviewId, JobStatus.EXECUTE_SUCCESS);
        openEulerJenkinsOperation.updateBinaryVulnerabilityScanStatus(reviewId, JobStatus.EXECUTE_SUCCESS);
        openEulerJenkinsOperation.updateVerifySignatureResult(reviewId, JobStatus.EXECUTE_SUCCESS);
        openEulerJenkinsOperation.updateExecuteSbomResult(reviewId, JobStatus.EXECUTE_SUCCESS);
    }

    /**
     * 工作台统计发布评审数
     *
     * @param userId 用户ID
     * @return 发布评审数
     */
    @Override
    public MultiResponse queryPublishReviewCount(String userId) {
        // 待办
        HashMap<String, Long> pendingMap = new HashMap<>(2);
        pendingMap.put("publishReviewCount", queryPendingReviewCount(userId));
        // 审批历史
        HashMap<String, Long> historyMap = new HashMap<>(2);
        historyMap.put("publishReviewCount", queryHistoryReviewCount(userId));
        // 申请
        HashMap<String, Long> applyMap = new HashMap<>(2);
        applyMap.put("publishReviewCount", queryApplyReviewCount(userId));
        HashMap<String, Map<String, Long>> resultMap = new HashMap<>(6);
        resultMap.put("back", pendingMap);
        resultMap.put("apply", applyMap);
        resultMap.put("history", historyMap);
        return new MultiResponse().result(resultMap).message("success").code(200);
    }

    /**
     * 工作平台发布待办数
     *
     * @param userId userId
     * @return long
     */
    private long queryPendingReviewCount(String userId) {
        ReviewTaskToWorkingPlatformModel reviewTask = new ReviewTaskToWorkingPlatformModel();
        reviewTask.setUserId(userId);
        reviewTask.setReviewStatus("评审中");
        reviewTask.setReviewItemStatus("评审中");
        return getReviewTaskByMainReviewer(reviewTask).size() + getReviewFieldItemsInReview(reviewTask).size();
    }

    /**
     * 工作平台历史评审数
     *
     * @param userId userId
     * @return long
     */
    private long queryHistoryReviewCount(String userId) {
        ReviewTaskToWorkingPlatformModel reviewTask = new ReviewTaskToWorkingPlatformModel();
        reviewTask.setUserId(userId);
        reviewTask.setReviewStatus("通过,驳回");
        reviewTask.setReviewItemStatus("01,02,03");
        return getReviewTaskByMainReviewer(reviewTask).size() + getReviewFieldItemsInReview(reviewTask).size();
    }

    /**
     * 工作平台我的申请评审数
     *
     * @param userId userId
     * @return long
     */
    private long queryApplyReviewCount(String userId) {
        ReviewTaskToWorkingPlatformModel reviewTask = new ReviewTaskToWorkingPlatformModel();
        reviewTask.setUserId(userId);
        return getReviewTaskByMainReviewer(reviewTask).size();
    }

    private List<ReviewInfoModel> getReviewTaskByMainReviewer(ReviewTaskToWorkingPlatformModel reviewTask) {
        Criteria infoCriteria = new Criteria();
        infoCriteria.and("mainReviewer").is(reviewTask.getUserId());
        if (StringUtils.isNotBlank(reviewTask.getReviewStatus())) {
            List<String> status = Arrays.asList(reviewTask.getReviewStatus().split(","));
            if (!CollectionUtils.isEmpty(status)) {
                infoCriteria.and("status").in(status);
            }
        }
        return publishReviewOperation.getReviews(infoCriteria);
    }

    /**
     * 查询专家评审项
     *
     * @param reviewTask 查询条件
     * @return List 查询结果集
     */
    public List<ReviewFieldInReviewItemModel> getReviewFieldItemsInReview(ReviewTaskToWorkingPlatformModel reviewTask) {
        Criteria criteria = Criteria.where("reviewers").is(reviewTask.getUserId());
        Query queryCheck = Query.query(criteria);
        List<ReviewFieldInReviewItemModel> reviewItems =
                publishReviewOperation.queryReviewFieldInReviewItems(queryCheck);
        List<String> reviewIds = new ArrayList<>();
        for (ReviewFieldInReviewItemModel reviewItem : reviewItems) {
            reviewIds.add(reviewItem.getReviewId());
        }
        List<String> status = Arrays.asList(reviewTask.getReviewStatus().split(","));
        Criteria mainCriteria = Criteria.where("_id").in(reviewIds.stream().distinct().collect(Collectors.toList()));
        if (!CollectionUtils.isEmpty(status)) {
            mainCriteria.and("status").in(status);
        }
        mainCriteria.and("deleted").ne(1);
        Query mainQueryCheck = Query.query(mainCriteria);
        List<ReviewInfoModel> reviewInfos = publishReviewOperation.queryReviewInfos(mainQueryCheck);
        Set<String> ids = new HashSet<>();
        for (ReviewInfoModel reviewInfo : reviewInfos) {
            ids.add(reviewInfo.getId());
        }
        List<ReviewFieldInReviewItemModel> filterReviewItems = new ArrayList<>();
        for (ReviewFieldInReviewItemModel reviewItem : reviewItems) {
            if (!ids.contains(reviewItem.getReviewId())) {
                continue;
            }
            filterReviewItems.add(reviewItem);
        }
        return filterReviewItems;
    }

    /**
     * 工作台查询发布评审
     *
     * @param userId 用户ID
     * @param reviewTask  同步工作台参数
     * @return MultiResponse
     */
    @Override
    public MultiResponse toWorkingPlatform(String userId, ReviewTaskToWorkingPlatformModel reviewTask) {
        reviewTask.setUserId(userId);
        ArrayList<ReviewTaskToWorkingPlatformVo> platformVos = new ArrayList<>();
        List<ReviewInfoModel> infos = getReviewTaskByMainReviewer(reviewTask);
        for (ReviewInfoModel info : infos) {
            ReviewTaskToWorkingPlatformVo platformVo = new ReviewTaskToWorkingPlatformVo();
            platformVo.setTaskName(info.getVersionNum());
            platformVo.setReviewId(info.getId());
            platformVo.setCreateTime(info.getCreateTime());
            platformVo.setStatus(info.getStatus());
            platformVo.setReviewType("评审单");
            platformVos.add(platformVo);
        }
        if (!reviewTask.getIsCreatorId()) {
            List<ReviewFieldInReviewItemModel> reviewItems = getReviewFieldItemsInReview(reviewTask);
            for (ReviewFieldInReviewItemModel reviewItem : reviewItems) {
                ReviewTaskToWorkingPlatformVo platformVo = new ReviewTaskToWorkingPlatformVo();
                platformVo.setTaskName(reviewItem.getContent());
                platformVo.setReviewId(String.valueOf(reviewItem.getReviewId()));
                if (StringUtils.isNotEmpty(String.valueOf(reviewItem.getCreateTime()))) {
                    platformVo.setCreateTime(String.valueOf(reviewItem.getCreateTime()));
                }
                platformVo.setStatus(String.valueOf(reviewItem.getStatus()));
                platformVo.setReviewType("评审项");
                platformVos.add(platformVo);
            }
        }
        // 手动分页
        List<ReviewTaskToWorkingPlatformVo> pageList = pagingUtil(reviewTask.getCurrentPage(),
                reviewTask.getPageSize(), platformVos);
        Map<String, Object> result = new HashMap<>(4);
        result.put("reviewTaskInfo", pageList);
        result.put("totalNumber", platformVos.size());
        return new MultiResponse().result(result).message("success").code(200);
    }

    private List<ReviewTaskToWorkingPlatformVo> pagingUtil(int page, int limit,
                                                           List<ReviewTaskToWorkingPlatformVo> platformVos) {
        long startRow = ((long) page - 1) * limit;
        return platformVos.stream()
                .sorted(Comparator.comparing(ReviewTaskToWorkingPlatformVo::getCreateTime))
                .skip(startRow)
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * 查询评审专家
     *
     * @param projectName 社区名
     * @return MultiResponse
     */
    @Override
    public MultiResponse getReviewExperts(String projectName) {
        return new MultiResponse().result(giteeRepoOperation.queryReviewExperts(projectName))
                .message("success").code(200);
    }

    /**
     * 查询当前用户角色信息
     *
     * @param userId 用户ID
     * @param projectName 社区名
     * @return 角色信息
     */
    @Override
    public MultiResponse queryRoleInformation(String userId, String projectName) {
        return new MultiResponse().result(giteeRepoOperation.queryUserInfo(userId, projectName))
                .message("success").code(200);
    }

    /**
     * 保存评审单操作历史记录
     *
     * @param reviewId  评审单id
     * @param content   操作详情
     * @param operateId 操作者
     * @param uuid      jenkinsUuid
     */
    public void saveReviewHistoryForJenkins(String reviewId, String content, String operateId, String uuid) {
        ReviewHistoryModel reviewHistoryModel = new ReviewHistoryModel();
        reviewHistoryModel.setOperateId(operateId);
        reviewHistoryModel.setOperateTime(dateFormat.format(new Date()));
        reviewHistoryModel.setContent(content);
        reviewHistoryModel.setReviewId(reviewId);
        reviewHistoryModel.setJobUuid(uuid);
        publishReviewOperation.saveReviewHistory(reviewHistoryModel);
    }

}