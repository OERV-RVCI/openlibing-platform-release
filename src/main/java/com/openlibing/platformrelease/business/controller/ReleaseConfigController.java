package com.openlibing.platformrelease.business.controller;


import com.openlibing.common.aspect.logapi.LogApi;
import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.platformrelease.business.dto.config.ReleaseCentralRepoInfoDTO;
import com.openlibing.platformrelease.business.dto.config.ReleaseFieldDTO;
import com.openlibing.platformrelease.business.dto.config.ReleaseFieldItemsDTO;
import com.openlibing.platformrelease.business.dto.config.ReleaseGroupDTO;
import com.openlibing.platformrelease.business.dto.config.ReleaseTemplateConfigDTO;
import com.openlibing.platformrelease.business.entity.config.RoleInfoEntity;
import com.openlibing.platformrelease.business.query.ReleaseFieldItemsPageQuery;
import com.openlibing.platformrelease.business.query.RepoListQuery;
import com.openlibing.platformrelease.business.query.UserPageQuery;
import com.openlibing.platformrelease.business.service.ReleaseConfigService;
import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import com.openlibing.platformrelease.business.vo.base.RepoVo;
import com.openlibing.platformrelease.business.vo.config.ReleaseCentralRepoInfoVo;
import com.openlibing.platformrelease.business.vo.config.ReleaseFieldItemsVo;
import com.openlibing.platformrelease.business.vo.config.ReleaseFieldVo;
import com.openlibing.platformrelease.business.vo.config.ReleaseGroupVo;
import com.openlibing.platformrelease.business.vo.config.UserVo;
import com.openlibing.platformrelease.common.aop.permissions.RequiresPermissions;
import com.openlibing.platformrelease.common.page.PageData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.openlibing.platformrelease.common.constants.LogOperationAndModule.*;

