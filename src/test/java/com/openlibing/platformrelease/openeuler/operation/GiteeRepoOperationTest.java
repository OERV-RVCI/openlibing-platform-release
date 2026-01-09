/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.operation;

import com.openlibing.platformrelease.openeuler.entity.po.GiteeRepoPermissionPO;
import com.openlibing.platformrelease.openeuler.entity.po.ReviewExpertsPO;
import com.openlibing.platformrelease.openeuler.mapper.UserRoleMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class GiteeRepoOperationTest {

    @Mock
    private UserRoleMapper userRoleMapper;

    @InjectMocks
    private GiteeRepoOperation giteeRepoOperation;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // 使用反射设置私有字段
        setPrivateField(giteeRepoOperation, "userRoleMapper", userRoleMapper);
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
    void testFindGiteeById() {
        String userId = "123";
        List<GiteeRepoPermissionPO> expectedList = new ArrayList<>();
        when(userRoleMapper.queryUserInfoByUserId(eq(userId))).thenReturn(expectedList);
        
        List<GiteeRepoPermissionPO> result = giteeRepoOperation.findGiteeById(userId);
        
        assertNotNull(result);
        verify(userRoleMapper, times(1)).queryUserInfoByUserId(eq(userId));
    }

    @Test
    void testFindGiteeById_Empty() {
        String userId = "123";
        when(userRoleMapper.queryUserInfoByUserId(eq(userId))).thenReturn(new ArrayList<>());
        
        List<GiteeRepoPermissionPO> result = giteeRepoOperation.findGiteeById(userId);
        
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(userRoleMapper, times(1)).queryUserInfoByUserId(eq(userId));
    }

    @Test
    void testFindGiteeById_Null() {
        String userId = "123";
        when(userRoleMapper.queryUserInfoByUserId(eq(userId))).thenReturn(null);
        
        List<GiteeRepoPermissionPO> result = giteeRepoOperation.findGiteeById(userId);
        
        assertNull(result);
        verify(userRoleMapper, times(1)).queryUserInfoByUserId(eq(userId));
    }

    @Test
    void testQueryReviewExperts() {
        String projectName = "openeuler";
        String projectId = "456";
        List<ReviewExpertsPO> expectedList = new ArrayList<>();
        
        when(userRoleMapper.queryProjectIdByProjectName(eq(projectName))).thenReturn(projectId);
        when(userRoleMapper.queryUserListByProjectId(eq(projectId))).thenReturn(expectedList);
        
        List<ReviewExpertsPO> result = giteeRepoOperation.queryReviewExperts(projectName);
        
        assertNotNull(result);
        verify(userRoleMapper, times(1)).queryProjectIdByProjectName(eq(projectName));
        verify(userRoleMapper, times(1)).queryUserListByProjectId(eq(projectId));
    }

    @Test
    void testQueryReviewExperts_EmptyProjectId() {
        String projectName = "openeuler";
        
        when(userRoleMapper.queryProjectIdByProjectName(eq(projectName))).thenReturn(null);
        
        List<ReviewExpertsPO> result = giteeRepoOperation.queryReviewExperts(projectName);

        assertEquals(0, result.size());
        verify(userRoleMapper, times(1)).queryProjectIdByProjectName(eq(projectName));
        verify(userRoleMapper, times(1)).queryUserListByProjectId(isNull());
    }

    @Test
    void testQueryReviewExperts_EmptyList() {
        String projectName = "openeuler";
        String projectId = "456";
        
        when(userRoleMapper.queryProjectIdByProjectName(eq(projectName))).thenReturn(projectId);
        when(userRoleMapper.queryUserListByProjectId(eq(projectId))).thenReturn(new ArrayList<>());
        
        List<ReviewExpertsPO> result = giteeRepoOperation.queryReviewExperts(projectName);
        
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(userRoleMapper, times(1)).queryProjectIdByProjectName(eq(projectName));
        verify(userRoleMapper, times(1)).queryUserListByProjectId(eq(projectId));
    }

    @Test
    void testQueryUserInfo_AdminRole() {
        String userId = "123";
        String projectName = "openeuler";
        String projectId = "456";
        List<String> adminRoles = new ArrayList<>();
        adminRoles.add("admin");
        
        when(userRoleMapper.queryUserRoleListByProjectIdAndUserId(isNull(), eq(userId))).thenReturn(adminRoles);
        when(userRoleMapper.queryProjectIdByProjectName(eq(projectName))).thenReturn(projectId);
        when(userRoleMapper.queryUserRoleListByProjectIdAndUserId(eq(projectId), eq(userId))).thenReturn(new ArrayList<>());
        
        Set<String> result = giteeRepoOperation.queryUserInfo(userId, projectName);
        
        assertNotNull(result);
        assertTrue(result.contains("version_manager"));
        verify(userRoleMapper, times(1)).queryUserRoleListByProjectIdAndUserId(isNull(), eq(userId));
        verify(userRoleMapper, times(1)).queryProjectIdByProjectName(eq(projectName));
        verify(userRoleMapper, times(1)).queryUserRoleListByProjectIdAndUserId(eq(projectId), eq(userId));
    }

    @Test
    void testQueryUserInfo_ProjectRole() {
        String userId = "123";
        String projectName = "openeuler";
        String projectId = "456";
        List<String> projectRoles = new ArrayList<>();
        projectRoles.add("member");
        
        when(userRoleMapper.queryUserRoleListByProjectIdAndUserId(isNull(), eq(userId))).thenReturn(new ArrayList<>());
        when(userRoleMapper.queryProjectIdByProjectName(eq(projectName))).thenReturn(projectId);
        when(userRoleMapper.queryUserRoleListByProjectIdAndUserId(eq(projectId), eq(userId))).thenReturn(projectRoles);
        
        Set<String> result = giteeRepoOperation.queryUserInfo(userId, projectName);
        
        assertNotNull(result);
        assertTrue(result.contains("version_manager"));
        verify(userRoleMapper, times(1)).queryUserRoleListByProjectIdAndUserId(isNull(), eq(userId));
        verify(userRoleMapper, times(1)).queryProjectIdByProjectName(eq(projectName));
        verify(userRoleMapper, times(1)).queryUserRoleListByProjectIdAndUserId(eq(projectId), eq(userId));
    }

    @Test
    void testQueryUserInfo_NoRole() {
        String userId = "123";
        String projectName = "openeuler";
        String projectId = "456";
        
        when(userRoleMapper.queryUserRoleListByProjectIdAndUserId(isNull(), eq(userId))).thenReturn(new ArrayList<>());
        when(userRoleMapper.queryProjectIdByProjectName(eq(projectName))).thenReturn(projectId);
        when(userRoleMapper.queryUserRoleListByProjectIdAndUserId(eq(projectId), eq(userId))).thenReturn(new ArrayList<>());
        
        Set<String> result = giteeRepoOperation.queryUserInfo(userId, projectName);
        
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(userRoleMapper, times(1)).queryUserRoleListByProjectIdAndUserId(isNull(), eq(userId));
        verify(userRoleMapper, times(1)).queryProjectIdByProjectName(eq(projectName));
        verify(userRoleMapper, times(1)).queryUserRoleListByProjectIdAndUserId(eq(projectId), eq(userId));
    }
}
