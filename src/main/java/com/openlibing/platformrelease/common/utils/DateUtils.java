/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2020-2020. All rights reserved.
 *
 */

package com.openlibing.platformrelease.common.utils;

import org.apache.commons.lang3.StringUtils;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/**
 * 日期时间工具类
 *
 * @since 2020-03-12
 */
public class DateUtils extends org.apache.commons.lang3.time.DateUtils {
    /**
     * 最小时间
     */
    public static final String CONTACT_MIN_HHMMSS = " 00:00:00";

    /**
     * 最大时间
     */
    public static final String CONTACT_MAX_HHMMSS = " 23:59:59";

    /**
     * 日期格式：yyyy-MM-dd HH:mm:ss
     */
    public static final String YYYYMMDDHHMMSS = "yyyy-MM-dd HH:mm:ss";

    /**
     * 年月格式：yyyy-MM
     */
    public static final String YEAR_MONTH_PATTERN = "yyyy-MM";

    /**
     * 年月格式 yyyy_MM
     */
    public static final String YEAR_MONTH_UNDERLINE_PATTERN = "yyyy_MM";

    /**
     * 日期格式：yyyy-MM-dd HH:mm:ss
     */
    public static final String YYYYMMDD = "yyyy-MM-dd";

    /**
     * 两个日期相差的天数（Calendar）
     *
     * @param firstCal 起始日期
     * @param secordCal 结束日期
     * @return 相差天数
     */
    public static long getDiffDay(Calendar firstCal, Calendar secordCal) {
        long diffTime = firstCal.getTimeInMillis() - secordCal.getTimeInMillis();
        return diffTime / (1000 * 60 * 60 * 24);
    }

    /**
     * 两个日期相差的天数（Date）
     *
     * @param firstCal 起始日期
     * @param secordCal 结束日期
     * @return 相差天数
     */
    public static long getDiffDay(Date firstCal, Date secordCal) {
        long diffTime = firstCal.getTime() - secordCal.getTime();
        return diffTime / (1000 * 60 * 60 * 24);
    }

    /**
     * 判断是否是今天
     *
     * @param timeStamp 时间值
     * @return bool结果
     */
    public static boolean isToday(Long timeStamp) {
        if (timeStamp != null) {
            Long now = System.currentTimeMillis() / (1000 * 60 * 60 * 24);
            Long timeStampForm = timeStamp / (1000 * 60 * 60 * 24);
            return now.equals(timeStampForm);
        }
        return false;
    }

