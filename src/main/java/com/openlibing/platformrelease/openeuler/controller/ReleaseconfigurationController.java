package com.openlibing.platformrelease.openeuler.controller;

import com.openlibing.platformrelease.openeuler.delegate.ReleaseconfigurationDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/publish/releaseConfiguration")
public class ReleaseconfigurationController {

    @Autowired
    private ReleaseconfigurationDelegate userReleaseconfigurationDelegate;

    @RequestMapping(value = "/addReleaseVersion", method = RequestMethod.POST)
    public MultiResponse addReleaseVersion(@RequestBody ReleaseVersionInfoModel releaseVersionInfo, @RequestParam(value = "userId", required = true) String userId){

        return userReleaseconfigurationDelegate.addReleaseVersion(releaseVersionInfo, userId);
    }


    @RequestMapping(value = "/addSoftwareRelation", method = RequestMethod.POST)
    public MultiResponse addSoftwareRelation(@RequestBody SoftwareRelationModel softwareRelationModel, @RequestParam(value = "userId", required = true) String userId){

        return userReleaseconfigurationDelegate.addSoftwareRelation(softwareRelationModel, userId);
    }


    @RequestMapping(value = "/addSoftwareRepoManage", method = RequestMethod.POST)
    public MultiResponse addSoftwareRepoManage(@RequestBody SoftwareRepoManageModel softwareRepoManageModel, @RequestParam(value = "userId", required = true) String userId){

        return userReleaseconfigurationDelegate.addSoftwareRepoManage(softwareRepoManageModel, userId);
    }


    @RequestMapping(value = "/batchDeleteReleaseVersion", method = RequestMethod.POST)
    public MultiResponse batchDeleteReleaseVersion( @RequestParam(value = "ids", required = true) String ids, @RequestParam(value = "projectId", required = true) String projectId, @RequestParam(value = "userId", required = true) String userId){

        return userReleaseconfigurationDelegate.batchDeleteReleaseVersion(ids, projectId, userId);
    }


    @RequestMapping(value = "/batchDeleteSoftwareRelationModel", method = RequestMethod.POST)
    public MultiResponse batchDeleteSoftwareRelationModel( @RequestParam(value = "ids", required = true) String ids, @RequestParam(value = "userId", required = true) String userId){

        return userReleaseconfigurationDelegate.batchDeleteSoftwareRelationModel(ids, userId);
    }


    @RequestMapping(value = "/batchDeleteSoftwareRepoManage", method = RequestMethod.POST)
    public MultiResponse batchDeleteSoftwareRepoManage( @RequestParam(value = "ids", required = true) String ids, @RequestParam(value = "userId", required = true) String userId){

        return userReleaseconfigurationDelegate.batchDeleteSoftwareRepoManage(ids, userId);
    }


    @RequestMapping(value = "/deleteReleaseVersion", method = RequestMethod.POST)
    public MultiResponse deleteReleaseVersion( @RequestParam(value = "ids", required = true) String ids, @RequestParam(value = "projectId", required = true) String projectId, @RequestParam(value = "userId", required = true) String userId){

        return userReleaseconfigurationDelegate.deleteReleaseVersion(ids, projectId, userId);
    }


    @RequestMapping(value = "/modifyReleaseVersion", method = RequestMethod.POST)
    public MultiResponse modifyReleaseVersion( @RequestBody ReleaseVersionInfoModel releaseVersionInfo, @RequestParam(value = "userId", required = true) String userId){

        return userReleaseconfigurationDelegate.modifyReleaseVersion(releaseVersionInfo, userId);
    }


    @RequestMapping(value = "/queryReleaseVersion", method = RequestMethod.POST)
    public MultiResponse queryReleaseVersion(@RequestBody QueryInfoModel queryInfo, @RequestParam(value = "userId", required = true) String userId){

        return userReleaseconfigurationDelegate.queryReleaseVersion(queryInfo, userId);
    }


    @RequestMapping(value = "/querySoftwareRelationModel", method = RequestMethod.POST)
    public MultiResponse querySoftwareRelationModel( @RequestBody SoftwareRelationQueryModel queryModel){

        return userReleaseconfigurationDelegate.querySoftwareRelationModel(queryModel);
    }


    @RequestMapping(value = "/querySoftwareRepoManage", method = RequestMethod.POST)
    public MultiResponse querySoftwareRepoManage( @RequestBody SoftwareRepoManageModel queryModel){

        return userReleaseconfigurationDelegate.querySoftwareRepoManage(queryModel);
    }


    @RequestMapping(value = "/updateSoftwareRelationModel", method = RequestMethod.POST)
    public MultiResponse updateSoftwareRelationModel( @RequestBody SoftwareRelationModel softwareRelationModel, @RequestParam(value = "userId", required = true) String userId){

        return userReleaseconfigurationDelegate.updateSoftwareRelationModel(softwareRelationModel, userId);
    }


    @RequestMapping(value = "/updateSoftwareRepoManage", method = RequestMethod.POST)
    public MultiResponse updateSoftwareRepoManage( @RequestBody SoftwareRepoManageModel softwareRepoManageModel, @RequestParam(value = "userId", required = true) String userId){

        return userReleaseconfigurationDelegate.updateSoftwareRepoManage(softwareRepoManageModel, userId);
    }

}
