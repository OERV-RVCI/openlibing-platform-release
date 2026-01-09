/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.impl;

import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.lts.*;
import com.openlibing.platformrelease.openeuler.entity.po.GiteeRepoPermissionPO;
import com.openlibing.platformrelease.openeuler.enums.YesOrNoEnum;
import com.openlibing.platformrelease.openeuler.operation.GiteeRepoOperation;
import com.openlibing.platformrelease.openeuler.operation.LtsBaseInfoOperation;
import com.openlibing.platformrelease.openeuler.operation.LtsRoundOperation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LtsbaseinfoDelegateImplTest {

    @InjectMocks
    private LtsbaseinfoDelegateImpl ltsbaseinfoDelegate;

    @Mock
    private ReleaseconfigurationDelegateImpl releaseconfigurationDelegate;

    @Mock
    private LtsBaseInfoOperation ltsBaseInfoOperation;

    @Mock
    private LtsRoundOperation ltsRoundOperation;

    @Mock
    private GiteeRepoOperation giteeRepoOperation;

    @Mock
    private LtsroundDelegateImpl lecturerDelegateImpl;

    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetLtsReviewList_Success() {
        // 准备测试数据
        String userId = "user1";
        LtsReviewItems ltsQueryInfo = new LtsReviewItems();
        ltsQueryInfo.setCurrentPage(1);
        ltsQueryInfo.setPageSize(10);
        ltsQueryInfo.setReviewName("test");
        ltsQueryInfo.setStatus("评审中");

        // 模拟依赖方法
        List<LtsReviewItems> reviewInfos = new ArrayList<>();
        LtsReviewItems reviewItem = new LtsReviewItems();
        reviewItem.setId("1");
        reviewItem.setReviewName("test review");
        reviewInfos.add(reviewItem);

        when(ltsBaseInfoOperation.queryLtsReviewTotalNum(any(Query.class))).thenReturn(1L);
        when(ltsBaseInfoOperation.queryLtsReviewInfos(any(Query.class))).thenReturn(reviewInfos);

        // 执行测试
        MultiResponse result = ltsbaseinfoDelegate.getLtsReviewList(userId, ltsQueryInfo);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertNotNull(result.getResult());
    }

    @Test
    void testGetLtsReviewList_WithMainReviewer() {
        // 准备测试数据
        String userId = "user1";
        LtsReviewItems ltsQueryInfo = new LtsReviewItems();
        ltsQueryInfo.setCurrentPage(1);
        ltsQueryInfo.setPageSize(10);
        ltsQueryInfo.setMainReviewer("user1");

        // 模拟依赖方法
        List<String> reviewIds = new ArrayList<>();
        reviewIds.add("1");
        reviewIds.add("2");

        when(ltsBaseInfoOperation.queryReviewIdsByCreatorId(userId)).thenReturn(reviewIds);
        when(ltsBaseInfoOperation.queryReviewIdsByDecisionMaker(userId)).thenReturn(reviewIds);

        List<LtsReviewItems> reviewInfos = new ArrayList<>();
        when(ltsBaseInfoOperation.queryLtsReviewTotalNum(any(Query.class))).thenReturn(2L);
        when(ltsBaseInfoOperation.queryLtsReviewInfos(any(Query.class))).thenReturn(reviewInfos);

        // 执行测试
        MultiResponse result = ltsbaseinfoDelegate.getLtsReviewList(userId, ltsQueryInfo);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
    }

    @Test
    void testGetLtsReviewList_Exception() {
        // 准备测试数据
        String userId = "user1";
        LtsReviewItems ltsQueryInfo = new LtsReviewItems();
        ltsQueryInfo.setCurrentPage(1);
        ltsQueryInfo.setPageSize(10);

        // 模拟异常
        when(ltsBaseInfoOperation.queryLtsReviewTotalNum(any(Query.class))).thenThrow(new RuntimeException("系统异常"));

        // 执行测试
        MultiResponse result = ltsbaseinfoDelegate.getLtsReviewList(userId, ltsQueryInfo);

        // 验证结果
        assertNotNull(result);
        assertEquals(500, result.getCode());
        assertEquals("系统异常", result.getMessage());
    }

    @Test
    void testGetLtsReviewByReviewId_Success() {
        // 准备测试数据
        String reviewId = "1";
        String userId = "user1";

        // 模拟依赖方法
        LtsReviewItems ltsReviewItems = new LtsReviewItems();
        ltsReviewItems.setId(reviewId);
        ltsReviewItems.setReviewName("test review");

        List<LtsReviewFieldItemRoundModel> sigModels = new ArrayList<>();
        LtsReviewFieldItemRoundModel sigModel = new LtsReviewFieldItemRoundModel();
        sigModel.setSigId("sig1,sig2");
        sigModels.add(sigModel);

        LtsReviewSigModel sigInfo = new LtsReviewSigModel();
        sigInfo.setId("sig1");
        sigInfo.setSigName("SIG1");

        when(ltsBaseInfoOperation.queryLtsReviewItemByReviewId(reviewId)).thenReturn(ltsReviewItems);
        when(ltsBaseInfoOperation.querySigByReviewId(reviewId)).thenReturn(sigModels);
        when(ltsBaseInfoOperation.queryLtsReviewSigById("sig1")).thenReturn(sigInfo);
        when(ltsBaseInfoOperation.queryLtsReviewSigById("sig2")).thenReturn(null);

        // 执行测试
        MultiResponse result = ltsbaseinfoDelegate.getLtsReviewByReviewId(reviewId, userId);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertNotNull(result.getResult());
    }

    @Test
    void testAddLtsReview_Success() {
        // 准备测试数据
        String userId = "user1";
        LtsReviewItems ltsReviewItems = new LtsReviewItems();
        ltsReviewItems.setReviewName("test review");
        ltsReviewItems.setDecisionMakerId("user2");
        ltsReviewItems.setReleaseDescription("test description");

        // 模拟依赖方法
        List<LtsReviewItems> existingReviews = new ArrayList<>();
        when(ltsBaseInfoOperation.queryLtsReview(any(Query.class))).thenReturn(existingReviews);

        List<GiteeRepoPermissionPO> creatorList = new ArrayList<>();
        GiteeRepoPermissionPO creator = new GiteeRepoPermissionPO();
        creator.setUserName("creator");
        creatorList.add(creator);

        List<GiteeRepoPermissionPO> decisionMakerList = new ArrayList<>();
        GiteeRepoPermissionPO decisionMaker = new GiteeRepoPermissionPO();
        decisionMaker.setUserName("decision maker");
        decisionMakerList.add(decisionMaker);

        when(giteeRepoOperation.findGiteeById(userId)).thenReturn(creatorList);
        when(giteeRepoOperation.findGiteeById("user2")).thenReturn(decisionMakerList);
        when(ltsBaseInfoOperation.saveLtsReviewItem(any(LtsReviewItems.class))).thenReturn("1");

        // 执行测试
        MultiResponse result = ltsbaseinfoDelegate.addLtsReview(ltsReviewItems, userId);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertEquals("1", result.getResult());
    }

    @Test
    void testAddLtsReview_ReviewExists() {
        // 准备测试数据
        String userId = "user1";
        LtsReviewItems ltsReviewItems = new LtsReviewItems();
        ltsReviewItems.setReviewName("test review");
        ltsReviewItems.setDecisionMakerId("user2");

        // 模拟依赖方法
        List<LtsReviewItems> existingReviews = new ArrayList<>();
        existingReviews.add(new LtsReviewItems());
        when(ltsBaseInfoOperation.queryLtsReview(any(Query.class))).thenReturn(existingReviews);

        // 执行测试
        MultiResponse result = ltsbaseinfoDelegate.addLtsReview(ltsReviewItems, userId);

        // 验证结果
        assertNotNull(result);
        assertEquals(400, result.getCode());
        assertEquals("版本已存在", result.getMessage());
    }

    @Test
    void testModifyLtsReview_Success() {
        // 准备测试数据
        String userId = "user1";
        LtsReviewItems ltsReviewItems = new LtsReviewItems();
        ltsReviewItems.setId("1");
        ltsReviewItems.setReviewName("updated review");
        ltsReviewItems.setDecisionMakerId("user1");
        ltsReviewItems.setCreatorId("user1");
        ltsReviewItems.setReleaseDescription("updated description");

        // 模拟依赖方法
        List<LtsReviewItems> existingReviews = new ArrayList<>();
        when(ltsBaseInfoOperation.queryLtsReview(any(Query.class))).thenReturn(existingReviews);

        List<GiteeRepoPermissionPO> userList = new ArrayList<>();
        GiteeRepoPermissionPO user = new GiteeRepoPermissionPO();
        user.setUserName("user1");
        userList.add(user);

        when(giteeRepoOperation.findGiteeById(userId)).thenReturn(userList);
        when(giteeRepoOperation.findGiteeById("user1")).thenReturn(userList);

        doNothing().when(ltsBaseInfoOperation).updateLtsReviewInfo(any(Query.class), any(Update.class));

        // 执行测试
        MultiResponse result = ltsbaseinfoDelegate.modifyLtsReview(ltsReviewItems, userId);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertEquals("1", result.getResult());
    }

    @Test
    void testModifyLtsReview_NoPermission() {
        // 准备测试数据
        String userId = "user3";
        LtsReviewItems ltsReviewItems = new LtsReviewItems();
        ltsReviewItems.setId("1");
        ltsReviewItems.setReviewName("updated review");
        ltsReviewItems.setDecisionMakerId("user2");
        ltsReviewItems.setCreatorId("user1");

        // 模拟依赖方法
        List<LtsReviewItems> existingReviews = new ArrayList<>();
        when(ltsBaseInfoOperation.queryLtsReview(any(Query.class))).thenReturn(existingReviews);

        // 执行测试
        MultiResponse result = ltsbaseinfoDelegate.modifyLtsReview(ltsReviewItems, userId);

        // 验证结果
        assertNotNull(result);
        assertEquals(400, result.getCode());
        assertEquals("Modification failed, no permission", result.getMessage());
    }

    @Test
    void testDeleteLtsReviewByReviewId_Success() {
        // 准备测试数据
        String reviewId = "1";
        String userId = "user1";

        // 模拟依赖方法
        LtsReviewItems ltsReviewItems = new LtsReviewItems();
        ltsReviewItems.setId(reviewId);
        ltsReviewItems.setCreatorId(userId);
        ltsReviewItems.setDelFlag(YesOrNoEnum.NO.getCode());

        List<LtsReviewRoundModel> roundModels = new ArrayList<>();
        LtsReviewRoundModel roundModel = new LtsReviewRoundModel();
        roundModel.setId("round1");
        roundModels.add(roundModel);

        when(ltsBaseInfoOperation.queryLtsReviewItemByReviewId(reviewId)).thenReturn(ltsReviewItems);
        when(ltsRoundOperation.queryRoundList(reviewId)).thenReturn(roundModels);

        doNothing().when(ltsBaseInfoOperation).deleteLtsReviewByReviewId(anyList());
        doNothing().when(lecturerDelegateImpl).deleteRoundRoundId("round1");

        // 执行测试
        MultiResponse result = ltsbaseinfoDelegate.deleteLtsReviewByReviewId(reviewId, userId);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertEquals(reviewId, result.getResult());
    }

    @Test
    void testDeleteLtsReviewByReviewId_NoPermission() {
        // 准备测试数据
        String reviewId = "1";
        String userId = "user2";

        // 模拟依赖方法
        LtsReviewItems ltsReviewItems = new LtsReviewItems();
        ltsReviewItems.setId(reviewId);
        ltsReviewItems.setCreatorId("user1");

        when(ltsBaseInfoOperation.queryLtsReviewItemByReviewId(reviewId)).thenReturn(ltsReviewItems);

        // 执行测试
        MultiResponse result = ltsbaseinfoDelegate.deleteLtsReviewByReviewId(reviewId, userId);

        // 验证结果
        assertNotNull(result);
        assertEquals(400, result.getCode());
        assertEquals("Deletion failed, no permission !", result.getMessage());
    }

    @Test
    void testGetLtsReviewSigs_Success() {
        // 准备测试数据
        String userId = "user1";

        // 模拟依赖方法
        List<LtsReviewSigModel> sigModels = new ArrayList<>();
        LtsReviewSigModel sigModel = new LtsReviewSigModel();
        sigModel.setId("sig1");
        sigModel.setSigName("SIG1");
        sigModels.add(sigModel);

        List<LtsReviewFieldItemModel> fieldItems = new ArrayList<>();
        fieldItems.add(new LtsReviewFieldItemModel());

        when(ltsBaseInfoOperation.queryLtsReviewSig(any(Query.class))).thenReturn(sigModels);
        when(ltsBaseInfoOperation.queryLtsReviewFieldItem(any(Query.class))).thenReturn(fieldItems);

        // 执行测试
        MultiResponse result = ltsbaseinfoDelegate.getLtsReviewSigs(userId);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertNotNull(result.getResult());
    }

    @Test
    void testAddLtsReviewSig_Success() {
        // 准备测试数据
        String userId = "user1";
        LtsReviewSigModel ltsReviewSigModel = new LtsReviewSigModel();
        ltsReviewSigModel.setSigName("SIG1");

        // 模拟依赖方法
        List<LtsReviewSigModel> existingSigs = new ArrayList<>();
        when(ltsBaseInfoOperation.queryLtsReviewSig(any(Query.class))).thenReturn(existingSigs);

        List<GiteeRepoPermissionPO> userList = new ArrayList<>();
        GiteeRepoPermissionPO user = new GiteeRepoPermissionPO();
        user.setUserName("user1");
        userList.add(user);

        when(giteeRepoOperation.findGiteeById(userId)).thenReturn(userList);
        when(ltsBaseInfoOperation.saveLtsReviewSig(any(LtsReviewSigModel.class))).thenReturn("sig1");

        // 执行测试
        MultiResponse result = ltsbaseinfoDelegate.addLtsReviewSig(ltsReviewSigModel, userId);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertEquals("sig1", result.getResult());
    }

    @Test
    void testAddLtsReviewSig_SigExists() {
        // 准备测试数据
        String userId = "user1";
        LtsReviewSigModel ltsReviewSigModel = new LtsReviewSigModel();
        ltsReviewSigModel.setSigName("SIG1");

        // 模拟依赖方法
        List<LtsReviewSigModel> existingSigs = new ArrayList<>();
        existingSigs.add(new LtsReviewSigModel());
        when(ltsBaseInfoOperation.queryLtsReviewSig(any(Query.class))).thenReturn(existingSigs);

        // 执行测试
        MultiResponse result = ltsbaseinfoDelegate.addLtsReviewSig(ltsReviewSigModel, userId);

        // 验证结果
        assertNotNull(result);
        assertEquals(400, result.getCode());
        assertEquals("Sig is already exists", result.getMessage());
    }

    @Test
    void testModifyLtsReviewSig_Success() {
        // 准备测试数据
        String userId = "user1";
        LtsReviewSigModel ltsReviewSigModel = new LtsReviewSigModel();
        ltsReviewSigModel.setId("sig1");
        ltsReviewSigModel.setSigName("Updated SIG");

        // 模拟依赖方法
        List<LtsReviewSigModel> existingSigs = new ArrayList<>();
        when(ltsBaseInfoOperation.queryLtsReviewSig(any(Query.class))).thenReturn(existingSigs);

        List<GiteeRepoPermissionPO> userList = new ArrayList<>();
        GiteeRepoPermissionPO user = new GiteeRepoPermissionPO();
        user.setUserName("user1");
        userList.add(user);

        when(giteeRepoOperation.findGiteeById(userId)).thenReturn(userList);
        doNothing().when(ltsBaseInfoOperation).updateLtsReviewSigInfo(any(Query.class), any(Update.class));

        // 执行测试
        MultiResponse result = ltsbaseinfoDelegate.modifyLtsReviewSig(ltsReviewSigModel, userId);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertEquals("sig1", result.getResult());
    }

    @Test
    void testDeleteLtsReviewSigById_Success() {
        // 准备测试数据
        String sigId = "sig1";
        String userId = "user1";

        // 模拟依赖方法
        List<LtsReviewFieldItemModel> fieldItems = new ArrayList<>();
        when(ltsBaseInfoOperation.queryLtsReviewFieldItem(any(Query.class))).thenReturn(fieldItems);

        doNothing().when(ltsBaseInfoOperation).deleteLtsReviewSig(sigId);

        // 执行测试
        MultiResponse result = ltsbaseinfoDelegate.deleteLtsReviewSigById(sigId, userId);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertEquals(sigId, result.getResult());
    }

    @Test
    void testDeleteLtsReviewSigById_SigInUse() {
        // 准备测试数据
        String sigId = "sig1";
        String userId = "user1";

        // 模拟依赖方法
        List<LtsReviewFieldItemModel> fieldItems = new ArrayList<>();
        fieldItems.add(new LtsReviewFieldItemModel());
        when(ltsBaseInfoOperation.queryLtsReviewFieldItem(any(Query.class))).thenReturn(fieldItems);

        // 执行测试
        MultiResponse result = ltsbaseinfoDelegate.deleteLtsReviewSigById(sigId, userId);

        // 验证结果
        assertNotNull(result);
        assertEquals(400, result.getCode());
        assertEquals("SIG is used !", result.getMessage());
    }
}
