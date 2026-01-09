/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.taskhandler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class PublishVerifyTaskTest {

    @TempDir
    File tempDir;

    @Test
    public void testValidatePathDir_ValidPath() throws IOException {
        String tempDirPath = tempDir.getAbsolutePath();
        String validPath = tempDirPath + File.separator + "test.txt";
        
        boolean result = PublishVerifyTask.validatePathDir(validPath, tempDirPath);
        assertFalse(result);
    }

    @Test
    public void testValidatePathDir_PathTraversal() throws IOException {
        String tempDirPath = tempDir.getAbsolutePath();
        String pathTraversal = tempDirPath + File.separator + ".." + File.separator + "test.txt";
        
        boolean result = PublishVerifyTask.validatePathDir(pathTraversal, tempDirPath);
        assertFalse(result);
    }

    @Test
    public void testValidatePathDir_AnotherDrive() throws IOException {
        String tempDirPath = tempDir.getAbsolutePath();
        String anotherDrive = "C:\\test.txt";
        
        boolean result = PublishVerifyTask.validatePathDir(anotherDrive, tempDirPath);
        assertFalse(result);
    }

    @Test
    public void testReadAndCopyFile_Success() throws IOException {
        PublishVerifyTask task = new PublishVerifyTask();
        String versionNumSub = "20.03";
        
        String inputFilePath = "/template/versionNum.repo";
        String tmpDir = System.getProperty("java.io.tmpdir");
        String outputFilePath = tmpDir + versionNumSub + "-temp.repo";
        
        try {
            // 执行文件复制操作
            task.readAndCopyFile(inputFilePath, outputFilePath, versionNumSub);
            
            // 验证文件是否创建成功
            File outputFile = new File(outputFilePath);
            assertTrue(outputFile.exists());
            
            // 验证文件内容是否包含替换后的版本号
            try (BufferedReader reader = new BufferedReader(new FileReader(outputFile))) {
                String content = reader.lines().collect(java.util.stream.Collectors.joining(System.lineSeparator()));
                assertTrue(content.contains(versionNumSub));
            }
        } finally {
            // 清理测试文件
            File outputFile = new File(outputFilePath);
            if (outputFile.exists()) {
                outputFile.delete();
            }
        }
    }

}