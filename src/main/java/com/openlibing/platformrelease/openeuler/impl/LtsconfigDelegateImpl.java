package com.openlibing.platformrelease.openeuler.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.TypeReference;
import com.openlibing.platformrelease.common.exception.BusinessException;
import com.openlibing.platformrelease.common.utils.GitPlatformUtil;
import com.openlibing.platformrelease.common.utils.HttpRequestUtil;
import com.openlibing.platformrelease.common.utils.RegexUtils;
import com.openlibing.platformrelease.openeuler.delegate.LtsconfigDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.bo.lts.issueowner.EnterpriseMember;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsIssueOwnerModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewItemHistoryModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.QueryLtsIssueOwnerModel;
import com.openlibing.platformrelease.openeuler.entity.po.GiteeRepoPermissionPO;
import com.openlibing.platformrelease.openeuler.enums.SundryConstantName;
import com.openlibing.platformrelease.openeuler.enums.YesOrNoEnum;
import com.openlibing.platformrelease.openeuler.operation.GiteeRepoOperation;
import com.openlibing.platformrelease.openeuler.operation.LtsConfigOperation;
import com.openlibing.platformrelease.openeuler.operation.OpenEulerJenkinsOperation;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;

@Component
@Slf4j
public class LtsconfigDelegateImpl implements LtsconfigDelegate {

    @Autowired
    private OpenEulerJenkinsOperation openEulerJenkinsOperation;

    @Autowired
    private GiteeRepoOperation giteeRepoOperation;

    @Autowired
    private LtsConfigOperation ltsConfigOperation;

    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");


    /**
     * lts发布设置-查询issue责任人
     *
     * @param queryLtsIssueOwnerModel 查询参数
     * @param userId                  操作用户id
     * @return MultiResponse
     */
    @Override
    public MultiResponse getLtsIssueOwnerList(QueryLtsIssueOwnerModel queryLtsIssueOwnerModel, String userId) {
        try {
            Criteria criteria = new Criteria();
            criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
            if (StringUtils.isNotBlank(queryLtsIssueOwnerModel.getOwnerLogin())) {
                criteria.and("ownerLogin").regex(RegexUtils.escapeRegExp(queryLtsIssueOwnerModel.getOwnerLogin()), "i");
            }
            Query query = new Query().with(Sort.by(Sort.Direction.DESC, "createTime"));
            query.addCriteria(criteria);
            // 分页查询
            long totalNum = ltsConfigOperation.queryLtsIssueOwnerTotalNum(query);
            int skipCount = (queryLtsIssueOwnerModel.getCurrentPage() - 1) * queryLtsIssueOwnerModel.getPageSize();
            query.skip(skipCount).limit(queryLtsIssueOwnerModel.getPageSize());
            List<LtsIssueOwnerModel> ownerList = ltsConfigOperation.queryLtsIssueOwner(query);
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("totalNum", totalNum);
            result.put("owners", ownerList);
            return new MultiResponse().code(200).message("success").result(result);
        } catch (Exception e) {
            return new MultiResponse().code(500).message("查询失败");
        }
    }

    /**
     * lts发布设置-添加issue责任人
     *
     * @param ltsIssueOwnerModel issue责任人信息
     * @param userId             操作用户id
     * @return 响应实体对象
     */
    @Override
    public MultiResponse addLtsIssueOwner(LtsIssueOwnerModel ltsIssueOwnerModel, String userId) {
        try {
            Criteria criteria = Criteria.where("ownerLogin").is(ltsIssueOwnerModel.getOwnerLogin());
            criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
            List<LtsIssueOwnerModel> ltsIssueOwnerList = ltsConfigOperation.queryLtsIssueOwner(Query.query(criteria));
            if (!ltsIssueOwnerList.isEmpty()) {
                throw new BusinessException("该用户已存在", 400);
            }

            // 查询该用户是不是openeuler企业成员
            boolean isEnterpriseMember = checkEnterpriseMembership(ltsIssueOwnerModel);
            if (!isEnterpriseMember) {
                // 如果不是企业成员，则通过gitee获取平台用户信息
                checkGiteeUser(ltsIssueOwnerModel);
            }
            // 设置通用字段
            setCommonFields(ltsIssueOwnerModel, userId);

            String issueOwnerId = ltsConfigOperation.saveLtsIssueOwner(ltsIssueOwnerModel);
            return new MultiResponse().code(200).message("success").result(issueOwnerId);
        } catch (BusinessException e) {
            return new MultiResponse().code(e.getCode()).message(e.getErrorMessage());
        } catch (IOException e) {
            return new MultiResponse().code(400).message("请输入正确的唯一标识");
        }
    }


