package com.openlibing.platformrelease.openeuler.delegate;

import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsAtTestResultModels;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsBuildingHealthResultModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsFeatureModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.QueryOpenSourceComplianceModel;

import java.util.List;

public interface LtsreviewitemDelegate {

    MultiResponse submitAtTestResultList(LtsAtTestResultModels ltsAtTestResultModels, String userId);

    MultiResponse queryAtTestResultList(String roundId,String userId);

    MultiResponse queryBuildingHealthResultList(String roundId,String userId);

    MultiResponse submitBuildingHealthResultList(List<LtsBuildingHealthResultModel> ltsBuildingHealthResultModels, String userId);

    MultiResponse queryFeatureList(LtsFeatureModel ltsFeatureModel, String userId);

    MultiResponse queryOpenSourceComplianceDetails(QueryOpenSourceComplianceModel queryOpenSourceComplianceModel, String userId);

    MultiResponse queryOpenSourceComplianceStatisticalData(QueryOpenSourceComplianceModel queryOpenSourceComplianceModel,String userId);
}
