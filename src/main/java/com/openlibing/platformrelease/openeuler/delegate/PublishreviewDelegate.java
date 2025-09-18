package com.openlibing.platformrelease.openeuler.delegate;


import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.*;

public interface PublishreviewDelegate {

    MultiResponse getPublishReviewField(String projectId);

    MultiResponse addPublishReviewField(ReviewFieldWriteModel fieldModel);

    MultiResponse modifyPublishReviewField(ReviewFieldWriteModel fieldModel);

    MultiResponse deletePublishReviewField(String fieldId);

    MultiResponse getPublishReviewFieldItems(ReviewFieldItemWriteModel queryInfo);

    MultiResponse addPublishReviewFieldItem(ReviewFieldItemWriteModel itemModel);

    MultiResponse modifyPublishReviewFieldItem(ReviewFieldItemWriteModel itemModel);

    MultiResponse deleteFieldItem(String fieldItemId);

    MultiResponse getReviews(String userId, ReviewInfoModel reviewItemModel);

    MultiResponse getReviewByReviewId(String reviewId,String userId);

    MultiResponse addReview(ReviewItemModel reviewItemModel, String userId);

    MultiResponse modifyReview(ReviewItemModel reviewItemModel,String userId);

    MultiResponse deleteReviewByReviewId(String reviewId,String projectId,String userId);

    MultiResponse getFieldItemByVersionTypeAndProjectId(String versionType,String projectId);

    MultiResponse updateReviewFieldInReview(ReviewItemModel reviewItem);

    MultiResponse getPublishFiles(FileFromRepoModel fileFromRepoModel, String projectId);

    MultiResponse queryReviewHistory(String reviewId);

    MultiResponse queryCveAndBugfixHeader(CveAndBugfixListHeaderModel queryModel,String userId);

    MultiResponse queryCveAndBugfix(CveAndBugfixModel cveAndBugfixModel);

    MultiResponse arbitrateReview(String userId,String reviewId,String arbitrationOpinion);

    MultiResponse issuanceReview(String userId,String reviewId,String status);

    MultiResponse queryPublishReviewCount(String userId);

    MultiResponse toWorkingPlatform(String userId,ReviewTaskToWorkingPlatformModel reviewTaskToWorkingPlatformModel);

    MultiResponse getToPublishFiles(ReviewItemModel reviewItemModel);

    MultiResponse getReviewExperts(String projectName);

    MultiResponse queryRoleInformation(String userId,String projectName);
}