    /**
     * 检查该用户是不是openeuler企业成员，如果是，则直接获取用户信息，否则通过gitee获取平台用户信息
     *
     * @param ltsIssueOwnerModel issue责任人信息    操作用户id
     * @return 响应实体对象
     */
    private boolean checkEnterpriseMembership(LtsIssueOwnerModel ltsIssueOwnerModel) throws BusinessException, IOException {
        String url;
        if (SundryConstantName.GITEE_KEY.equals(SundryConstantName.OPEN_EULER_GIT_PLATFORM)) {
            url = GitPlatformUtil.getGitPlatformAddress(SundryConstantName.OPEN_EULER_GIT_PLATFORM)
                    + "api/v5/enterprises/open_euler/members/"
                    + ltsIssueOwnerModel.getOwnerLogin();
        } else if (SundryConstantName.GITCODE_KEY.equals(SundryConstantName.OPEN_EULER_GIT_PLATFORM)) {
            url = GitPlatformUtil.getGitPlatformAddress(SundryConstantName.OPEN_EULER_GIT_PLATFORM)
                    + "api/v8/enterprises/open_euler/members/"
                    + ltsIssueOwnerModel.getOwnerLogin();
        } else {
            throw new BusinessException("Unsupported git platform", 400);
        }
        String accessToken = GitPlatformUtil.getGitPlatformToken(null, "openeuler", SundryConstantName.OPEN_EULER_GIT_PLATFORM);
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(url)
                .queryParam("access_token", accessToken);
        String finalUrl = builder.toUriString();
        Response response = HttpRequestUtil.getResponse(finalUrl);

        if (response.code() == 200) {
            Map<String, Object> responseBodyMap = JSONObject.parseObject(response.body().string(), new TypeReference<Map<String, Object>>() {});
            if (!(responseBodyMap.get("user") instanceof Map)) {
                throw new BusinessException("通过gitee获取成员信息异常", 400);
            }
            if (responseBodyMap.containsKey("remark") && !(responseBodyMap.get("remark") instanceof String)) {
                throw new BusinessException("通过gitee获取成员备注信息异常", 400);
            }
            ltsIssueOwnerModel.setOwnerRemark((String) responseBodyMap.get("remark"));
            Map<String, Object> userMap = (Map<String, Object>) responseBodyMap.get("user");
            ltsIssueOwnerModel.setOwnerLogin((String) userMap.get("login"));
            ltsIssueOwnerModel.setOwnerName((String) userMap.get("name"));
            ltsIssueOwnerModel.setOwnerId(String.valueOf(userMap.get("id")));
            return true;
        }
        return false;
    }

    /**
     * 通过gitee获取平台用户信息
     *
     * @param ltsIssueOwnerModel issue责任人信息
     */
    private void checkGiteeUser(LtsIssueOwnerModel ltsIssueOwnerModel) throws BusinessException, IOException {
        String giteeUrl = GitPlatformUtil.getGitPlatformAddress(SundryConstantName.OPEN_EULER_GIT_PLATFORM)
                + "api/v5/users/"
                + ltsIssueOwnerModel.getOwnerLogin();
        String accessToken = GitPlatformUtil.getGitPlatformToken(null, "openeuler", SundryConstantName.OPEN_EULER_GIT_PLATFORM);
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(giteeUrl)
                .queryParam("access_token", accessToken);
        String finalUrl = builder.toUriString();
        Response giteeResponse = HttpRequestUtil.getResponse(finalUrl);
        if (giteeResponse.code() != 200) {
            throw new BusinessException( "该用户不是gitee用户，请输入正确的唯一标识", 400);
        }
        Map<String, Object> giteeResponseBodyMap = JSONObject.parseObject(giteeResponse.body().string(), new TypeReference<Map<String, Object>>() {});
        ltsIssueOwnerModel.setOwnerLogin((String) giteeResponseBodyMap.get("login"));
        ltsIssueOwnerModel.setOwnerName((String) giteeResponseBodyMap.get("name"));
        ltsIssueOwnerModel.setOwnerId(String.valueOf(giteeResponseBodyMap.get("id")));
    }

