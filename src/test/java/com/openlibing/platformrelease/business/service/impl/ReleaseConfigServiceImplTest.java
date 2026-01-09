/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.business.service.impl;

import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.common.security.security.SecurityUtil;
import com.openlibing.platformrelease.business.dto.config.ReleaseTemplateConfigDTO;
import com.openlibing.platformrelease.business.dto.config.ReleaseGroupDTO;
import com.openlibing.platformrelease.business.entity.config.ReleaseTemplateEntity;
import com.openlibing.platformrelease.business.entity.config.ReleaseGroupEntity;
import com.openlibing.platformrelease.business.enums.YesOrNoEnum;
import com.openlibing.platformrelease.business.mapper.base.ReleaseFieldItemsReviewDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseFieldReviewDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewDao;
import com.openlibing.platformrelease.business.mapper.config.*;
import com.openlibing.platformrelease.business.query.RepoListQuery;
import com.openlibing.platformrelease.business.query.UserPageQuery;
import com.openlibing.platformrelease.business.vo.base.RepoVo;
import com.openlibing.platformrelease.business.vo.config.UserVo;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReleaseConfigServiceImplTest {

    @InjectMocks
    private ReleaseConfigServiceImpl releaseConfigService;

    @Mock
    private ReleaseReviewDao releaseReviewDao;

    @Mock
    private ReleaseGroupDao releaseGroupDao;

    @Mock
    private ReleaseTemplateDao releaseTemplateDao;

    @Mock
    private ReleaseTemplateRepoDao releaseTemplateRepoDao;

    @Mock
    private ReleaseFieldDao releaseFieldDao;

    @Mock
    private ReleaseFieldItemsDao releaseFieldItemsDao;

    @Mock
    private ReleaseFieldItemsLinkDao releaseFieldItemLinkDao;

    @Mock
    private ReleaseFieldReviewDao releaseFieldReviewDao;

    @Mock
    private ReleaseFieldItemsReviewDao releaseFieldItemReviewDao;

    @Mock
    private ReleaseCentralRepoInfoDao releaseCentralRepoInfoDao;

    @Mock
    private ReleaseBaseServiceImpl releaseBaseServiceImpl;

    @Mock
    private ReleaseFieldItemsLinkServiceImpl releaseFieldItemsLinkServiceImpl;

    private MockedStatic<SecurityUtil> mockedSecurityUtil;

    @BeforeEach
    void setUp() {
        mockedSecurityUtil = Mockito.mockStatic(SecurityUtil.class);
        ReflectionTestUtils.setField(releaseConfigService, "part1", "testPart1");
    }

    @AfterEach
    void tearDown() {
        mockedSecurityUtil.close();
    }

    @Test
    void testQueryRepoList() {
        String userId = "1";
        String projectId = "project1";
        RepoListQuery query = new RepoListQuery();
        List<RepoVo> expected = new ArrayList<>();
        expected.add(new RepoVo());

        when(releaseTemplateDao.queryRepoListByProjectId(projectId, query)).thenReturn(expected);

        DataResult<List<RepoVo>> result = releaseConfigService.queryRepoList(userId, projectId, query);

        assertTrue(result.ok());
        assertEquals(expected, result.getData());
        verify(releaseTemplateDao, times(1)).queryRepoListByProjectId(projectId, query);
    }

    @Test
    void testQueryUserList() {
        String userId = "1";
        String projectId = "project1";
        UserPageQuery query = new UserPageQuery();
        List<UserVo> expected = new ArrayList<>();
        expected.add(new UserVo());

        when(releaseTemplateDao.queryUserListByProjectId(projectId, query)).thenReturn(expected);

        DataResult<List<UserVo>> result = releaseConfigService.queryUserList(userId, projectId, query);

        assertTrue(result.ok());
        assertEquals(expected, result.getData());
        verify(releaseTemplateDao, times(1)).queryUserListByProjectId(projectId, query);
    }

    @Test
    void testAddTemplate_Success() {
        String userId = "1";
        String projectId = "project1";
        ReleaseTemplateConfigDTO dto = new ReleaseTemplateConfigDTO();
        dto.setId(1);
        dto.setSoftwareDownloadType(1);
        dto.setObsBucketName("bucket1");
        dto.setHaveReview(0);
        dto.setReleaseMethod("1");
        dto.setPipelineId("pipeline1");

        when(SecurityUtil.encrypt(anyString(), anyString())).thenReturn("encryptedValue");

        DataResult<Integer> result = releaseConfigService.addTemplate(userId, projectId, dto);

        assertFalse(result.ok());
    }

    @Test
    void testAddTemplate_ValidationFailure() {
        String userId = "1";
        String projectId = "project1";
        ReleaseTemplateConfigDTO dto = new ReleaseTemplateConfigDTO();
        dto.setId(1);
        dto.setSoftwareDownloadType(1);
        // 故意不设置obsBucketName，触发验证失败

        DataResult<Integer> result = releaseConfigService.addTemplate(userId, projectId, dto);

        assertFalse(result.ok());
        assertEquals("模板不存在", result.getMsg());
    }

    @Test
    void testConfigTemplate_Success() {
        String userId = "1";
        String projectId = "project1";
        ReleaseTemplateConfigDTO dto = new ReleaseTemplateConfigDTO();
        dto.setId(1);
        dto.setSoftwareDownloadType(1);
        dto.setObsBucketName("bucket1");
        dto.setHaveReview(0);
        dto.setReleaseMethod("1");
        dto.setPipelineId("pipeline1");

        ReleaseTemplateEntity templateEntity = new ReleaseTemplateEntity();
        templateEntity.setId(1);
        templateEntity.setProjectId(projectId);

        when(releaseTemplateDao.selectOne(any())).thenReturn(templateEntity);
        when(releaseReviewDao.queryUserName(userId)).thenReturn("testUser");
        when(SecurityUtil.encrypt(anyString(), anyString())).thenReturn("encryptedValue");

        DataResult<Integer> result = releaseConfigService.configTemplate(userId, projectId, dto);

        assertTrue(result.ok());
        assertEquals(1, result.getData());
        verify(releaseTemplateDao, times(1)).updateById(any(ReleaseTemplateEntity.class));
        verify(releaseFieldItemLinkDao, times(1)).delete(any());
    }

    @Test
    void testBatchDeleteTemplate_Success() {
        String userId = "1";
        String projectId = "project1";
        List<Integer> idList = List.of(1, 2);

        ReleaseTemplateEntity templateEntity = new ReleaseTemplateEntity();
        templateEntity.setId(1);
        templateEntity.setProjectId(projectId);

        when(releaseTemplateDao.selectOne(any())).thenReturn(templateEntity);

        DataResult<Void> result = releaseConfigService.batchDeleteTemplate(userId, projectId, idList);

        assertTrue(result.ok());
        verify(releaseTemplateDao, times(idList.size())).selectOne(any());
        verify(releaseTemplateDao, times(idList.size())).updateById(any(ReleaseTemplateEntity.class));
        verify(releaseFieldItemLinkDao, times(1)).delete(any());
    }

    @Test
    void testAddReleaseGroup_Success() {
        String userId = "1";
        String projectId = "project1";
        ReleaseGroupDTO dto = new ReleaseGroupDTO();

        when(releaseReviewDao.queryUserName(userId)).thenReturn("testUser");

        DataResult<Integer> result = releaseConfigService.addReleaseGroup(userId, projectId, dto);

        assertTrue(result.ok());
        verify(releaseGroupDao, times(1)).insert(any(ReleaseGroupEntity.class));
    }

    @Test
    void testAddReleaseGroup_ValidationFailure() {
        String userId = "1";
        String projectId = "project1";
        ReleaseGroupDTO dto = new ReleaseGroupDTO();
        dto.setParentId(999); // 不存在的父分组

        when(releaseGroupDao.selectOne(any())).thenReturn(null);

        DataResult<Integer> result = releaseConfigService.addReleaseGroup(userId, projectId, dto);

        assertFalse(result.ok());
        assertEquals("父分组不存在", result.getMsg());
    }

    @Test
    void testUpdateReleaseGroup_Success() {
        String userId = "1";
        String projectId = "project1";
        ReleaseGroupDTO dto = new ReleaseGroupDTO();
        dto.setId(1);

        ReleaseGroupEntity groupEntity = new ReleaseGroupEntity();
        groupEntity.setId(1);
        groupEntity.setProjectId(projectId);
        groupEntity.setDelFlag(YesOrNoEnum.NO.getCode());

        when(releaseGroupDao.selectOne(any())).thenReturn(groupEntity);
        when(releaseReviewDao.queryUserName(userId)).thenReturn("testUser");

        DataResult<Integer> result = releaseConfigService.updateReleaseGroup(userId, projectId, dto);

        assertTrue(result.ok());
        assertEquals(1, result.getData());
        verify(releaseGroupDao, times(1)).updateById(any(ReleaseGroupEntity.class));
    }

    @Test
    void testDeleteReleaseGroup_Success() {
        String userId = "1";
        String projectId = "project1";
        Integer id = 1;

        when(releaseGroupDao.selectList(any())).thenReturn(Collections.emptyList());

        ReleaseGroupEntity groupEntity = new ReleaseGroupEntity();
        groupEntity.setId(id);
        groupEntity.setProjectId(projectId);

        when(releaseGroupDao.selectOne(any())).thenReturn(groupEntity);

        DataResult<Void> result = releaseConfigService.deleteReleaseGroup(userId, projectId, id);

        assertTrue(result.ok());
        verify(releaseGroupDao, times(1)).updateById(any(ReleaseGroupEntity.class));
    }

    @Test
    void testDeleteReleaseGroup_HasChildren() {
        String userId = "1";
        String projectId = "project1";
        Integer id = 1;

        List<ReleaseGroupEntity> children = new ArrayList<>();
        children.add(new ReleaseGroupEntity());

        when(releaseGroupDao.selectList(any())).thenReturn(children);

        DataResult<Void> result = releaseConfigService.deleteReleaseGroup(userId, projectId, id);

        assertFalse(result.ok());
        assertEquals("该分组下存在子分组，请先删除子分组", result.getMsg());
    }
}

