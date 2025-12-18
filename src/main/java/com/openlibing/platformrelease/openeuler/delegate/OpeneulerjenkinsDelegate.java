package com.openlibing.platformrelease.openeuler.delegate;

import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.BatchModifyCveOrBugfixOperationsModel;
import com.openlibing.platformrelease.openeuler.entity.model.JenkinsParamQuery;

public interface OpeneulerjenkinsDelegate {

    MultiResponse scheduledQueryCveList(String reviewId);

    MultiResponse querySoftwareList(String reviewId);

    MultiResponse addCveOrBugfix(String userId, String operateType, String reviewId, String issuePr, String issueId);

    MultiResponse batchModifyCveOrBugfixOperations(BatchModifyCveOrBugfixOperationsModel queryInfo, String userId);

    MultiResponse checkBaseline(String reviewId,String userId);

    MultiResponse checkVersions(JenkinsParamQuery jenkinsParamQuery, String userId);

    MultiResponse scheduledQueryCheckVersionsResult(String reviewId);

    MultiResponse updateVersionStatus(String issueUrl,String reviewId,String status,String userId);

    MultiResponse operateTestingRepo(JenkinsParamQuery jenkinsParamQuery,String userId);

    MultiResponse scheduledTestRepoResult(String reviewId);

    MultiResponse executeVirusScanning(String reviewId,String userId);

    MultiResponse queryVirusScanningResult(String reviewId,String userId);

    MultiResponse queryVirusScanDetails(String reviewId,String type);

    MultiResponse binaryVulnerabilityScanning(String reviewId,String userId,String userName);

    MultiResponse queryBinaryVulnerabilityScanResult(String reviewId,String userId);
}
