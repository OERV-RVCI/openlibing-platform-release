package com.openlibing.platformrelease.openeuler.delegate;

import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.BatchModifyCveOrBugfixOperationsModel;
import com.openlibing.platformrelease.openeuler.entity.model.CallbackResultModel;
import com.openlibing.platformrelease.openeuler.entity.model.JenkinsParamQuery;

public interface OpeneulerjenkinsDelegate {

    MultiResponse addCveOrBugfix(String userId, String operateType, String reviewId, String issuePr, String issueId);

    MultiResponse batchModifyCveOrBugfixOperations(BatchModifyCveOrBugfixOperationsModel queryInfo, String userId);

    MultiResponse binaryVulnerabilityScanning(String reviewId,String userId,String userName);

    MultiResponse checkBaseline(String reviewId,String userId);

    MultiResponse checkVersions(JenkinsParamQuery jenkinsParamQuery, String userId);

    MultiResponse executeVirusScanning(String reviewId,String userId);

    MultiResponse operateTestingRepo(JenkinsParamQuery jenkinsParamQuery,String userId);

    MultiResponse queryBinaryVulnerabilityScanResult(String reviewId,String userId);

    MultiResponse querySoftwareList(String reviewId);

    MultiResponse queryVirusScanDetails(String reviewId,String type);

    MultiResponse queryVirusScanningResult(String reviewId,String userId);

    MultiResponse saveJenkinsCallbackResult(CallbackResultModel callbackResultModel);

    MultiResponse scheduledQueryCheckVersionsResult(String reviewId);

    MultiResponse scheduledQueryCveList(String reviewId);

    MultiResponse scheduledTestRepoResult(String reviewId);

    MultiResponse updateVersionStatus(String issueId,String reviewId,String status,String userId,String operateType);
}
