/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import com.openlibing.platformrelease.business.entity.decision.ProjectCommonAccountInfoEntity;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewDao;
import com.openlibing.platformrelease.openeuler.mapper.UserRoleMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * GitPlatformUtil测试类
 */
class GitPlatformUtilTest {

    private GitPlatformUtil gitPlatformUtil;
    private ReleaseReviewDao mockReleaseReviewDao;
    private UserRoleMapper mockUserRoleMapper;

    @BeforeEach
    void setUp() {
        // 初始化测试对象
        gitPlatformUtil = new GitPlatformUtil();
        
        // 创建mock对象
        mockReleaseReviewDao = mock(ReleaseReviewDao.class);
        mockUserRoleMapper = mock(UserRoleMapper.class);
        
        // 设置依赖
        ReflectionTestUtils.setField(gitPlatformUtil, "releaseReviewDao", mockReleaseReviewDao);
        ReflectionTestUtils.setField(gitPlatformUtil, "userRoleMapper", mockUserRoleMapper);
        ReflectionTestUtils.setField(gitPlatformUtil, "gitPlatformAddress", "{\"gitee\":\"https://gitee.com\",\"gitcode\":\"https://gitcode.net\"}");
        ReflectionTestUtils.setField(gitPlatformUtil, "publicNetworkAddress", "{\"api\":\"https://api.example.com\",\"download\":\"https://download.example.com\"}");
        
        // 调用初始化方法
        gitPlatformUtil.init();
    }

    @Test
    void testGetGitPlatformTokenWithBlankParameters() {
        // 测试参数为空的情况
        assertNull(GitPlatformUtil.getGitPlatformToken(null, null, null));
        assertNull(GitPlatformUtil.getGitPlatformToken(null, null, "gitee"));
    }

    @Test
    void testGetGitPlatformTokenWithProjectName() {
        // 模拟通过项目名称查询项目ID
        when(mockUserRoleMapper.queryProjectIdByProjectName("test-project")).thenReturn("123");
        
        // 模拟查询项目通用账户信息
        ProjectCommonAccountInfoEntity mockEntity = new ProjectCommonAccountInfoEntity();
        mockEntity.setGiteeToken("encrypted-token");
        when(mockReleaseReviewDao.queryProjectCommonAccountInfoEntity("123")).thenReturn(mockEntity);
        
        // 模拟SecurityManagerUtil解密
        try (MockedStatic<SecurityManagerUtil> mockedSecurityManagerUtil = Mockito.mockStatic(SecurityManagerUtil.class)) {
            mockedSecurityManagerUtil.when(() -> SecurityManagerUtil.decrypt("encrypted-token")).thenReturn("decrypted-token");
            
            // 测试通过项目名称获取token
            String token = GitPlatformUtil.getGitPlatformToken(null, "test-project", "gitee");
            assertEquals("decrypted-token", token);
        }
    }

    @Test
    void testGetGitPlatformTokenWithProjectId() {
        // 模拟查询项目通用账户信息
        ProjectCommonAccountInfoEntity mockEntity = new ProjectCommonAccountInfoEntity();
        mockEntity.setGitcodeToken("encrypted-token");
        when(mockReleaseReviewDao.queryProjectCommonAccountInfoEntity("123")).thenReturn(mockEntity);
        
        // 模拟SecurityManagerUtil解密
        try (MockedStatic<SecurityManagerUtil> mockedSecurityManagerUtil = Mockito.mockStatic(SecurityManagerUtil.class)) {
            mockedSecurityManagerUtil.when(() -> SecurityManagerUtil.decrypt("encrypted-token")).thenReturn("decrypted-token");
            
            // 测试通过项目ID获取token
            String token = GitPlatformUtil.getGitPlatformToken("123", null, "gitcode");
            assertEquals("decrypted-token", token);
        }
    }

    @Test
    void testGetGitPlatformTokenWithNullEntity() {
        // 模拟查询项目通用账户信息返回null
        when(mockReleaseReviewDao.queryProjectCommonAccountInfoEntity("123")).thenReturn(null);
        
        // 测试项目通用账户信息不存在的情况
        assertNull(GitPlatformUtil.getGitPlatformToken("123", null, "gitee"));
    }

    @Test
    void testGetGitPlatformAddress() {
        // 测试获取Git平台地址
        assertEquals("https://gitee.com", GitPlatformUtil.getGitPlatformAddress("gitee"));
        assertEquals("https://gitcode.net", GitPlatformUtil.getGitPlatformAddress("gitcode"));
        assertNull(GitPlatformUtil.getGitPlatformAddress(null));
        assertNull(GitPlatformUtil.getGitPlatformAddress("unknown"));
    }

    @Test
    void testGetPublicNetworkAddress() {
        // 测试获取公网地址
        assertEquals("https://api.example.com", GitPlatformUtil.getPublicNetworkAddress("api"));
        assertEquals("https://download.example.com", GitPlatformUtil.getPublicNetworkAddress("download"));
        assertNull(GitPlatformUtil.getPublicNetworkAddress(null));
        assertNull(GitPlatformUtil.getPublicNetworkAddress("unknown"));
    }
}