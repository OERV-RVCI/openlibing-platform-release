/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2012-2025. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class DateUtilTest {

    private static final String TEST_DATE_STRING = "2023-01-01 12:00:00";
    private static final String TEST_DATE_ISO_STRING = "2023-01-01T12:00:00";

    @Test
    void testDateToISODate() {
        // 测试正常日期转换
        Date result = DateUtil.dateToISODate(TEST_DATE_STRING);
        assertNotNull(result);
        
        // 测试无效日期字符串
        result = DateUtil.dateToISODate("invalid date");
        assertNull(result);
    }

    @Test
    void testDateToISODateString() {
        // 测试正常日期转换
        String result = DateUtil.dateToISODateString(TEST_DATE_STRING);
        assertNotNull(result);
        assertTrue(result.startsWith("2023-01-01T12:00:00"));
        
        // 测试无效日期字符串
        result = DateUtil.dateToISODateString("invalid date");
        assertNull(result);
    }

    @Test
    void testDateToDate() {
        // 测试年月日格式 (10位)
        Date result = DateUtil.dateToDate("2023-01-01");
        assertNotNull(result);
        
        // 测试年月日时格式 (13位)
        result = DateUtil.dateToDate("2023-01-01 12");
        assertNotNull(result);
        
        // 测试年月日时分格式 (16位)
        result = DateUtil.dateToDate("2023-01-01 12:00");
        assertNotNull(result);
        
        // 测试年月日时分秒格式 (19位)
        result = DateUtil.dateToDate(TEST_DATE_STRING);
        assertNotNull(result);
        
        // 测试带空格的日期字符串
        result = DateUtil.dateToDate("2023-01-01  ");
        assertNotNull(result);
        
        // 测试无效日期字符串
        result = DateUtil.dateToDate("invalid date");
        assertNull(result);
    }

    @Test
    void testDateToString() {
        // 测试正常日期转换
        Date date = new Date();
        String result = DateUtil.dateToString(date);
        assertNotNull(result);
        assertTrue(result.length() == 19);
    }

    @Test
    void testGetFirstDay() {
        // 测试获取月份第一天
        Date result = DateUtil.getFirstDay(2023, 1);
        assertNotNull(result);
        
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(result);
        assertEquals(2023, calendar.get(Calendar.YEAR));
        assertEquals(0, calendar.get(Calendar.MONTH)); // 注意：Calendar.MONTH是从0开始的
        assertEquals(1, calendar.get(Calendar.DAY_OF_MONTH));
    }

    @Test
    void testGetLastDay() {
        // 测试获取月份最后一天
        Date result = DateUtil.getLastDay(2023, 1);
        assertNotNull(result);
        
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(result);
        assertEquals(2023, calendar.get(Calendar.YEAR));
        assertEquals(0, calendar.get(Calendar.MONTH)); // 注意：Calendar.MONTH是从0开始的
        assertEquals(31, calendar.get(Calendar.DAY_OF_MONTH));
        
        // 测试闰年2月
        result = DateUtil.getLastDay(2024, 2);
        assertNotNull(result);
        
        calendar.setTime(result);
        assertEquals(2024, calendar.get(Calendar.YEAR));
        assertEquals(1, calendar.get(Calendar.MONTH)); // 2月
        assertEquals(29, calendar.get(Calendar.DAY_OF_MONTH)); // 闰年2月有29天
    }

    @Test
    void testGetDay() {
        // 测试获取当前日期
        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        String result = DateUtil.getDay(0);
        assertEquals(today, result);
        
        // 测试获取明天
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DATE, 1);
        String tomorrow = new SimpleDateFormat("yyyy-MM-dd").format(calendar.getTime());
        result = DateUtil.getDay(1);
        assertEquals(tomorrow, result);
        
        // 测试获取昨天
        calendar = Calendar.getInstance();
        calendar.add(Calendar.DATE, -1);
        String yesterday = new SimpleDateFormat("yyyy-MM-dd").format(calendar.getTime());
        result = DateUtil.getDay(-1);
        assertEquals(yesterday, result);
    }

    @Test
    void testGetAppointDay() {
        // 测试获取指定日期的N天后日期
        String result = DateUtil.getAppointDay(TEST_DATE_STRING, 1, false);
        assertEquals("2023-01-02 12:00:00", result);
        
        // 测试获取指定日期的N天前日期
        result = DateUtil.getAppointDay(TEST_DATE_STRING, -1, false);
        assertEquals("2022-12-31 12:00:00", result);
        
        // 测试整点时间
        result = DateUtil.getAppointDay(TEST_DATE_STRING, 1, true);
        assertEquals("2023-01-02 00:00:00", result);
        
    }

    @Test
    void testGetAppointTime() {
        // 测试获取指定日期的N小时后时间
        String result = DateUtil.getAppointTime(TEST_DATE_STRING, 1, false);
        assertEquals("2023-01-01 13:00:00", result);
        
        // 测试获取指定日期的N小时前时间
        result = DateUtil.getAppointTime(TEST_DATE_STRING, -1, false);
        assertEquals("2023-01-01 11:00:00", result);
        
        // 测试整点时间
        result = DateUtil.getAppointTime(TEST_DATE_STRING, 1, true);
        assertEquals("2023-01-01 13:00:00", result);
    }

    @Test
    void testDaysBetween() throws ParseException {
        // 测试计算两天之间的天数差
        String startTime = "2023-01-01 00:00:00";
        String endTime = "2023-01-02 00:00:00";
        BigDecimal result = DateUtil.daysBetween(startTime, endTime);
        assertEquals("1.00", result.toString());
        
        // 测试计算同一天的天数差
        startTime = "2023-01-01 12:00:00";
        endTime = "2023-01-01 13:00:00";
        result = DateUtil.daysBetween(startTime, endTime);
        assertEquals(BigDecimal.valueOf(0.04), result); // 1小时 = 0.041666...天
    }

    @Test
    void testHoursBetween() throws ParseException {
        // 测试计算两小时之间的小时差
        String startTime = "2023-01-01 12:00:00";
        String endTime = "2023-01-01 13:00:00";
        BigDecimal result = DateUtil.hoursBetween(startTime, endTime);
        assertEquals("1.00", result.toString());
        
        // 测试计算30分钟的小时差
        startTime = "2023-01-01 12:00:00";
        endTime = "2023-01-01 12:30:00";
        result = DateUtil.hoursBetween(startTime, endTime);
        assertEquals("0.50", result.toString());
    }

    @Test
    void testGetDate() {
        // 测试日期格式转换
        String result = DateUtil.getDate(TEST_DATE_STRING);
        assertEquals("20230101120000", result);
        
        // 测试无效日期字符串
        try {
            DateUtil.getDate("invalid date");
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // 预期的异常
        }
    }

    @Test
    void testGetIssuePlanCloseTime() {
        // 测试CVSS评分>=9的情况
        String result = DateUtil.getIssuePlanCloseTime(TEST_DATE_STRING, 9.0f);
        assertEquals(DateUtil.getAppointDay(TEST_DATE_STRING, 7, false), result);
        
        // 测试7<=CVSS评分<9的情况
        result = DateUtil.getIssuePlanCloseTime(TEST_DATE_STRING, 8.0f);
        assertEquals(DateUtil.getAppointDay(TEST_DATE_STRING, 14, false), result);
        
        // 测试CVSS评分<7的情况
        result = DateUtil.getIssuePlanCloseTime(TEST_DATE_STRING, 6.0f);
        assertEquals(DateUtil.getAppointDay(TEST_DATE_STRING, 30, false), result);
        
        // 测试CVSS评分为null的情况
        result = DateUtil.getIssuePlanCloseTime(TEST_DATE_STRING, null);
        assertEquals(DateUtil.getAppointDay(TEST_DATE_STRING, 30, false), result);
        
        // 测试CVSS评分为0的情况
        result = DateUtil.getIssuePlanCloseTime(TEST_DATE_STRING, 0.0f);
        assertEquals(DateUtil.getAppointDay(TEST_DATE_STRING, 30, false), result);
    }

    @Test
    void testGetLastMonth() {
        // 测试获取上个月
        String result = DateUtil.getLastMonth("2023-01");
        assertEquals("2022-12", result);
        
        // 测试获取1月份的上个月
        result = DateUtil.getLastMonth("2023-02");
        assertEquals("2023-01", result);
        
        // 测试无效月份字符串
        result = DateUtil.getLastMonth("invalid month");
        assertEquals("", result);
    }

    @Test
    void testStringToDate() {
        // 测试正常字符串转换为Date
        Date result = DateUtil.stringToDate(TEST_DATE_STRING);
        assertNotNull(result);
        
        // 测试无效字符串
        result = DateUtil.stringToDate("invalid date");
        assertNull(result);
    }

    @Test
    void testBetweenToDate() {
        // 测试时间差大于12小时
        Calendar calendar = Calendar.getInstance();
        Date date1 = calendar.getTime();
        calendar.add(Calendar.HOUR_OF_DAY, 13);
        Date date2 = calendar.getTime();
        assertTrue(DateUtil.betweenToDate(date1, date2));
        
        // 测试时间差等于12小时
        calendar = Calendar.getInstance();
        date1 = calendar.getTime();
        calendar.add(Calendar.HOUR_OF_DAY, 12);
        date2 = calendar.getTime();
        assertTrue(DateUtil.betweenToDate(date1, date2));
        
        // 测试时间差小于12小时
        calendar = Calendar.getInstance();
        date1 = calendar.getTime();
        calendar.add(Calendar.HOUR_OF_DAY, 11);
        date2 = calendar.getTime();
        assertFalse(DateUtil.betweenToDate(date1, date2));
    }
}
