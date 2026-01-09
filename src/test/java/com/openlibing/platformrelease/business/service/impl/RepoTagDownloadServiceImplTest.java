/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.business.service.impl;

import com.openlibing.common.security.security.SecurityUtil;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewEntity;
import com.openlibing.platformrelease.business.entity.decision.ProjectCommonAccountInfoEntity;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewDao;
import com.openlibing.platformrelease.common.utils.GitUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * RepoTagDownloadServiceImpl测试类
 */
class RepoTagDownloadServiceImplTest {

    private RepoTagDownloadServiceImpl service;
    private ReleaseReviewDao mockReleaseReviewDao;

    @BeforeEach
    void setUp() {
        // 初始化测试对象
        service = new RepoTagDownloadServiceImpl();
        
        // 创建mock对象
        mockReleaseReviewDao = mock(ReleaseReviewDao.class);
        
        // 设置依赖
        org.springframework.test.util.ReflectionTestUtils.setField(service, "releaseReviewDao", mockReleaseReviewDao);
        org.springframework.test.util.ReflectionTestUtils.setField(service, "part1", "test-part1");
    }

    @Test
    void testSoftwareDownloadWithGiteeRepo() throws IOException {
        // 模拟项目通用账户信息
        ProjectCommonAccountInfoEntity mockEntity = new ProjectCommonAccountInfoEntity();
        mockEntity.setGiteeToken("encrypted-gitee-token");
        mockEntity.setGiteeLogin("test-user");
        when(mockReleaseReviewDao.queryProjectCommonAccountInfoEntity("123")).thenReturn(mockEntity);
        
        // 模拟评审单信息
        ReleaseReviewEntity reviewEntity = new ReleaseReviewEntity();
        reviewEntity.setRepoUrl("https://gitee.com/test/repo");
        reviewEntity.setTagName("v1.0.0");
        
        // 模拟SecurityUtil解密
        try (MockedStatic<SecurityUtil> mockedSecurityUtil = Mockito.mockStatic(SecurityUtil.class)) {
            mockedSecurityUtil.when(() -> SecurityUtil.decrypt("encrypted-gitee-token", "test-part1")).thenReturn("decrypted-token");
            
            // 模拟GitUtil.gitCloneRepository
            try (MockedStatic<GitUtil> mockedGitUtil = Mockito.mockStatic(GitUtil.class)) {
                // 创建临时目录作为克隆路径
                Path tempDir = Files.createTempDirectory("test-clone");
                String clonePath = tempDir.toString();
                
                mockedGitUtil.when(() -> GitUtil.gitCloneRepository(anyString(), any())).thenReturn(clonePath);
                
                // 模拟zipDirectory方法（通过反射或使用真实实现）
                // 这里我们使用真实的zipDirectory方法，因为它依赖于文件系统操作
                
                // 执行测试
                List<String> result = service.softwareDownload("123", reviewEntity, "test-folder");
                
                // 验证结果
                assertNotNull(result);
                assertFalse(result.isEmpty());
                
                // 清理临时文件
                Files.deleteIfExists(Path.of(clonePath + ".zip"));
                Files.walk(tempDir)
                    .sorted((a, b) -> b.compareTo(a))
                    .forEach(path -> {
                        try {
                            Files.delete(path);
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    });
            }
        }
    }

    @Test
    void testSoftwareDownloadWithGitcodeRepo() throws IOException {
        // 模拟项目通用账户信息
        ProjectCommonAccountInfoEntity mockEntity = new ProjectCommonAccountInfoEntity();
        mockEntity.setGitcodeToken("encrypted-gitcode-token");
        mockEntity.setGitcodeLogin("test-user");
        when(mockReleaseReviewDao.queryProjectCommonAccountInfoEntity("123")).thenReturn(mockEntity);
        
        // 模拟评审单信息
        ReleaseReviewEntity reviewEntity = new ReleaseReviewEntity();
        reviewEntity.setRepoUrl("https://gitcode.net/test/repo");
        reviewEntity.setTagName("v1.0.0");
        
        // 模拟SecurityUtil解密
        try (MockedStatic<SecurityUtil> mockedSecurityUtil = Mockito.mockStatic(SecurityUtil.class)) {
            mockedSecurityUtil.when(() -> SecurityUtil.decrypt("encrypted-gitcode-token", "test-part1")).thenReturn("decrypted-token");
            
            // 模拟GitUtil.gitCloneRepository
            try (MockedStatic<GitUtil> mockedGitUtil = Mockito.mockStatic(GitUtil.class)) {
                // 创建临时目录作为克隆路径
                Path tempDir = Files.createTempDirectory("test-clone");
                String clonePath = tempDir.toString();
                
                mockedGitUtil.when(() -> GitUtil.gitCloneRepository(anyString(), any())).thenReturn(clonePath);
                
                // 执行测试
                List<String> result = service.softwareDownload("123", reviewEntity, "test-folder");
                
                // 验证结果
                assertNotNull(result);
                assertFalse(result.isEmpty());
                
                // 清理临时文件
                Files.deleteIfExists(Path.of(clonePath + ".zip"));
                Files.walk(tempDir)
                    .sorted((a, b) -> b.compareTo(a))
                    .forEach(path -> {
                        try {
                            Files.delete(path);
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    });
            }
        }
    }

    @Test
    void testSoftwareDownloadWithIOException() throws IOException {
        // 模拟项目通用账户信息
        ProjectCommonAccountInfoEntity mockEntity = new ProjectCommonAccountInfoEntity();
        mockEntity.setGiteeToken("encrypted-gitee-token");
        mockEntity.setGiteeLogin("test-user");
        when(mockReleaseReviewDao.queryProjectCommonAccountInfoEntity("123")).thenReturn(mockEntity);
        
        // 模拟评审单信息
        ReleaseReviewEntity reviewEntity = new ReleaseReviewEntity();
        reviewEntity.setRepoUrl("https://gitee.com/test/repo");
        reviewEntity.setTagName("v1.0.0");
        
        // 模拟SecurityUtil解密
        try (MockedStatic<SecurityUtil> mockedSecurityUtil = Mockito.mockStatic(SecurityUtil.class)) {
            mockedSecurityUtil.when(() -> SecurityUtil.decrypt("encrypted-gitee-token", "test-part1")).thenReturn("decrypted-token");
            
            // 模拟GitUtil.gitCloneRepository抛出IOException
            try (MockedStatic<GitUtil> mockedGitUtil = Mockito.mockStatic(GitUtil.class)) {
                mockedGitUtil.when(() -> GitUtil.gitCloneRepository(anyString(), any())).thenThrow(new IOException("Clone failed"));
                
                // 执行测试
                List<String> result = service.softwareDownload("123", reviewEntity, "test-folder");
                
                // 验证结果为空列表
                assertNotNull(result);
                assertTrue(result.isEmpty());
            }
        }
    }

    @Test
    void testAfterPropertiesSet() throws Exception {
        // 执行测试
        service.afterPropertiesSet();
        
        // 验证方法正常执行，无异常
    }
}