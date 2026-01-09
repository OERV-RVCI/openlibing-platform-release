/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.platformrelease.business.dto.base.ReleaseReviewDTO;
import com.openlibing.platformrelease.business.entity.base.ReleaseFieldItemsReviewEntity;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewEntity;
import com.openlibing.platformrelease.business.entity.config.ReleaseGroupEntity;
import com.openlibing.platformrelease.business.mapper.base.ReleaseFieldItemsReviewDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseFieldReviewDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewVirusScanDao;
import com.openlibing.platformrelease.business.mapper.common.UserBasicInfoDao;
import com.openlibing.platformrelease.business.mapper.config.*;
import com.openlibing.platformrelease.business.service.CommonService;
import com.openlibing.platformrelease.business.service.ReleaseSoftwareBuildDataService;
import com.openlibing.platformrelease.business.vo.config.ReleaseGroupVo;
import com.openlibing.platformrelease.common.utils.ConvertUtils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReleaseBaseServiceImplTest {

    @InjectMocks
    private ReleaseBaseServiceImpl releaseBaseService;

    @Mock
    private ReleaseReviewDao releaseReviewDao;

    @Mock
    private ReleaseGroupDao releaseGroupDao;

    @Mock
    private ReleaseTemplateDao releaseTemplateDao;

    @Mock
    private ReleaseTemplateRepoDao releaseTemplateRepoDao;

    @Mock
    private ReleaseReviewVirusScanDao releaseReviewVirusScanDao;

    @Mock
    private ReleaseFieldReviewDao releaseFieldReviewDao;

    @Mock
    private ReleaseFieldItemsReviewDao releaseFieldItemReviewDao;

    @Mock
    private ReleaseDecisionServiceImpl releaseDecisionServiceImpl;

    @Mock
    private ExternalInterfaceServiceImpl externalInterfaceServiceImpl;

    @Mock
    private SafeScanServiceImpl safeScanServiceImpl;

    @Mock
    private ReleaseFieldDao releaseFieldDao;

    @Mock
    private ReleaseRepoTagHandleServiceImpl releaseRepoTagHandleServiceImpl;

    @Mock
    private ReleaseSoftwareBuildDataService releaseSoftwareBuildDataService;

    @Mock
    private UserBasicInfoDao userBasicInfoDao;

    @Mock
    private CommonService commonService;

    @Mock
    private ReleaseCentralRepoInfoDao releaseCentralRepoInfoDao;

    @Test
    void testQueryReleaseGroupTree() {
        try (MockedStatic<ConvertUtils> mockedConvertUtils = Mockito.mockStatic(ConvertUtils.class)) {
            List<ReleaseGroupEntity> groupEntityList = new ArrayList<>();
            ReleaseGroupEntity groupEntity = new ReleaseGroupEntity();
            groupEntity.setId(1);
            groupEntity.setParentId(0);
            groupEntity.setGroupName("testGroup");
            groupEntityList.add(groupEntity);
            when(releaseGroupDao.selectList(any(LambdaQueryWrapper.class))).thenReturn(groupEntityList);

            List<ReleaseGroupVo> groupVoList = new ArrayList<>();
            ReleaseGroupVo groupVo = new ReleaseGroupVo();
            groupVo.setId(1);
            groupVo.setParentId(0);
            groupVo.setGroupName("testGroup");
            groupVoList.add(groupVo);
            mockedConvertUtils.when(() -> ConvertUtils.sourceToTarget(groupEntityList, ReleaseGroupVo.class)).thenReturn(groupVoList);

            DataResult<List<ReleaseGroupVo>> result = releaseBaseService.queryReleaseGroupTree("1", "1");

            assertTrue(result.ok());
            assertEquals(1, result.getData().size());
        }
    }

    @Test
    void testBuildTree() {
        List<ReleaseGroupVo> source = new ArrayList<>();
        ReleaseGroupVo parentVo = new ReleaseGroupVo();
        parentVo.setId(1);
        parentVo.setParentId(0);
        parentVo.setGroupName("parent");
        source.add(parentVo);

        ReleaseGroupVo childVo = new ReleaseGroupVo();
        childVo.setId(2);
        childVo.setParentId(1);
        childVo.setGroupName("child");
        source.add(childVo);

        List<ReleaseGroupVo> result = releaseBaseService.buildTree(source, 0);

        assertEquals(1, result.size());
        assertEquals("parent", result.get(0).getGroupName());
        assertEquals(1, result.get(0).getChild().size());
        assertEquals("child", result.get(0).getChild().get(0).getGroupName());
    }

    @Test
    void testCreateReleaseReviewExisting() {
        ReleaseReviewDTO dto = new ReleaseReviewDTO();
        dto.setProductName("testProduct");
        dto.setProductVersion("1.0.0");

        ReleaseReviewEntity reviewEntityOld = new ReleaseReviewEntity();
        when(releaseReviewDao.selectOne(any(LambdaQueryWrapper.class))).thenReturn(reviewEntityOld);

        DataResult<Integer> result = releaseBaseService.createReleaseReview("1", "1", dto);

        assertTrue(!result.ok());
        assertEquals("该产品和版本已经创建有发布评审单", result.getMsg());
    }


    @Test
    void testDeleteReleaseReviewNotFound() {
        when(releaseReviewDao.selectById(1)).thenReturn(null);

        DataResult<Integer> result = releaseBaseService.deleteReleaseReview("1", "1", 1);

        assertTrue(!result.ok());
        assertEquals("该评审单不存在", result.getMsg());
    }

    @Test
    void testDeleteReleaseReviewNoPermission() {
        ReleaseReviewEntity reviewEntityOld = new ReleaseReviewEntity();
        reviewEntityOld.setCreatorId("2");
        when(releaseReviewDao.selectById(1)).thenReturn(reviewEntityOld);

        DataResult<Integer> result = releaseBaseService.deleteReleaseReview("1", "1", 1);

        assertTrue(!result.ok());
        assertEquals("无修改权限", result.getMsg());
    }

    @Test
    void testQueryReviewHistory() {
        List<ReleaseFieldItemsReviewEntity> fieldItemsReviewEntityList = new ArrayList<>();
        ReleaseFieldItemsReviewEntity fieldItemsReviewEntity = new ReleaseFieldItemsReviewEntity();
        fieldItemsReviewEntity.setId(1);
        fieldItemsReviewEntity.setReviewId(1);
        fieldItemsReviewEntityList.add(fieldItemsReviewEntity);
        when(releaseFieldItemReviewDao.selectList(any(LambdaQueryWrapper.class))).thenReturn(fieldItemsReviewEntityList);

        DataResult<List<ReleaseFieldItemsReviewEntity>> result = releaseBaseService.queryReviewHistory("1", "1", 1);

        assertTrue(result.ok());
        assertEquals(1, result.getData().size());
    }

}