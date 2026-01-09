/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.File;
import java.io.FileInputStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Sha256UtilsTest {

    @Mock
    private File mockFile;

    @Mock
    private FileInputStream mockFileInputStream;

    @Test
    void testGenerateFileSha256WithNullFile() {
        // 测试空文件参数
        assertThrows(IllegalArgumentException.class, () -> {
            Sha256Utils.generateFileSha256((File) null);
        });
    }

    @Test
    void testGenerateFileSha256WithNonExistentFile() {
        // 测试文件不存在的情况
        when(mockFile.exists()).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> {
            Sha256Utils.generateFileSha256(mockFile);
        });
    }

    @Test
    void testGenerateFileSha256WithDirectory() {
        // 测试文件是目录的情况
        when(mockFile.exists()).thenReturn(true);
        when(mockFile.isFile()).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> {
            Sha256Utils.generateFileSha256(mockFile);
        });
    }


    @Test
    void testVerifyFileSha256WithNullExpectedHash() {
        // 测试期望哈希值为空的情况
        assertThrows(IllegalArgumentException.class, () -> {
            Sha256Utils.verifyFileSha256(mockFile, null);
        });
    }
}