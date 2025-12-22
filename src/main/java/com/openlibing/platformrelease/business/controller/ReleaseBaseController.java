package com.openlibing.platformrelease.business.controller;

import com.openlibing.common.aspect.logapi.LogApi;
import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.platformrelease.business.dto.base.ReleaseFieldItemsReviewDTO;
import com.openlibing.platformrelease.business.dto.base.ReleaseReviewDTO;
import com.openlibing.platformrelease.business.entity.base.ReleaseFieldItemsReviewEntity;
import com.openlibing.platformrelease.business.enums.ReleaseStatus;
import com.openlibing.platformrelease.business.query.RepoPageQuery;
import com.openlibing.platformrelease.business.query.ReviewPageQuery;
import com.openlibing.platformrelease.business.query.TemplatePageQuery;
import com.openlibing.platformrelease.business.service.ReleaseBaseService;
import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import com.openlibing.platformrelease.business.vo.base.ReleaseReviewVo;
import com.openlibing.platformrelease.business.vo.base.RepoVo;
import com.openlibing.platformrelease.business.vo.config.ReleaseGroupVo;
import com.openlibing.platformrelease.business.vo.config.ReleaseTemplateVo;
import com.openlibing.platformrelease.common.aop.permissions.RequiresPermissions;
import com.openlibing.platformrelease.common.page.PageData;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.openlibing.platformrelease.common.constants.LogOperationAndModule.*;

