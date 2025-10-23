package com.openlibing.platformrelease.openeuler.controller;

import com.openlibing.common.aspect.logapi.LogApi;
import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import com.openlibing.platformrelease.openeuler.delegate.ReleaseconfigurationDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static com.openlibing.platformrelease.common.constants.OpenEulerLogOperationAndModule.*;

/**
 * 发布配置
 */
@RestController
@RequestMapping("/publish/releaseConfiguration")
public class ReleaseconfigurationController {

    @Autowired
    private ReleaseconfigurationDelegate userReleaseconfigurationDelegate;

    /**
     * 版本号管理-查询
     * @param queryInfo 查询条件
     * @param userId 用户ID
     * @return MultiResponse
     */
    @RequestMapping(value = "/queryReleaseVersion", method = RequestMethod.POST)
    public MultiResponse queryReleaseVersion(@RequestBody @Validated QueryInfoModel queryInfo, @RequestParam(value = "userId", required = true) String userId){

        return userReleaseconfigurationDelegate.queryReleaseVersion(queryInfo, userId);
    }

    /**
     * 版本号管理-新增
     * @param releaseVersionInfo 版本号信息
     * @param userId 用户ID 
     * @return MultiResponse
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_RELEASE_CONFIG, operation =
            ADD_RELEASE_VERSION)
    @RequestMapping(value = "/addReleaseVersion", method = RequestMethod.POST)
    public MultiResponse addReleaseVersion(@RequestBody @Validated(CommonGroups.addData.class) ReleaseVersionInfoModel releaseVersionInfo, @RequestParam(value = "userId", required = true) String userId){

        return userReleaseconfigurationDelegate.addReleaseVersion(releaseVersionInfo, userId);
    }

    /**
     * 版本号管理-修改
     * @param releaseVersionInfo 版本号信息
     * @param userId 用户ID
     * @return MultiResponse
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_RELEASE_CONFIG, operation =
            UPDATE_RELEASE_VERSION)
    @RequestMapping(value = "/modifyReleaseVersion", method = RequestMethod.POST)
    public MultiResponse modifyReleaseVersion( @RequestBody @Validated(CommonGroups.updateData.class) ReleaseVersionInfoModel releaseVersionInfo, @RequestParam(value = "userId", required = true) String userId){

        return userReleaseconfigurationDelegate.modifyReleaseVersion(releaseVersionInfo, userId);
    }

    /**
     * 版本号管理-删除
     * @param ids 唯一标识
     * @param projectId 项目ID
     * @param userId 用户ID
     * @return MultiResponse
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_RELEASE_CONFIG, operation =
            DELETE_RELEASE_VERSION)
    @RequestMapping(value = "/deleteReleaseVersion", method = RequestMethod.POST)
    public MultiResponse deleteReleaseVersion( @RequestParam(value = "ids", required = true) String ids, @RequestParam(value = "projectId", required = true) String projectId, @RequestParam(value = "userId", required = true) String userId){

        return userReleaseconfigurationDelegate.deleteReleaseVersion(ids, projectId, userId);
    }

    /**
     * 版本号管理-批量删除
     * @param ids 唯一标识
     * @param projectId 项目ID
     * @param userId 用户ID
     * @return ID
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_RELEASE_CONFIG, operation =
            DELETE_RELEASE_VERSION_BATCH)
    @RequestMapping(value = "/batchDeleteReleaseVersion", method = RequestMethod.POST)
    public MultiResponse batchDeleteReleaseVersion( @RequestParam(value = "ids", required = true) String ids, @RequestParam(value = "projectId", required = true) String projectId, @RequestParam(value = "userId", required = true) String userId){

        return userReleaseconfigurationDelegate.batchDeleteReleaseVersion(ids, projectId, userId);
    }


    /**
     * 软件包名称管理-查询
     * @param queryModel 查询条件
     * @return 软件包名称管理
     */
    @RequestMapping(value = "/querySoftwareRelationModel", method = RequestMethod.POST)
    public MultiResponse querySoftwareRelationModel( @RequestBody @Validated SoftwareRelationQueryModel queryModel, @RequestParam(value = "userId", required = true) String userId){

        return userReleaseconfigurationDelegate.querySoftwareRelationModel(queryModel);
    }

