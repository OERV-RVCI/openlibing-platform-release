/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.platformrelease.business.dto.base.ReleaseReviewDTO;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewEntity;
import com.openlibing.platformrelease.business.entity.config.*;
import com.openlibing.platformrelease.business.enums.YesOrNoEnum;
import com.openlibing.platformrelease.business.mapper.base.ReleaseFieldItemsReviewDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseFieldReviewDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewDao;
import com.openlibing.platformrelease.business.mapper.config.*;
import com.openlibing.platformrelease.business.vo.base.RepoVo;
import com.openlibing.platformrelease.business.vo.config.UserVo;
import com.openlibing.platformrelease.common.utils.ConvertUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExternalInterfaceServiceImplTest {

    @InjectMocks
    private ExternalInterfaceServiceImpl externalInterfaceService;

    @Mock
    private ReleaseReviewDao releaseReviewDao;

    @Mock
    private ReleaseTemplateDao releaseTemplateDao;

    @Mock
    private ReleaseTemplateRepoDao releaseTemplateRepoDao;

    @Mock
    private ReleaseFieldItemsLinkDao releaseFieldItemLinkDao;

    @Mock
    private ReleaseFieldDao releaseFieldDao;

    @Mock
    private ReleaseFieldItemsDao releaseFieldItemsDao;

    @Mock
    private ReleaseFieldReviewDao releaseFieldReviewDao;

    @Mock
    private ReleaseFieldItemsReviewDao releaseFieldItemReviewDao;

    @Test
    void testAddReleaseReviewSuccess() {
        try (MockedStatic<ConvertUtils> mockedConvertUtils = Mockito.mockStatic(ConvertUtils.class)) {
            ReleaseReviewDTO dto = new ReleaseReviewDTO();
            dto.setRepoId(1);
            dto.setRunNumber(1);
            dto.setCreatorId("1");
            dto.setHaveReview(YesOrNoEnum.YES.getCode());

            ReleaseReviewEntity reviewEntityOld = null;
            when(releaseReviewDao.selectOne(any(LambdaQueryWrapper.class))).thenReturn(reviewEntityOld);

            ReleaseReviewEntity reviewEntity = new ReleaseReviewEntity();
            reviewEntity.setId(1);
            reviewEntity.setRepoId(1);
            reviewEntity.setRunNumber(1);
            reviewEntity.setProjectId("1");
            reviewEntity.setCreatorId("1");
            reviewEntity.setHaveReview(YesOrNoEnum.YES.getCode());
            mockedConvertUtils.when(() -> ConvertUtils.sourceToTarget(dto, ReleaseReviewEntity.class)).thenReturn(reviewEntity);

            ReleaseTemplateRepoEntity templateRepoEntity = new ReleaseTemplateRepoEntity();
            templateRepoEntity.setTemplateId(1);
            when(releaseTemplateRepoDao.selectOne(any(LambdaQueryWrapper.class))).thenReturn(templateRepoEntity);

            ReleaseTemplateEntity templateEntity = new ReleaseTemplateEntity();
            templateEntity.setId(1);
            templateEntity.setProjectId("1");
            when(releaseTemplateDao.selectById(1)).thenReturn(templateEntity);

            when(releaseReviewDao.queryUserName("1")).thenReturn("testUser");

            RepoVo repoVo = new RepoVo();
            repoVo.setRepoName("testRepo");
            repoVo.setRepoUrl("https://test.com/repo");
            when(releaseTemplateDao.queryRepoById(1)).thenReturn(repoVo);

            List<ReleaseFieldItemsLinkEntity> linkEntityList = new ArrayList<>();
            ReleaseFieldItemsLinkEntity linkEntity = new ReleaseFieldItemsLinkEntity();
            linkEntity.setFieldId(1);
            linkEntity.setDataId(1);
            linkEntity.setReviewerIds("1,2");
            linkEntityList.add(linkEntity);
            when(releaseFieldItemLinkDao.selectList(any(LambdaQueryWrapper.class))).thenReturn(linkEntityList);

            List<ReleaseFieldEntity> fieldEntities = new ArrayList<>();
            ReleaseFieldEntity fieldEntity = new ReleaseFieldEntity();
            fieldEntity.setId(1);
            fieldEntity.setFieldName("testField");
            fieldEntities.add(fieldEntity);
            when(releaseFieldDao.selectBatchIds(anyList())).thenReturn(fieldEntities);

            List<ReleaseFieldItemsEntity> fieldItemsEntities = new ArrayList<>();
            ReleaseFieldItemsEntity fieldItemsEntity = new ReleaseFieldItemsEntity();
            fieldItemsEntity.setId(1);
            fieldItemsEntity.setItemContent("testItem");
            fieldItemsEntities.add(fieldItemsEntity);
            when(releaseFieldItemsDao.selectBatchIds(anyList())).thenReturn(fieldItemsEntities);

            List<UserVo> userVos = new ArrayList<>();
            UserVo userVo1 = new UserVo();
            userVo1.setUserId("1");
            userVo1.setUserName("user1");
            UserVo userVo2 = new UserVo();
            userVo2.setUserId("2");
            userVo2.setUserName("user2");
            userVos.add(userVo1);
            userVos.add(userVo2);
            when(releaseTemplateDao.queryUserList(anyString(), anySet())).thenReturn(userVos);

            DataResult<Integer> result = externalInterfaceService.addReleaseReview(dto);

            assertTrue(result.ok());
            assertEquals(1, result.getData());
        }
    }

    @Test
    void testAddReleaseReviewExisting() {
        ReleaseReviewDTO dto = new ReleaseReviewDTO();
        dto.setRepoId(1);
        dto.setRunNumber(1);

        ReleaseReviewEntity reviewEntityOld = new ReleaseReviewEntity();
        when(releaseReviewDao.selectOne(any(LambdaQueryWrapper.class))).thenReturn(reviewEntityOld);

        DataResult<Integer> result = externalInterfaceService.addReleaseReview(dto);

        assertTrue(!result.ok());
        assertEquals("该流水线已存在该仓库发布评审单", result.getMsg());
    }

    @Test
    void testAddReleaseReviewNoTemplateRepo() {
        ReleaseReviewDTO dto = new ReleaseReviewDTO();
        dto.setRepoId(1);
        dto.setRunNumber(1);

        ReleaseReviewEntity reviewEntityOld = null;
        when(releaseReviewDao.selectOne(any(LambdaQueryWrapper.class))).thenReturn(reviewEntityOld);

        when(releaseTemplateRepoDao.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        DataResult<Integer> result = externalInterfaceService.addReleaseReview(dto);

        assertTrue(!result.ok());
        assertEquals("未找到对应的模板仓库记录", result.getMsg());
    }

    @Test
    void testAddReleaseReviewNoTemplate() {
        ReleaseReviewDTO dto = new ReleaseReviewDTO();
        dto.setRepoId(1);
        dto.setRunNumber(1);

        ReleaseReviewEntity reviewEntityOld = null;
        when(releaseReviewDao.selectOne(any(LambdaQueryWrapper.class))).thenReturn(reviewEntityOld);

        ReleaseTemplateRepoEntity templateRepoEntity = new ReleaseTemplateRepoEntity();
        templateRepoEntity.setTemplateId(1);
        when(releaseTemplateRepoDao.selectOne(any(LambdaQueryWrapper.class))).thenReturn(templateRepoEntity);

        when(releaseTemplateDao.selectById(1)).thenReturn(null);

        DataResult<Integer> result = externalInterfaceService.addReleaseReview(dto);

        assertTrue(!result.ok());
        assertEquals("未找到对应的模板记录", result.getMsg());
    }

    @Test
    void testAddReleaseReviewException() {
        ReleaseReviewDTO dto = new ReleaseReviewDTO();
        dto.setRepoId(1);
        dto.setRunNumber(1);

        when(releaseReviewDao.selectOne(any(LambdaQueryWrapper.class))).thenThrow(new RuntimeException("数据库异常"));

        DataResult<Integer> result = externalInterfaceService.addReleaseReview(dto);

        assertTrue(!result.ok());
        assertEquals("添加发布评审失败", result.getMsg());
    }

    @Test
    void testRetryAutoReviewNotFound() {
        ReleaseReviewDTO dto = new ReleaseReviewDTO();
        dto.setCicdPipelineId("pipeline1");
        dto.setCicdPipelineRunId("run1");

        when(releaseReviewDao.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        DataResult<Integer> result = externalInterfaceService.retryAutoReview(dto);

        assertTrue(!result.ok());
        assertEquals("发布评审单不存在", result.getMsg());
    }

    @Test
    void testRetryAutoReviewNotSupported() {
        ReleaseReviewDTO dto = new ReleaseReviewDTO();
        dto.setCicdPipelineId("pipeline1");
        dto.setCicdPipelineRunId("run1");

        ReleaseReviewEntity reviewEntity = new ReleaseReviewEntity();
        reviewEntity.setId(1);
        reviewEntity.setAutoReview(YesOrNoEnum.NO.getCode());
        when(releaseReviewDao.selectOne(any(LambdaQueryWrapper.class))).thenReturn(reviewEntity);

        DataResult<Integer> result = externalInterfaceService.retryAutoReview(dto);

        assertTrue(!result.ok());
        assertEquals("该评审单不支持自动评审", result.getMsg());
    }
}