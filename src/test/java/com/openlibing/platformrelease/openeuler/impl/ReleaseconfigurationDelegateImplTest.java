/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.impl;

import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.*;
import com.openlibing.platformrelease.openeuler.entity.po.ReleaseVersionInfoPO;
import com.openlibing.platformrelease.openeuler.operation.ReleaseConfigurationOperation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.mongodb.core.query.Query;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ReleaseconfigurationDelegateImpl 测试类
 */
class ReleaseconfigurationDelegateImplTest {

    @InjectMocks
    private ReleaseconfigurationDelegateImpl releaseconfigurationDelegate;

    @Mock
    private ReleaseConfigurationOperation releaseConfigurationOperation;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testQueryReleaseVersion_Success() {
        QueryInfoModel queryInfo = new QueryInfoModel();
        queryInfo.setProjectId("openeuler");
        queryInfo.setCurrentPage(1);
        queryInfo.setPageSize(10);

        ReleaseVersionInfoPO releaseVersionInfoPO = new ReleaseVersionInfoPO();
        releaseVersionInfoPO.setId("1");
        releaseVersionInfoPO.setVersionNumber("23.03");
        releaseVersionInfoPO.setProjectId("openeuler");

        List<ReleaseVersionInfoPO> infos = new ArrayList<>();
        infos.add(releaseVersionInfoPO);

        List<ReviewVersionMilestoneModel> milestones = new ArrayList<>();
        ReviewVersionMilestoneModel milestone = new ReviewVersionMilestoneModel();
        milestone.setReleaseVersionId("1");
        milestone.setVersionNumber("23.03");
        milestones.add(milestone);

        when(releaseConfigurationOperation.queryReleaseVersionTotalNum(any(Query.class))).thenReturn(1L);
        when(releaseConfigurationOperation.queryReleaseVersionInfo(any(Query.class))).thenReturn(infos);
        when(releaseConfigurationOperation.queryReleaseVersionMilestoneList(anyList())).thenReturn(milestones);

        MultiResponse result = releaseconfigurationDelegate.queryReleaseVersion(queryInfo, "1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertNotNull(result.getResult());
    }

    @Test
    void testQueryReleaseVersion_WithVersionNumber() {
        QueryInfoModel queryInfo = new QueryInfoModel();
        queryInfo.setProjectId("openeuler");
        queryInfo.setVersionNumber("23.03");
        queryInfo.setCurrentPage(1);
        queryInfo.setPageSize(10);

        List<ReleaseVersionInfoPO> infos = new ArrayList<>();

        when(releaseConfigurationOperation.queryReleaseVersionTotalNum(any(Query.class))).thenReturn(0L);
        when(releaseConfigurationOperation.queryReleaseVersionInfo(any(Query.class))).thenReturn(infos);

        MultiResponse result = releaseconfigurationDelegate.queryReleaseVersion(queryInfo, "1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
    }

    @Test
    void testAddReleaseVersion_Success() {
        ReleaseVersionInfoModel releaseVersionInfoModel = new ReleaseVersionInfoModel();
        releaseVersionInfoModel.setVersionNumber("23.03");
        releaseVersionInfoModel.setProjectId("openeuler");
        releaseVersionInfoModel.setHasTag("true");
        releaseVersionInfoModel.setIsMultiVersion("true");

        when(releaseConfigurationOperation.queryReleaseVersionInfo(any(Query.class))).thenReturn(Collections.emptyList());
        when(releaseConfigurationOperation.addReleaseVersionInfo(any(ReleaseVersionInfoPO.class))).thenReturn("1");

        MultiResponse result = releaseconfigurationDelegate.addReleaseVersion(releaseVersionInfoModel, "1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertEquals("1", result.getResult());
    }

    @Test
    void testAddReleaseVersion_VersionExists() {
        ReleaseVersionInfoModel releaseVersionInfoModel = new ReleaseVersionInfoModel();
        releaseVersionInfoModel.setVersionNumber("23.03");
        releaseVersionInfoModel.setProjectId("openeuler");

        ReleaseVersionInfoPO releaseVersionInfoPO = new ReleaseVersionInfoPO();
        releaseVersionInfoPO.setId("1");
        releaseVersionInfoPO.setVersionNumber("23.03");
        releaseVersionInfoPO.setProjectId("openeuler");

        List<ReleaseVersionInfoPO> infos = new ArrayList<>();
        infos.add(releaseVersionInfoPO);

        when(releaseConfigurationOperation.queryReleaseVersionInfo(any(Query.class))).thenReturn(infos);

        MultiResponse result = releaseconfigurationDelegate.addReleaseVersion(releaseVersionInfoModel, "1");

        assertEquals(400, result.getCode());
        assertEquals("版本已存在", result.getMessage());
    }

    @Test
    void testAddReleaseVersion_EmptyVersionNumber() {
        ReleaseVersionInfoModel releaseVersionInfoModel = new ReleaseVersionInfoModel();
        releaseVersionInfoModel.setProjectId("openeuler");

        MultiResponse result = releaseconfigurationDelegate.addReleaseVersion(releaseVersionInfoModel, "1");

        assertEquals(400, result.getCode());
        assertEquals("version number is null", result.getMessage());
    }

    @Test
    void testModifyReleaseVersion_Success() {
        ReleaseVersionInfoModel releaseVersionInfoModel = new ReleaseVersionInfoModel();
        releaseVersionInfoModel.setId("1");
        releaseVersionInfoModel.setVersionNumber("23.03");
        releaseVersionInfoModel.setProjectId("openeuler");

        ReleaseVersionInfoPO releaseVersionInfoPO = new ReleaseVersionInfoPO();
        releaseVersionInfoPO.setId("1");
        releaseVersionInfoPO.setVersionNumber("23.03");
        releaseVersionInfoPO.setProjectId("openeuler");

        List<ReleaseVersionInfoPO> infos = new ArrayList<>();
        infos.add(releaseVersionInfoPO);

        when(releaseConfigurationOperation.queryReleaseVersionInfo(any(Query.class))).thenReturn(infos);

        MultiResponse result = releaseconfigurationDelegate.modifyReleaseVersion(releaseVersionInfoModel, "1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertEquals("1", result.getResult());
    }

    @Test
    void testModifyReleaseVersion_VersionExists() {
        ReleaseVersionInfoModel releaseVersionInfoModel = new ReleaseVersionInfoModel();
        releaseVersionInfoModel.setId("1");
        releaseVersionInfoModel.setVersionNumber("23.03");
        releaseVersionInfoModel.setProjectId("openeuler");

        ReleaseVersionInfoPO releaseVersionInfoPO = new ReleaseVersionInfoPO();
        releaseVersionInfoPO.setId("2");
        releaseVersionInfoPO.setVersionNumber("23.03");
        releaseVersionInfoPO.setProjectId("openeuler");

        List<ReleaseVersionInfoPO> infos = new ArrayList<>();
        infos.add(releaseVersionInfoPO);

        when(releaseConfigurationOperation.queryReleaseVersionInfo(any(Query.class))).thenReturn(infos);

        MultiResponse result = releaseconfigurationDelegate.modifyReleaseVersion(releaseVersionInfoModel, "1");

        assertEquals(400, result.getCode());
        assertEquals("版本已存在", result.getMessage());
    }

    @Test
    void testDeleteReleaseVersion_Success() {
        String ids = "1";
        String projectId = "openeuler";

        MultiResponse result = releaseconfigurationDelegate.deleteReleaseVersion(ids, projectId, "1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertEquals("1", result.getResult());
    }

    @Test
    void testDeleteReleaseVersion_Exception() {
        String ids = "1";
        String projectId = "openeuler";

        doThrow(new RuntimeException("删除失败")).when(releaseConfigurationOperation).deleteReleaseVersion(any(Query.class));

        MultiResponse result = releaseconfigurationDelegate.deleteReleaseVersion(ids, projectId, "1");

        assertEquals(500, result.getCode());
        assertEquals("删除失败", result.getMessage());
    }

    @Test
    void testBatchDeleteReleaseVersion_Success() {
        String ids = "1,2,3";
        String projectId = "openeuler";

        MultiResponse result = releaseconfigurationDelegate.batchDeleteReleaseVersion(ids, projectId, "1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertEquals("1,2,3", result.getResult());
    }

    @Test
    void testBatchDeleteReleaseVersion_Exception() {
        String ids = "1,2,3";
        String projectId = "openeuler";

        doThrow(new RuntimeException("批量删除失败")).when(releaseConfigurationOperation).deleteReleaseVersion(any(Query.class));

        MultiResponse result = releaseconfigurationDelegate.batchDeleteReleaseVersion(ids, projectId, "1");

        assertEquals(500, result.getCode());
        assertEquals("批量删除失败", result.getMessage());
    }

    @Test
    void testQuerySoftwareRelationModel_Success() {
        SoftwareRelationQueryModel queryModel = new SoftwareRelationQueryModel();
        queryModel.setCurrentPage(1);
        queryModel.setPageSize(10);

        List<SoftwareRelationModel> resultList = new ArrayList<>();
        SoftwareRelationModel softwareRelationModel = new SoftwareRelationModel();
        softwareRelationModel.setId("1");
        softwareRelationModel.setSoftware("test");
        resultList.add(softwareRelationModel);

        when(releaseConfigurationOperation.querySoftwareRelationCount(any(Query.class))).thenReturn(1L);
        when(releaseConfigurationOperation.querySoftwareRelation(any(Query.class))).thenReturn(resultList);

        MultiResponse result = releaseconfigurationDelegate.querySoftwareRelationModel(queryModel);

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertNotNull(result.getResult());
    }

    @Test
    void testAddSoftwareRelation_Success() {
        SoftwareRelationModel softwareRelationModel = new SoftwareRelationModel();
        softwareRelationModel.setId("1");
        softwareRelationModel.setSoftware("test");

        when(releaseConfigurationOperation.querySoftwareRelation(any(Query.class))).thenReturn(Collections.emptyList());

        MultiResponse result = releaseconfigurationDelegate.addSoftwareRelation(softwareRelationModel, "1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertEquals("1", result.getResult());
    }

    @Test
    void testAddSoftwareRelation_SoftwareExists() {
        SoftwareRelationModel softwareRelationModel = new SoftwareRelationModel();
        softwareRelationModel.setSoftware("test");

        List<SoftwareRelationModel> infos = new ArrayList<>();
        SoftwareRelationModel existingModel = new SoftwareRelationModel();
        existingModel.setId("1");
        existingModel.setSoftware("test");
        infos.add(existingModel);

        when(releaseConfigurationOperation.querySoftwareRelation(any(Query.class))).thenReturn(infos);

        MultiResponse result = releaseconfigurationDelegate.addSoftwareRelation(softwareRelationModel, "1");

        assertEquals(400, result.getCode());
        assertEquals("仓库名已存在", result.getMessage());
    }

    @Test
    void testUpdateSoftwareRelationModel_Success() {
        SoftwareRelationModel softwareRelationModel = new SoftwareRelationModel();
        softwareRelationModel.setId("1");
        softwareRelationModel.setSoftware("test");

        when(releaseConfigurationOperation.querySoftwareRelation(any(Query.class))).thenReturn(Collections.emptyList());

        MultiResponse result = releaseconfigurationDelegate.updateSoftwareRelationModel(softwareRelationModel, "1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertEquals("1", result.getResult());
    }

    @Test
    void testBatchDeleteSoftwareRelationModel_Success() {
        String ids = "1,2,3";

        MultiResponse result = releaseconfigurationDelegate.batchDeleteSoftwareRelationModel(ids, "1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertEquals("1,2,3", result.getResult());
    }

    @Test
    void testBatchDeleteSoftwareRelationModel_Exception() {
        String ids = "1,2,3";

        doThrow(new RuntimeException("删除失败")).when(releaseConfigurationOperation).deleteSoftwareRelation(any(Query.class));

        MultiResponse result = releaseconfigurationDelegate.batchDeleteSoftwareRelationModel(ids, "1");

        assertEquals(500, result.getCode());
        assertEquals("删除失败", result.getMessage());
    }

    @Test
    void testQuerySoftwareRepoManage_Success() {
        SoftwareRepoManageModel queryModel = new SoftwareRepoManageModel();
        queryModel.setCurrentPage(1);
        queryModel.setPageSize(10);

        List<SoftwareRepoManageModel> resultList = new ArrayList<>();
        SoftwareRepoManageModel softwareRepoManageModel = new SoftwareRepoManageModel();
        softwareRepoManageModel.setId("1");
        softwareRepoManageModel.setSoftware("test");
        resultList.add(softwareRepoManageModel);

        when(releaseConfigurationOperation.querySoftwareRepoManageCount(any(Query.class))).thenReturn(1L);
        when(releaseConfigurationOperation.querySoftwareRepoManage(any(Query.class))).thenReturn(resultList);

        MultiResponse result = releaseconfigurationDelegate.querySoftwareRepoManage(queryModel);

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertNotNull(result.getResult());
    }

    @Test
    void testAddSoftwareRepoManage_Success() {
        SoftwareRepoManageModel softwareRepoManageModel = new SoftwareRepoManageModel();
        softwareRepoManageModel.setId("1");
        softwareRepoManageModel.setSoftware("test");
        softwareRepoManageModel.setVersionNumSub("23.03");

        when(releaseConfigurationOperation.querySoftwareRepoManage(any(Query.class))).thenReturn(Collections.emptyList());

        MultiResponse result = releaseconfigurationDelegate.addSoftwareRepoManage(softwareRepoManageModel, "1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertEquals("1", result.getResult());
    }

    @Test
    void testAddSoftwareRepoManage_Exists() {
        SoftwareRepoManageModel softwareRepoManageModel = new SoftwareRepoManageModel();
        softwareRepoManageModel.setSoftware("test");
        softwareRepoManageModel.setVersionNumSub("23.03");

        List<SoftwareRepoManageModel> infos = new ArrayList<>();
        SoftwareRepoManageModel existingModel = new SoftwareRepoManageModel();
        existingModel.setId("1");
        existingModel.setSoftware("test");
        existingModel.setVersionNumSub("23.03");
        infos.add(existingModel);

        when(releaseConfigurationOperation.querySoftwareRepoManage(any(Query.class))).thenReturn(infos);

        MultiResponse result = releaseconfigurationDelegate.addSoftwareRepoManage(softwareRepoManageModel, "1");

        assertEquals(400, result.getCode());
        assertEquals("test软件包在23.03版本中已存在配置", result.getMessage());
    }

    @Test
    void testUpdateSoftwareRepoManage_Success() {
        SoftwareRepoManageModel softwareRepoManageModel = new SoftwareRepoManageModel();
        softwareRepoManageModel.setId("1");
        softwareRepoManageModel.setSoftware("test");
        softwareRepoManageModel.setVersionNumSub("23.03");

        when(releaseConfigurationOperation.querySoftwareRepoManage(any(Query.class))).thenReturn(Collections.emptyList());

        MultiResponse result = releaseconfigurationDelegate.updateSoftwareRepoManage(softwareRepoManageModel, "1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertEquals("1", result.getResult());
    }

    @Test
    void testBatchDeleteSoftwareRepoManage_Success() {
        String ids = "1,2,3";

        MultiResponse result = releaseconfigurationDelegate.batchDeleteSoftwareRepoManage(ids, "1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertEquals("1,2,3", result.getResult());
    }

    @Test
    void testBatchDeleteSoftwareRepoManage_Exception() {
        String ids = "1,2,3";

        doThrow(new RuntimeException("删除失败")).when(releaseConfigurationOperation).deleteSoftwareRepoManage(any(Query.class));

        MultiResponse result = releaseconfigurationDelegate.batchDeleteSoftwareRepoManage(ids, "1");

        assertEquals(500, result.getCode());
        assertEquals("删除失败", result.getMessage());
    }
}