    /**
     * 判断是否是昨天
     *
     * @param timeStamp 时间值
     * @return bool结果
     */
    public static boolean isYesTerday(Long timeStamp) {
        if (timeStamp != null) {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_YEAR, -1);
            Long nowCal = cal.getTimeInMillis() / (1000 * 60 * 60 * 24);
            Long timeStampForm = timeStamp / (1000 * 60 * 60 * 24);
            return nowCal.equals(timeStampForm);
        }
        return false;
    }

    /**
     * 格式化日期值（yyyy-MM-dd HH:mm:ss）
     *
     * @param date 日期
     * @return string类型日期值
     */
    public static String formatDateTime(Date date) {
        DateFormat dateTimeFormat = new SimpleDateFormat(YYYYMMDDHHMMSS);
        return dateTimeFormat.format(date);
    }

    /**
     * 格式化日期值（yyyy-MM-dd）
     *
     * @param date 日期
     * @return string类型日期值
     */
    public static String formatDate(Date date) {
        DateFormat dateTimeFormat = new SimpleDateFormat(YYYYMMDD);
        return dateTimeFormat.format(date);
    }

    /**
     * 格式化日期值（yyyy-MM-dd）
     *
     * @param date 日期
     * @return Date类型日期值
     * @throws ParseException 解析异常
     */
    public static Date parserDate(String date) throws ParseException {
        DateFormat dateFormat = new SimpleDateFormat(YYYYMMDD);
        dateFormat.setLenient(false);
        return dateFormat.parse(date);
    }

    /**
     * 用指定格式解析日期
     *
     * @param date 日期值
     * @param pattern 格式
     * @return Date类型日期值
     * @throws ParseException 解析异常
     */
    public static Date parser(String date, String pattern) throws ParseException {
        DateFormat dateFormat = new SimpleDateFormat(pattern);
        dateFormat.setLenient(false);
        return dateFormat.parse(date);
    }

    /**
     * 格式化日期值（yyyy-MM-dd HH:mm:ss）
     *
     * @param dateTime string类型日期值
     * @return Date类型日期值
     * @throws ParseException 解析异常
     */
    public static Date parserDateTime(String dateTime) throws ParseException {
        DateFormat dateTimeFormat = new SimpleDateFormat(YYYYMMDDHHMMSS);
        dateTimeFormat.setLenient(false);
        return dateTimeFormat.parse(dateTime);
    }

    /**
     * 获取当前年月信息
     *
     * @return String类型日期值
     */
    public static String getCurrentYearMonth() {
        DateFormat dateFormat = new SimpleDateFormat("yyyyMM");
        return dateFormat.format(new Date());
    }

    /**
     * 根据给定日期获取年月信息
     *
     * @param date 指定日期值
     * @return String类型日期值
     */
    public static String getYearMonth(Date date) {
        DateFormat dateFormat = new SimpleDateFormat("yyyyMM");
        return dateFormat.format(date);
    }

    /**
     * 判断给定日期是否是今天
     *
     * @param date 指定日期值
     * @return bool结果
     */
    public static boolean isCurrentDay(Date date) {
        if (date != null) {
            return format(date, YYYYMMDD).equals(getToday());
        }
        throw new IllegalArgumentException("date cannot be null ");
    }

    /**
     * 判断给定日期是否是明天
     *
     * @param date 指定日期值
     * @return bool结果
     */
    public static boolean isTomorrow(Date date) {
        if (date == null) {
            throw new IllegalArgumentException("date cannot be null");
        }
        Date tommorowDate = addDay(1);
        return format(date, YYYYMMDD).equals(format(tommorowDate, YYYYMMDD));
    }

    /**
     * 判断给定日期是否是昨天
     *
     * @param date 指定日期值
     * @return bool结果
     */
    public static boolean isYesterday(Date date) {
        if (date == null) {
            throw new IllegalArgumentException("date cannot be null");
        }
        Date tommorowDate = addDay(-1);
        return format(date, YYYYMMDD).equals(format(tommorowDate, YYYYMMDD));
    }

    /**
     * 给指定日期添加year年
     *
     * @param date 指定日期值
     * @param year 年个数
     * @return 添加后的日期（Date）
     */
    public static Date addYear(Date date, Integer year) {
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(date);
        calendar.add(Calendar.YEAR, year);
        return calendar.getTime();
    }

    /**
     * 给当前日期添加year年
     *
     * @param year 年个数
     * @return 添加后的日期（Date）
     */
    public static Date addYear(Integer year) {
        return addYear(new Date(), year);
    }

    /**
     * 给指定日期添加month月
     *
     * @param date 指定日期值
     * @param month 月个数
     * @return 添加后的日期（Date）
     */
    public static Date addMonth(Date date, Integer month) {
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(date);
        calendar.add(Calendar.MONTH, month);
        return calendar.getTime();
    }

    /**
     * 给当前日期添加month月
     *
     * @param month 月个数
     * @return 添加后的日期（Date）
     */
    public static Date addMonth(Integer month) {
        return addMonth(new Date(), month);
    }

    /**
     * 获取当前系统时间加指定天数
     *
     * @param day 天数
     * @return 添加后的日期（Date）
     */
    public static Date addDay(Integer day) {
        return addDay(new Date(), day);
    }

    /**
     * 给指定日期添加指定天数
     *
     * @param date 指定日期值
     * @param day 天数
     * @return 添加后的日期（Date）
     */
    public static Date addDay(Date date, Integer day) {
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(date);
        calendar.add(Calendar.DATE, day);
        return calendar.getTime();
    }

    /**
     * 获取当前系统时间加指定小时数
     *
     * @param hour 小时数
     * @return 添加后的日期（Date）
     */
    public static Date addHour(Integer hour) {
        return addHour(new Date(), hour);
    }

    /**
     * 给指定日期添加指定小时数
     *
     * @param date 指定日期值
     * @param hour 小时数
     * @return 添加后的日期（Date）
     */
    public static Date addHour(Date date, Integer hour) {
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(date);
        calendar.add(Calendar.HOUR_OF_DAY, hour);
        return calendar.getTime();
    }

    /**
     * 给指定日期添加指定分钟数
     *
     * @param date 指定日期值
     * @param minute 分钟数
     * @return 添加后的日期（Date）
     */
    public static Date addMinute(Date date, Integer minute) {
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(date);
        calendar.add(Calendar.MINUTE, minute);
        return calendar.getTime();
    }

    /**
     * 获取当前系统时间加指定分钟数
     *
     * @param minute 分钟数
     * @return 添加后的日期（Date）
     */
    public static Date addMinute(Integer minute) {
        return addMinute(new Date(), minute);
    }

    /**
     * 给指定日期添加指定秒数
     *
     * @param date 指定日期值
     * @param second 秒数
     * @return 添加后的日期（Date）
     */
    public static Date addSecond(Date date, Integer second) {
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(date);
        calendar.add(Calendar.SECOND, second);
        return calendar.getTime();
    }

    /**
     * 获取当前系统时间加指定秒数
     *
     * @param second 秒数
     * @return 添加后的日期（Date）
     */
    public static Date addSecond(Integer second) {
        return addSecond(new Date(), second);
    }

    /**
     * 获得当天的时间字符串，包含年月日<br />
     * 形如：2012-11-29
     *
     * @return 当天的时间字符串
     */
    public static String getToday() {
        DateFormat dateFormat = new SimpleDateFormat(YYYYMMDD);
        return dateFormat.format(new Date());
    }

    /**
     * 按照给定格式，格式化指定date类型日期
     *
     * @param date 指定日期值
     * @param pattern 给定格式
     * @return String日期值
     */
    public static String format(Date date, String pattern) {
        if (date == null) {
            return null;
        }
        return new SimpleDateFormat(pattern).format(date);
    }

    /**
     * 将指定秒数转换成小时、分钟、秒格式数据
     *
     * @param second 指定秒数
     * @return String[]
     */
    public static String[] parserTime(long second) {
        long hourL = 0L;
        long minuteL = 0L;
        long secondL = 0L;
        if (second > 3600) {
            hourL = second / 3600;
            if (second % 3600 > 60) {
                minuteL = (second % 3600) / 60;
                secondL = (second % 3600) % 60;
            } else {
                secondL = (second % 3600) % 60;
            }
        } else if (second > 60) {
            minuteL = second / 60;
            secondL = second % 60;
        } else if (second > 0) {
            secondL = second;
        }
        String hour;
        String minute;
        String secondValue;
        if (hourL < 10) {
            hour = "0" + hourL;
        } else {
            hour = String.valueOf(hourL);
        }
        if (minuteL < 10) {
            minute = "0" + minuteL;
        } else {
            minute = String.valueOf(minuteL);
        }
        if (secondL < 10) {
            secondValue = "0" + secondL;
        } else {
            secondValue = String.valueOf(secondL);
        }
        return new String[] {hour, minute, secondValue};
    }

    /**
     * 将指定秒数转换成天、小时、分钟、秒格式数据
     *
     * @param second 指定秒数
     * @return String[]
     */
    public static String[] parserDayTime(long second) {
        String day;
        long dayL = 0L;
        String[] hms;
        if (second > 86400) {
            dayL = second / 86400;
            hms = parserTime(second % 86400);
        } else {
            hms = parserTime(second);
        }
        if (dayL > 9) {
            day = String.valueOf(dayL);
        } else {
            day = String.valueOf("0" + dayL);
        }
        String[] dayTime = new String[4];
        dayTime[0] = day;
        System.arraycopy(hms, 0, dayTime, 1, hms.length);
        return dayTime;
    }

    /**
     * 获取明天的00:00:00
     *
     * @return Date
     */
    public static Date tomorrow() {
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(new Date());
        calendar.add(Calendar.DATE, 1);
        String datetime = format(calendar.getTime(), YYYYMMDD) + " 00:00:00";
        try {
            return parserDate(datetime);
        } catch (ParseException e) {
            return null;
        }
    }

    /**
     * 获取当天距离24点00分00秒剩余的毫秒数
     *
     * @return long
     */
    public static long todayLastTime() {
        return tomorrow().getTime() - System.currentTimeMillis();
    }

    /**
     * 获取星期数
     *
     * @return int
     */
    public static int getWeek() {
        int week = GregorianCalendar.getInstance().get(Calendar.DAY_OF_WEEK);
        if (week - 1 == 0) {
            week = 7;
        } else {
            --week;
        }
        return week;
    }

    /**
     * getWeekByYear
     *
     * @return int
     */
    public static int getWeekByYear() {
        if (getWeek() == 7) {
            return GregorianCalendar.getInstance().get(Calendar.WEEK_OF_YEAR) - 1;
        } else {
            return GregorianCalendar.getInstance().get(Calendar.WEEK_OF_YEAR);
        }
    }

    /**
     * 获取下一个星期五的间隔时间 单位（毫秒） 如果本周未到周五的话，返回距离本周五的时间 否则获取距离下周五的时间
     *
     * @return long
     */
    public static long getNextWeekFiveIntervalTime() {
        int week = getWeek();
        Date date = null;
        if (week < 5) {
            date = addDay(5 - week);
        } else {
            date = addDay(7 - week + 5);
        }
        try {
            return parserDate(format(date, YYYYMMDD)).getTime() - System.currentTimeMillis();
        } catch (ParseException e) {
            return -1;
        }
    }

    /**
     * <p>
     * 将传入日期抹去时分秒.毫秒的值并。
     * </p>
     * <p>
     * 如果传入null,则使用当前系统时间
     * </p>
     *
     * @param date 指定日期值
     * @return 传入日期抹去时分秒.毫秒
     */
    public static Date trimHms(Date date) {
        Calendar calendar = new GregorianCalendar();
        if (date == null) {
            calendar.setTimeInMillis(System.currentTimeMillis());
        } else {
            calendar.setTime(date);
        }
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    /**
     * 判断是否是月初或月末
     *
     * @return boolean
     * @throws ParseException 解析异常
     */
    public static boolean isFirstOrLastDayOfMonth() throws ParseException {
        Calendar calendar = GregorianCalendar.getInstance();
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        return day == 1 || getDaysOfMonth(year, month) == day;
    }

    /**
     * getDaysOfMonth
     *
     * @param year year
     * @param month month
     * @return int
     * @throws ParseException 解析异常
     */
    public static int getDaysOfMonth(int year, int month) throws ParseException {
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(DateUtils.parserDate(year + "-" + month + "-01"));
        return calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
    }

    /**
     * getRestSecondsOfToday
     *
     * @return int
     */
    public static int getRestSecondsOfToday() {
        return (int) (tomorrow().getTime() - System.currentTimeMillis()) / 1000;
    }

    /**
     * 给日期字符串后面缀上00:00:00
     *
     * @param dateStr 日期字符串
     * @return 新日期字符串
     */
    public static String contactBeginTime(String dateStr) {
        if (StringUtils.isNotBlank(dateStr)) {
            return dateStr + CONTACT_MIN_HHMMSS;
        } else {
            return dateStr;
        }
    }

    /**
     * 给日期字符串后面缀上23:59:59
     *
     * @param dateStr 日期字符串
     * @return 新日期字符串
     */
    public static String contactEndTime(String dateStr) {
        if (StringUtils.isNotBlank(dateStr)) {
            return dateStr + CONTACT_MAX_HHMMSS;
        } else {
            return dateStr;
        }
    }

    /**
     * 获取指定月份的第一天日期
     *
     * @param paramDate 指定月份
     * @return 第一天日期 yyyy-MM-dd
     */
    public static String getMonthMinDay(Date paramDate) {
        Calendar ca = Calendar.getInstance();
        ca.setTime(paramDate);
        ca.set(Calendar.DAY_OF_MONTH, 1);
        return new SimpleDateFormat(YYYYMMDD).format(ca.getTime());
    }

    /**
     * 获取指定月份的最后一天日期
     *
     * @param paramDate 指定月份
     * @return 最后一天日期 yyyy-MM-dd
     */
    public static String getMonthMaxDay(Date paramDate) {
        Calendar ca = Calendar.getInstance();
        ca.setTime(paramDate);
        ca.set(Calendar.DAY_OF_MONTH, ca.getActualMaximum(Calendar.DAY_OF_MONTH));
        return new SimpleDateFormat(YYYYMMDD).format(ca.getTime());
    }

    /**
     * 使用用户格式提取字符串日期
     *
     * @param strDate 日期字符串
     * @param pattern 日期格式
     * @return Date
     * @throws ParseException 解析异常
     */
    public static Date parseToDate(String strDate, String pattern) throws ParseException {
        SimpleDateFormat df = new SimpleDateFormat(pattern);
        return df.parse(strDate);
    }

    /**
     * 格式化日期
     *
     * @param date 本地时间
     * @param pattern 需要的日期格式
     * @return 格式化后的日期字符串
     */
    public static String localDateTimeFormat(LocalDateTime date, String pattern) {
        return date == null ? null : DateTimeFormatter.ofPattern(pattern).format(date);
    }

    /**
     * 获取当前时间添加8小时后的时间
     *
     * @return LocalDateTime
     */
    public static LocalDateTime getCurrentTimePlus8Hours() {
        return LocalDateTime.now().plusHours(8);
    }

    /**
     * 获取当前时间
     *
     * @return LocalDateTime
     */
    public static LocalDateTime getCurrentTime() {
        return LocalDateTime.now();
    }
}
