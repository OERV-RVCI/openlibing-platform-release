package com.openlibing.business.service;

import com.openlibing.business.dto.base.ReleaseReviewDTO;
import com.openlibing.business.query.RepoPageQuery;
import com.openlibing.business.query.ReviewPageQuery;
import com.openlibing.business.query.TemplatePageQuery;
import com.openlibing.common.domain.DataResult;

/**
 * Description: 发布基础功能
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
public interface ReleaseBaseService {

    DataResult queryReleaseGroupTree(String userId, String projectId);

    DataResult queryReleaseTemplatePage(String userId, String projectId, TemplatePageQuery query);

    DataResult queryTemplateRepoList(String userId, String projectId, RepoPageQuery query);

    DataResult queryRepoList(String userId, String projectId, RepoPageQuery query);

    DataResult addReleaseReview(String userId, String projectId, ReleaseReviewDTO dto);

    DataResult queryReleaseReviewPage(String userId, String projectId, ReviewPageQuery query);

    DataResult queryReleaseReviewDetail(String userId, String projectId, String reviewId);
}
