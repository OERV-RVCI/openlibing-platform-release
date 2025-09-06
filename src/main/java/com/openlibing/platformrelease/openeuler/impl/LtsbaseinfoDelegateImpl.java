package com.openlibing.platformrelease.openeuler.impl;

import com.openlibing.platformrelease.common.exception.BusinessException;
import com.openlibing.platformrelease.common.utils.DefenseXssUtil;
import com.openlibing.platformrelease.common.utils.RegexUtils;
import com.openlibing.platformrelease.openeuler.delegate.LtsbaseinfoDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.lts.*;
import com.openlibing.platformrelease.openeuler.entity.po.GiteeRepoPermissionPO;
import com.openlibing.platformrelease.openeuler.enums.YesOrNoEnum;
import com.openlibing.platformrelease.openeuler.operation.GiteeRepoOperation;
import com.openlibing.platformrelease.openeuler.operation.LtsBaseInfoOperation;
import com.openlibing.platformrelease.openeuler.operation.LtsRoundOperation;
import org.apache.commons.collections4.map.HashedMap;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.safety.Safelist;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class LtsbaseinfoDelegateImpl implements LtsbaseinfoDelegate {

    private static final Logger LOGGER = LoggerFactory.getLogger(LtsbaseinfoDelegateImpl.class);

    @Autowired
    private ReleaseconfigurationDelegateImpl releaseconfigurationDelegate;

    @Autowired
    private LtsBaseInfoOperation ltsBaseInfoOperation;

    @Autowired
    private LtsRoundOperation ltsRoundOperation;

    @Autowired
    private GiteeRepoOperation giteeRepoOperation;

    @Autowired
    private LtsroundDelegateImpl lecturerDelegateImpl;

    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    /**
     * @param ltsReviewItems 评审单信息
     * @param userId         当前用户id
     * @return new MultiResponse
     */
    @Override
    public MultiResponse addLtsReview(LtsReviewItems ltsReviewItems, String userId) {
        try {
            // 1.横向鉴权
            if (releaseconfigurationDelegate.verifyPermissions(userId, "openEuler")) {
                throw new BusinessException("no permission", 400);
            }
            if (StringUtils.isBlank(ltsReviewItems.getReviewName())) {
                throw new BusinessException("versionName is null", 400);
            }
            Criteria criteria = new Criteria();
            criteria.and("reviewName").is(ltsReviewItems.getReviewName());
            criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
            List<LtsReviewItems> ltsReviewItemsList = ltsBaseInfoOperation.queryLtsReview(Query.query(criteria));
            if (!ltsReviewItemsList.isEmpty()) {
                throw new BusinessException("版本已存在", 400);
            }
            LtsReviewItems reviewItems = new LtsReviewItems();
            GiteeRepoPermissionPO creatorInfo = giteeRepoOperation.findGiteeById(userId).get(0);
            GiteeRepoPermissionPO decisionMakerInfo = giteeRepoOperation.findGiteeById(ltsReviewItems.getDecisionMakerId()).get(0);
            reviewItems.setDelFlag(YesOrNoEnum.NO.getCode());
            reviewItems.setStatus("评审中");
            reviewItems.setCreatorId(userId);
            reviewItems.setDecisionMakerId(ltsReviewItems.getDecisionMakerId());
            reviewItems.setDecisionMakerName(decisionMakerInfo.getUserName());
            reviewItems.setCreatorName(creatorInfo.getUserName());
            reviewItems.setReviewName(ltsReviewItems.getReviewName());
            reviewItems.setCreateTime(dateFormat.format(new Date()));
            this.defenseXss(ltsReviewItems);
            reviewItems.setReleaseDescription(ltsReviewItems.getReleaseDescription());
            ltsBaseInfoOperation.saveLtsReviewItem(reviewItems);
            return new MultiResponse().code(200).message("success");
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 查询评审单信息
     *
     * @param reviewId 评审单id
     * @return MultiResponse
     */
    @Override
    public MultiResponse getLtsReviewByReviewId(String reviewId, String userId) {
        LtsReviewItems ltsReviewItems = ltsBaseInfoOperation.queryLtsReviewItemByReviewId(reviewId);
        List<LtsReviewFieldItemRoundModel> ltsReviewFieldItemRoundModels = ltsBaseInfoOperation.querySigByReviewId(reviewId);
        if (ltsReviewFieldItemRoundModels.size() >0) {
            List<String> sigIds = new ArrayList<>();
            for (LtsReviewFieldItemRoundModel ltsReviewFieldItemRoundModel : ltsReviewFieldItemRoundModels) {
                String[] asList = ltsReviewFieldItemRoundModel.getSigId().split(",");
                Collections.addAll(sigIds, asList);
            }
            List<String> sigIdList = sigIds.stream().distinct().collect(Collectors.toList());
            List<String> sigNameList = new ArrayList<>();
            for (String sigId : sigIdList) {
                Optional.ofNullable(ltsBaseInfoOperation.queryLtsReviewSigById(sigId))
                        .map(LtsReviewSigModel::getSigName)
                        .ifPresent(sigNameList::add);
            }
            ltsReviewItems.setReviewSigs(sigNameList);
        }
        // 校验用户是否是该社区版本经理
        if (releaseconfigurationDelegate.verifyPermissions(userId, "openEuler")) {
            Optional.ofNullable(ltsReviewItems).ifPresent(item -> {
                item.setCreatorId("***");
                item.setCreatorName("***");
                item.setUpdaterId("***");
                item.setUpdaterName("***");
            });
        }
        return new MultiResponse().result(ltsReviewItems).message("success").code(200);
    }

    /**
     * @param userId       当前用户id
     * @param ltsQueryInfo 查询参数实体
     * @return new MultiResponse
     */
    @Override
    public MultiResponse getLtsReviewList(String userId, LtsReviewItems ltsQueryInfo) {
        try {
            this.getLtsReviewsVerification(ltsQueryInfo);
            Criteria criteria = new Criteria();
            criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
            if (StringUtils.isNotBlank(ltsQueryInfo.getReviewName())) {
                criteria.and("reviewName").regex(RegexUtils.escapeRegExp(ltsQueryInfo.getReviewName()), "i");
            }
            if (StringUtils.isNotBlank(ltsQueryInfo.getStatus())) {
                criteria.and("status").is(ltsQueryInfo.getStatus());
            }
            // mainReviewer不为空表示我的评审单筛选，查询当前账户为创建人、评审专家、主评审人、签发人的评审单
            String currentId = ltsQueryInfo.getMainReviewer();
            if (StringUtils.isNotBlank(currentId)) {
                // 请求参数中不能出现userId，userId统一由网关从token中解析后重写请求放入
                currentId = userId;
                List<String> reviewIds = new ArrayList<>();
                // 当前账户为创建人
                reviewIds.addAll(ltsBaseInfoOperation.queryReviewIdsByCreatorId(currentId));
                // 当前账户为签发人
                reviewIds.addAll(ltsBaseInfoOperation.queryReviewIdsByDecisionMaker(currentId));
                criteria.and("_id").in(reviewIds.stream().distinct().collect(Collectors.toList()));
            }
            Query query = new Query().with(Sort.by(Sort.Direction.DESC, "createTime"));
            query.addCriteria(criteria);
            long totalNumber = ltsBaseInfoOperation.queryLtsReviewTotalNum(query);
            // 分页信息
            int skipCount = (ltsQueryInfo.getCurrentPage() - 1) * ltsQueryInfo.getPageSize();
            query.skip(skipCount).limit(ltsQueryInfo.getPageSize());
            List<LtsReviewItems> reviewInfos = ltsBaseInfoOperation.queryLtsReviewInfos(query);
            Map<String, Object> result = new HashedMap<>();
            result.put("totalNumber", totalNumber);
            result.put("reviews", reviewInfos);
            return new MultiResponse().result(result).message("success").code(200);
        } catch (BusinessException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 查询评审单校验
     *
     * @param ltsQueryInfo 查询信息
     * @throws BusinessException 异常
     */
    private void getLtsReviewsVerification(LtsReviewItems ltsQueryInfo) throws BusinessException {
        if (Objects.isNull(ltsQueryInfo.getCurrentPage())) {
            throw new BusinessException("当前页码不能为空", 400);
        }
        if (Objects.isNull(ltsQueryInfo.getPageSize())) {
            throw new BusinessException("页码大小不能为空", 400);
        }
    }

    /**
     * 删除评审单，及评审单相关数据
     *
     * @param reviewId 评审单id
     * @return MultiResponse
     */
    @Override
    public MultiResponse deleteLtsReviewByReviewId(String reviewId, String userId) {
        try {
            if (StringUtils.isEmpty(reviewId)) {
                throw new BusinessException("reviewId is empty", 400);
            }
            List<String> reviewIdList;
            if (reviewId.contains(",")) {
                reviewIdList = Arrays.asList(reviewId.split(","));
            } else {
                reviewIdList = new ArrayList<>();
                reviewIdList.add(reviewId);
            }
            List<LtsReviewRoundModel> roundModelList = new ArrayList<>();
            for (String reviewIdString : reviewIdList) {
                LtsReviewItems ltsReviewItems = ltsBaseInfoOperation.queryLtsReviewItemByReviewId(reviewIdString);
                if (!userId.equals(ltsReviewItems.getCreatorId())) {
                    throw new BusinessException("Deletion failed, no permission !", 400);
                }
                if (YesOrNoEnum.YES.getCode().equals(ltsReviewItems.getDelFlag())) {
                    throw new BusinessException("Repeated deletion !", 400);
                }
                List<LtsReviewRoundModel> roundModels = ltsRoundOperation.queryRoundList(reviewIdString);
                roundModelList.addAll(roundModels);
            }
            ltsBaseInfoOperation.deleteLtsReviewByReviewId(reviewIdList);

            for (LtsReviewRoundModel roundModel : roundModelList) {
                lecturerDelegateImpl.deleteRoundRoundId(roundModel.getId());
            }
            return new MultiResponse().message("success").code(200);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * @param ltsReviewItems 编辑后的评审单信息
     * @param userId         用户ID
     * @return 是否修改成功信息
     */
    @Override
    public MultiResponse modifyLtsReview(LtsReviewItems ltsReviewItems, String userId) {
        try {
            this.validateLtsModifyReview(ltsReviewItems, userId);
            GiteeRepoPermissionPO updaterInfo = giteeRepoOperation.findGiteeById(userId).get(0);
            GiteeRepoPermissionPO decisionMakerInfo = giteeRepoOperation.findGiteeById(ltsReviewItems.getDecisionMakerId()).get(0);
            ltsReviewItems.setUpdaterId(userId);
            ltsReviewItems.setUpdaterName(updaterInfo.getUserName());
            ltsReviewItems.setDecisionMakerName(decisionMakerInfo.getUserName());
            ltsReviewItems.setUpdateTime(dateFormat.format(new Date()));
            this.defenseXss(ltsReviewItems);
            Query query = Query.query(Criteria.where("_id").is(ltsReviewItems.getId()));
            Update update = this.packageReviewUpdateInfo(ltsReviewItems);
            ltsBaseInfoOperation.updateLtsReviewInfo(query, update);
            return new MultiResponse().message("success").code(200);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 校验修改发布评审单
     *
     * @param ltsReviewItems LTS评审单信息
     * @param userId         用户Id
     * @throws BusinessException 异常
     */
    private void validateLtsModifyReview(LtsReviewItems ltsReviewItems, String userId) throws BusinessException {
        if (ObjectUtils.isEmpty(ltsReviewItems) || StringUtils.isBlank(ltsReviewItems.getId())) {
            throw new BusinessException("Review is null.", 400);
        }
        //
        Criteria criteria = new Criteria();
        criteria.and("_id").ne(ltsReviewItems.getId());
        criteria.and("reviewName").is(ltsReviewItems.getReviewName());
        criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
        List<LtsReviewItems> ltsReviewItemsList = ltsBaseInfoOperation.queryLtsReview(Query.query(criteria));
        if (ltsReviewItemsList.size() > 0) {
            throw new BusinessException("Review is duplicated.", 400);
        }
        this.validateUpdaterIdIsReviewer(ltsReviewItems, userId);
    }

    /**
     * 校验修改人是否为评审单中人员
     *
     * @param ltsReviewItems 修改信息
     * @param userId         用户id
     * @throws BusinessException 异常
     */
    private void validateUpdaterIdIsReviewer(LtsReviewItems ltsReviewItems, String userId) throws BusinessException {
        List<String> idList = new ArrayList<>();
        idList.add(ltsReviewItems.getCreatorId());
        idList.add(ltsReviewItems.getDecisionMakerId());
        if (!idList.contains(userId)) {
            throw new BusinessException("Modification failed, no permission", 400);
        }
    }

    /**
     * 封装评审单更新信息
     *
     * @param ltsReviewItems 评审单信息
     * @return update 更新信息
     */
    private Update packageReviewUpdateInfo(LtsReviewItems ltsReviewItems) {
        return Update.update("_id", ltsReviewItems.getId())
                .set("reviewName", ltsReviewItems.getReviewName())
                .set("updaterId", ltsReviewItems.getUpdaterId())
                .set("updaterName", ltsReviewItems.getUpdaterName())
                .set("updateTime", ltsReviewItems.getUpdateTime())
                .set("decisionMakerId", ltsReviewItems.getDecisionMakerId())
                .set("decisionMakerName", ltsReviewItems.getDecisionMakerName())
                .set("releaseDescription", ltsReviewItems.getReleaseDescription());
    }

    /**
     * 富文本防御xss攻击
     *
     * @param ltsReviewItems 评审单信息
     */
    private void defenseXss(LtsReviewItems ltsReviewItems) {
        String richText = ltsReviewItems.getReleaseDescription();
        // 对文本转义
        Safelist safelist = DefenseXssUtil.getSafeList();
        richText = DefenseXssUtil.htmlStr(richText, safelist);
        ltsReviewItems.setReleaseDescription(richText);
    }

    /**
     * 新增sig组信息
     *
     * @param ltsReviewSigModel SIG组信息
     * @param userId            用户ID
     * @return MultiResponse 新增成功信息
     */
    @Override
    public MultiResponse addLtsReviewSig(LtsReviewSigModel ltsReviewSigModel, String userId) {
        try {
            // 1.横向鉴权
            if (releaseconfigurationDelegate.verifyPermissions(userId, "openEuler")) {
                throw new BusinessException("no permission", 400);
            }
            if (StringUtils.isBlank(ltsReviewSigModel.getSigName())) {
                throw new BusinessException("sigName is null", 400);
            }
            Criteria criteria = new Criteria();
            criteria.and("sigName").is(ltsReviewSigModel.getSigName());
            criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
            List<LtsReviewSigModel> ltsReviewSigModelList = ltsBaseInfoOperation.queryLtsReviewSig(Query.query(criteria));
            if (!ltsReviewSigModelList.isEmpty()) {
                throw new BusinessException("Sig is already exists", 400);
            }
            LtsReviewSigModel reviewSig = new LtsReviewSigModel();
            GiteeRepoPermissionPO creatorInfo = giteeRepoOperation.findGiteeById(userId).get(0);
            reviewSig.setDelFlag(YesOrNoEnum.NO.getCode());
            reviewSig.setUsedFlag(YesOrNoEnum.NO.getCode());
            reviewSig.setCreatorId(userId);
            reviewSig.setCreatorName(creatorInfo.getUserName());
            reviewSig.setSigName(ltsReviewSigModel.getSigName());
            reviewSig.setCreateTime(dateFormat.format(new Date()));
            ltsBaseInfoOperation.saveLtsReviewSig(reviewSig);
            return new MultiResponse().code(200).message("success");
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 获取全部sig组信息
     *
     * @param userId 用户id
     * @return sig信息
     */
    @Override
    public MultiResponse getLtsReviewSigs(String userId) {
        try {
            // 1.横向鉴权
            if (releaseconfigurationDelegate.verifyPermissions(userId, "openEuler")) {
                throw new BusinessException("no permission", 400);
            }
            Criteria criteria = new Criteria();
            criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
            Query query = new Query().with(Sort.by(Sort.Direction.ASC, "createTime"));
            query.addCriteria(criteria);
            List<LtsReviewSigModel> querySigList = ltsBaseInfoOperation.queryLtsReviewSig(query);
            for (LtsReviewSigModel querySig : querySigList) {
                Criteria itemCriteria = Criteria.where("sigId").regex(".*\\b" + querySig.getId() + "\\b.*");
                List<LtsReviewFieldItemModel> queryItem = ltsBaseInfoOperation.queryLtsReviewFieldItem(Query.query(itemCriteria));
                if (queryItem.size() > 0) {
                    querySig.setUsedFlag(YesOrNoEnum.YES.getCode());
                }
            }
            return new MultiResponse().code(200).message("success").result(querySigList);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 根据id删除sig信息
     *
     * @param sigId  sig组id
     * @param userId 用户id
     * @return 是否删除成功
     */
    @Override
    public MultiResponse deleteLtsReviewSigById(String sigId, String userId) {
        try {
            // 1.横向鉴权
            if (releaseconfigurationDelegate.verifyPermissions(userId, "openEuler")) {
                throw new BusinessException("no permission", 400);
            }
            LtsReviewSigModel reviewSigModel = ltsBaseInfoOperation.queryLtsReviewSigById(sigId);
            if (YesOrNoEnum.YES.getCode().equals(reviewSigModel.getDelFlag())) {
                throw new BusinessException("Repeated deletion !", 400);
            }
            Criteria itemCriteria = Criteria.where("sigId").regex(".*\\b" + sigId + "\\b.*");
            List<LtsReviewFieldItemModel> queryItem = ltsBaseInfoOperation.queryLtsReviewFieldItem(Query.query(itemCriteria));
            if (queryItem.size() > 0) {
                throw new BusinessException("SIG is used !", 400);
            }
            ltsBaseInfoOperation.deleteLtsReviewSig(sigId);
            return new MultiResponse().message("success").code(200);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 新增sig组信息
     *
     * @param ltsReviewSigModel SIG组信息
     * @param userId            用户ID
     * @return MultiResponse 修改成功信息
     */
    @Override
    public MultiResponse modifyLtsReviewSig(LtsReviewSigModel ltsReviewSigModel, String userId) {
        try {
            // 1.横向鉴权
            if (releaseconfigurationDelegate.verifyPermissions(userId, "openEuler")) {
                throw new BusinessException("no permission", 400);
            }
            if (YesOrNoEnum.YES.getCode().equals(ltsReviewSigModel.getDelFlag())) {
                throw new BusinessException("Illegal deletion !", 400);
            }
            Criteria criteria = new Criteria();
            criteria.and("sigName").is(ltsReviewSigModel.getSigName());
            criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
            criteria.and("_id").ne(ltsReviewSigModel.getId());
            List<LtsReviewSigModel> ltsReviewSigModelList = ltsBaseInfoOperation.queryLtsReviewSig(Query.query(criteria));
            if (!ltsReviewSigModelList.isEmpty()) {
                throw new BusinessException("Sig is already exists", 400);
            }
            GiteeRepoPermissionPO updaterInfo = giteeRepoOperation.findGiteeById(userId).get(0);
            ltsReviewSigModel.setUpdaterId(userId);
            ltsReviewSigModel.setUpdaterName(updaterInfo.getUserName());
            ltsReviewSigModel.setUpdateTime(dateFormat.format(new Date()));
            Query query = Query.query(Criteria.where("_id").is(ltsReviewSigModel.getId()));
            Update update = this.packageReviewSigUpdateInfo(ltsReviewSigModel);
            ltsBaseInfoOperation.updateLtsReviewSigInfo(query, update);
            return new MultiResponse().message("success").code(200);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 封装评审单sig更新信息
     *
     * @param ltsReviewSigModel 评审单sig信息
     * @return update 更新信息
     */
    private Update packageReviewSigUpdateInfo(LtsReviewSigModel ltsReviewSigModel) {
        return Update.update("_id", ltsReviewSigModel.getId())
                .set("sigName", ltsReviewSigModel.getSigName())
                .set("updaterId", ltsReviewSigModel.getUpdaterId())
                .set("updaterName", ltsReviewSigModel.getUpdaterName())
                .set("updateTime", ltsReviewSigModel.getUpdateTime());
    }

    /**
     * 新增sig组成员
     *
     * @param ltsReviewSigMemberModel sig组成员信息
     * @param userId                  用户Id
     * @return 新增成功信息
     */
    @Override
    public MultiResponse addLtsReviewSigMember(LtsReviewSigMemberModel ltsReviewSigMemberModel, String userId) {
        try {
            // 1.横向鉴权
            if (releaseconfigurationDelegate.verifyPermissions(userId, "openEuler")) {
                throw new BusinessException("no permission", 400);
            }
            if (StringUtils.isBlank(ltsReviewSigMemberModel.getSigId()) || StringUtils.isBlank(ltsReviewSigMemberModel.getSigMemberId()) || StringUtils.isBlank(ltsReviewSigMemberModel.getSigMemberRole())) {
                throw new BusinessException("sigMessage is null", 400);
            }
            Criteria criteria = new Criteria();
            criteria.and("sigId").is(ltsReviewSigMemberModel.getSigId());
            criteria.and("sigMemberId").is(ltsReviewSigMemberModel.getSigMemberId());
            criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
            List<LtsReviewSigMemberModel> ltsReviewSigMemberModelList = ltsBaseInfoOperation.queryLtsReviewSigMember(Query.query(criteria));
            if (!ltsReviewSigMemberModelList.isEmpty()) {
                throw new BusinessException("SigMember is already exists", 400);
            }
            LtsReviewSigMemberModel reviewSigMember = new LtsReviewSigMemberModel();
            GiteeRepoPermissionPO creatorInfo = giteeRepoOperation.findGiteeById(userId).get(0);
            GiteeRepoPermissionPO sigMemberInfo = giteeRepoOperation.findGiteeById(ltsReviewSigMemberModel.getSigMemberId()).get(0);
            reviewSigMember.setDelFlag(YesOrNoEnum.NO.getCode());
            reviewSigMember.setCreatorId(userId);
            reviewSigMember.setCreatorName(creatorInfo.getUserName());
            reviewSigMember.setSigId(ltsReviewSigMemberModel.getSigId());
            reviewSigMember.setSigMemberId(ltsReviewSigMemberModel.getSigMemberId());
            reviewSigMember.setSigMemberName(sigMemberInfo.getUserName());
            reviewSigMember.setSigMemberRole(ltsReviewSigMemberModel.getSigMemberRole());
            reviewSigMember.setCreateTime(dateFormat.format(new Date()));
            ltsBaseInfoOperation.saveLtsReviewSigMember(reviewSigMember);
            return new MultiResponse().code(200).message("success");
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 查询sig成员信息表
     *
     * @param ltsReviewSigMemberModel sig成员查询信息
     * @param userId                  用户Id
     * @return 成员信息列表
     */
    @Override
    public MultiResponse getLtsReviewSigMembers(LtsReviewSigMemberModel ltsReviewSigMemberModel, String userId) {
        try {
            // 1.横向鉴权
            if (releaseconfigurationDelegate.verifyPermissions(userId, "openEuler")) {
                throw new BusinessException("no permission", 400);
            }
            Criteria criteria = new Criteria();
            criteria.and("sigId").is(ltsReviewSigMemberModel.getSigId());
            criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
            Query query = Query.query(criteria).with(Sort.by(Sort.Direction.ASC, "createTime"));
            long totalNumber = ltsBaseInfoOperation.queryLtsReviewSigMemberTotalNum(query);
            // 分页信息
            int skipCount = (ltsReviewSigMemberModel.getCurrentPage() - 1) * ltsReviewSigMemberModel.getPageSize();
            query.skip(skipCount).limit(ltsReviewSigMemberModel.getPageSize());
            List<LtsReviewSigMemberModel> sigMemberModelInfos = ltsBaseInfoOperation.queryLtsReviewSigMember(query);
            Map<String, Object> result = new HashedMap<>();
            result.put("totalNumber", totalNumber);
            result.put("sigMembers", sigMemberModelInfos);
            return new MultiResponse().result(result).message("success").code(200);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 根据id删除sig成员
     *
     * @param sigMemberId 成员id
     * @param userId      用户id
     * @return new MultiResponse() 是否删除成功信息
     */
    @Override
    public MultiResponse deleteLtsReviewSigMemberById(String sigMemberId, String userId) {
        try {
            // 1.横向鉴权
            if (releaseconfigurationDelegate.verifyPermissions(userId, "openEuler")) {
                throw new BusinessException("no permission", 400);
            }
            List<String> sigMemberIdList;
            if (sigMemberId.contains(",")) {
                sigMemberIdList = Arrays.asList(sigMemberId.split(","));
            } else {
                sigMemberIdList = new ArrayList<>();
                sigMemberIdList.add(sigMemberId);
            }
            for (String memberId : sigMemberIdList) {
                LtsReviewSigMemberModel querySigMemberModel = ltsBaseInfoOperation.queryLtsReviewSigMemberById(memberId);
                if (YesOrNoEnum.YES.getCode().equals(querySigMemberModel.getDelFlag())) {
                    throw new BusinessException("Repeated deletion !", 400);
                }
            }
            ltsBaseInfoOperation.deleteLtsReviewSigMemberById(sigMemberIdList);
            return new MultiResponse().message("success").code(200);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 修改成员信息
     *
     * @param ltsReviewSigMemberModel 成员信息
     * @param userId                  用户id
     * @return 是否修改成功消息
     */
    @Override
    public MultiResponse modifyLtsReviewSigMember(LtsReviewSigMemberModel ltsReviewSigMemberModel, String userId) {
        try {
            // 1.横向鉴权
            if (releaseconfigurationDelegate.verifyPermissions(userId, "openEuler")) {
                throw new BusinessException("no permission", 400);
            }
            if (YesOrNoEnum.YES.getCode().equals(ltsReviewSigMemberModel.getDelFlag())) {
                throw new BusinessException("Illegal deletion !", 400);
            }
            GiteeRepoPermissionPO updaterInfo = giteeRepoOperation.findGiteeById(userId).get(0);
            GiteeRepoPermissionPO sigMemberInfo = giteeRepoOperation.findGiteeById(ltsReviewSigMemberModel.getSigMemberId()).get(0);
            ltsReviewSigMemberModel.setUpdaterId(userId);
            ltsReviewSigMemberModel.setUpdaterName(updaterInfo.getUserName());
            ltsReviewSigMemberModel.setUpdateTime(dateFormat.format(new Date()));
            ltsReviewSigMemberModel.setSigMemberName(sigMemberInfo.getUserName());
            Query query = Query.query(Criteria.where("_id").is(ltsReviewSigMemberModel.getId()));
            Update update = this.packageSigMemberUpdateInfo(ltsReviewSigMemberModel);
            ltsBaseInfoOperation.updateLtsReviewSigMemberInfo(query, update);
            return new MultiResponse().message("success").code(200);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 封装评审单sig成员更新信息
     *
     * @param ltsReviewSigMemberModel 评审单sig成员信息
     * @return update 更新信息
     */
    private Update packageSigMemberUpdateInfo(LtsReviewSigMemberModel ltsReviewSigMemberModel) {
        return Update.update("_id", ltsReviewSigMemberModel.getId())
                .set("updaterId", ltsReviewSigMemberModel.getUpdaterId())
                .set("updaterName", ltsReviewSigMemberModel.getUpdaterName())
                .set("updateTime", ltsReviewSigMemberModel.getUpdateTime())
                .set("sigMemberId", ltsReviewSigMemberModel.getSigMemberId())
                .set("sigMemberName", ltsReviewSigMemberModel.getSigMemberName())
                .set("sigMemberRole", ltsReviewSigMemberModel.getSigMemberRole());
    }

    /**
     * 查询lts版本评审领域列表
     *
     * @param userId 用户id
     * @return 领域列表实体
     */
    @Override
    public MultiResponse getLtsReviewFields(String userId) {
        try {
            // 1.横向鉴权
            if (releaseconfigurationDelegate.verifyPermissions(userId, "openEuler")) {
                throw new BusinessException("no permission", 400);
            }
            Criteria criteria = new Criteria();
            criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
            Query query = new Query().with(Sort.by(Sort.Direction.ASC, "dataSort"));
            query.addCriteria(criteria);
            return new MultiResponse().code(200).message("success").result(ltsBaseInfoOperation.queryLtsReviewField(query));
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 查询lts版本评审领域评审项列表
     *
     * @param ltsReviewFieldItemModel 查询评审项实体
     * @param userId                  用户id
     * @return 领域评审项列表实体
     */
    @Override
    public MultiResponse getLtsReviewFieldItems(LtsReviewFieldItemModel ltsReviewFieldItemModel, String userId) {
        try {
            // 1.横向鉴权
            if (releaseconfigurationDelegate.verifyPermissions(userId, "openEuler")) {
                throw new BusinessException("no permission", 400);
            }
            Criteria criteria = new Criteria();
            criteria.and("fieldId").is(ltsReviewFieldItemModel.getFieldId());
            criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
            Query query = Query.query(criteria).with(Sort.by(Sort.Direction.ASC, "dataSort"));
            long totalNumber = ltsBaseInfoOperation.queryLtsReviewFieldItemTotalNum(query);
            // 分页信息
            int skipCount = (ltsReviewFieldItemModel.getCurrentPage() - 1) * ltsReviewFieldItemModel.getPageSize();
            query.skip(skipCount).limit(ltsReviewFieldItemModel.getPageSize());
            List<LtsReviewFieldItemModel> ltsReviewFieldItemModelInfos = ltsBaseInfoOperation.queryLtsReviewFieldItem(query);
            for (LtsReviewFieldItemModel ltsReviewFieldItemModelInfo : ltsReviewFieldItemModelInfos) {
                String[] sigIds = ltsReviewFieldItemModelInfo.getSigId().split(",");
                List<String> sigNames = new ArrayList<>();
                for (String sigId : sigIds) {
                    List<LtsReviewSigModel> sigInfos = ltsBaseInfoOperation.queryLtsReviewSig(Query.query(Criteria.where("_id").is(sigId)));
                    if (!CollectionUtils.isEmpty(sigInfos)) {
                        sigNames.add(sigInfos.get(0).getSigName());
                    }
                }
                ltsReviewFieldItemModelInfo.setSigName(String.join(",", sigNames));
            }
            Map<String, Object> result = new HashedMap<>();
            result.put("totalNumber", totalNumber);
            result.put("items", ltsReviewFieldItemModelInfos);
            return new MultiResponse().result(result).message("success").code(200);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 修改评审领域评审项（仅可修改责任团队和sig组id）
     *
     * @param ltsReviewFieldItemModel 修改信息
     * @param userId                  用户id
     * @return 修改成功信息
     */
    @Override
    public MultiResponse modifyLtsReviewFieldItem(LtsReviewFieldItemModel ltsReviewFieldItemModel, String userId) {
        try {
            // 1.横向鉴权
            if (releaseconfigurationDelegate.verifyPermissions(userId, "openEuler")) {
                throw new BusinessException("no permission", 400);
            }
            if (YesOrNoEnum.YES.getCode().equals(ltsReviewFieldItemModel.getDelFlag())) {
                throw new BusinessException("Illegal deletion !", 400);
            }
            Query query = Query.query(Criteria.where("_id").is(ltsReviewFieldItemModel.getId()));
            Update update = this.packageFieldItemUpdateInfo(ltsReviewFieldItemModel);
            ltsBaseInfoOperation.updateLtsReviewFieldItemInfo(query, update);
            return new MultiResponse().message("success").code(200);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 封装评审单评审项信息
     *
     * @param ltsReviewFieldItemModel 评审单评审项信息
     * @return update 更新信息
     */
    private Update packageFieldItemUpdateInfo(LtsReviewFieldItemModel ltsReviewFieldItemModel) {
        // 仅更新责任团队名称和sig组id
        return Update.update("_id", ltsReviewFieldItemModel.getId())
                .set("sigId", ltsReviewFieldItemModel.getSigId())
                .set("responsibleTeam", ltsReviewFieldItemModel.getResponsibleTeam());
    }

    /**
     * 添加版本评审信息
     *
     * @param ltsReviewVersionModel 版本评审实体
     * @param userId                用户id
     * @return 添加成功信息
     */
    @Override
    public MultiResponse addLtsReviewVersion(LtsReviewVersionModel ltsReviewVersionModel, String userId) {
        try {
            // 1.横向鉴权
            if (releaseconfigurationDelegate.verifyPermissions(userId, "openEuler")) {
                throw new BusinessException("no permission", 400);
            }
            if (StringUtils.isBlank(ltsReviewVersionModel.getVersionName())) {
                throw new BusinessException("versionName is null", 400);
            }
            Criteria criteria = new Criteria();
            criteria.and("versionName").is(ltsReviewVersionModel.getVersionName());
            criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
            List<LtsReviewVersionModel> ltsReviewVersionModelList = ltsBaseInfoOperation.queryLtsReviewVersion(Query.query(criteria));
            if (!ltsReviewVersionModelList.isEmpty()) {
                throw new BusinessException("Version is already exists", 400);
            }
            LtsReviewVersionModel reviewVersion = new LtsReviewVersionModel();
            GiteeRepoPermissionPO creatorInfo = giteeRepoOperation.findGiteeById(userId).get(0);
            reviewVersion.setDelFlag(YesOrNoEnum.NO.getCode());
            reviewVersion.setUsedFlag(YesOrNoEnum.NO.getCode());
            reviewVersion.setCreatorId(userId);
            reviewVersion.setCreatorName(creatorInfo.getUserName());
            reviewVersion.setVersionName(ltsReviewVersionModel.getVersionName());
            reviewVersion.setCreateTime(dateFormat.format(new Date()));
            ltsBaseInfoOperation.saveLtsReviewRevision(reviewVersion);
            return new MultiResponse().code(200).message("success");
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 获取版本列表
     *
     * @param userId 用户id
     * @return 版本列表信息
     */
    @Override
    public MultiResponse getLtsReviewVersionList(LtsReviewVersionModel ltsReviewVersionModel, String userId) {
        try {
            // 1.横向鉴权
            if (releaseconfigurationDelegate.verifyPermissions(userId, "openEuler")) {
                throw new BusinessException("no permission", 400);
            }
            Criteria criteria = new Criteria();
            criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
            if (StringUtils.isNotBlank(ltsReviewVersionModel.getVersionName())) {
                criteria.and("versionName").regex(RegexUtils.escapeRegExp(ltsReviewVersionModel.getVersionName() ), "i");
            }
            Query query = new Query().with(Sort.by(Sort.Direction.ASC, "createTime"));
            query.addCriteria(criteria);
            long totalNum = ltsBaseInfoOperation.queryLtsReviewVersionTotalNum(query);
            int skipCount = (ltsReviewVersionModel.getCurrentPage() - 1) * ltsReviewVersionModel.getPageSize();
            query.skip(skipCount).limit(ltsReviewVersionModel.getPageSize());
            List<LtsReviewVersionModel> ltsReviewVersionModelList = ltsBaseInfoOperation.queryLtsReviewVersion(query);
            for (LtsReviewVersionModel queryVersion : ltsReviewVersionModelList) {
                Criteria itemCriteria = Criteria.where("reviewName").is(queryVersion.getVersionName());
                List<LtsReviewItems> queryItem = ltsBaseInfoOperation.queryLtsReview(Query.query(itemCriteria));
                if (queryItem.size() > 0) {
                    queryVersion.setUsedFlag(YesOrNoEnum.YES.getCode());
                }
            }
            Map<String, Object> result = new HashMap<>();
            result.put("totalNum", totalNum);
            result.put("versions", ltsReviewVersionModelList);
            return new MultiResponse().code(200).message("success").result(result);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 删除版本信息
     *
     * @param versionId 版本id
     * @param userId    用户id
     * @return 删除成功信息
     */
    @Override
    public MultiResponse deleteLtsReviewVersionById(String versionId, String userId) {
        try {
            // 1.横向鉴权
            if (releaseconfigurationDelegate.verifyPermissions(userId, "openEuler")) {
                throw new BusinessException("no permission", 400);
            }
            if (StringUtils.isBlank(versionId)) {
                throw new BusinessException("versionId is null", 400);
            }
            List<String> versionIdList;
            if (versionId.contains(",")) {
                versionIdList = Arrays.asList(versionId.split(","));
            } else {
                versionIdList = Collections.singletonList(versionId);
            }
            for (String vesion : versionIdList) {
                Criteria criteria = new Criteria();
                criteria.and("id").is(vesion);
                List<LtsReviewVersionModel> ltsReviewVersionModels = ltsBaseInfoOperation.queryLtsReviewVersion(Query.query(criteria));
                if (ltsReviewVersionModels.isEmpty()) {
                    throw new BusinessException("No such version!", 400);
                }
                if (YesOrNoEnum.YES.getCode().equals(ltsReviewVersionModels.get(0).getDelFlag())) {
                    throw new BusinessException("Repeated deletion!", 400);
                }
                Criteria itemCriteria = Criteria.where("reviewName").is(ltsReviewVersionModels.get(0).getVersionName());
                List<LtsReviewItems> queryItem = ltsBaseInfoOperation.queryLtsReview(Query.query(itemCriteria));
                if (queryItem.size() > 0) {
                    throw new BusinessException("Version is used!", 400);
                }
            }
            ltsBaseInfoOperation.batchDeleteLtsReviewVersion(versionIdList);
            return new MultiResponse().message("success").code(200);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 修改版本信息
     *
     * @param ltsReviewVersionModel 版本实体
     * @param userId                用户id
     * @return 修改成功信息
     */
    @Override
    public MultiResponse modifyLtsReviewVersion(LtsReviewVersionModel ltsReviewVersionModel, String userId) {
        try {
            // 1.横向鉴权
            if (releaseconfigurationDelegate.verifyPermissions(userId, "openEuler")) {
                throw new BusinessException("no permission", 400);
            }
            if (YesOrNoEnum.YES.getCode().equals(ltsReviewVersionModel.getDelFlag())) {
                throw new BusinessException("Illegal deletion !", 400);
            }
            Criteria criteria = new Criteria();
            criteria.and("versionName").is(ltsReviewVersionModel.getVersionName());
            criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
            criteria.and("_id").ne(ltsReviewVersionModel.getId());
            List<LtsReviewVersionModel> ltsReviewVersionModels = ltsBaseInfoOperation.queryLtsReviewVersion(Query.query(criteria));
            if (!ltsReviewVersionModels.isEmpty()) {
                throw new BusinessException("Version is already exists", 400);
            }
            GiteeRepoPermissionPO updaterInfo = giteeRepoOperation.findGiteeById(userId).get(0);
            ltsReviewVersionModel.setUpdaterId(userId);
            ltsReviewVersionModel.setUpdaterName(updaterInfo.getUserName());
            ltsReviewVersionModel.setUpdateTime(dateFormat.format(new Date()));
            Query query = Query.query(Criteria.where("_id").is(ltsReviewVersionModel.getId()));
            Update update = this.packageReviewVersionUpdateInfo(ltsReviewVersionModel);
            ltsBaseInfoOperation.updateLtsReviewVersionInfo(query, update);
            return new MultiResponse().message("success").code(200);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }

    /**
     * 封装version更新信息
     *
     * @param ltsReviewVersionModel version信息
     * @return update 更新信息
     */
    private Update packageReviewVersionUpdateInfo(LtsReviewVersionModel ltsReviewVersionModel) {
        return Update.update("_id", ltsReviewVersionModel.getId())
                .set("versionName", ltsReviewVersionModel.getVersionName())
                .set("updaterId", ltsReviewVersionModel.getUpdaterId())
                .set("updaterName", ltsReviewVersionModel.getUpdaterName())
                .set("updateTime", ltsReviewVersionModel.getUpdateTime());
    }

    /**
     * 获取所有版本信息-新建评审单时查询
     *
     * @param userId 用户id
     * @return 所有版本信息
     */
    @Override
    public MultiResponse getAllLtsReviewVersions(String userId) {
        try {
            // 1.横向鉴权
            if (releaseconfigurationDelegate.verifyPermissions(userId, "openEuler")) {
                throw new BusinessException("no permission", 400);
            }
            Criteria criteria = new Criteria();
            criteria.and("delFlag").is(YesOrNoEnum.NO.getCode());
            Query query = new Query().with(Sort.by(Sort.Direction.ASC, "createTime"));
            query.addCriteria(criteria);
            // 2.查询所有的版本信息
            List<LtsReviewVersionModel> ltsReviewVersionModelList = ltsBaseInfoOperation.queryLtsReviewVersion(query);
            // 3.只提取出版本号名称信息
            List<String> versionNameList = ltsReviewVersionModelList.stream().filter(model -> YesOrNoEnum.NO.getCode().equals(model.getUsedFlag())).map(LtsReviewVersionModel::getVersionName).collect(Collectors.toList());
            return new MultiResponse().code(200).message("success").result(versionNameList);
        } catch (BusinessException e) {
            return new MultiResponse().message(e.getErrorMessage()).code(e.getCode());
        }
    }
}