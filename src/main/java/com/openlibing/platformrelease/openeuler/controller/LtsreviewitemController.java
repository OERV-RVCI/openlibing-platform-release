package com.openlibing.platformrelease.openeuler.controller;

import com.openlibing.platformrelease.openeuler.delegate.LtsreviewitemDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsAtTestResultModels;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsBuildingHealthResultModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsFeatureModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.QueryOpenSourceComplianceModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/publish/ltsReviewItem")
public class LtsreviewitemController {

    @Autowired
    private LtsreviewitemDelegate userLtsreviewitemDelegate;

    @RequestMapping(value = "/queryAtTestResultList",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse queryAtTestResultList( @RequestParam(value = "roundId", required = true) String roundId, @RequestParam(value = "userId", required = true) String userId){

        return userLtsreviewitemDelegate.queryAtTestResultList(roundId, userId);
    }


    @RequestMapping(value = "/queryBuildingHealthResultList",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse queryBuildingHealthResultList( @RequestParam(value = "roundId", required = true) String roundId, @RequestParam(value = "userId", required = true) String userId){

        return userLtsreviewitemDelegate.queryBuildingHealthResultList(roundId, userId);
    }


    @RequestMapping(value = "/queryFeatureList",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse queryFeatureList(@RequestBody LtsFeatureModel ltsFeatureModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsreviewitemDelegate.queryFeatureList(ltsFeatureModel, userId);
    }


    @RequestMapping(value = "/queryOpenSourceComplianceDetails",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse queryOpenSourceComplianceDetails(@RequestBody QueryOpenSourceComplianceModel queryOpenSourceComplianceModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsreviewitemDelegate.queryOpenSourceComplianceDetails(queryOpenSourceComplianceModel, userId);
    }


    @RequestMapping(value = "/queryOpenSourceComplianceStatisticalData",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse queryOpenSourceComplianceStatisticalData( @RequestBody QueryOpenSourceComplianceModel queryOpenSourceComplianceModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsreviewitemDelegate.queryOpenSourceComplianceStatisticalData(queryOpenSourceComplianceModel, userId);
    }


    @RequestMapping(value = "/submitAtTestResultList",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse submitAtTestResultList(@RequestBody LtsAtTestResultModels ltsAtTestResultModels, @RequestParam(value = "userId", required = true) String userId){

        return userLtsreviewitemDelegate.submitAtTestResultList(ltsAtTestResultModels, userId);
    }


    @RequestMapping(value = "/submitBuildingHealthResultList",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse submitBuildingHealthResultList(@RequestBody List<LtsBuildingHealthResultModel> ltsBuildingHealthResultModels, @RequestParam(value = "userId", required = true) String userId){

        return userLtsreviewitemDelegate.submitBuildingHealthResultList(ltsBuildingHealthResultModels, userId);
    }

}
