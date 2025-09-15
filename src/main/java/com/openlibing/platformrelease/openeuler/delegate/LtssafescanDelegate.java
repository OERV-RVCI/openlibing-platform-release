package com.openlibing.platformrelease.openeuler.delegate;


import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewRoundScanModel;

public interface LtssafescanDelegate {

    MultiResponse addRoundScan(LtsReviewRoundScanModel ltsReviewRoundScanModel, String userId);

    MultiResponse deleteRoundScan(String roundId,String userId);

    MultiResponse queryRoundScanDetails(String roundId,String userId);

    MultiResponse executeScanTask(String userId,String scanTaskId);
}
