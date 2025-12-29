package com.openlibing.platformrelease.business.service;

import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.platformrelease.business.dto.base.ReleaseFieldItemsReviewDTO;
import com.openlibing.platformrelease.business.dto.base.ReleaseReviewDTO;
import com.openlibing.platformrelease.business.entity.base.ReleaseFieldItemsReviewEntity;
import com.openlibing.platformrelease.business.query.RepoPageQuery;
import com.openlibing.platformrelease.business.query.ReviewPageQuery;
import com.openlibing.platformrelease.business.query.TemplatePageQuery;
import com.openlibing.platformrelease.business.vo.base.ReleaseReviewVo;
import com.openlibing.platformrelease.business.vo.base.RepoVo;
import com.openlibing.platformrelease.business.vo.config.ReleaseGroupVo;
import com.openlibing.platformrelease.business.vo.config.ReleaseTemplateVo;
import com.openlibing.platformrelease.common.page.PageData;

import java.util.List;

/**
 * Description: 发布基础功能
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
public interface ReleaseBaseService {

    DataResult<List<ReleaseGroupVo>> queryReleaseGroupTree(String userId, String projectId);

    DataResult<PageData<ReleaseTemplateVo>> queryReleaseTemplatePage(String userId, String projectId, TemplatePageQuery query);

    DataResult<PageData<RepoVo>> queryTemplateRepoList(String userId, String projectId, RepoPageQuery query);

    DataResult<Integer> addReleaseReview(String userId, String projectId, ReleaseReviewDTO dto);

    DataResult<Integer> createReleaseReview(String userId, String projectId, ReleaseReviewDTO dto);
    DataResult<Integer> deleteReleaseReview(String userId, String projectId, Integer id);

    DataResult<PageData<ReleaseReviewVo>> queryReleaseReviewPage(String userId, String projectId, ReviewPageQuery query);

    DataResult<ReleaseReviewVo> queryReleaseReviewDetail(String userId, String projectId, Integer reviewId, String cicdPipelineId, String cicdPipelineRunId);

    DataResult<Integer> updateFieldItemsReview(String userId, String projectId, ReleaseFieldItemsReviewDTO dto);

    DataResult<Integer> updateReviewTag(String userId, String projectId, Integer reviewId, String reviewTag);

    DataResult<List<ReleaseFieldItemsReviewEntity>> queryReviewHistory
        (String userId, String projectId, Integer reviewId);
}
