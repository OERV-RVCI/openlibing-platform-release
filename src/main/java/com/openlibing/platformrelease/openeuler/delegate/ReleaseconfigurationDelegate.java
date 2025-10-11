package com.openlibing.platformrelease.openeuler.delegate;

import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.*;

public interface ReleaseconfigurationDelegate {

    MultiResponse queryReleaseVersion(QueryInfoModel queryInfo, String userId);

    MultiResponse addReleaseVersion(ReleaseVersionInfoModel releaseVersionInfo, String userId);

    MultiResponse modifyReleaseVersion(ReleaseVersionInfoModel releaseVersionInfo,String userId);

    MultiResponse deleteReleaseVersion(String ids,String projectId,String userId);

    MultiResponse batchDeleteReleaseVersion(String ids,String projectId,String userId);

    MultiResponse querySoftwareRelationModel(SoftwareRelationQueryModel queryModel);

    MultiResponse addSoftwareRelation(SoftwareRelationModel softwareRelationModel,String userId);

    MultiResponse updateSoftwareRelationModel(SoftwareRelationModel softwareRelationModel, String userId);

    MultiResponse batchDeleteSoftwareRelationModel(String ids,String userId);

    MultiResponse querySoftwareRepoManage(SoftwareRepoManageModel queryModel);

    MultiResponse addSoftwareRepoManage(SoftwareRepoManageModel softwareRepoManageModel, String userId);

    MultiResponse updateSoftwareRepoManage(SoftwareRepoManageModel softwareRepoManageModel,String userId);

    MultiResponse batchDeleteSoftwareRepoManage(String ids,String userId);
}