    /**
     * 设置通用字段
     *
     * @param ltsIssueOwnerModel issue责任人信息
     * @param userId             操作用户id
     */
    private void setCommonFields(LtsIssueOwnerModel ltsIssueOwnerModel, String userId) throws BusinessException {
        ltsIssueOwnerModel.setDelFlag(YesOrNoEnum.NO.getCode());
        ltsIssueOwnerModel.setCreateTime(dateFormat.format(new Date()));
        ltsIssueOwnerModel.setCreatorId(userId);
        List<GiteeRepoPermissionPO> creatorInfoList = giteeRepoOperation.findGiteeById(userId);
        if (creatorInfoList.isEmpty()) {
            throw new BusinessException("无法找到创建者信息", 400);
        }
        GiteeRepoPermissionPO creatorInfo = creatorInfoList.get(0);
        ltsIssueOwnerModel.setCreatorName(creatorInfo.getUserName());
    }

    /**
     * lts发布设置-修改issue责任人
     *
     * @param ltsIssueOwnerModel issue责任人信息
     * @param userId             操作用户id
     * @return MultiResponse
     */
    @Override
    public MultiResponse modifyLtsIssueOwner(LtsIssueOwnerModel ltsIssueOwnerModel, String userId) {
        try {
            GiteeRepoPermissionPO updaterInfo = giteeRepoOperation.findGiteeById(userId).get(0);
            ltsIssueOwnerModel.setUpdaterId(userId);
            ltsIssueOwnerModel.setUpdaterName(updaterInfo.getUserName());
            ltsIssueOwnerModel.setUpdateTime(dateFormat.format(new Date()));
            Query query = Query.query(Criteria.where("_id").is(ltsIssueOwnerModel.getId()));
            Update update = this.packageIssueOwnerUpdateInfo(ltsIssueOwnerModel);
            ltsConfigOperation.updateLtsIssueOwnerInfo(query, update);
            return new MultiResponse().message("success").code(200).result(ltsIssueOwnerModel.getId());
        } catch (Exception e) {
            return new MultiResponse().code(500).message("修改失败");
        }
    }

    /**
     * 组装issue责任人信息
     *
     * @param ltsIssueOwnerModel issue责任人信息
     * @return Update
     */
    private Update packageIssueOwnerUpdateInfo(LtsIssueOwnerModel ltsIssueOwnerModel) {
        return Update.update("_id", ltsIssueOwnerModel.getId())
                .set("department", ltsIssueOwnerModel.getDepartment())
                .set("domain", ltsIssueOwnerModel.getDomain())
                .set("updaterId", ltsIssueOwnerModel.getUpdaterId())
                .set("updaterName", ltsIssueOwnerModel.getUpdaterName())
                .set("updateTime", ltsIssueOwnerModel.getUpdateTime());
    }

    /**
     * lts发布设置-删除issue责任人
     *
     * @param id     issue责任人id
     * @param userId 操作用户id
     * @return MultiResponse
     */
    @Override
    public MultiResponse deleteIssueOwnerInfoById(String id, String userId) {
        try {
            List<String> ownerIdList = Arrays.stream(id.split(","))
                    .toList();
            ltsConfigOperation.batchDeleteLtsIssueOwner(ownerIdList);
            return new MultiResponse().message("success").code(200).result(id);
        } catch (Exception e) {
            return new MultiResponse().code(500).message("删除失败");
        }
    }

