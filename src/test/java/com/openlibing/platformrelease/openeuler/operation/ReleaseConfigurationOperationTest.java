/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.operation;

import com.openlibing.platformrelease.openeuler.entity.model.ReviewVersionMilestoneModel;
import com.openlibing.platformrelease.openeuler.entity.model.SoftwareRelationModel;
import com.openlibing.platformrelease.openeuler.entity.model.SoftwareRepoManageModel;
import com.openlibing.platformrelease.openeuler.entity.po.ReleaseVersionInfoPO;
import com.openlibing.platformrelease.openeuler.enums.PublishReviewCollectionName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class ReleaseConfigurationOperationTest {

    @Mock
    private MongoTemplate mongoTemplate;

    @InjectMocks
    private ReleaseConfigurationOperation releaseConfigurationOperation;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // 使用反射设置私有字段
        setPrivateField(releaseConfigurationOperation, "mongoTemplate", mongoTemplate);
    }

    private void setPrivateField(Object obj, String fieldName, Object value) {
        try {
            Field field = obj.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(obj, value);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    void testQueryReleaseVersionInfo() {
        Query query = new Query();
        List<ReleaseVersionInfoPO> expectedList = new ArrayList<>();
        when(mongoTemplate.find(eq(query), eq(ReleaseVersionInfoPO.class), eq(PublishReviewCollectionName.RELEASE_VERSION_INFO))).thenReturn(expectedList);
        
        List<ReleaseVersionInfoPO> result = releaseConfigurationOperation.queryReleaseVersionInfo(query);
        
        assertNotNull(result);
        verify(mongoTemplate, times(1)).find(eq(query), eq(ReleaseVersionInfoPO.class), eq(PublishReviewCollectionName.RELEASE_VERSION_INFO));
    }

    @Test
    void testQueryReleaseVersionInfoById() {
        String id = "123";
        Map<String, Object> expectedMap = new HashMap<>();
        expectedMap.put("_id", id);
        List<ReviewVersionMilestoneModel> milestoneList = new ArrayList<>();
        
        when(mongoTemplate.findOne(any(Query.class), eq(Map.class), eq(PublishReviewCollectionName.RELEASE_VERSION_INFO))).thenReturn(expectedMap);
        when(mongoTemplate.find(any(Query.class), eq(ReviewVersionMilestoneModel.class), eq(PublishReviewCollectionName.RELEASE_VERSION_INFO_MILESTONE))).thenReturn(milestoneList);
        
        Map result = releaseConfigurationOperation.queryReleaseVersionInfoById(id);
        
        assertNotNull(result);
        assertTrue(result.containsKey("milestoneList"));
        verify(mongoTemplate, times(1)).findOne(any(Query.class), eq(Map.class), eq(PublishReviewCollectionName.RELEASE_VERSION_INFO));
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(ReviewVersionMilestoneModel.class), eq(PublishReviewCollectionName.RELEASE_VERSION_INFO_MILESTONE));
    }

    @Test
    void testQueryReleaseVersionInfoById_Empty() {
        String id = "123";
        
        when(mongoTemplate.findOne(any(Query.class), eq(Map.class), eq(PublishReviewCollectionName.RELEASE_VERSION_INFO))).thenReturn(null);
        
        Map result = releaseConfigurationOperation.queryReleaseVersionInfoById(id);
        
        assertNull(result);
        verify(mongoTemplate, times(1)).findOne(any(Query.class), eq(Map.class), eq(PublishReviewCollectionName.RELEASE_VERSION_INFO));
        verify(mongoTemplate, times(0)).find(any(Query.class), eq(ReviewVersionMilestoneModel.class), eq(PublishReviewCollectionName.RELEASE_VERSION_INFO_MILESTONE));
    }

    @Test
    void testQueryReleaseVersionById() {
        String versionNumber = "22.03";
        ReleaseVersionInfoPO expectedPO = new ReleaseVersionInfoPO();
        expectedPO.setVersionNumber(versionNumber);
        
        when(mongoTemplate.findOne(any(Query.class), eq(ReleaseVersionInfoPO.class), eq(PublishReviewCollectionName.RELEASE_VERSION_INFO))).thenReturn(expectedPO);
        
        ReleaseVersionInfoPO result = releaseConfigurationOperation.queryReleaseVersionById(versionNumber);
        
        assertNotNull(result);
        assertEquals(versionNumber, result.getVersionNumber());
        verify(mongoTemplate, times(1)).findOne(any(Query.class), eq(ReleaseVersionInfoPO.class), eq(PublishReviewCollectionName.RELEASE_VERSION_INFO));
    }

    @Test
    void testAddReleaseVersionInfo() {
        ReleaseVersionInfoPO releaseVersionInfo = new ReleaseVersionInfoPO();
        releaseVersionInfo.setId("123");
        
        when(mongoTemplate.save(eq(releaseVersionInfo), eq(PublishReviewCollectionName.RELEASE_VERSION_INFO))).thenReturn(releaseVersionInfo);
        
        String result = releaseConfigurationOperation.addReleaseVersionInfo(releaseVersionInfo);
        
        assertNotNull(result);
        assertEquals("123", result);
        verify(mongoTemplate, times(1)).save(eq(releaseVersionInfo), eq(PublishReviewCollectionName.RELEASE_VERSION_INFO));
    }

    @Test
    void testQueryReleaseVersionTotalNum() {
        Query query = new Query();
        long expectedCount = 5;
        
        when(mongoTemplate.count(eq(query), eq(PublishReviewCollectionName.RELEASE_VERSION_INFO))).thenReturn(expectedCount);
        
        long result = releaseConfigurationOperation.queryReleaseVersionTotalNum(query);
        
        assertEquals(expectedCount, result);
        verify(mongoTemplate, times(1)).count(eq(query), eq(PublishReviewCollectionName.RELEASE_VERSION_INFO));
    }

    @Test
    void testQuerySoftwareRelation() {
        Query query = new Query();
        List<SoftwareRelationModel> expectedList = new ArrayList<>();
        
        when(mongoTemplate.find(eq(query), eq(SoftwareRelationModel.class), eq(PublishReviewCollectionName.SOFTWARE_RELATION))).thenReturn(expectedList);
        
        List<SoftwareRelationModel> result = releaseConfigurationOperation.querySoftwareRelation(query);
        
        assertNotNull(result);
        verify(mongoTemplate, times(1)).find(eq(query), eq(SoftwareRelationModel.class), eq(PublishReviewCollectionName.SOFTWARE_RELATION));
    }

    @Test
    void testQuerySoftwareRelationById() {
        String id = "123";
        SoftwareRelationModel expectedModel = new SoftwareRelationModel();
        expectedModel.setId(id);
        
        when(mongoTemplate.findOne(any(Query.class), eq(SoftwareRelationModel.class), eq(PublishReviewCollectionName.SOFTWARE_RELATION))).thenReturn(expectedModel);
        
        SoftwareRelationModel result = releaseConfigurationOperation.querySoftwareRelationById(id);
        
        assertNotNull(result);
        assertEquals(id, result.getId());
        verify(mongoTemplate, times(1)).findOne(any(Query.class), eq(SoftwareRelationModel.class), eq(PublishReviewCollectionName.SOFTWARE_RELATION));
    }

    @Test
    void testQuerySoftwareRelationBySourceCode() {
        String sourceCode = "test-source";
        SoftwareRelationModel expectedModel = new SoftwareRelationModel();
        expectedModel.setSourceCode(sourceCode);
        
        when(mongoTemplate.findOne(any(Query.class), eq(SoftwareRelationModel.class), eq(PublishReviewCollectionName.SOFTWARE_RELATION))).thenReturn(expectedModel);
        
        SoftwareRelationModel result = releaseConfigurationOperation.querySoftwareRelationBySourceCode(sourceCode);
        
        assertNotNull(result);
        assertEquals(sourceCode, result.getSourceCode());
        verify(mongoTemplate, times(1)).findOne(any(Query.class), eq(SoftwareRelationModel.class), eq(PublishReviewCollectionName.SOFTWARE_RELATION));
    }

    @Test
    void testQuerySoftwareRelationCount() {
        Query query = new Query();
        long expectedCount = 10;
        
        when(mongoTemplate.count(eq(query), eq(PublishReviewCollectionName.SOFTWARE_RELATION))).thenReturn(expectedCount);
        
        long result = releaseConfigurationOperation.querySoftwareRelationCount(query);
        
        assertEquals(expectedCount, result);
        verify(mongoTemplate, times(1)).count(eq(query), eq(PublishReviewCollectionName.SOFTWARE_RELATION));
    }

    @Test
    void testQuerySoftwareRepoManageCount() {
        Query query = new Query();
        long expectedCount = 8;
        
        when(mongoTemplate.count(eq(query), eq(PublishReviewCollectionName.SOFTWARE_REPO_MANAGE))).thenReturn(expectedCount);
        
        long result = releaseConfigurationOperation.querySoftwareRepoManageCount(query);
        
        assertEquals(expectedCount, result);
        verify(mongoTemplate, times(1)).count(eq(query), eq(PublishReviewCollectionName.SOFTWARE_REPO_MANAGE));
    }

    @Test
    void testQuerySoftwareRepoManage() {
        Query query = new Query();
        List<SoftwareRepoManageModel> expectedList = new ArrayList<>();
        
        when(mongoTemplate.find(eq(query), eq(SoftwareRepoManageModel.class), eq(PublishReviewCollectionName.SOFTWARE_REPO_MANAGE))).thenReturn(expectedList);
        
        List<SoftwareRepoManageModel> result = releaseConfigurationOperation.querySoftwareRepoManage(query);
        
        assertNotNull(result);
        verify(mongoTemplate, times(1)).find(eq(query), eq(SoftwareRepoManageModel.class), eq(PublishReviewCollectionName.SOFTWARE_REPO_MANAGE));
    }

    @Test
    void testQuerySoftwareRepoManageById() {
        String id = "123";
        SoftwareRepoManageModel expectedModel = new SoftwareRepoManageModel();
        expectedModel.setId(id);
        
        when(mongoTemplate.findOne(any(Query.class), eq(SoftwareRepoManageModel.class), eq(PublishReviewCollectionName.SOFTWARE_REPO_MANAGE))).thenReturn(expectedModel);
        
        SoftwareRepoManageModel result = releaseConfigurationOperation.querySoftwareRepoManageById(id);
        
        assertNotNull(result);
        assertEquals(id, result.getId());
        verify(mongoTemplate, times(1)).findOne(any(Query.class), eq(SoftwareRepoManageModel.class), eq(PublishReviewCollectionName.SOFTWARE_REPO_MANAGE));
    }

    @Test
    void testQueryOneSoftwareRepoManage() {
        String software = "test-software";
        String versionNumSub = "1.0";
        SoftwareRepoManageModel expectedModel = new SoftwareRepoManageModel();
        expectedModel.setSoftware(software);
        expectedModel.setVersionNumSub(versionNumSub);
        
        when(mongoTemplate.findOne(any(Query.class), eq(SoftwareRepoManageModel.class), eq(PublishReviewCollectionName.SOFTWARE_REPO_MANAGE))).thenReturn(expectedModel);
        
        SoftwareRepoManageModel result = releaseConfigurationOperation.queryOneSoftwareRepoManage(software, versionNumSub);
        
        assertNotNull(result);
        assertEquals(software, result.getSoftware());
        assertEquals(versionNumSub, result.getVersionNumSub());
        verify(mongoTemplate, times(1)).findOne(any(Query.class), eq(SoftwareRepoManageModel.class), eq(PublishReviewCollectionName.SOFTWARE_REPO_MANAGE));
    }

    @Test
    void testQueryReleaseVersionMilestoneList() {
        List<String> releaseVersionIdList = Collections.singletonList("123");
        List<ReviewVersionMilestoneModel> expectedList = new ArrayList<>();
        
        when(mongoTemplate.find(any(Query.class), eq(ReviewVersionMilestoneModel.class), eq(PublishReviewCollectionName.RELEASE_VERSION_INFO_MILESTONE))).thenReturn(expectedList);
        
        List<ReviewVersionMilestoneModel> result = releaseConfigurationOperation.queryReleaseVersionMilestoneList(releaseVersionIdList);
        
        assertNotNull(result);
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(ReviewVersionMilestoneModel.class), eq(PublishReviewCollectionName.RELEASE_VERSION_INFO_MILESTONE));
    }
}
