package com.openlibing.platformrelease.openeuler.delegate;

import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.*;

public interface ManyframeworkreleaseDelegate {

    MultiResponse addManyFrameworkReviews(ManyFrameworkReviewsVoModel manyFrameworkReviewsVoModel, String userId);

    MultiResponse updateManyFrameworkReviews(ManyFrameworkReviewsVoModel manyFrameworkReviewsVoModel,String userId);

    MultiResponse deleteManyFrameworkReviews(String ids,String userId);

    MultiResponse queryManyFrameworkReviewsList(ManyFrameworkReviewsQueryModel queryModel,String userId);

    MultiResponse queryManyFrameworkReviewsDetail(String id,String userId);

    MultiResponse saveCveAndBugfix(SaveCveAndBugfixModel saveCveAndBugfixModel, String userId);

    MultiResponse queryCveAndBugfixHeader(ManyFrameworkCveAndBugfixHeaderModel queryModel, String userId);

    MultiResponse queryCveAndBugfix(ManyFrameworkCveAndBugfixModel manyFrameworkCveAndBugfixModel, String userId);

    MultiResponse operateTestingRepo(ManyFrameworkJenkinsQuery manyFrameworkJenkinsQuery, String userId);

    MultiResponse updateSourceCode(String manyFrameworkReviewId,String userId);

    MultiResponse releaseDecision(ReleaseDecisionQuery releaseDecisionQuery,String userId);

    MultiResponse releaseSoftware(String manyFrameworkReviewId,String userId);

    MultiResponse releaseSafeNotice(String manyFrameworkReviewId,String userId);
}
