package com.openlibing.platformrelease.business.service;

import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.platformrelease.business.dto.base.ReleaseReviewDTO;
import com.openlibing.platformrelease.business.query.RepoPageQuery;
import com.openlibing.platformrelease.business.query.ReviewPageQuery;
import com.openlibing.platformrelease.business.query.TemplatePageQuery;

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

    DataResult addReleaseReview(String userId, String projectId, ReleaseReviewDTO dto);

    DataResult queryReleaseReviewPage(String userId, String projectId, ReviewPageQuery query);

    DataResult queryReleaseReviewDetail(String userId, String projectId, Integer reviewId);
}
