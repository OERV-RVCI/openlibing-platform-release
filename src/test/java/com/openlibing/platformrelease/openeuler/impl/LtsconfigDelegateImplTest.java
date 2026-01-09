/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.impl;

import com.openlibing.platformrelease.common.utils.GitPlatformUtil;
import com.openlibing.platformrelease.common.utils.HttpRequestUtil;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsIssueOwnerModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewItemHistoryModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.QueryLtsIssueOwnerModel;
import com.openlibing.platformrelease.openeuler.entity.po.GiteeRepoPermissionPO;
import com.openlibing.platformrelease.openeuler.enums.SundryConstantName;
import com.openlibing.platformrelease.openeuler.operation.GiteeRepoOperation;
import com.openlibing.platformrelease.openeuler.operation.LtsConfigOperation;
import com.openlibing.platformrelease.openeuler.operation.OpenEulerJenkinsOperation;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.query.Query;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class LtsconfigDelegateImplTest {

    @InjectMocks
    private LtsconfigDelegateImpl ltsconfigDelegate;

    @Mock
    private OpenEulerJenkinsOperation openEulerJenkinsOperation;

    @Mock
    private GiteeRepoOperation giteeRepoOperation;

    @Mock
    private LtsConfigOperation ltsConfigOperation;

    @Mock
    private Response mockResponse;

    @Mock
    private ResponseBody mockResponseBody;

    @Mock
    private InputStream mockInputStream;

    private QueryLtsIssueOwnerModel queryLtsIssueOwnerModel;
    private LtsIssueOwnerModel ltsIssueOwnerModel;
    private LtsReviewItemHistoryModel ltsReviewItemHistoryModel;
    private GiteeRepoPermissionPO giteeRepoPermissionPO;

    @BeforeEach
    void setUp() {
        queryLtsIssueOwnerModel = new QueryLtsIssueOwnerModel();
        queryLtsIssueOwnerModel.setCurrentPage(1);
        queryLtsIssueOwnerModel.setPageSize(10);
        queryLtsIssueOwnerModel.setOwnerLogin("test");

        ltsIssueOwnerModel = new LtsIssueOwnerModel();
        ltsIssueOwnerModel.setId("1");
        ltsIssueOwnerModel.setOwnerLogin("testuser");
        ltsIssueOwnerModel.setOwnerName("Test User");
        ltsIssueOwnerModel.setOwnerId("123");

        ltsReviewItemHistoryModel = new LtsReviewItemHistoryModel();
        ltsReviewItemHistoryModel.setReviewItemId("1");

        giteeRepoPermissionPO = new GiteeRepoPermissionPO();
        giteeRepoPermissionPO.setId("1");
        giteeRepoPermissionPO.setUserName("Test User");
    }

    @Test
    void testGetLtsIssueOwnerList_Success() {
        List<LtsIssueOwnerModel> ownerList = new ArrayList<>();
        ownerList.add(ltsIssueOwnerModel);

        when(ltsConfigOperation.queryLtsIssueOwnerTotalNum(any(Query.class))).thenReturn(1L);
        when(ltsConfigOperation.queryLtsIssueOwner(any(Query.class))).thenReturn(ownerList);

        MultiResponse result = ltsconfigDelegate.getLtsIssueOwnerList(queryLtsIssueOwnerModel, "user1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
    }

    @Test
    void testGetLtsIssueOwnerList_Exception() {
        when(ltsConfigOperation.queryLtsIssueOwnerTotalNum(any(Query.class))).thenThrow(new RuntimeException("Database error"));

        MultiResponse result = ltsconfigDelegate.getLtsIssueOwnerList(queryLtsIssueOwnerModel, "user1");

        assertEquals(500, result.getCode());
        assertEquals("查询失败", result.getMessage());
    }

    @Test
    void testAddLtsIssueOwner_Success() throws Exception {
        List<LtsIssueOwnerModel> existingOwners = new ArrayList<>();
        when(ltsConfigOperation.queryLtsIssueOwner(any(Query.class))).thenReturn(existingOwners);

        try (MockedStatic<GitPlatformUtil> mockedGitPlatformUtil = Mockito.mockStatic(GitPlatformUtil.class);
             MockedStatic<HttpRequestUtil> mockedHttpRequestUtil = Mockito.mockStatic(HttpRequestUtil.class)) {
            mockedGitPlatformUtil.when(() -> GitPlatformUtil.getGitPlatformAddress(SundryConstantName.OPEN_EULER_GIT_PLATFORM)).thenReturn("https://gitee.com/");
            mockedGitPlatformUtil.when(() -> GitPlatformUtil.getGitPlatformToken(null, "openeuler", SundryConstantName.OPEN_EULER_GIT_PLATFORM)).thenReturn("token");
            when(mockResponse.code()).thenReturn(404);
            mockedHttpRequestUtil.when(() -> HttpRequestUtil.getResponse(anyString())).thenReturn(mockResponse);

            MultiResponse result = ltsconfigDelegate.addLtsIssueOwner(ltsIssueOwnerModel, "user1");

            assertEquals(400, result.getCode());
            assertEquals("该用户不是gitee用户，请输入正确的唯一标识", result.getMessage());
        }
    }

    @Test
    void testAddLtsIssueOwner_UserExists() {
        List<LtsIssueOwnerModel> existingOwners = new ArrayList<>();
        existingOwners.add(ltsIssueOwnerModel);

        when(ltsConfigOperation.queryLtsIssueOwner(any(Query.class))).thenReturn(existingOwners);

        MultiResponse result = ltsconfigDelegate.addLtsIssueOwner(ltsIssueOwnerModel, "user1");

        assertEquals(400, result.getCode());
        assertEquals("该用户已存在", result.getMessage());
    }

    @Test
    void testModifyLtsIssueOwner_Success() {
        List<GiteeRepoPermissionPO> updaterInfoList = new ArrayList<>();
        updaterInfoList.add(giteeRepoPermissionPO);

        when(giteeRepoOperation.findGiteeById(anyString())).thenReturn(updaterInfoList);

        MultiResponse result = ltsconfigDelegate.modifyLtsIssueOwner(ltsIssueOwnerModel, "user1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
    }

    @Test
    void testModifyLtsIssueOwner_Exception() {
        when(giteeRepoOperation.findGiteeById(anyString())).thenThrow(new RuntimeException("Database error"));

        MultiResponse result = ltsconfigDelegate.modifyLtsIssueOwner(ltsIssueOwnerModel, "user1");

        assertEquals(500, result.getCode());
        assertEquals("修改失败", result.getMessage());
    }

    @Test
    void testDeleteIssueOwnerInfoById_Success() {
        MultiResponse result = ltsconfigDelegate.deleteIssueOwnerInfoById("1", "user1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
    }

    @Test
    void testDeleteIssueOwnerInfoById_Exception() {
        Mockito.doThrow(new RuntimeException("Database error")).when(ltsConfigOperation).batchDeleteLtsIssueOwner(anyList());

        MultiResponse result = ltsconfigDelegate.deleteIssueOwnerInfoById("1", "user1");

        assertEquals(500, result.getCode());
        assertEquals("删除失败", result.getMessage());
    }

    @Test
    void testQueryLtsReviewItemHistory_Success() {
        List<LtsReviewItemHistoryModel> historyList = new ArrayList<>();
        historyList.add(ltsReviewItemHistoryModel);

        when(ltsConfigOperation.queryLtsReviewItemHistory(any(Query.class))).thenReturn(historyList);
        when(ltsConfigOperation.queryLtsReviewItemHistoryTotalNum(any(Query.class))).thenReturn(1L);

        MultiResponse result = ltsconfigDelegate.queryLtsReviewItemHistory(ltsReviewItemHistoryModel, "user1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
    }

    @Test
    void testQueryLtsReviewItemHistory_Exception() {
        when(ltsConfigOperation.queryLtsReviewItemHistory(any(Query.class))).thenThrow(new RuntimeException("Database error"));

        MultiResponse result = ltsconfigDelegate.queryLtsReviewItemHistory(ltsReviewItemHistoryModel, "user1");

        assertEquals(500, result.getCode());
        assertEquals("查询失败", result.getMessage());
    }
}
