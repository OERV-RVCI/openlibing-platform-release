package com.openlibing.platformrelease.openeuler.delegate;

import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsIssueOwnerModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewItemHistoryModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.QueryLtsIssueOwnerModel;

public interface LtsconfigDelegate {

    MultiResponse addLtsIssueOwner(LtsIssueOwnerModel ltsIssueOwnerModel, String userId);

    MultiResponse deleteIssueOwnerInfoById(String id,String userId);

    MultiResponse getLtsIssueOwnerList(QueryLtsIssueOwnerModel queryLtsIssueOwnerModel, String userId);

    MultiResponse manualSyncIssueOwnerList();

    MultiResponse modifyLtsIssueOwner(LtsIssueOwnerModel ltsIssueOwnerModel,String userId);

    MultiResponse queryLtsReviewItemHistory(LtsReviewItemHistoryModel ltsReviewItemHistoryModel, String userId);

    MultiResponse scheduledSyncIssueOwnerList();
}