/**
 * Description: 发布基础功能
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
@RestController
@RequestMapping("/base")
public class ReleaseBaseController {

    @Autowired
    private ReleaseBaseService releaseBaseService;

    /**
     * 查询发布分组树
     *
     * @param userId
     * @param projectId
     * @return
     */
    @RequiresPermissions
    @PostMapping("/queryReleaseGroupTree")
    public DataResult<List<ReleaseGroupVo>> queryReleaseGroupTree(@RequestParam(value = "userId") String userId,
                                                                  @RequestParam(value = "projectId") String projectId) {
        return releaseBaseService.queryReleaseGroupTree(userId, projectId);
    }

    /**
     * 查询发布模板分页
     *
     * @param userId
     * @param query
     * @return
     */
    @RequiresPermissions
    @PostMapping("/queryReleaseTemplatePage")
    public DataResult<PageData<ReleaseTemplateVo>> queryReleaseTemplatePage(@RequestParam(value = "userId") String userId,
                                                                            @RequestParam(value = "projectId") String projectId,
                                                                            @RequestBody @Validated TemplatePageQuery query) {
        return releaseBaseService.queryReleaseTemplatePage(userId, projectId, query);
    }

    /**
     * 查询模板配置仓库分页
     * @param userId
     * @param projectId
     * @param query
     * @return
     */
    @RequiresPermissions
    @PostMapping("/queryTemplateRepoList")
    public DataResult<PageData<RepoVo>> queryTemplateRepoList(@RequestParam(value = "userId") String userId,
                                                              @RequestParam(value = "projectId") String projectId,
                                                              @RequestBody @Validated RepoPageQuery query) {
        return releaseBaseService.queryTemplateRepoList(userId, projectId, query);
    }

    /**
     * 手动添加发布评审单
     * @param dto
     * @return
     */
    @RequiresPermissions
    @PostMapping("/saveReleaseReview")
    public DataResult<Integer> updateReleaseReview(@RequestParam(value = "userId") String userId,
                                       @RequestParam(value = "projectId") String projectId,
                                       @RequestBody @Validated(CommonGroups.addReleaseReviewByUser.class)
                                       ReleaseReviewDTO dto) {
        dto.setOperation(ReleaseStatus.SAVE.value);
        return releaseBaseService.addReleaseReview(userId, projectId, dto);
    }

    /**
     * 提交发布评审单
     * @param dto
     * @return
     */
    @RequiresPermissions
    @PostMapping("/submitReleaseReview")
    public DataResult<Integer> submitReleaseReview(@RequestParam(value = "userId") String userId,
                                                @RequestParam(value = "projectId") String projectId,
                                                @RequestBody @Validated({CommonGroups.addReleaseReviewByUser.class,
                                                        CommonGroups.submitReleaseReview.class}) ReleaseReviewDTO dto) {
        dto.setOperation(ReleaseStatus.IN_REVIEW.value);
        return releaseBaseService.addReleaseReview(userId, projectId, dto);
    }

    /**
     * 手动新建发布评审单
     * @param dto
     * @return
     */
    @RequiresPermissions
    @PostMapping("/createReleaseReview")
    public DataResult<Integer> createReleaseReview(@RequestParam(value = "userId") String userId,
                                                @RequestParam(value = "projectId") String projectId,
                                                @RequestBody ReleaseReviewDTO dto) {
        return releaseBaseService.createReleaseReview(userId, projectId, dto);
    }

    /**
     * 手动新建发布评审单
     * @param id
     * @return
     */
    @RequiresPermissions
    @PostMapping("/deleteReleaseReview")
    public DataResult<Integer> deleteReleaseReview(@RequestParam(value = "userId") String userId,
                                                   @RequestParam(value = "projectId") String projectId,
                                                   @RequestParam(value = "id") Integer id) {
        return releaseBaseService.deleteReleaseReview(userId, projectId, id);
    }

    /**
     * 查询发布评审单分页
     * @param userId
     * @param projectId
     * @param query
     * @return
     */
    @RequiresPermissions
    @PostMapping("/queryReleaseReviewPage")
    public DataResult<PageData<ReleaseReviewVo>> queryReleaseReviewPage(@RequestParam(value = "userId") String userId,
                                                                        @RequestParam(value = "projectId") String projectId,
                                                                        @RequestBody @Validated ReviewPageQuery query) {
        return releaseBaseService.queryReleaseReviewPage(userId, projectId, query);
    }

    /**
     * 查询发布评审单详情
     * @param userId
     * @param projectId
     * @param reviewId
     * @return
     */
    @RequiresPermissions
    @PostMapping("/queryReleaseReviewDetail")
    public DataResult<ReleaseReviewVo> queryReleaseReviewDetail(@RequestParam(value = "userId") String userId,
                                               @RequestParam(value = "projectId") String projectId,
                                               @RequestParam(value = "reviewId", required = false) Integer reviewId,
                                               @RequestParam(value = "cicdPipelineId", required = false) String cicdPipelineId,
                                               @RequestParam(value = "cicdPipelineRunId", required = false) String cicdPipelineRunId) {
        return releaseBaseService.queryReleaseReviewDetail(userId, projectId, reviewId, cicdPipelineId, cicdPipelineRunId);
    }

    /**
     * 评审评审单评审项
     *
     * @param userId
     * @param projectId
     * @param dto
     * @return
     */
    @RequiresPermissions
    @LogApi(tableName = LOG_PLATFORM_RELEASE, operationModule = OPERATION_MODULE_RELEASE_REVIEW, operation =
            UPDATE_RELEASE_FIELD_ITEMS_REVIEW)
    @PostMapping("/updateFieldItemsReview")
    public DataResult<Integer> updateFieldItemsReview(@RequestParam(value = "userId") String userId,
                                                      @RequestParam(value = "projectId") String projectId,
                                                      @RequestBody @Validated ReleaseFieldItemsReviewDTO dto) {
        return releaseBaseService.updateFieldItemsReview(userId, projectId, dto);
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
    @RequiresPermissions
    @PostMapping("/updateReviewTag")
    public DataResult<Integer> updateReviewTag(@RequestParam(value = "userId") String userId,
                                               @RequestParam(value = "projectId") String projectId,
                                               @RequestParam(value = "reviewId") Integer reviewId,
                                               @RequestParam(value = "reviewTag") String reviewTag) {
        return releaseBaseService.updateReviewTag(userId, projectId, reviewId, reviewTag);
    }

    /**
     * 查询评审历史记录
     *
     * @param userId 用户id
     * @param projectId 项目id
     * @param reviewId 评审单id
     * @return 评审历史
     */
    @RequiresPermissions
    @GetMapping("/queryReviewHistory")
    public DataResult<List<ReleaseFieldItemsReviewEntity>> queryReviewHistory(
        @RequestParam(value = "userId") String userId, @RequestParam(value = "projectId") String projectId,
        @RequestParam(value = "reviewId") Integer reviewId) {
        return releaseBaseService.queryReviewHistory(userId, projectId, reviewId);
    }
}
