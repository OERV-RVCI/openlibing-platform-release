/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.taskhandler;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class CVSSCalculatorTest {

    @Test
    public void testCalculateCVSSV3BaseScore_NoneVector() {
        String vector = "None";
        double score = CVSSCalculator.calculateCVSSV3BaseScore(vector);
        assertEquals(0.0, score);
    }

    @Test
    public void testCalculateCVSSV3BaseScore_InvalidVectorLength() {
        String vector = "AV:N/AC:L/PR:N/UI:N/S:U";
        double score = CVSSCalculator.calculateCVSSV3BaseScore(vector);
        assertEquals(0.0, score);
    }

    @Test
    public void testCalculateCVSSV3BaseScore_UnchangedScope() {
        String vector = "AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H";
        double score = CVSSCalculator.calculateCVSSV3BaseScore(vector);
        assertEquals(9.8, score);
    }

    @Test
    public void testCalculateCVSSV3BaseScore_ChangedScope() {
        String vector = "AV:N/AC:L/PR:N/UI:N/S:C/C:H/I:H/A:H";
        double score = CVSSCalculator.calculateCVSSV3BaseScore(vector);
        assertEquals(10.0, score);
    }

    @Test
    public void testCalculateCVSSV3BaseScore_LowSeverity() {
        String vector = "AV:N/AC:H/PR:H/UI:R/S:U/C:N/I:L/A:N";
        double score = CVSSCalculator.calculateCVSSV3BaseScore(vector);
        // 预期得分应该是2.0左右
        assertEquals(2.0, score, 0.1);
    }

    @Test
    public void testCalculateCVSSV3BaseScore_MediumSeverity() {
        String vector = "AV:A/AC:L/PR:L/UI:N/S:U/C:L/I:L/A:N";
        double score = CVSSCalculator.calculateCVSSV3BaseScore(vector);
        // 预期得分应该是4.6左右
        assertEquals(4.6, score, 0.1);
    }

    @Test
    public void testCalculateCVSSV3BaseScore_HighSeverity() {
        String vector = "AV:L/AC:L/PR:N/UI:R/S:U/C:H/I:H/A:H";
        double score = CVSSCalculator.calculateCVSSV3BaseScore(vector);
        // 预期得分应该是7.8左右
        assertEquals(7.8, score, 0.1);
    }

    @Test
    public void testCalculateCVSSV3BaseScore_IscBaseZero() {
        String vector = "AV:N/AC:L/PR:N/UI:N/S:U/C:N/I:N/A:N";
        double score = CVSSCalculator.calculateCVSSV3BaseScore(vector);
        assertEquals(0.0, score);
    }

    @Test
    public void testCalculateCVSSV3BaseScore_WithChangedPr() {
        String vector = "AV:N/AC:L/PR:L/UI:N/S:C/C:H/I:H/A:H";
        double score = CVSSCalculator.calculateCVSSV3BaseScore(vector);
        // 预期得分应该是9.9
        assertEquals(9.9, score);
    }

    @Test
    public void testCalculateCVSSV3BaseScore_WithUnchangedPr() {
        String vector = "AV:N/AC:L/PR:L/UI:N/S:U/C:H/I:H/A:H";
        double score = CVSSCalculator.calculateCVSSV3BaseScore(vector);
        // 预期得分应该是8.8
        assertEquals(8.8, score);
    }
}