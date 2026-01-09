/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class ExecCmdUtilTest {

    @Test
    void testExecuteCmdArray() throws IOException {
        String[] cmdArray = {"echo", "test"};
        try (MockedStatic<ExecCmdUtil> mockedExecCmdUtil = Mockito.mockStatic(ExecCmdUtil.class, Mockito.CALLS_REAL_METHODS)) {
            // 模拟executeCmd方法
            String expected = "test\n";
            mockedExecCmdUtil.when(() -> ExecCmdUtil.executeCmd("echo test")).thenReturn(expected);

            String result = ExecCmdUtil.executeCmdArray(cmdArray);
            assertEquals(expected, result);
        }
    }
}
