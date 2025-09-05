package com.openlibing.platformrelease.openeuler.delegate;

import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.*;

public interface ReleaseconfigurationDelegate {

    MultiResponse addReleaseVersion(ReleaseVersionInfoModel releaseVersionInfo, String userId);

    MultiResponse addSoftwareRelation(SoftwareRelationModel softwareRelationModel,String userId);

    MultiResponse addSoftwareRepoManage(SoftwareRepoManageModel softwareRepoManageModel, String userId);

    MultiResponse batchDeleteReleaseVersion(String ids,String projectId,String userId);

    MultiResponse batchDeleteSoftwareRelationModel(String ids,String userId);

    MultiResponse batchDeleteSoftwareRepoManage(String ids,String userId);

    MultiResponse deleteReleaseVersion(String ids,String projectId,String userId);

    MultiResponse modifyReleaseVersion(ReleaseVersionInfoModel releaseVersionInfo,String userId);

    MultiResponse queryReleaseVersion(QueryInfoModel queryInfo, String userId);

    MultiResponse querySoftwareRelationModel(SoftwareRelationQueryModel queryModel);

    MultiResponse querySoftwareRepoManage(SoftwareRepoManageModel queryModel);

    MultiResponse updateSoftwareRelationModel(SoftwareRelationModel softwareRelationModel, String userId);

    MultiResponse updateSoftwareRepoManage(SoftwareRepoManageModel softwareRepoManageModel,String userId);
}
