/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FileUtilTest {

    @Test
    void testGetFileNameWithoutExtFromFileName() {
        // 测试带扩展名的文件名
        assertEquals("test", FileUtil.getFileNameWithoutExtFromFileName("test.txt"));
        
        // 测试不带扩展名的文件名
        assertEquals("test", FileUtil.getFileNameWithoutExtFromFileName("test"));
        
        // 测试带多个点的文件名
        assertEquals("test.file", FileUtil.getFileNameWithoutExtFromFileName("test.file.txt"));
        
        // 测试以点开头的文件名
        assertEquals("", FileUtil.getFileNameWithoutExtFromFileName(".hidden"));
        
        // 测试空字符串
        assertEquals("", FileUtil.getFileNameWithoutExtFromFileName(""));
        
        // 测试只有点的文件名
        assertEquals("", FileUtil.getFileNameWithoutExtFromFileName("."));
    }

    @Test
    void testDeleteFileWithNonExistentFile() throws IOException {
        // 测试删除不存在的文件
        FileUtil.deleteFile("non_existent_file.txt");
        // 应该不会抛出异常
    }

    @Test
    void testDeleteFileWithRegularFile(@TempDir Path tempDir) throws IOException {
        // 创建临时文件
        Path tempFile = tempDir.resolve("test.txt");
        Files.writeString(tempFile, "test content");
        
        // 验证文件存在
        assertTrue(Files.exists(tempFile));
        
        // 删除文件
        FileUtil.deleteFile(tempFile.toString());
        
        // 验证文件被删除
        assertFalse(Files.exists(tempFile));
    }

    @Test
    void testDeleteFileWithDirectory(@TempDir Path tempDir) throws IOException {
        // 创建临时目录结构
        Path subDir = tempDir.resolve("subdir");
        Files.createDirectory(subDir);
        Files.writeString(subDir.resolve("file1.txt"), "content1");
        Files.writeString(subDir.resolve("file2.txt"), "content2");
        Files.writeString(tempDir.resolve("file3.txt"), "content3");
        
        // 验证目录和文件存在
        assertTrue(Files.exists(tempDir));
        assertTrue(Files.exists(subDir));
        assertTrue(Files.exists(subDir.resolve("file1.txt")));
        assertTrue(Files.exists(subDir.resolve("file2.txt")));
        assertTrue(Files.exists(tempDir.resolve("file3.txt")));
        
        // 删除目录
        FileUtil.deleteFile(tempDir.toString());
        
        // 验证目录被删除
        assertFalse(Files.exists(tempDir));
    }
}
