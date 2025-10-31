package com.openlibing.platformrelease.openeuler.delegate;

import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.CommentAndHistoryModel;
import com.openlibing.platformrelease.openeuler.entity.model.ExecuteTagModel;
import com.openlibing.platformrelease.openeuler.entity.model.JenkinsParamQuery;
import com.openlibing.platformrelease.openeuler.entity.model.TransferTestEmailModel;

public interface PlatformreleaseDelegate {

    MultiResponse startModule(String reviewId,String userId);

    MultiResponse collectBugfix(String reviewId,String userId);

    MultiResponse generateIssueByPr(String prUrl, String userId);

    MultiResponse publicityIssueAddress(String reviewId,String userId);

    MultiResponse getTransferTestEmail(String reviewId,String userId);

    MultiResponse sendTransferTestEmail(TransferTestEmailModel transferTestEmailModel,String userId);

    MultiResponse verifySignature(String reviewId,String userId);

    MultiResponse verifySignatureResult(String reviewId,String userId,String status);

    MultiResponse executeSbom(String reviewId,String userId);

    MultiResponse executeSbomResult(String reviewId,String userId);

    MultiResponse updateReviewComment(CommentAndHistoryModel reviewCommentModel, String userId);

    MultiResponse releaseToolsSoftware(JenkinsParamQuery jenkinsParamQuery, String userId);

    MultiResponse executeTag(ExecuteTagModel executeTagModel, String userId);

    MultiResponse generateNotice(String reviewId,String userId);

    MultiResponse generateBugfixNotice(String reviewId,String userId);

    MultiResponse confirmCveNotice(String reviewId, String userId);

    MultiResponse releaseNotice(String reviewId,String userId);

    MultiResponse fileArchive(String reviewId,String userId);

    MultiResponse executeFileArchive(String reviewId,String userId);

    MultiResponse publishArchive(String reviewId,String userId);

    MultiResponse publishArchiveResult(String reviewId,String userId);

    MultiResponse updateNoticeStatus(String reviewId,String userId);

    MultiResponse updateSourceCode(String reviewId,String userId);

    MultiResponse getReleaseEmail(String reviewId,String userId);

    MultiResponse sendReleaseEmail(TransferTestEmailModel transferTestEmailModel, String userId);

}
