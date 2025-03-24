package com.openlibing.business.controller;


import com.openlibing.business.dto.base.ReleaseReviewDTO;
import com.openlibing.business.query.RepoPageQuery;
import com.openlibing.business.query.ReviewPageQuery;
import com.openlibing.business.query.TemplatePageQuery;
import com.openlibing.business.service.ReleaseBaseService;
import com.openlibing.business.validatedGroup.CommonGroups;
import com.openlibing.common.domain.DataResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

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
    @PostMapping("/queryReleaseGroupTree")
    public DataResult queryReleaseGroupTree(@RequestParam(value = "userId") String userId,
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
    @PostMapping("/queryReleaseTemplatePage")
    public DataResult queryReleaseTemplatePage(@RequestParam(value = "userId") String userId,
                                               @RequestParam(value = "projectId") String projectId,
                                               @RequestBody @Validated TemplatePageQuery query) {
        return releaseBaseService.queryReleaseTemplatePage(userId, projectId, query);
    }

    /**
     * 查询模板配置仓库分页
     * @param userId
     * @param projectId
     * @param templateId
     * @param query
     * @return
     */
    @PostMapping("/queryTemplateRepoList")
    public DataResult queryTemplateRepoList(@RequestParam(value = "userId") String userId,
                                            @RequestParam(value = "projectId") String projectId,
                                            @RequestBody @Validated RepoPageQuery query) {
        return releaseBaseService.queryTemplateRepoList(userId, projectId, query);
    }

    /**
     * 查询项目下仓库分页
     * @param userId
     * @param projectId
     * @param query
     * @return
     */
    @PostMapping("/queryRepoList")
    public DataResult queryRepoList(@RequestParam(value = "userId") String userId,
                                       @RequestParam(value = "projectId") String projectId,
                                       @RequestBody @Validated RepoPageQuery query) {
        return releaseBaseService.queryRepoList(userId, projectId, query);
    }

    /**
     * 手动添加发布评审单
     * @param dto
     * @return
     */
    @PostMapping("/addReleaseReview")
    public DataResult addReleaseReview(@RequestParam(value = "userId") String userId,
                                       @RequestParam(value = "projectId") String projectId,
                                       @RequestBody @Validated(CommonGroups.addReleaseReviewByUser.class) ReleaseReviewDTO dto) {
        return releaseBaseService.addReleaseReview(userId, projectId, dto);
    }

    /**
     * 查询发布评审单分页
     * @param userId
     * @param projectId
     * @param query
     * @return
     */
    @PostMapping("/queryReleaseReviewPage")
    public DataResult queryReleaseReviewPage(@RequestParam(value = "userId") String userId,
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
    @PostMapping("/queryReleaseReviewDetail")
    public DataResult queryReleaseReviewDetail(@RequestParam(value = "userId") String userId,
                                               @RequestParam(value = "projectId") String projectId,
                                               @RequestParam(value = "reviewId") String reviewId) {
        return releaseBaseService.queryReleaseReviewDetail(userId, projectId, reviewId);
    }

}
