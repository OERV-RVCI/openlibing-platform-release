package com.openlibing.platformrelease.openeuler.delegate;

import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.LtsTransferTestEmailModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.ApprovalInfoModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewRoundModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.ProblemSolveListHeaderModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.QueryProblemSolveModel;

public interface LtsroundDelegate {

    MultiResponse queryRoundName(String userId);

    MultiResponse queryReviewField(String userId,String roundId);

    MultiResponse addRound(LtsReviewRoundModel ltsReviewRoundModel, String userId);

    MultiResponse updateRound(LtsReviewRoundModel ltsReviewRoundModel,String userId);

    MultiResponse deleteRound(String roundId,String userId);

    MultiResponse queryRoundList(String reviewId,String userId);

    MultiResponse queryRoundDetail(String roundId,String userId);

    MultiResponse queryProblemSolveSum(String roundId,String userId,String domain);

    MultiResponse queryProblemSolveListHeader(ProblemSolveListHeaderModel queryModel, String userId);

    MultiResponse queryProblemSolveList(QueryProblemSolveModel queryInfo,String userId);

    MultiResponse queryRoundMilestoneList(QueryProblemSolveModel queryInfo, String userId);

    MultiResponse approvalReviewFieldItem(ApprovalInfoModel approvalInfo, String userId);

    MultiResponse approvalReviewRound(ApprovalInfoModel approvalInfo,String userId);

    MultiResponse getLtsTransferTestEmail(String roundId,String userId);

    MultiResponse sendLtsTransferTestEmail(LtsTransferTestEmailModel ltsTransferTestEmailModel, String userId);
}