/**
 * Description: 发布配置
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
@RestController
@RequestMapping("/config")
public class ReleaseConfigController {

    @Autowired
    private ReleaseConfigService releaseConfigService;

    /**
     * 查询项目下仓库分页
     *
     * @param userId
     * @param projectId
     * @param query
     * @return
     */
    @RequiresPermissions
    @PostMapping("/queryRepoList")
    public DataResult<List<RepoVo>> queryRepoList(@RequestParam(value = "userId") String userId,
                                                  @RequestParam(value = "projectId") String projectId,
                                                  @RequestBody @Validated RepoListQuery query) {
        return releaseConfigService.queryRepoList(userId, projectId, query);
    }

    /**
     * 查询项目下用户分页
     *
     * @param userId
     * @param projectId
     * @param query
     * @return
     */
    @RequiresPermissions
    @PostMapping("/queryUserList")
    public DataResult<List<UserVo>> queryUserList(@RequestParam(value = "userId") String userId,
                                                  @RequestParam(value = "projectId") String projectId,
                                                  @RequestBody @Validated UserPageQuery query) {
        return releaseConfigService.queryUserList(userId, projectId, query);
    }

    /**
     * 新增发布模板
     * @param userId
     * @param projectId
     * @param dto
     * @return
     */
    @RequiresPermissions
    @LogApi(tableName = LOG_PLATFORM_RELEASE, operationModule = OPERATION_MODULE_RELEASE_TEMPLATE, operation =
            ADD_RELEASE_TEMPLATE)
    @PostMapping("/addTemplate")
    public DataResult addTemplate(@RequestParam(value = "userId") String userId,
                                  @RequestParam(value = "projectId") String projectId,
                                  @RequestBody @Validated(CommonGroups.addData.class) ReleaseTemplateConfigDTO dto) {
        return releaseConfigService.addTemplate(userId, projectId, dto);
    }

    /**
     * 配置发布模板
     *
     * @param userId
     * @param projectId
     * @param dto
     * @return
     */
    @RequiresPermissions
    @LogApi(tableName = LOG_PLATFORM_RELEASE, operationModule = OPERATION_MODULE_RELEASE_TEMPLATE, operation =
            UPDATE_RELEASE_TEMPLATE)
    @PostMapping("/configTemplate")
    public DataResult<Integer> configTemplate(@RequestParam(value = "userId") String userId,
                                     @RequestParam(value = "projectId") String projectId,
                                     @RequestBody @Validated(CommonGroups.updateData.class) ReleaseTemplateConfigDTO dto) {
        return releaseConfigService.configTemplate(userId, projectId, dto);
    }

    /**
     * 批量删除发布模板
     *
     * @param userId
     * @param projectId
     * @param idList
     * @return
     */
    @RequiresPermissions
    @LogApi(tableName = LOG_PLATFORM_RELEASE, operationModule = OPERATION_MODULE_RELEASE_TEMPLATE, operation =
            DELETE_RELEASE_TEMPLATE)
    @PostMapping("/batchDeleteTemplate")
    public DataResult batchDeleteTemplate(@RequestParam(value = "userId") String userId,
                                          @RequestParam(value = "projectId") String projectId,
                                          @RequestBody List<Integer> idList) {
        return releaseConfigService.batchDeleteTemplate(userId, projectId, idList);
    }

    /**
     * 添加发布分组
     * @param userId
     * @param projectId
     * @param dto
     * @return
     */
    @RequiresPermissions
    @LogApi(tableName = LOG_PLATFORM_RELEASE, operationModule = OPERATION_MODULE_RELEASE_GROUP, operation =
            ADD_RELEASE_GROUP)
    @PostMapping("/addReleaseGroup")
    public DataResult<Integer> addReleaseGroup(@RequestParam(value = "userId") String userId,
                                      @RequestParam(value = "projectId") String projectId,
                                      @RequestBody @Validated(CommonGroups.addData.class) ReleaseGroupDTO dto) {
        return releaseConfigService.addReleaseGroup(userId, projectId, dto);
    }

    /**
     * 修改发布分组
     * @param userId
     * @param projectId
     * @param dto
     * @return
     */
    @RequiresPermissions
    @LogApi(tableName = LOG_PLATFORM_RELEASE, operationModule = OPERATION_MODULE_RELEASE_GROUP, operation =
            UPDATE_RELEASE_GROUP)
    @PostMapping("/updateReleaseGroup")
    public DataResult<Integer> updateReleaseGroup(@RequestParam(value = "userId") String userId,
                                         @RequestParam(value = "projectId") String projectId,
                                         @RequestBody @Validated(CommonGroups.updateData.class) ReleaseGroupDTO dto) {
        return releaseConfigService.updateReleaseGroup(userId, projectId, dto);
    }

    /**
     * 删除发布分组
     * @param userId
     * @param projectId
     * @param id
     * @return
     */
    @RequiresPermissions
    @LogApi(tableName = LOG_PLATFORM_RELEASE, operationModule = OPERATION_MODULE_RELEASE_GROUP, operation =
            DELETE_RELEASE_GROUP)
    @PostMapping("/deleteReleaseGroup")
    public DataResult<Void> deleteReleaseGroup(@RequestParam(value = "userId") String userId,
                                         @RequestParam(value = "projectId") String projectId,
                                         @RequestParam(value = "id") Integer id) {
        return releaseConfigService.deleteReleaseGroup(userId, projectId, id);
    }

    /**
     * 发布分组排序
     *
     * @param userId
     * @param projectId
     * @param voList
     * @return
     */
    @RequiresPermissions
    @LogApi(tableName = LOG_PLATFORM_RELEASE, operationModule = OPERATION_MODULE_RELEASE_GROUP, operation =
            UPDATE_RELEASE_GROUP_SORT)
    @PostMapping("/updateReleaseGroupSort")
    public DataResult<List<Integer>> updateReleaseGroupSort(@RequestParam(value = "userId") String userId,
                                             @RequestParam(value = "projectId") String projectId,
                                             @RequestBody List<ReleaseGroupVo> voList) {
        return releaseConfigService.updateReleaseGroupSort(userId, projectId, voList);
    }

    /**
     * 添加发布领域
     * @param userId
     * @param projectId
     * @param dto
     * @return
     */
    @RequiresPermissions
    @LogApi(tableName = LOG_PLATFORM_RELEASE, operationModule = OPERATION_MODULE_RELEASE_FIELD, operation =
            ADD_RELEASE_FIELD)
    @PostMapping("/addReleaseField")
    public DataResult<Integer> addReleaseField(@RequestParam(value = "userId") String userId,
                                               @RequestParam(value = "projectId") String projectId,
                                               @RequestBody @Validated(CommonGroups.addData.class) ReleaseFieldDTO dto) {
        return releaseConfigService.addReleaseField(userId, projectId, dto);
    }

    /**
     * 修改发布领域
     * @param userId
     * @param projectId
     * @param dto
     * @return
     */
    @RequiresPermissions
    @LogApi(tableName = LOG_PLATFORM_RELEASE, operationModule = OPERATION_MODULE_RELEASE_FIELD, operation =
            UPDATE_RELEASE_FIELD)
    @PostMapping("/updateReleaseField")
    public DataResult<Integer> updateReleaseField(@RequestParam(value = "userId") String userId,
                                                  @RequestParam(value = "projectId") String projectId,
                                                  @RequestBody @Validated(CommonGroups.updateData.class) ReleaseFieldDTO dto) {
        return releaseConfigService.updateReleaseField(userId, projectId, dto);
    }

    /**
     * 删除发布领域
     * @param userId
     * @param projectId
     * @param id
     * @return
     */
    @RequiresPermissions
    @LogApi(tableName = LOG_PLATFORM_RELEASE, operationModule = OPERATION_MODULE_RELEASE_FIELD, operation =
            DELETE_RELEASE_FIELD)
    @PostMapping("/deleteReleaseField")
    public DataResult<Void> deleteReleaseField(@RequestParam(value = "userId") String userId,
                                               @RequestParam(value = "projectId") String projectId,
                                               @RequestParam(value = "id") Integer id) {
        return releaseConfigService.deleteReleaseField(userId, projectId, id);
    }

    /**
     * 查询发布领域列表
     *
     * @param userId 用户ID
     * @param projectId 项目ID
     * @return 发布领域表
     */
    @RequiresPermissions
    @PostMapping("/queryReleaseFieldList")
    public DataResult<List<ReleaseFieldVo>> queryReleaseFieldList(@RequestParam(value = "userId") String userId,
                                                                  @RequestParam(value = "projectId") String projectId) {
        return releaseConfigService.queryReleaseFieldList(userId, projectId);
    }

    /**
     * 添加发布评审项
     *
     * @param userId    用户ID
     * @param projectId 项目ID
     * @param dto       发布评审项
     * @return ID
     */
    @RequiresPermissions
    @LogApi(tableName = LOG_PLATFORM_RELEASE, operationModule = OPERATION_MODULE_RELEASE_FIELD_ITEMS, operation =
            ADD_RELEASE_FIELD_ITEMS)
    @PostMapping("/addReleaseFieldItems")
    public DataResult<Integer> addReleaseFieldItems(@RequestParam(value = "userId") String userId,
                                                    @RequestParam(value = "projectId") String projectId,
                                                    @RequestBody @Validated(CommonGroups.addData.class) ReleaseFieldItemsDTO dto) {
        return releaseConfigService.addReleaseFieldItems(userId, projectId, dto);
    }

    /**
     * 修改发布评审项
     *
     * @param userId    用户ID
     * @param projectId 项目ID
     * @param dto       发布评审项
     * @return ID
     */
    @RequiresPermissions
    @LogApi(tableName = LOG_PLATFORM_RELEASE, operationModule = OPERATION_MODULE_RELEASE_FIELD_ITEMS, operation =
            UPDATE_RELEASE_FIELD_ITEMS)
    @PostMapping("/updateReleaseFieldItems")
    public DataResult<Integer> updateReleaseFieldItems(@RequestParam(value = "userId") String userId,
                                                       @RequestParam(value = "projectId") String projectId,
                                                       @RequestBody @Validated(CommonGroups.updateData.class) ReleaseFieldItemsDTO dto) {
        return releaseConfigService.updateReleaseFieldItems(userId, projectId, dto);
    }

    /**
     * 删除发布评审项
     *
     * @param userId    用户ID
     * @param projectId 项目ID
     * @param idList        发布评审项ID
     * @return
     */
    @RequiresPermissions
    @LogApi(tableName = LOG_PLATFORM_RELEASE, operationModule = OPERATION_MODULE_RELEASE_FIELD_ITEMS, operation =
            DELETE_RELEASE_FIELD_ITEMS)
    @PostMapping("/deleteReleaseFieldItems")
    public DataResult<Void> deleteReleaseFieldItems(@RequestParam(value = "userId") String userId,
                                                    @RequestParam(value = "projectId") String projectId,
                                                    @RequestBody List<Integer> idList) {
        return releaseConfigService.deleteReleaseFieldItems(userId, projectId, idList);
    }

    /**
     * 查询发布评审项列表分页
     *
     * @param userId    用户ID
     * @param projectId 项目ID
     * @param query     查询条件
     * @return 发布评审项
     */
    @RequiresPermissions
    @PostMapping("/queryReleaseFieldItemsPage")
    public DataResult<PageData<ReleaseFieldItemsVo>> queryReleaseFieldItemsPage(@RequestParam(value = "userId") String userId,
                                                                                @RequestParam(value = "projectId") String projectId,
                                                                                @RequestBody @Validated ReleaseFieldItemsPageQuery query) {
        return releaseConfigService.queryReleaseFieldItemsPage(userId, projectId, query);
    }

    /**
     * 查询发布领域评审项列表
     *
     * @param userId     用户ID
     * @param projectId  项目ID
     * @param templateId 模板ID
     * @return 发布领域表
     */
    @RequiresPermissions
    @PostMapping("/queryReleaseFieldItemsList")
    public DataResult<List<ReleaseFieldVo>> queryReleaseFieldItemsList(@RequestParam(value = "userId") String userId,
                                                                       @RequestParam(value = "projectId") String projectId,
                                                                       @RequestParam(value = "templateId", required = false) Integer templateId) {
        return releaseConfigService.queryReleaseFieldItemsList(userId, projectId, templateId);
    }

    /**
     * 获取仓库角色
     *
     * @param userId 用户ID
     * @param projectId 项目ID
     * @return 仓库角色
     */
    @RequiresPermissions
    @PostMapping("/queryRepoUserRole")
    public DataResult<List<RoleInfoEntity>> queryRepoUserRole(@RequestParam(value = "userId") String userId,
                                                              @RequestParam(value = "projectId") String projectId) {
        return releaseConfigService.queryRepoUserRole(userId, projectId);
    }

    /**
     * 查询仓库信息列表
     *
     * @param userId 用户ID
     * @param projectId 项目ID
     * @return 仓库信息表
     */
    @RequiresPermissions
    @PostMapping("/queryCentralRepoInfoList")
    public DataResult<List<ReleaseCentralRepoInfoVo>> queryCentralRepoInfoList(
        @RequestParam(value = "userId") String userId,
        @RequestParam(value = "projectId") String projectId) {
        return releaseConfigService.queryCentralRepoInfoList(userId, projectId);
    }

    /**
     * 添加仓库信息
     *
     * @param userId 用户ID
     * @param projectId 项目ID
     * @return 仓库信息ID
     */
    @RequiresPermissions
    @PostMapping("/addCentralRepoInfo")
    public DataResult<Integer> addCentralRepoInfo(
        @RequestParam(value = "userId") String userId,
        @RequestParam(value = "projectId") String projectId,
        @RequestBody @Validated(CommonGroups.addData.class) ReleaseCentralRepoInfoDTO dto) {
        return releaseConfigService.addCentralRepoInfo(userId, projectId, dto);
    }


    /**
     * 删除仓库信息
     *
     * @param userId 用户ID
     * @param projectId 项目ID
     * @return 仓库信息ID
     */
    @RequiresPermissions
    @PostMapping("/deleteCentralRepoInfo")
    public DataResult<Integer> deleteCentralRepoInfo(
        @RequestParam(value = "userId") String userId,
        @RequestParam(value = "projectId") String projectId,
        @RequestBody List<Integer> idList) {
        return releaseConfigService.deleteCentralRepoInfo(userId, projectId, idList);
    }


    /**
     * 修改仓库信息
     *
     * @param userId 用户ID
     * @param projectId 项目ID
     * @return 仓库信息ID
     */
    @RequiresPermissions
    @PostMapping("/updateCentralRepoInfo")
    public DataResult<Integer> updateCentralRepoInfo(
        @RequestParam(value = "userId") String userId,
        @RequestParam(value = "projectId") String projectId,
        @RequestBody @Validated(CommonGroups.updateData.class) ReleaseCentralRepoInfoDTO dto) {
        return releaseConfigService.updateCentralRepoInfo(userId, projectId, dto);
    }
}
