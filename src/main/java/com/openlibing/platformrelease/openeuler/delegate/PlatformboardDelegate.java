package com.openlibing.platformrelease.openeuler.delegate;

import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.PlatformBoardQueryModel;

public interface PlatformboardDelegate {

    MultiResponse queryBugFixesList(PlatformBoardQueryModel queryModel, String userId);

    MultiResponse queryPlatformCveOrBugfixSumList(PlatformBoardQueryModel queryModel, String userId);

    MultiResponse querySigProportionList(PlatformBoardQueryModel queryModel,String userId);
}
