package com.openlibing.platformrelease.openeuler.delegate;


import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.lts.*;

public interface LtsbaseinfoDelegate {

    MultiResponse getLtsReviewList(String userId, LtsReviewItems ltsQueryInfo);

    MultiResponse getLtsReviewByReviewId(String reviewId,String userId);

    MultiResponse addLtsReview(LtsReviewItems ltsReviewItems, String userId);

    MultiResponse modifyLtsReview(LtsReviewItems ltsReviewItems,String userId);

    MultiResponse deleteLtsReviewByReviewId(String reviewId,String userId);

    MultiResponse getLtsReviewSigs(String userId);

    MultiResponse addLtsReviewSig(LtsReviewSigModel ltsReviewSigModel, String userId);

    MultiResponse modifyLtsReviewSig(LtsReviewSigModel ltsReviewSigModel,String userId);

    MultiResponse deleteLtsReviewSigById(String sigId,String userId);

    MultiResponse getLtsReviewSigMembers(LtsReviewSigMemberModel ltsReviewSigMemberModel,String userId);

    MultiResponse addLtsReviewSigMember(LtsReviewSigMemberModel ltsReviewSigMemberModel, String userId);

    MultiResponse modifyLtsReviewSigMember(LtsReviewSigMemberModel ltsReviewSigModel,String userId);

    MultiResponse deleteLtsReviewSigMemberById(String sigMemberId,String userId);

    MultiResponse getLtsReviewVersionList(LtsReviewVersionModel ltsReviewVersionModel,String userId);

    MultiResponse getAllLtsReviewVersions(String userId);

    MultiResponse addLtsReviewVersion(LtsReviewVersionModel ltsReviewVersionModel, String userId);

    MultiResponse modifyLtsReviewVersion(LtsReviewVersionModel ltsReviewVersionModel,String userId);

    MultiResponse deleteLtsReviewVersionById(String versionId,String userId);

    MultiResponse getLtsReviewFields(String userId);

    MultiResponse getLtsReviewFieldItems(LtsReviewFieldItemModel ltsReviewFieldItemModel, String userId);

    MultiResponse modifyLtsReviewFieldItem(LtsReviewFieldItemModel ltsReviewFieldItemModel,String userId);
}
