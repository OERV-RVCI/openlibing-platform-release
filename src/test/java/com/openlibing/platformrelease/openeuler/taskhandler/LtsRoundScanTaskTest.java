/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.taskhandler;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LtsRoundScanTaskTest {

    @Test
    public void testConvertKiBToMB_ValidConversion() {
        String kiB = "1024";
        String result = LtsRoundScanTask.convertKiBToMB(kiB);
        assertEquals("1.00", result);
    }

    @Test
    public void testConvertKiBToMB_LargeNumber() {
        String kiB = "512000";
        String result = LtsRoundScanTask.convertKiBToMB(kiB);
        assertEquals("500.00", result);
    }

    @Test
    public void testConvertKiBToMB_SmallNumber() {
        String kiB = "512";
        String result = LtsRoundScanTask.convertKiBToMB(kiB);
        assertEquals("0.50", result);
    }

    @Test
    public void testConvertKiBToMB_InvalidInput() {
        String kiB = "invalid";
        String result = LtsRoundScanTask.convertKiBToMB(kiB);
        assertNull(result);
    }

    @Test
    public void testConvertKiBToMB_Zero() {
        String kiB = "0";
        String result = LtsRoundScanTask.convertKiBToMB(kiB);
        assertEquals("0.00", result);
    }

    @Test
    public void testConvertKiBToMB_DecimalInput() {
        String kiB = "1536.5";
        String result = LtsRoundScanTask.convertKiBToMB(kiB);
        assertEquals("1.50", result);
    }
}