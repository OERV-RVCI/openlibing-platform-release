package com.openlibing.platformrelease.business.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.openlibing.common.pojo.entity.OpenLiBingUserInfoEntity;
import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.platformrelease.business.dto.base.ReleaseFieldItemsReviewDTO;
import com.openlibing.platformrelease.business.dto.base.ReleaseFieldReviewDTO;
import com.openlibing.platformrelease.business.dto.base.ReleaseReviewDTO;
import com.openlibing.platformrelease.business.dto.config.ReleaseFieldDTO;
import com.openlibing.platformrelease.business.dto.config.ReleaseFieldItemsDTO;
import com.openlibing.platformrelease.business.entity.base.ReleaseFieldItemsReviewEntity;
import com.openlibing.platformrelease.business.entity.base.ReleaseResultEntity;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewEntity;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewVirusScanEntity;
import com.openlibing.platformrelease.business.entity.config.ReleaseCentralRepoInfoEntity;
import com.openlibing.platformrelease.business.entity.config.ReleaseFieldEntity;
import com.openlibing.platformrelease.business.entity.config.ReleaseGroupEntity;
import com.openlibing.platformrelease.business.entity.config.ReleaseTemplateEntity;
import com.openlibing.platformrelease.business.enums.DelFlagEnum;
import com.openlibing.platformrelease.business.enums.ExecuteStatusEnum;
import com.openlibing.platformrelease.business.enums.ReleaseMethod;
import com.openlibing.platformrelease.business.enums.ReleaseStatus;
import com.openlibing.platformrelease.business.mapper.base.ReleaseFieldItemsReviewDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseFieldReviewDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseResultDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewVirusScanDao;
import com.openlibing.platformrelease.business.mapper.common.UserBasicInfoDao;
import com.openlibing.platformrelease.business.mapper.config.ReleaseCentralRepoInfoDao;
import com.openlibing.platformrelease.business.mapper.config.ReleaseFieldDao;
import com.openlibing.platformrelease.business.mapper.config.ReleaseGroupDao;
import com.openlibing.platformrelease.business.mapper.config.ReleaseTemplateDao;
import com.openlibing.platformrelease.business.mapper.config.ReleaseTemplateRepoDao;
import com.openlibing.platformrelease.business.query.RepoPageQuery;
import com.openlibing.platformrelease.business.query.ReviewPageQuery;
import com.openlibing.platformrelease.business.query.TemplatePageQuery;
import com.openlibing.platformrelease.business.service.CommonService;
import com.openlibing.platformrelease.business.service.ReleaseBaseService;
import com.openlibing.platformrelease.business.service.ReleaseSoftwareBuildDataService;
import com.openlibing.platformrelease.business.vo.base.ReleaseResultVo;
import com.openlibing.platformrelease.business.vo.base.ReleaseReviewVirusScanVo;
import com.openlibing.platformrelease.business.vo.base.ReleaseReviewVo;
import com.openlibing.platformrelease.business.vo.base.RepoVo;
import com.openlibing.platformrelease.business.vo.config.HwProjectInfoVo;
import com.openlibing.platformrelease.business.vo.config.ReleaseCentralRepoInfoVo;
import com.openlibing.platformrelease.business.vo.config.ReleaseGroupVo;
import com.openlibing.platformrelease.business.vo.config.ReleaseTemplateVo;
import com.openlibing.platformrelease.common.aop.ratelimiter.RequestLimiter;
import com.openlibing.platformrelease.common.constants.NumberConstant;
import com.openlibing.platformrelease.common.page.PageData;
import com.openlibing.platformrelease.common.utils.ConvertUtils;
import com.openlibing.platformrelease.common.utils.EmailUtil;
import com.openlibing.platformrelease.openeuler.entity.bo.EmailBO;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Description: 发布基础功能
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
@Slf4j
@Service
public class ReleaseBaseServiceImpl extends ServiceImpl<ReleaseGroupDao, ReleaseGroupEntity>
    implements ReleaseBaseService {

    @Value("${obs.endpoint}")
    private String obsEndPoint;

    // PyPI仓库URL
    @Value("${release.pypi.repository.url}")
    public String pypiRepositoryUrl;

    @Resource
    private ReleaseReviewDao releaseReviewDao;// 发布评审单
    @Resource
    private ReleaseGroupDao releaseGroupDao; // 发布分组
    @Resource
    private ReleaseTemplateDao releaseTemplateDao; // 发布模板
    @Resource
    private ReleaseTemplateRepoDao releaseTemplateRepoDao; // 发布模板仓库关联
    @Resource
    private ReleaseReviewVirusScanDao releaseReviewVirusScanDao; // 发布评审单病毒扫描详情
    @Resource
    private ReleaseFieldReviewDao releaseFieldReviewDao;// 评审单评审领域表
    @Resource
    private ReleaseFieldItemsReviewDao releaseFieldItemReviewDao;// 评审单评审项表

    @Autowired
    private ReleaseDecisionServiceImpl releaseDecisionServiceImpl;

    @Autowired
    private ExternalInterfaceServiceImpl externalInterfaceServiceImpl;

    @Autowired
    private SafeScanServiceImpl safeScanServiceImpl;
    @Autowired
    private ReleaseFieldDao releaseFieldDao;

    @Autowired
    private ReleaseRepoTagHandleServiceImpl releaseRepoTagHandleServiceImpl;

    @Resource
    ReleaseSoftwareBuildDataService releaseSoftwareBuildDataService;

    @Resource
    UserBasicInfoDao userBasicInfoDao;

    @Resource
    CommonService commonService;

    @Autowired
    private ReleaseResultDao releaseResultDao;

    @Autowired
    private ReleaseCentralRepoInfoDao releaseCentralRepoInfoDao;

    // openlibing系统域名
    @Value("${openlibing.domain}")
    private String openlibingDomain;

    /**
     * 查询发布分组树
     * @param userId
     * @param projectId
     * @return
     */
    @Override
    public DataResult<List<ReleaseGroupVo>> queryReleaseGroupTree(String userId, String projectId) {
        List<ReleaseGroupEntity> groupEntityList = releaseGroupDao.selectList(new LambdaQueryWrapper<ReleaseGroupEntity>()
                .eq(ReleaseGroupEntity::getDelFlag, DelFlagEnum.NO.getCode())
                .eq(StringUtils.isNotBlank(projectId), ReleaseGroupEntity::getProjectId, projectId)
                .orderByDesc(ReleaseGroupEntity::getSortOrder));
        List<ReleaseGroupVo> groupVoList = ConvertUtils.sourceToTarget(groupEntityList, ReleaseGroupVo.class);
        return DataResult.successData(buildTree(groupVoList, 0));
    }

    // 递归生成树形结构
    public List<ReleaseGroupVo> buildTree(List<ReleaseGroupVo> source, Integer pid) {
        List<ReleaseGroupVo> tree = new LinkedList<>();
        for (ReleaseGroupVo vo : source) {
            if (vo.getParentId().equals(pid)) {
                vo.setChild(buildTree(source, vo.getId()));
                tree.add(vo);
            }
        }
        return CollectionUtils.isNotEmpty(tree) ? tree : null;
    }

    /**
     * 查询发布模板分页
     * @param userId
     * @param query
     * @return
     */
    @Override
    public DataResult<PageData<ReleaseTemplateVo>> queryReleaseTemplatePage(String userId, String projectId, TemplatePageQuery query) {
        // 查询模板分页数据
        Page<Object> page = query.toPageRequest();
        List<ReleaseTemplateVo> templateVoPage = releaseReviewDao.queryReleaseTemplatePage(page, projectId, query);

        return DataResult.successData(new PageData<>(templateVoPage, page.getTotal()));
    }

    /**
     * 查询模板配置仓库分页
     * @param userId
     * @param projectId
     * @param query
     * @return
     */
    @Override
    public DataResult<PageData<RepoVo>> queryTemplateRepoList(String userId, String projectId, RepoPageQuery query) {
        Page<Object> page = query.toPageRequest();
        List<RepoVo> repoList = releaseReviewDao.queryTemplateRepoList(page, query, projectId);
        return DataResult.successData(new PageData<>(repoList, page.getTotal()));
    }

    /**
     * 手动添加发布评审单
     * @param userId
     * @param projectId
     * @param dto
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public DataResult<Integer> addReleaseReview(String userId, String projectId, ReleaseReviewDTO dto) {
        try {
            List<ReleaseReviewVirusScanVo> softwarePackageList = dto.getScanVirusScanVoList();
            if (NumberConstant.INTEGER_TWO.equals(dto.getSoftwareDownloadType())) {
                dto.setReleaseMethod(ReleaseMethod.REPO_RELEASE.code);
                if (dto.getRepoId() == null || dto.getTagSource() == null || StringUtils.isBlank(dto.getTagSourceData())
                    || StringUtils.isBlank(dto.getTagMessage()) || StringUtils.isBlank(dto.getTagName())) {
                    return DataResult.failureMessage("必要参数不能为空");
                }
            } else {
                if (StringUtils.isBlank(dto.getReleaseMethod())) {
                    return DataResult.failureMessage("请选择发布方式");
                }

                if (ReleaseStatus.IN_REVIEW.value.equals(dto.getOperation())) {
                    if (CollectionUtils.isEmpty(softwarePackageList)) {
                        return DataResult.failureMessage("请选择制品包");
                    }
                }

                if (dto.getReleaseMethod().contains("1")) {
                    if (StringUtils.isBlank(dto.getPipelineId())) {
                        return DataResult.failureMessage("请填写流水线ID");
                    }
                }
                if (dto.getReleaseMethod().contains("2")) {
                    if (dto.getRepoId() == null
                        ||  StringUtils.isBlank(dto.getTagMessage())
                        || StringUtils.isBlank(dto.getTagName())) {
                        return DataResult.failureMessage("必要参数不能为空");
                    }
                }
            }
            // 查询该评审单是否存在
            ReleaseReviewEntity reviewEntityOld = releaseReviewDao.selectById(dto.getId());
            // 初次创建发布单
            if (reviewEntityOld == null) {
                return DataResult.failureMessage("该评审单不存在");
            }

            if (NumberConstant.INTEGER_ONE.equals(reviewEntityOld.getVirusScanStatus())) {
                return DataResult.failureMessage("病毒扫描执行中，扫描结束后再进行操作");
            }
            if (!userId.equals(reviewEntityOld.getCreatorId())) {
                return DataResult.failureMessage("无修改权限");
            }
            if (reviewEntityOld.getReviewStatus() != ReleaseStatus.SAVE.code) {
                return DataResult.failureMessage("该评审单处于非编辑状态，无法进行修改");
            }

            dto.setCreatorId(userId);
            ReleaseReviewEntity reviewEntity = ConvertUtils.sourceToTarget(dto, ReleaseReviewEntity.class);
            reviewEntity.setProjectId(reviewEntityOld.getProjectId());
            // 设置评审单状态
            reviewEntity.setReviewStatus(ReleaseStatus.getStatus(dto.getOperation()).code);

            // 有选择发布仓地址 进行校验发布仓地址是否在该项目下,tag是否存在
            if (dto.getReleaseMethod().contains(ReleaseMethod.REPO_RELEASE.code)) {
                RepoVo repoVo = releaseTemplateDao.queryRepoById(dto.getRepoId());
                // 验证仓库是否在该项目下
                if (repoVo == null || !projectId.equals(repoVo.getProjectId())) {
                    return DataResult.failureMessage("仓库不在该项目下");
                }

                String repoUrl = repoVo.getRepoUrl();
                if (ExecuteStatusEnum.WAIT.getCode().equals(reviewEntityOld.getReleaseTagStatus())
                    || ExecuteStatusEnum.FAIL.getCode().equals(reviewEntityOld.getReleaseTagStatus())) {
                    if (StringUtils.isNotBlank(repoUrl)) {
                        List<String> exitingTags = releaseRepoTagHandleServiceImpl.queryRepoTagList(projectId, repoUrl);
                        if (exitingTags.contains(dto.getTagName())) {
                            return DataResult.failureMessage("该仓库已存在同名tag");
                        }
                    }
                }
            }

            // 查询模板
            ReleaseTemplateEntity templateEntity = releaseTemplateDao.selectOne(
                new LambdaQueryWrapper<ReleaseTemplateEntity>().eq(ReleaseTemplateEntity::getId, dto.getTemplateId())
                    .eq(ReleaseTemplateEntity::getProjectId, projectId));

            // 提交评审的时候选择线下评审直接将状态设置为签发中
            if (ReleaseStatus.IN_REVIEW.value.equals(dto.getOperation())) {
                if (dto.getHaveReview() != null && dto.getHaveReview() == 2) {
                    reviewEntity.setReviewStatus(ReleaseStatus.IN_SIGNED.code);
                }
            }
            // 设置pypi的仓库id
            if (dto.getReleaseMethod().contains(ReleaseMethod.REPO_PYPI.code) && !CollectionUtils.isEmpty(
                dto.getPypiRepoIds())) {
                reviewEntity.setPypiRepoId(StringUtils.join(dto.getPypiRepoIds(), ","));
            }

            // 华为云obsendpoint保留创建时的初始数据
            reviewEntity.setObsEndpoint(reviewEntityOld.getObsEndpoint());

            // 根据表单信息插入评审项
            if (dto.getHaveReview() != null && dto.getHaveReview() == 1 && dto.getFieldItemList() != null) {
                // 非自动评审
                int reviewFiledNum = this.insertReviewFiledItem(reviewEntity, dto.getFieldItemList());
                if (ReleaseStatus.IN_REVIEW.value.equals(dto.getOperation()) && reviewFiledNum == 0) {
                    return DataResult.failureMessage("线上评审,需要选择评审项和评审专家");
                }
            }

            // 新增发布评审单
            externalInterfaceServiceImpl.insertReviewEntity(reviewEntity, templateEntity);
            LinkedHashSet<ReleaseReviewVirusScanVo> softwarePackageSet = new LinkedHashSet<>();
            if (!CollectionUtils.isEmpty(softwarePackageList)) {
                softwarePackageSet = new LinkedHashSet<>(softwarePackageList);
            }


            Integer reviewId = reviewEntity.getId();

            Boolean promiseVirusScan = true;

            if (NumberConstant.INTEGER_TWO.equals(reviewEntityOld.getVirusScanStatus())
                && NumberConstant.INTEGER_ONE.equals(reviewEntity.getSoftwareDownloadType())) {
                List<ReleaseReviewVirusScanEntity> existingRecords = releaseReviewVirusScanDao.selectList(
                    new LambdaQueryWrapper<ReleaseReviewVirusScanEntity>()
                        .eq(ReleaseReviewVirusScanEntity::getReviewId, reviewId)
                );
                List<String> filePathList = softwarePackageSet.stream()
                    .map(ReleaseReviewVirusScanVo::getFilePath)
                    .toList();
                LinkedHashSet<ReleaseReviewVirusScanEntity> existingRecordsSet =  new LinkedHashSet<>(existingRecords);
                List<String> existingFilePathList = existingRecordsSet.stream()
                    .map(ReleaseReviewVirusScanEntity::getFilePath)
                    .toList();
                // 2.1 软件包前后一致，则删除所有记录，重新保存软件包并执行病毒扫描
                if (filePathList.equals(existingFilePathList)) {
                    promiseVirusScan = false;
                }

            }
            safeScanServiceImpl.saveSoftwarePackageList(softwarePackageSet, reviewEntity, reviewEntityOld);
            // 当发布内容为源码包时，先创建Tag，再执行病毒扫描
            safeScanServiceImpl.virusScan(userId, projectId, reviewId, reviewEntityOld, promiseVirusScan);

            // 如果是提交评审，则需要给评审人发邮件通知
            if (ReleaseStatus.IN_REVIEW.value.equals(dto.getOperation())) {
                sendEmailToReviewer(reviewId);
            }
            return DataResult.successData(reviewEntity.getId());
        } catch (Exception e) {
            log.error("Failed to add release review", e);
            return DataResult.failureMessage("添加发布评审失败");
        }

    }




    @Override
    public DataResult<Integer> createReleaseReview(String userId, String projectId, ReleaseReviewDTO dto) {
        // 查询该流水线是否已存在该仓库发布评审单
        ReleaseReviewEntity reviewEntityOld = releaseReviewDao.selectOne(new LambdaQueryWrapper<ReleaseReviewEntity>()
                .eq(ReleaseReviewEntity::getDelFlag, DelFlagEnum.NO.getCode())
                .eq(ReleaseReviewEntity::getProductName, dto.getProductName())
                .eq(ReleaseReviewEntity::getProductVersion, dto.getProductVersion())
                .last("LIMIT 1"));
        if (reviewEntityOld != null) {
            return DataResult.failureMessage("该产品和版本已经创建有发布评审单");
        }

        // 获取项目的obs_endpoint
        HwProjectInfoVo hwProjectInfoVo = releaseReviewDao.queryHwProjectInfoVo(projectId);
        if (hwProjectInfoVo == null) {
            return DataResult.failureMessage("项目华为云账号信息为空，请录入账号信息");
        }
        String[] split = obsEndPoint.split("\\.");
        String obsEndpoint = split[0] + "." + hwProjectInfoVo.getRegion() + "." + split[2] + "." + split[3];
        if (!obsEndpoint.startsWith("https")) {
            obsEndpoint = "https://" + obsEndpoint + "/";
        }
        ReleaseReviewEntity reviewEntity = new ReleaseReviewEntity();
        reviewEntity.setProductName(dto.getProductName());
        reviewEntity.setProductVersion(dto.getProductVersion());
        reviewEntity.setProjectId(projectId);
        reviewEntity.setCreatorId(userId);
        reviewEntity.setObsEndpoint(obsEndpoint);
        reviewEntity.setCreatorName(releaseReviewDao.queryUserName(userId));
        reviewEntity.setAutoReview(0);
        reviewEntity.setReviewStatus(ReleaseStatus.SAVE.code);
        reviewEntity.setReleaseTagStatus(ExecuteStatusEnum.WAIT.getCode());
        reviewEntity.setVirusScanStatus(ExecuteStatusEnum.WAIT.getCode());
        int insertResult = releaseReviewDao.insert(reviewEntity);
        if (insertResult == 1) {
            return DataResult.successData(reviewEntity.getId());
        }
        return DataResult.failureMessage("创建失败，请重试");
    }

    @Override
    public DataResult<Integer> deleteReleaseReview(String userId, String projectId, Integer id) {
        ReleaseReviewEntity reviewEntityOld = releaseReviewDao.selectById(id);
        // 发布单是否存在
        if (reviewEntityOld == null) {
            return DataResult.failureMessage("该评审单不存在");
        }
        if (!userId.equals(reviewEntityOld.getCreatorId())) {
            return DataResult.failureMessage("无修改权限");
        }
        if (reviewEntityOld.getReviewStatus() != ReleaseStatus.SAVE.code) {
            return DataResult.failureMessage("该评审单处于非编辑状态，无法进行修改");
        }
        reviewEntityOld.setDelFlag(DelFlagEnum.YES.getCode());
        releaseReviewDao.updateById(reviewEntityOld);
        return DataResult.success();

    }

    /**
     * 插入评审专家
     *
     * @param reviewEntity 评审单详情内容
     * @param fieldsDTO 评审项内容
     */
    @Transactional(rollbackFor = Exception.class)
    public int insertReviewFiledItem(ReleaseReviewEntity reviewEntity, List<ReleaseFieldDTO> fieldsDTO) {
        releaseFieldItemReviewDao.delete(new LambdaQueryWrapper<ReleaseFieldItemsReviewEntity>()
                        .eq(ReleaseFieldItemsReviewEntity::getReviewId, reviewEntity.getId())
                        .eq(ReleaseFieldItemsReviewEntity::getDelFlag, DelFlagEnum.NO.getCode()));
        int reviewFiledNum = 0;
        for (ReleaseFieldDTO releaseFieldDTO : fieldsDTO) {
            List<ReleaseFieldItemsDTO> itemsDTO = releaseFieldDTO.getReleaseFieldItemsList();
            if (itemsDTO == null) {
                continue;
            }
            for (ReleaseFieldItemsDTO item : itemsDTO) {
                if (!item.isEnableStatus() || item.getReviewerIds() == null) {
                    continue;
                }
                ReleaseFieldItemsReviewEntity releaseFieldItemsReviewEntity = new ReleaseFieldItemsReviewEntity();
                releaseFieldItemsReviewEntity.setReviewId(reviewEntity.getId());
                releaseFieldItemsReviewEntity.setReviewerId(item.getReviewerIds());
                releaseFieldItemsReviewEntity.setReviewerName(releaseReviewDao.queryUserName(item.getReviewerIds()));
                releaseFieldItemsReviewEntity.setItemContent(item.getItemContent());
                releaseFieldItemsReviewEntity.setProjectId(reviewEntity.getProjectId());
                releaseFieldItemsReviewEntity.setFieldId(releaseFieldDTO.getId());
                releaseFieldItemsReviewEntity.setItemId(item.getId());
                releaseFieldItemsReviewEntity.setProjectId(reviewEntity.getProjectId());
                releaseFieldItemReviewDao.insert(releaseFieldItemsReviewEntity);
                reviewFiledNum++;
            }
        }
        return reviewFiledNum;
    }

    /**
     * 查询发布评审单分页
     * @param userId
     * @param projectId
     * @param query
     * @return
     */
    @Override
    public DataResult<PageData<ReleaseReviewVo>> queryReleaseReviewPage(String userId, String projectId, ReviewPageQuery query) {
        Page<Object> page = query.toPageRequest();
        query.addOneDayToCreateTimeEnd();
        Boolean hasPermissions = releaseReviewDao.queryHasPermissions(userId, projectId, "project_manager");
        if (!hasPermissions) {
            // 没有项目管理员权限需要进行用户过滤,包含评审人员也可以查看
            query.setUserId(userId);
        }
        List<ReleaseReviewVo> repoList = releaseReviewDao.queryReleaseReviewPage(page, query, projectId);
        return DataResult.successData(new PageData<>(repoList, page.getTotal()));
    }

    /**
     * 查询发布评审单详情
     * @param userId
     * @param projectId
     * @param reviewId
     * @return
     */
    @Override
    public DataResult<ReleaseReviewVo> queryReleaseReviewDetail(String userId, String projectId, Integer reviewId, String cicdPipelineId, String cicdPipelineRunId) {
        // 查询发布评审单
        LambdaQueryWrapper<ReleaseReviewEntity> queryWrapper = new LambdaQueryWrapper<ReleaseReviewEntity>()
                .eq(ReleaseReviewEntity::getProjectId, projectId)
                .eq(ReleaseReviewEntity::getId, reviewId).last("LIMIT 1");

        ReleaseReviewEntity reviewEntity = releaseReviewDao.selectOne(queryWrapper);
        if (reviewEntity == null) {
            return DataResult.failureMessage("发布评审单不存在");
        }

        if (Objects.equals(reviewEntity.getDelFlag(), DelFlagEnum.YES.getCode())) {
            return DataResult.failureMessage("发布评审单已删除");
        }
        // 只有表单创建人、评审人员、项目管理员（签发发布人员）才能有权限查看
        if (!userId.equals(reviewEntity.getCreatorId())) {
            Boolean hasPermissions = releaseReviewDao.queryHasPermissions(userId, projectId, "project_manager");
            if (!hasPermissions) {
                List<ReleaseFieldItemsReviewEntity> fieldItemsReviewEntityList = releaseFieldItemReviewDao.selectList(
                    new LambdaQueryWrapper<ReleaseFieldItemsReviewEntity>()
                        .eq(ReleaseFieldItemsReviewEntity::getDelFlag, DelFlagEnum.NO.getCode())
                        .eq(ReleaseFieldItemsReviewEntity::getReviewId, reviewEntity.getId())
                );
                if (CollectionUtils.isEmpty(fieldItemsReviewEntityList)) {
                    return DataResult.failureMessage("发布评审单只有申请,评审,签发人员可以查看");
                }
                boolean match = fieldItemsReviewEntityList.stream().anyMatch(
                    item -> userId.equals(item.getReviewerId()));
                if (!match) {
                    return DataResult.failureMessage("发布评审单只有申请,评审,签发人员可以查看");
                }
            }
        }

        // 查询更新发布流水线结果
        releaseDecisionServiceImpl.getPipelineRunDetail(projectId, reviewEntity);

        ReleaseReviewVo reviewVo = ConvertUtils.sourceToTarget(reviewEntity, ReleaseReviewVo.class);

        // 设置发布流水线参数
        if (StringUtils.isNotBlank(reviewEntity.getReleasePipelineParams())) {
            try {
                List<Map<String, String>> releasePipelineParams = JSON.parseObject(
                        reviewEntity.getReleasePipelineParams(),
                        new TypeReference<List<Map<String, String>>>(){}
                );
                reviewVo.setReleasePipelineParams(releasePipelineParams);
            } catch (Exception e) {
                log.warn("Failed to parse releasePipelineParams, reviewId: {}", reviewEntity.getId(), e);
                reviewVo.setReleasePipelineParams(Collections.emptyList());
            }
        }

        // 查询病毒扫描结果
        List<ReleaseReviewVirusScanEntity> virusScanEntityList = releaseReviewVirusScanDao.selectList(
                new LambdaQueryWrapper<ReleaseReviewVirusScanEntity>()
                        .eq(ReleaseReviewVirusScanEntity::getDelFlag, DelFlagEnum.NO.getCode())
                        .eq(ReleaseReviewVirusScanEntity::getReviewId, reviewEntity.getId())
        );
        if (!CollectionUtils.isEmpty(virusScanEntityList)) {
            List<ReleaseReviewVirusScanVo> virusScanVoList = ConvertUtils
                .sourceToTarget(virusScanEntityList, ReleaseReviewVirusScanVo.class);
            reviewVo.setScanVirusScanVoList(virusScanVoList);
        }

        List<ReleaseReviewVirusScanVo> releaseReviewVirusScanVos = releaseReviewVirusScanDao
            .querySoftwareListByReviewId(reviewId);
        ArrayList<String> softwareUrls = new ArrayList<>();
        for (ReleaseReviewVirusScanVo releaseReviewVirusScanVo : releaseReviewVirusScanVos) {
            String filePath = releaseReviewVirusScanVo.getFilePath();
            softwareUrls.add(filePath);
        }
        reviewVo.setSoftwareUrls(softwareUrls);
        // 查询多人评审内容
        if (reviewEntity.getHaveReview() != null && reviewEntity.getHaveReview() == 1) {
            // 查询多人评审项
            List<ReleaseFieldItemsReviewEntity> fieldItemsReviewEntityList = releaseFieldItemReviewDao.selectList(
                    new LambdaQueryWrapper<ReleaseFieldItemsReviewEntity>()
                            .eq(ReleaseFieldItemsReviewEntity::getDelFlag, DelFlagEnum.NO.getCode())
                            .eq(ReleaseFieldItemsReviewEntity::getReviewId, reviewEntity.getId())
            );
            // 构建并设置多人评审内容
            if (CollectionUtils.isNotEmpty(fieldItemsReviewEntityList)) {
                List<ReleaseFieldEntity> fieldEntityList = new ArrayList<>();
                HashSet<Object> fieldIds = new HashSet<>();
                for (ReleaseFieldItemsReviewEntity releaseFieldItemsReviewEntity : fieldItemsReviewEntityList) {
                    if (!fieldIds.add(releaseFieldItemsReviewEntity.getFieldId())) {
                        continue;
                    }
                    ReleaseFieldEntity releaseFieldEntity = releaseFieldDao
                        .selectById(releaseFieldItemsReviewEntity.getFieldId());
                    fieldEntityList.add(releaseFieldEntity);
                }
                List<ReleaseFieldReviewDTO> fieldReviewDTOList = ConvertUtils
                    .sourceToTarget(fieldEntityList, ReleaseFieldReviewDTO.class);
                List<ReleaseFieldItemsReviewDTO> fieldItemsReviewDTOList = ConvertUtils
                    .sourceToTarget(fieldItemsReviewEntityList, ReleaseFieldItemsReviewDTO.class);
                fieldItemsReviewDTOList.forEach(item -> item.setReviewerIds(item.getReviewerId()));
                Map<Integer, List<ReleaseFieldItemsReviewDTO>> fieldItemsMap = fieldItemsReviewDTOList.stream()
                        .collect(Collectors.groupingBy(ReleaseFieldItemsReviewDTO::getFieldId));
                fieldReviewDTOList.forEach(vo ->
                        vo.setReleaseFieldItemsList(fieldItemsMap.getOrDefault(vo.getId(), Collections.emptyList()))
                );

                reviewVo.setFieldItemList(fieldReviewDTOList);
            }
        }

        // 查询发布中心仓数据列表
        reviewVo.setCentralRepoInfoList(getPypiRepoList(reviewEntity));

        // 查询已选中的中心仓id列表
        reviewVo.setPypiRepoIds(getPypiRepoIds(reviewEntity));

        // 查询发布结果,主要为了展示发布后的数据
        reviewVo.setReleaseResultList(setReleaseResult(reviewEntity));
        return DataResult.successData(reviewVo);
    }

    private List<Integer> getPypiRepoIds(ReleaseReviewEntity reviewEntity) {
        String pypiRepoId = reviewEntity.getPypiRepoId();
        if (pypiRepoId == null) {
            return Collections.emptyList();
        }
        String[] ids = pypiRepoId.split(",");
        return Arrays.stream(ids).map(id -> {
            if (id.chars().allMatch(Character::isDigit)) {
                return Integer.parseInt(id);
            } else {
                return 0;
            }
        }).collect(Collectors.toList());
    }

    private List<ReleaseCentralRepoInfoVo> getPypiRepoList(ReleaseReviewEntity reviewEntity) {
        // 根据projectId查询中心仓列表,然后根据review主表中id判断是否选中
        LambdaQueryWrapper<ReleaseCentralRepoInfoEntity> queryWrapper
            = new LambdaQueryWrapper<ReleaseCentralRepoInfoEntity>().eq(
            ReleaseCentralRepoInfoEntity::getProjectId, reviewEntity.getProjectId());
        if (reviewEntity.getReviewStatus() == null || reviewEntity.getReviewStatus() == ReleaseStatus.SAVE.code) {
            // 新建状态只查询未删除的中心仓数据
            queryWrapper.eq(ReleaseCentralRepoInfoEntity::getDelFlag, DelFlagEnum.NO);
        }
        List<ReleaseCentralRepoInfoEntity> releaseCentralRepoInfoEntities = releaseCentralRepoInfoDao.selectList(
            queryWrapper);
        ArrayList<ReleaseCentralRepoInfoVo> centralRepoInfoVos = new ArrayList<>();
        for (ReleaseCentralRepoInfoEntity centralRepoInfoEntity : releaseCentralRepoInfoEntities) {
            ReleaseCentralRepoInfoVo releaseCentralRepoInfoVo = ConvertUtils.sourceToTarget(centralRepoInfoEntity,
                ReleaseCentralRepoInfoVo.class);
            centralRepoInfoVos.add(releaseCentralRepoInfoVo);
        }
        return centralRepoInfoVos;
    }

    private List<ReleaseResultVo> setReleaseResult(ReleaseReviewEntity reviewEntity) {
        if (reviewEntity.getReviewStatus() == ReleaseStatus.RELEASE_SUCCESS.code
            || reviewEntity.getReviewStatus() == ReleaseStatus.RELEASE_FAILED.code) {
            List<ReleaseResultEntity> resultEntities = releaseResultDao.selectList(
                new LambdaQueryWrapper<ReleaseResultEntity>()
                    .eq(ReleaseResultEntity::getReviewId, reviewEntity.getId())
                    .orderByDesc(ReleaseResultEntity::getId));
            ArrayList<ReleaseResultVo> result = new ArrayList<>();
            HashSet<String> releaseMethods = new HashSet<>();
            if (CollectionUtils.isEmpty(resultEntities)) {
                // 如果ReleaseResult表没数据,兼容旧数据
                ReleaseResultVo releaseResultVo = new ReleaseResultVo();
                releaseResultVo.setReleaseMethod(reviewEntity.getReleaseMethod());
                releaseResultVo.setSoftwareReleaseUrl(reviewEntity.getReleaseUrl());
                releaseResultVo.setReleaseStatus(reviewEntity.getReviewStatus());
                releaseResultVo.setReleaseStatusName(
                    ReleaseStatus.getStatusByCode(reviewEntity.getReviewStatus()).zhValue);
                result.add(releaseResultVo);
                return result;
            }
            for (ReleaseResultEntity resultEntity : resultEntities) {
                if (releaseMethods.add(resultEntity.getReleaseMethod() + resultEntity.getSoftwareReleaseUrl())) {
                    ReleaseResultVo releaseResultVo =
                        ConvertUtils.sourceToTarget(resultEntity, ReleaseResultVo.class);
                    releaseResultVo.setReleaseStatusName(
                        ReleaseStatus.getStatusByCode(resultEntity.getReleaseStatus()).zhValue);
                    result.add(releaseResultVo);
                }
            }
            return result;
        }
        return Collections.emptyList();
    }

    // 计算病毒扫描结果汇总
    private Map<String, Integer> calculateScanResultSummary(List<ReleaseReviewVirusScanVo> virusScanVoList) {
        Map<String, Integer> scanVirusScanVoSum = new HashMap<>();
        scanVirusScanVoSum.put("total", virusScanVoList.size());

        long successCount = virusScanVoList.stream()
                .filter(virusScanVo -> "success".equals(virusScanVo.getScanResult()))
                .count();
        scanVirusScanVoSum.put("success", (int) successCount);

        long failCount = virusScanVoList.stream()
                .filter(virusScanVo -> "fail".equals(virusScanVo.getScanResult()))
                .count();
        scanVirusScanVoSum.put("fail", (int) failCount);

        return scanVirusScanVoSum;
    }

    /**
     * 评审评审单评审项
     *
     * @param userId
     * @param projectId
     * @param dto
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public DataResult<Integer> updateFieldItemsReview(String userId, String projectId, ReleaseFieldItemsReviewDTO dto) {
        ReleaseFieldItemsReviewEntity fieldItemsReviewEntity = releaseFieldItemReviewDao.selectOne(
                new LambdaQueryWrapper<ReleaseFieldItemsReviewEntity>()
                        .eq(ReleaseFieldItemsReviewEntity::getId, dto.getId())
                        .eq(ReleaseFieldItemsReviewEntity::getProjectId, projectId)
        );
        if (fieldItemsReviewEntity == null) {
            return DataResult.failureMessage("评审项不存在");
        }
        if (!Objects.equals(fieldItemsReviewEntity.getReviewerId(), userId)) {
            return DataResult.failureMessage("无权限修改");
        }
        if (fieldItemsReviewEntity.getItemStatus() != 0) {
            return DataResult.failureMessage("该评审项已评审，请勿重复操作");
        }
        ReleaseReviewEntity releaseReviewEntity = releaseReviewDao
            .selectOne(new LambdaUpdateWrapper<ReleaseReviewEntity>()
                .eq(ReleaseReviewEntity::getId, fieldItemsReviewEntity.getReviewId())
                .eq(ReleaseReviewEntity::getProjectId, fieldItemsReviewEntity.getProjectId()));
        if (releaseReviewEntity.getReviewStatus() != ReleaseStatus.IN_REVIEW.code) {
            return DataResult.failureMessage("该评审单不在评审状态，请确认");
        }

        fieldItemsReviewEntity.setItemComment(dto.getItemComment());
        fieldItemsReviewEntity.setItemStatus(dto.getItemStatus());
        releaseFieldItemReviewDao.updateById(fieldItemsReviewEntity);

        // 查询当前评审单下的所有有效评审项
        List<ReleaseFieldItemsReviewEntity> fieldItemsReviewEntityList = releaseFieldItemReviewDao.selectList(
                new LambdaQueryWrapper<ReleaseFieldItemsReviewEntity>()
                        .eq(ReleaseFieldItemsReviewEntity::getDelFlag, DelFlagEnum.NO.getCode())
                        .eq(ReleaseFieldItemsReviewEntity::getReviewId, fieldItemsReviewEntity.getReviewId())
        );
        Set<Integer> itemStatusSet = fieldItemsReviewEntityList.stream()
                .map(ReleaseFieldItemsReviewEntity::getItemStatus)
                .collect(Collectors.toSet());
        int releaseReviewStatus = ExecuteStatusEnum.calculateStatus(itemStatusSet);

        releaseReviewEntity.setReleaseReviewStatus(releaseReviewStatus);
        // 全部评审完成且通过之后设置到签发状态
        if (releaseReviewStatus == ExecuteStatusEnum.SUCCESS.getCode()) {
            releaseReviewEntity.setReviewStatus(ReleaseStatus.IN_SIGNED.code);
        }
        // 有评审驳回的场景将发布单重置到新建可修改状态 todo 评审项状态处理和历史记录处理
        if (releaseReviewStatus == ExecuteStatusEnum.FAIL.getCode()) {
            releaseReviewEntity.setReviewStatus(ReleaseStatus.SAVE.code);
            // 原记录设置为删除,供后面历史记录处理
            for (ReleaseFieldItemsReviewEntity releaseFieldItemsReviewEntity : fieldItemsReviewEntityList) {
                if (releaseFieldItemsReviewEntity.getItemStatus() == null
                    || releaseFieldItemsReviewEntity.getItemStatus() == 0) {
                    continue; // 未进行评审的不做处理
                }
                // 已评审过的记录设置为删除状态
                releaseFieldItemsReviewEntity.setDelFlag(DelFlagEnum.YES.getCode());
                releaseFieldItemReviewDao.updateById(releaseFieldItemsReviewEntity);
            }
            // 重新插入评审记录
            for (ReleaseFieldItemsReviewEntity releaseFieldItemsReviewEntity : fieldItemsReviewEntityList) {
                if (releaseFieldItemsReviewEntity.getItemStatus() == null
                    || releaseFieldItemsReviewEntity.getItemStatus() == 0) {
                    continue; // 未进行评审的不做处理
                }
                // 已做评审处理的重新插入评审项
                releaseFieldItemsReviewEntity.setDelFlag(DelFlagEnum.NO.getCode());
                releaseFieldItemsReviewEntity.setId(null);
                releaseFieldItemsReviewEntity.setItemStatus(0);
                releaseFieldItemsReviewEntity.setItemComment("");
                releaseFieldItemReviewDao.insert(releaseFieldItemsReviewEntity);
            }
        }
        releaseReviewDao.updateById(releaseReviewEntity);

        return DataResult.successData(fieldItemsReviewEntity.getId());
    }

    /**
     * 修改评审单tag
     *
     * @param userId
     * @param projectId
     * @param reviewId
     * @param reviewTag
     * @return
     */
    @Override
    public DataResult<Integer> updateReviewTag(String userId, String projectId, Integer reviewId, String reviewTag) {
        releaseReviewDao.update(
                new LambdaUpdateWrapper<ReleaseReviewEntity>()
                        .eq(ReleaseReviewEntity::getId, reviewId)
                        .eq(ReleaseReviewEntity::getProjectId, projectId)
                        .set(ReleaseReviewEntity::getReviewTag, reviewTag)
        );
        return DataResult.successData(reviewId);
    }

    /**
     * 查询评审历史记录
     *
     * @param userId 用户id
     * @param projectId 项目id
     * @param reviewId 评审单id
     * @return 评审历史
     */
    @Override
    public DataResult<List<ReleaseFieldItemsReviewEntity>> queryReviewHistory(String userId, String projectId,
        Integer reviewId) {
        // 按照评审时间降序
        List<ReleaseFieldItemsReviewEntity> fieldItemsReviewEntityList =
            releaseFieldItemReviewDao.selectList(
                new LambdaQueryWrapper<ReleaseFieldItemsReviewEntity>()
                    .eq(ReleaseFieldItemsReviewEntity::getReviewId, reviewId)
                    .orderByDesc(ReleaseFieldItemsReviewEntity::getUpdateTime) // 降序
            );
        return DataResult.successData(fieldItemsReviewEntityList);
    }

    /**
     * 评审单发起评审时，通知评审人员
     *
     * @param reviewId 评审单ID
     */
    @RequestLimiter(timeRangeKey = "submitReviewTimeRange", limitKey = "submitReviewLimit")
    private void sendEmailToReviewer(Integer reviewId) {
        // 获取评审单信息
        ReleaseReviewEntity reviewEntity = releaseReviewDao.selectById(reviewId);
        if (reviewEntity == null) {
            log.info("----- send email:review info is empty -----");
            return;
        }
        // 获取评审人信息
        List<ReleaseFieldItemsReviewEntity> fieldItemsReviewEntityList = releaseFieldItemReviewDao.selectList(
            new LambdaQueryWrapper<ReleaseFieldItemsReviewEntity>().eq(ReleaseFieldItemsReviewEntity::getDelFlag,
                DelFlagEnum.NO.getCode()).eq(ReleaseFieldItemsReviewEntity::getReviewId, reviewId));
        if (CollectionUtils.isEmpty(fieldItemsReviewEntityList)) {
            log.info("----- send email: review items is empty -----");
            return;
        }
        CompletableFuture.runAsync(() -> {
            // 获取评审人邮箱信息
            List<String> reviewerIds = fieldItemsReviewEntityList.stream()
                .map(ReleaseFieldItemsReviewEntity::getReviewerId)
                .distinct()
                .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(reviewerIds)) {
                log.info("----- send email: reviewer ids is empty -----");
                return;
            }
            List<OpenLiBingUserInfoEntity> openLiBingUserInfoEntities = userBasicInfoDao.queryByIds(reviewerIds);
            if (CollectionUtils.isEmpty(openLiBingUserInfoEntities)) {
                log.info("----- send email: reviewer is empty -----");
                return;
            }
            List<String> reviewerEmails = openLiBingUserInfoEntities.stream()
                .filter(item -> StringUtils.isNotBlank(item.getUserEmail()))
                .map(OpenLiBingUserInfoEntity::getUserEmail)   // no second stream()
                .distinct()
                .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(reviewerEmails)) {
                log.info("----- send email: reviewer email is empty -----");
                return;
            }
            // 拼接邮件内容
            String emailContent = getEmailContent(reviewEntity);
            try {
                // 组装邮件验证码信息并发送
                EmailBO emailBO = commonService.getEmailAccount();
                emailBO.setRecipientTo(reviewerEmails); // 设置主送人信息为用户提供的邮箱地址
                emailBO.setTitle("openLiBing-发布评审");
                // 设置邮件内容，包括登录账号、平台信息和验证码，通过html格式化
                emailBO.setContent(emailContent);
                emailBO.setSendDate(new Date()); // 设置发送日期为当前日期
                EmailUtil.sendEmail(emailBO); // 调用邮件工具类发送邮件
            } catch (Exception e) {
                // 记录异常日志
                log.error("Failed to send email:{}", e.getMessage());
            }
        });
    }

    /**
     * 组装邮件内容详情
     *
     * @param reviewEntity 评审单信息
     * @return 邮件内容
     */
    private String getEmailContent(ReleaseReviewEntity reviewEntity) {
        StringBuilder content = new StringBuilder("<html><head></head><body>");
        content.append("<h3>尊敬的评审人你好！你有1条发布信息待评审，请查收。</h3>");
        content.append("<table style=\"width: 80%;overflow-x: scroll;font-size=14px;\">");
        content.append(
            "<tr bgcolor=\"#CCEEFF\" align=\"center\">"
                + "<td><b>申请人</b></td>"
                + "<td><b>申请人联系方式</b></td>"
                + "<td><b>产品名称</b></td>"
                + "<td><b>版本号</b></td>"
                + "<td><b>申请时间</b></td>"
                + "<td><b>查看</b></td>"
                + "</tr>");
        String creatorName = reviewEntity.getCreatorName();
        String creatorEmail = "";
        if (StringUtils.isNotBlank(reviewEntity.getCreatorId())) {
            OpenLiBingUserInfoEntity openLiBingUserInfoEntity = userBasicInfoDao.queryById(reviewEntity.getCreatorId());
            if (openLiBingUserInfoEntity != null) {
                creatorName = openLiBingUserInfoEntity.getUserName();
                creatorEmail = openLiBingUserInfoEntity.getUserEmail();
            }
        }

        content.append(
            "<tr bgcolor=\"#F2F4FC\" align=\"center\">"
                + "<td>" + creatorName + "</td>"
                + "<td>" + creatorEmail + "</td>"
                + "<td>" + reviewEntity.getProductName() + "</td>"
                + "<td>" + reviewEntity.getProductVersion()
                + "</td>" + "<td>" + reviewEntity.getCreateTime() + "</td>"
                + "<td><a href=\"" + openlibingDomain
                + "/apps/publishReviewDetail?reviewId=" + reviewEntity.getId() + "&projectId="
                + reviewEntity.getProjectId() + "\">查看数据详情</a></td>"
                + "</tr>");
        content.append("</table>");
        content.append("</body></html>");
        content.append("跳转目的：便于直接定位到页面，展示数据详情");
        content.append(
            "安全声明：此链接跳转至openLiBing系统，跳转前请确认域名是否为：[" + openlibingDomain + "]请确认后进行跳转");
        return content.toString();
    }

}
