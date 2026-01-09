/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2012-2020. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import org.eclipse.jgit.api.CloneCommand;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GitUtilTest {

    @Test
    void testGetRepoName() throws Exception {
        // 使用反射测试私有方法getRepoName
        Method method = GitUtil.class.getDeclaredMethod("getRepoName", String.class);
        method.setAccessible(true);
        
        // 测试带.git后缀的URL
        String result = (String) method.invoke(null, "https://github.com/user/repo.git");
        assertEquals("repo", result);
        
        // 测试不带.git后缀的URL
        result = (String) method.invoke(null, "https://github.com/user/repo");
        assertEquals("repo", result);
        
        // 测试带路径的URL
        result = (String) method.invoke(null, "https://github.com/user/repo/path");
        assertEquals("path", result);
        
        // 测试简单URL
        result = (String) method.invoke(null, "repo.git");
        assertEquals("repo", result);
        
        // 测试空URL
        result = (String) method.invoke(null, "");
        assertEquals("", result);
    }

    @Test
    void testGitCloneRepository() throws IOException, GitAPIException {
        // 创建测试数据
        String localPath = "/tmp/test";  //NOSONAR
        GitUtil.GitInfo gitInfo = new GitUtil.GitInfo();
        gitInfo.setGitUrl("https://github.com/user/repo.git");
        gitInfo.setGitUserName("user");
        gitInfo.setGitToken("token");
        gitInfo.setGitTagName("main");
        
        // 模拟Paths.get
        Path mockPath = mock(Path.class);
        File mockFile = mock(File.class);
        when(mockPath.toFile()).thenReturn(mockFile);
        when(mockFile.getAbsolutePath()).thenReturn(localPath);
        
        // 模拟Paths.get返回mockPath
        try (MockedStatic<Paths> mockedPaths = Mockito.mockStatic(Paths.class);
             MockedStatic<FileUtil> mockedFileUtil = Mockito.mockStatic(FileUtil.class);
             MockedStatic<Git> mockedGit = Mockito.mockStatic(Git.class)) {
            
            mockedPaths.when(() -> Paths.get(localPath)).thenReturn(mockPath);
            
            // 模拟clonePath
            Path mockClonePath = mock(Path.class);
            File mockCloneFile = mock(File.class);
            when(mockClonePath.toFile()).thenReturn(mockCloneFile);
            when(mockCloneFile.getAbsolutePath()).thenReturn(localPath + File.separator + "repo");
            mockedPaths.when(() -> Paths.get(localPath, "repo")).thenReturn(mockClonePath);
            
            // 模拟FileUtil.deleteFile
            mockedFileUtil.when(() -> FileUtil.deleteFile(localPath)).thenAnswer(invocation -> null);
            
            // 模拟Git.cloneRepository
            CloneCommand mockCloneCommand = mock(CloneCommand.class);
            mockedGit.when(Git::cloneRepository).thenReturn(mockCloneCommand);
            
            // 模拟cloneCommand的链式调用
            when(mockCloneCommand.setURI(anyString())).thenReturn(mockCloneCommand);
            when(mockCloneCommand.setBranch(anyString())).thenReturn(mockCloneCommand);
            when(mockCloneCommand.setDirectory(any(File.class))).thenReturn(mockCloneCommand);
            when(mockCloneCommand.setCredentialsProvider(any(UsernamePasswordCredentialsProvider.class))).thenReturn(mockCloneCommand);
            
            // 模拟cloneCommand.call()
            Git mockGitInstance = mock(Git.class);
            when(mockCloneCommand.call()).thenReturn(mockGitInstance);
            
            // 执行测试
            String result = GitUtil.gitCloneRepository(localPath, gitInfo);
            
            // 验证结果
            assertEquals(localPath + File.separator + "repo", result);
            
            // 验证调用
            mockedFileUtil.verify(() -> FileUtil.deleteFile(localPath), times(1));
            mockedGit.verify(Git::cloneRepository, times(1));
            verify(mockCloneCommand).setURI("https://github.com/user/repo.git");
            verify(mockCloneCommand).setBranch("main");
            verify(mockCloneCommand).setCredentialsProvider(any(UsernamePasswordCredentialsProvider.class));
            verify(mockCloneCommand).call();
            verify(mockGitInstance).close(); // 验证try-with-resources关闭
        }
    }

    @Test
    void testGitCloneRepositoryWithGitAPIException() throws IOException, GitAPIException {
        // 创建测试数据
        String localPath = "/tmp/test";  //NOSONAR
        GitUtil.GitInfo gitInfo = new GitUtil.GitInfo();
        gitInfo.setGitUrl("https://github.com/user/repo.git");
        gitInfo.setGitUserName("user");
        gitInfo.setGitToken("token");
        gitInfo.setGitTagName("main");
        
        // 模拟Paths.get
        Path mockPath = mock(Path.class);
        File mockFile = mock(File.class);
        when(mockPath.toFile()).thenReturn(mockFile);
        when(mockFile.getAbsolutePath()).thenReturn(localPath);
        
        // 模拟Paths.get返回mockPath
        try (MockedStatic<Paths> mockedPaths = Mockito.mockStatic(Paths.class);
             MockedStatic<FileUtil> mockedFileUtil = Mockito.mockStatic(FileUtil.class);
             MockedStatic<Git> mockedGit = Mockito.mockStatic(Git.class)) {
            
            mockedPaths.when(() -> Paths.get(localPath)).thenReturn(mockPath);
            
            // 模拟clonePath
            Path mockClonePath = mock(Path.class);
            File mockCloneFile = mock(File.class);
            when(mockClonePath.toFile()).thenReturn(mockCloneFile);
            when(mockCloneFile.getAbsolutePath()).thenReturn(localPath + File.separator + "repo");
            mockedPaths.when(() -> Paths.get(localPath, "repo")).thenReturn(mockClonePath);
            
            // 模拟FileUtil.deleteFile
            mockedFileUtil.when(() -> FileUtil.deleteFile(localPath)).thenAnswer(invocation -> null);
            
            // 模拟Git.cloneRepository
            CloneCommand mockCloneCommand = mock(CloneCommand.class);
            mockedGit.when(Git::cloneRepository).thenReturn(mockCloneCommand);
            
            // 模拟cloneCommand的链式调用
            when(mockCloneCommand.setURI(anyString())).thenReturn(mockCloneCommand);
            when(mockCloneCommand.setBranch(anyString())).thenReturn(mockCloneCommand);
            when(mockCloneCommand.setDirectory(any(File.class))).thenReturn(mockCloneCommand);
            when(mockCloneCommand.setCredentialsProvider(any(UsernamePasswordCredentialsProvider.class))).thenReturn(mockCloneCommand);
            
            // 模拟cloneCommand.call()抛出异常
            when(mockCloneCommand.call()).thenThrow(new GitAPIException("Clone failed") {});
            
            // 执行测试
            String result = GitUtil.gitCloneRepository(localPath, gitInfo);
            
            // 验证结果
            assertEquals(localPath + File.separator + "repo", result);
            
            // 验证调用
            mockedFileUtil.verify(() -> FileUtil.deleteFile(localPath), times(1));
            mockedGit.verify(Git::cloneRepository, times(1));
            verify(mockCloneCommand).setURI("https://github.com/user/repo.git");
            verify(mockCloneCommand).setBranch("main");
            verify(mockCloneCommand).setCredentialsProvider(any(UsernamePasswordCredentialsProvider.class));
            verify(mockCloneCommand).call();
        }
    }

    @Test
    void testGitCloneRepositoryWithIOException() throws IOException {
        // 创建测试数据
        String localPath = "/tmp/test";  //NOSONAR
        GitUtil.GitInfo gitInfo = new GitUtil.GitInfo();
        gitInfo.setGitUrl("https://github.com/user/repo.git");
        gitInfo.setGitUserName("user");
        gitInfo.setGitToken("token");
        gitInfo.setGitTagName("main");
        
        // 模拟FileUtil.deleteFile抛出IOException
            try (MockedStatic<FileUtil> mockedFileUtil = Mockito.mockStatic(FileUtil.class)) {
            mockedFileUtil.when(() -> FileUtil.deleteFile(localPath)).thenThrow(new IOException("Delete failed"));
            
            // 执行测试并验证抛出异常
            IOException exception = assertThrows(IOException.class, () -> {
                GitUtil.gitCloneRepository(localPath, gitInfo);
            });
            
            assertEquals("Delete failed", exception.getMessage());
            
            // 验证调用
            mockedFileUtil.verify(() -> FileUtil.deleteFile(localPath), times(1));
        }
    }
}