    /**
     * lts发布设置-查询评审项操作历史
     *
     * @param ltsReviewItemHistoryModel 操作历史信息
     * @param userId                    操作用户id
     * @return MultiResponse
     */
    @Override
    public MultiResponse queryLtsReviewItemHistory(LtsReviewItemHistoryModel ltsReviewItemHistoryModel, String userId) {
        try {
            // 构造查询条件
            Criteria criteria = new Criteria();
            criteria.and("reviewItemId").is(ltsReviewItemHistoryModel.getReviewItemId());
            Query query = new Query().with(Sort.by(Sort.Direction.ASC, "operatingTime"));
            query.addCriteria(criteria);
            // 查询操作历史列表
            List<LtsReviewItemHistoryModel> ltsReviewItemHistoryModelList = ltsConfigOperation.queryLtsReviewItemHistory(query);
            long totalNum = ltsConfigOperation.queryLtsReviewItemHistoryTotalNum(query);
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("totalNum", totalNum);
            result.put("history", ltsReviewItemHistoryModelList);
            return new MultiResponse().code(200).message("success").result(result);
        } catch (Exception e) {
            return new MultiResponse().code(500).message("查询失败");
        }
    }

    /**
     * lts发布设置-手动同步issue责任人
     *
     * @return 响应实体对象
     */
    @Override
    public MultiResponse manualSyncIssueOwnerList() {
        return bothScheduledSyncIssueOwnerList();
    }

    /**
     * 同步issue责任人列表
     *
     * @return 响应实体对象
     */
    public MultiResponse bothScheduledSyncIssueOwnerList() {
        List<LtsIssueOwnerModel> newList = new ArrayList<>();
        String url;
        if (SundryConstantName.GITEE_KEY.equals(SundryConstantName.OPEN_EULER_GIT_PLATFORM)) {
            url = GitPlatformUtil.getGitPlatformAddress(SundryConstantName.OPEN_EULER_GIT_PLATFORM)
                    + "api/v5/enterprises/open_euler/members";
        } else if (SundryConstantName.GITCODE_KEY.equals(SundryConstantName.OPEN_EULER_GIT_PLATFORM)) {
            url = GitPlatformUtil.getGitPlatformAddress(SundryConstantName.OPEN_EULER_GIT_PLATFORM)
                    + "api/v8/enterprises/open_euler/members";
        } else {
            return new MultiResponse().code(500).message("Unsupported git platform");
        }
        String accessToken = GitPlatformUtil.getGitPlatformToken(null, "openeuler", SundryConstantName.OPEN_EULER_GIT_PLATFORM);

        int page = 1;
        boolean hasMore = true; // 用于控制循环是否继续
        while (hasMore) {
            try {
                String finalUrl = UriComponentsBuilder.fromHttpUrl(url)
                        .queryParam("page", page)
                        .queryParam("per_page", 100)
                        .queryParam("access_token", accessToken)
                        .toUriString();

                Response response = HttpRequestUtil.getResponse(finalUrl);
                if (response.code() != 200) {
                    log.warn("Request exception, response code: {}", response.code());
                    hasMore = false;
                }
                // 解析响应
                String jsonString = response.body().string();
                List<EnterpriseMember> enterpriseMemberList = JSON.parseArray(jsonString, EnterpriseMember.class);
                if (CollectionUtils.isEmpty(enterpriseMemberList)) {
                    hasMore = false;
                } else {
                    for (EnterpriseMember member : enterpriseMemberList) {
                        LtsIssueOwnerModel ltsIssueOwnerModel = new LtsIssueOwnerModel();
                        ltsIssueOwnerModel.setOwnerId(String.valueOf(member.getUser().getId()));
                        ltsIssueOwnerModel.setOwnerLogin(member.getUser().getLogin());
                        ltsIssueOwnerModel.setOwnerName(member.getUser().getName());
                        ltsIssueOwnerModel.setOwnerRemark(member.getRemark());
                        ltsIssueOwnerModel.setDelFlag(YesOrNoEnum.NO.getCode());
                        ltsIssueOwnerModel.setCreateTime(dateFormat.format(new Date()));
                        ltsIssueOwnerModel.setCreatorName("scheduledSync");
                        newList.add(ltsIssueOwnerModel);
                    }
                    page++;
                }
            } catch (Exception e) {
                log.warn("Request exception: {}", e.getMessage());
            }
        }
        ltsConfigOperation.savaOrUpdateIssueOwnerList(newList);
        return new MultiResponse().code(200).message("success");
    }
}