    /**
     * 软件包名称管理-新增
     * @param softwareRelationModel 软件包名称管理
     * @param userId 用户ID
     * @return ID
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_RELEASE_CONFIG, operation =
            ADD_SOFTWARE_RELATION)
    @RequestMapping(value = "/addSoftwareRelation", method = RequestMethod.POST)
    public MultiResponse addSoftwareRelation(@RequestBody @Validated(CommonGroups.addData.class) SoftwareRelationModel softwareRelationModel, @RequestParam(value = "userId", required = true) String userId){

        return userReleaseconfigurationDelegate.addSoftwareRelation(softwareRelationModel, userId);
    }

    /**
     * 软件包名称管理-修改
     * @param softwareRelationModel 软件包名称管理
     * @param userId 用户ID
     * @return ID
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_RELEASE_CONFIG, operation =
            UPDATE_SOFTWARE_RELATION)
    @RequestMapping(value = "/updateSoftwareRelationModel", method = RequestMethod.POST)
    public MultiResponse updateSoftwareRelationModel( @RequestBody @Validated(CommonGroups.updateData.class) SoftwareRelationModel softwareRelationModel, @RequestParam(value = "userId", required = true) String userId){

        return userReleaseconfigurationDelegate.updateSoftwareRelationModel(softwareRelationModel, userId);
    }

    /**
     * 软件包名称管理-删除
     * @param ids 唯一标识
     * @param userId 用户ID
     * @return ID
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_RELEASE_CONFIG, operation =
            DELETE_SOFTWARE_RELATION)
    @RequestMapping(value = "/batchDeleteSoftwareRelationModel", method = RequestMethod.POST)
    public MultiResponse batchDeleteSoftwareRelationModel( @RequestParam(value = "ids", required = true) String ids, @RequestParam(value = "userId", required = true) String userId){

        return userReleaseconfigurationDelegate.batchDeleteSoftwareRelationModel(ids, userId);
    }


    /**
     * 软件包repo源管理-查询
     * @param queryModel 查询条件
     * @return 软件包repo源
     */
    @RequestMapping(value = "/querySoftwareRepoManage", method = RequestMethod.POST)
    public MultiResponse querySoftwareRepoManage( @RequestBody @Validated(CommonGroups.queryData.class) SoftwareRepoManageModel queryModel, @RequestParam(value = "userId", required = true) String userId){

        return userReleaseconfigurationDelegate.querySoftwareRepoManage(queryModel);
    }

    /**
     * 软件包repo源管理-新增
     * @param softwareRepoManageModel 软件包repo源
     * @param userId 用户ID
     * @return ID
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_RELEASE_CONFIG, operation =
            ADD_SOFTWARE_REPO_MANAGE)
    @RequestMapping(value = "/addSoftwareRepoManage", method = RequestMethod.POST)
    public MultiResponse addSoftwareRepoManage(@RequestBody @Validated(CommonGroups.addData.class) SoftwareRepoManageModel softwareRepoManageModel, @RequestParam(value = "userId", required = true) String userId){

        return userReleaseconfigurationDelegate.addSoftwareRepoManage(softwareRepoManageModel, userId);
    }

    /**
     * 软件包repo源管理-修改
     * @param softwareRepoManageModel 软件包repo源
     * @param userId 用户ID
     * @return ID
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_RELEASE_CONFIG, operation =
            UPDATE_SOFTWARE_REPO_MANAGE)
    @RequestMapping(value = "/updateSoftwareRepoManage", method = RequestMethod.POST)
    public MultiResponse updateSoftwareRepoManage( @RequestBody @Validated(CommonGroups.updateData.class) SoftwareRepoManageModel softwareRepoManageModel, @RequestParam(value = "userId", required = true) String userId){

        return userReleaseconfigurationDelegate.updateSoftwareRepoManage(softwareRepoManageModel, userId);
    }

    /**
     * 软件包repo源管理-删除
     * @param ids 唯一标识
     * @param userId 用户ID
     * @return ID
     */
    @LogApi(tableName = LOG_PLATFORM_RELEASE_OPEN_EULER, operationModule = OPERATION_MODULE_RELEASE_CONFIG, operation =
            DELETE_SOFTWARE_REPO_MANAGE)
    @RequestMapping(value = "/batchDeleteSoftwareRepoManage", method = RequestMethod.POST)
    public MultiResponse batchDeleteSoftwareRepoManage( @RequestParam(value = "ids", required = true) String ids, @RequestParam(value = "userId", required = true) String userId){

        return userReleaseconfigurationDelegate.batchDeleteSoftwareRepoManage(ids, userId);
    }

}
