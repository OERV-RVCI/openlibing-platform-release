/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.text.ParseException;
import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DateUtilsTest {

    @Test
    void testGetDiffDayWithCalendar() {
        Calendar cal1 = new GregorianCalendar(2023, Calendar.JANUARY, 10);
        Calendar cal2 = new GregorianCalendar(2023, Calendar.JANUARY, 5);
        
        long diff = DateUtils.getDiffDay(cal1, cal2);
        assertEquals(5, diff);
        
        diff = DateUtils.getDiffDay(cal2, cal1);
        assertEquals(-5, diff);
    }

    @Test
    void testFormatDateTime() throws ParseException {
        Date date = DateUtils.parserDate("2023-01-10");
        String formatted = DateUtils.formatDateTime(date);
        assertEquals("2023-01-10 00:00:00", formatted);
    }

    @Test
    void testFormatDate() throws ParseException {
        Date date = DateUtils.parserDate("2023-01-10");
        String formatted = DateUtils.formatDate(date);
        assertEquals("2023-01-10", formatted);
    }

    @Test
    void testParserDate() throws ParseException {
        String dateStr = "2023-01-10";
        Date date = DateUtils.parserDate(dateStr);
        assertNotNull(date);
        assertEquals(dateStr, DateUtils.formatDate(date));
        
        // 测试异常情况
        assertThrows(ParseException.class, () -> DateUtils.parserDate("2023-13-40"));
    }

    @Test
    void testParser() throws ParseException {
        String dateStr = "2023-01-10 12:34:56";
        Date date = DateUtils.parser(dateStr, DateUtils.YYYYMMDDHHMMSS);
        assertNotNull(date);
        assertEquals(dateStr, DateUtils.formatDateTime(date));
        
        // 测试异常情况
        assertThrows(ParseException.class, () -> DateUtils.parser("2023-13-40 25:60:60", DateUtils.YYYYMMDDHHMMSS));
    }

    @Test
    void testParserDateTime() throws ParseException {
        String dateTimeStr = "2023-01-10 12:34:56";
        Date date = DateUtils.parserDateTime(dateTimeStr);
        assertNotNull(date);
        assertEquals(dateTimeStr, DateUtils.formatDateTime(date));
        
        // 测试异常情况
        assertThrows(ParseException.class, () -> DateUtils.parserDateTime("2023-13-40 25:60:60"));
    }

    @Test
    void testParserTime() {
        // 测试小于60秒
        String[] result1 = DateUtils.parserTime(30);
        assertArrayEquals(new String[]{"00", "00", "30"}, result1);
        
        // 测试小于3600秒
        String[] result2 = DateUtils.parserTime(1234);
        assertArrayEquals(new String[]{"00", "20", "34"}, result2);
        
        // 测试大于3600秒
        String[] result3 = DateUtils.parserTime(45678);
        assertArrayEquals(new String[]{"12", "41", "18"}, result3);
    }

    @Test
    void testParserDayTime() {
        // 测试小于86400秒
        String[] result1 = DateUtils.parserDayTime(45678);
        assertArrayEquals(new String[]{"00", "12", "41", "18"}, result1);
        
        // 测试大于86400秒
        String[] result2 = DateUtils.parserDayTime(123456);
        assertArrayEquals(new String[]{"01", "10", "17", "36"}, result2);
    }

    @Test
    void testContactBeginTime() {
        String dateStr = "2023-01-10";
        String result = DateUtils.contactBeginTime(dateStr);
        assertEquals("2023-01-10 00:00:00", result);
        
        // 测试空字符串
        assertEquals(null, DateUtils.contactBeginTime(null));
        assertEquals("", DateUtils.contactBeginTime(""));
    }

    @Test
    void testContactEndTime() {
        String dateStr = "2023-01-10";
        String result = DateUtils.contactEndTime(dateStr);
        assertEquals("2023-01-10 23:59:59", result);
        
        // 测试空字符串
        assertEquals(null, DateUtils.contactEndTime(null));
        assertEquals("", DateUtils.contactEndTime(""));
    }

    @Test
    void testGetMonthMinDay() throws ParseException {
        Date date = DateUtils.parserDate("2023-02-15");
        String firstDay = DateUtils.getMonthMinDay(date);
        assertEquals("2023-02-01", firstDay);
        
        date = DateUtils.parserDate("2023-01-15");
        firstDay = DateUtils.getMonthMinDay(date);
        assertEquals("2023-01-01", firstDay);
    }

    @Test
    void testGetMonthMaxDay() throws ParseException {
        Date date = DateUtils.parserDate("2023-02-15");
        String lastDay = DateUtils.getMonthMaxDay(date);
        assertEquals("2023-02-28", lastDay);
        
        date = DateUtils.parserDate("2024-02-15"); // 闰年
        lastDay = DateUtils.getMonthMaxDay(date);
        assertEquals("2024-02-29", lastDay);
        
        date = DateUtils.parserDate("2023-01-15");
        lastDay = DateUtils.getMonthMaxDay(date);
        assertEquals("2023-01-31", lastDay);
    }

    @Test
    void testFormat() throws ParseException {
        Date date = DateUtils.parserDate("2023-01-10");
        
        String result1 = DateUtils.format(date, DateUtils.YYYYMMDD);
        assertEquals("2023-01-10", result1);
        
        String result2 = DateUtils.format(date, DateUtils.YYYYMMDDHHMMSS);
        assertEquals("2023-01-10 00:00:00", result2);
        
        String result3 = DateUtils.format(date, DateUtils.YEAR_MONTH_PATTERN);
        assertEquals("2023-01", result3);
        
        // 测试null日期
        assertNull(DateUtils.format(null, DateUtils.YYYYMMDD));
    }

    @Test
    void testGetDaysOfMonth() throws ParseException {
        int days1 = DateUtils.getDaysOfMonth(2023, 2);
        assertEquals(28, days1);
        
        int days2 = DateUtils.getDaysOfMonth(2024, 2);
        assertEquals(29, days2);
        
        int days3 = DateUtils.getDaysOfMonth(2023, 1);
        assertEquals(31, days3);
        
        int days4 = DateUtils.getDaysOfMonth(2023, 4);
        assertEquals(30, days4);
    }

    @Test
    void testLocalDateTimeFormat() {
        LocalDateTime dateTime = LocalDateTime.of(2023, 1, 10, 12, 34, 56);
        
        String result1 = DateUtils.localDateTimeFormat(dateTime, DateUtils.YYYYMMDDHHMMSS);
        assertEquals("2023-01-10 12:34:56", result1);
        
        String result2 = DateUtils.localDateTimeFormat(dateTime, DateUtils.YYYYMMDD);
        assertEquals("2023-01-10", result2);
        
        // 测试null日期
        assertNull(DateUtils.localDateTimeFormat(null, DateUtils.YYYYMMDD));
    }


    @Test
    void testGetWeek() {
        // 模拟当前日期为星期一
        try (MockedStatic<Calendar> mockedCalendar = mockStatic(Calendar.class)) {
            Calendar mockCal = mock(Calendar.class);
            when(Calendar.getInstance()).thenReturn(mockCal);
            when(mockCal.get(Calendar.DAY_OF_WEEK)).thenReturn(Calendar.MONDAY);
            
            int week = DateUtils.getWeek();
            assertEquals(1, week);
        }
        
        // 模拟当前日期为星期日
        try (MockedStatic<Calendar> mockedCalendar = mockStatic(Calendar.class)) {
            Calendar mockCal = mock(Calendar.class);
            when(Calendar.getInstance()).thenReturn(mockCal);
            when(mockCal.get(Calendar.DAY_OF_WEEK)).thenReturn(Calendar.SUNDAY);
            
            int week = DateUtils.getWeek();
            assertEquals(7, week);
        }
    }

    @Test
    void testGetWeekByYear() {
        // 模拟当前日期为星期一，第10周
        try (MockedStatic<Calendar> mockedCalendar = mockStatic(Calendar.class)) {
            Calendar mockCal = mock(Calendar.class);
            when(Calendar.getInstance()).thenReturn(mockCal);
            when(mockCal.get(Calendar.DAY_OF_WEEK)).thenReturn(Calendar.MONDAY);
            when(mockCal.get(Calendar.WEEK_OF_YEAR)).thenReturn(10);
            
            int weekByYear = DateUtils.getWeekByYear();
            assertEquals(10, weekByYear);
        }
        
        // 模拟当前日期为星期日，第10周
        try (MockedStatic<Calendar> mockedCalendar = mockStatic(Calendar.class)) {
            Calendar mockCal = mock(Calendar.class);
            when(Calendar.getInstance()).thenReturn(mockCal);
            when(mockCal.get(Calendar.DAY_OF_WEEK)).thenReturn(Calendar.SUNDAY);
            when(mockCal.get(Calendar.WEEK_OF_YEAR)).thenReturn(10);
            
            int weekByYear = DateUtils.getWeekByYear();
            assertEquals(9, weekByYear);
        }
    }

    @Test
    void testGetCurrentTimePlus8Hours() {
        LocalDateTime now = LocalDateTime.now();
        
        try (MockedStatic<LocalDateTime> mockedLocalDateTime = mockStatic(LocalDateTime.class)) {
            mockedLocalDateTime.when(LocalDateTime::now).thenReturn(now);
            
            LocalDateTime result = DateUtils.getCurrentTimePlus8Hours();
            assertNotNull(result);
            assertEquals(now.plusHours(8), result);
        }
    }
    

    @Test
    void testGetYearMonth() throws ParseException {
        Date date = DateUtils.parserDate("2023-01-10");
        String yearMonth = DateUtils.getYearMonth(date);
        assertEquals("202301", yearMonth);
    }

    @Test
    void testGetSafeList() {
        // 验证白名单方法存在且能正常调用
        assertNotNull(DateUtils.getCurrentYearMonth());
        assertNotNull(DateUtils.getToday());
        assertNotNull(DateUtils.getCurrentTime());
    }

    @Test
    void testIsCurrentDay() throws ParseException {
        Date today = DateUtils.parserDate(DateUtils.getToday());
        assertTrue(DateUtils.isCurrentDay(today));
        
        Date yesterday = DateUtils.addDay(today, -1);
        assertFalse(DateUtils.isCurrentDay(yesterday));
        
        // 测试null参数
        assertThrows(IllegalArgumentException.class, () -> DateUtils.isCurrentDay(null));
    }

}
