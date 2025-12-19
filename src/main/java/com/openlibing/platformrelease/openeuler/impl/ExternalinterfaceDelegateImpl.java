package com.openlibing.platformrelease.openeuler.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.google.gson.Gson;
import com.openlibing.platformrelease.common.exception.BusinessException;
import com.openlibing.platformrelease.common.utils.GitPlatformUtil;
import com.openlibing.platformrelease.common.utils.LogInjection;
import com.openlibing.platformrelease.openeuler.delegate.ExternalinterfaceDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.CallbackResultModel;
import com.openlibing.platformrelease.openeuler.entity.model.CveAndBugfixModel;
import com.openlibing.platformrelease.openeuler.entity.model.ReviewInfoModel;
import com.openlibing.platformrelease.openeuler.entity.po.JenkinsJobReviewRelation;
import com.openlibing.platformrelease.openeuler.entity.po.ReleaseVersionInfoPO;
import com.openlibing.platformrelease.openeuler.enums.*;
import com.openlibing.platformrelease.openeuler.operation.OpenEulerJenkinsOperation;
import com.openlibing.platformrelease.openeuler.operation.PublishReviewOperation;
import com.openlibing.platformrelease.openeuler.operation.ReleaseConfigurationOperation;

import lombok.extern.log4j.Log4j2;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Log4j2
@Component
public class ExternalinterfaceDelegateImpl implements ExternalinterfaceDelegate {
    @Autowired
    private ReleaseConfigurationOperation releaseConfigurationOperation;

    @Autowired
    private OpenEulerJenkinsOperation openEulerJenkinsOperation;

    @Autowired
    private PublishReviewOperation publishReviewOperation;

    @Autowired
    private PublishreviewDelegateImpl publishreviewDelegateImpl;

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

    @Override
    public MultiResponse queryReleaseVersion() {
        try {
            Query query = new Query();
            query.addCriteria(Criteria.where("project_id").is("openeuler"));
            List<ReleaseVersionInfoPO> infoPOList = releaseConfigurationOperation.queryReleaseVersionInfo(query);
            return new MultiResponse().code(200)
                .message("success")
                .result(infoPOList.stream().map(ReleaseVersionInfoPO::getVersionNumber).collect(Collectors.toList()));
        } catch (Exception e) {
            log.error("Failed to query release version", e);
            return new MultiResponse().code(500).message("Failed to query release version");
        }
    }

    /**
     * 收集cve列表任务结果回调
     *
     * @param callbackResultModel
     * @return
     */
    @Override
    public MultiResponse saveCveCallbackResult(CallbackResultModel callbackResultModel) {
        try {
            String code = callbackResultModel.getCode();
            String jobUuid = callbackResultModel.getId();
            Object data = callbackResultModel.getData();
            log.info(
                "CveCallbackResult result:" + LogInjection.commonEncodeForLog(JSON.toJSONString(callbackResultModel)));
            JenkinsJobReviewRelation relation = openEulerJenkinsOperation.queryJobReviewRelationByUuid(jobUuid);
            String jobName = relation.getJobName();
            String reviewId = relation.getReviewId();
            String action = relation.getAction();
            if (!ResponseEnum.RESPONSE_SUCCESS_CODE.getCode().toString().equals(code) || Objects.isNull(data)) {
                // 修改jenkins job状态为”执行失败”
                openEulerJenkinsOperation.updateJenkinsJobExecStatus(jobName, reviewId, action,
                    JobStatus.EXECUTE_FAILED);
                publishReviewOperation.updateReviewHistoryStatus(reviewId, jobUuid, JobStatus.EXECUTE_FAILED);
                throw new BusinessException("收集cve列表任务结果回调执行失败", 400);
            }
            String content = "收集cve-manager中cve，添加issue：";
            if (JenkinsJobName.START_MODULE.equals(jobName)) {
                String issueIds = this.saveCveAndBugfixList(data, reviewId);
                content += issueIds;
            }
            ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
            // 修改jenkins job状态为”执行成功”
            openEulerJenkinsOperation.updateJenkinsJobExecStatus(jobName, reviewId, action, JobStatus.EXECUTE_SUCCESS);
            publishReviewOperation.updateReviewHistoryStatus(reviewId, jobUuid, JobStatus.EXECUTE_SUCCESS);
            publishreviewDelegateImpl.saveReviewHistory(reviewId, content, reviewInfo.getCreatorId(),
                JobStatus.EXECUTE_SUCCESS);
            return new MultiResponse().code(200).message("success");
        } catch (Exception e) {
            log.error("Failed to save cve callback result", e);
            return new MultiResponse().code(500).message("Failed to save cve callback result");
        }
    }

    /**
     * 保存待发布cve回调结果
     */
    private String saveCveAndBugfixList(Object data, String reviewId) {
        String json = new Gson().toJson(data);
        JSONArray objects = JSON.parseArray(json);

        List<CveAndBugfixModel> list = new ArrayList<>();
        String issueUrlFormat = GitPlatformUtil.getGitPlatformAddress(updatePlatform)
            + "src-openeuler/{repo}/issues/{number}";
        String issueUrlFormatReplace = issueUrlFormat.replace("api.", "");
        for (Object object : objects) {
            CveAndBugfixModel dataEntity = JSONObject.parseObject(object.toString(), CveAndBugfixModel.class);
            dataEntity.setReviewId(reviewId);
            dataEntity.setIsDelete(0);
            dataEntity.setType("cve");
            dataEntity.setOperations("unresolved");
            dataEntity.setIssueTitle(dataEntity.getCve());
            if (StringUtils.isNotBlank(dataEntity.getIssueId())) {
                dataEntity.setIssueId(dataEntity.getIssueId());
                dataEntity.setCve(dataEntity.getIssueId() + ":" + dataEntity.getIssueTitle());
                String issueUrl = issueUrlFormatReplace.replace("{repo}", dataEntity.getSoftware())
                    .replace("{number}", dataEntity.getIssueId());
                dataEntity.setIssueUrl(issueUrl);
            }
            dataEntity.setSourceType("cve-manager");
            dataEntity.setIsGenerateNotice(YesOrNoEnum.YES.getCode());
            dataEntity.setNoticeStatus("未发布");
            CveAndBugfixModel cveAndBugfixModel = openEulerJenkinsOperation.queryCveOrBugfixGitcode(
                dataEntity.getIssueUrl(), reviewId);
            if (ObjectUtils.isEmpty(cveAndBugfixModel)) {
                list.add(dataEntity);
            }
        }
        if (!CollectionUtils.isEmpty(list)) {
            openEulerJenkinsOperation.saveCveAndBugfixList(list);
            return list.stream().map(CveAndBugfixModel::getIssueId).collect(Collectors.joining(","));
        }
        return "";
    }
}