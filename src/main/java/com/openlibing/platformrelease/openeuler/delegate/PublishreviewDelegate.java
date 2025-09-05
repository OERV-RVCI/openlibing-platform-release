package com.openlibing.platformrelease.openeuler.delegate;


import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.*;

public interface PublishreviewDelegate {

    MultiResponse addPublishReviewField(ReviewFieldWriteModel fieldModel);

    MultiResponse addPublishReviewFieldItem(ReviewFieldItemWriteModel itemModel);

    MultiResponse addReview(ReviewItemModel reviewItemModel, String userId);

    MultiResponse arbitrateReview(String userId,String reviewId,String arbitrationOpinion);

    MultiResponse deleteFieldItem(String fieldItemId);

    MultiResponse deletePublishReviewField(String fieldId);

    MultiResponse deleteReviewByReviewId(String reviewId,String projectId,String userId);

    MultiResponse getFieldItemByVersionTypeAndProjectId(String versionType,String projectId);

    MultiResponse getPublishFiles(FileFromRepoModel fileFromRepoModel, String projectId);

    MultiResponse getPublishReviewField(String projectId);

    MultiResponse getPublishReviewFieldItems(ReviewFieldItemWriteModel queryInfo);

    MultiResponse getReviewByReviewId(String reviewId,String userId);

    MultiResponse getReviewExperts(String projectName);

    MultiResponse getReviews(String userId, ReviewInfoModel reviewItemModel);

    MultiResponse getToPublishFiles(ReviewItemModel reviewItemModel);

    MultiResponse issuanceReview(String userId,String reviewId,String status);

    MultiResponse modifyPublishReviewField(ReviewFieldWriteModel fieldModel);

    MultiResponse modifyPublishReviewFieldItem(ReviewFieldItemWriteModel itemModel);

    MultiResponse modifyReview(ReviewItemModel reviewItemModel,String userId);

    MultiResponse queryCveAndBugfix(CveAndBugfixModel cveAndBugfixModel);

    MultiResponse queryCveAndBugfixHeader(CveAndBugfixListHeaderModel queryModel,String userId);

    MultiResponse queryPublishReviewCount(String userId);

    MultiResponse queryReviewHistory(String reviewId);

    MultiResponse queryRoleInformation(String userId,String projectName);

    MultiResponse toWorkingPlatform(String userId,ReviewTaskToWorkingPlatformModel reviewTaskToWorkingPlatformModel);

    MultiResponse updateReviewFieldInReview(ReviewItemModel reviewItem);
}
