package com.openlibing.platformrelease.common.utils;

import org.apache.commons.lang3.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/**
    * 日期工具类
    *
    * @since 2021-5-3
    */
@Component
public class DateUtil {
    private static final Logger logger = LoggerFactory.getLogger(DateUtil.class);

    /**
     * 日期格式化
     *
     * @param dateStr 日期字符串
     * @return 日期
     */
    public static Date dateToISODate(String dateStr) {
        Date parse = null;
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date date = dateFormat.parse(dateStr);
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
            parse = simpleDateFormat.parse(simpleDateFormat.format(date));
        } catch (ParseException e) {
            logger.error("format string to date error : {}", e);
        }
        return parse;
    }

    /**
     * 日期格式化
     *
     * @param dateStr 日期字符串
     * @return 日期string
     */
    public static String dateToISODateString(String dateStr) {
        String parse = null;
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date date = dateFormat.parse(dateStr);
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX");
            parse = simpleDateFormat.format(date);
        } catch (ParseException e) {
            logger.error("format string to date error : {}", e);
        }
        return parse;
    }

    /**
     * 转换年月日格式的日期
     *
     * @param dateStr 日期
     * @return Date
     */
    public static Date dateToDate(String dateStr) {
        Date parse = null;
        try {
            SimpleDateFormat dateFormat;
            dateStr = dateStr.trim(); // 去掉后面的空格（可能某些数据存在空格）
            if (dateStr.length() == 10) { // 年月日
                dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            } else if (dateStr.length() == 13) { // 年月日时
                dateFormat = new SimpleDateFormat("yyyy-MM-dd HH");
            } else if (dateStr.length() == 16) { // 年月日时分
                dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            } else {
                dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            }
            Date date = dateFormat.parse(dateStr);
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
            parse = simpleDateFormat.parse(simpleDateFormat.format(date));
        } catch (ParseException e) {
            logger.error("format string to date error : {}", e);
        }
        return parse;
    }

    /**
     * 将date解析为string类型日期
     *
     * @param date 时间
     * @return String
     */
    public static String dateToString(Date date) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return dateFormat.format(date);
    }

    /**
     * 获取指定月份第一天日期。
     *
     * @param year  年份
     * @param month 月份
     * @return Date
     */
    public static Date getFirstDay(int year, int month) {
        // 获取Calendar类的实例
        Calendar calendar = Calendar.getInstance();
        // 设置年份
        calendar.set(Calendar.YEAR, year);
        // 设置月份，因为月份从0开始，所以用month - 1
        calendar.set(Calendar.MONTH, month - 1);
        // 设置日期
        calendar.set(Calendar.DAY_OF_MONTH, 1);

        return calendar.getTime();
    }

    /**
     * 获取指定月份最后一天日期。
     *
     * @param year  年份
     * @param month 月份
     * @return Date
     */
    public static Date getLastDay(int year, int month) {
        // 获取Calendar类的实例
        Calendar calendar = Calendar.getInstance();
        // 设置年份
        calendar.set(Calendar.YEAR, year);
        // 设置月份，因为月份从0开始，所以用month - 1
        calendar.set(Calendar.MONTH, month - 1);
        // 获取当前时间下，该月的最大日期的数字
        int lastDay = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
        // 将获取的最大日期数设置为Calendar实例的日期数
        calendar.set(Calendar.DAY_OF_MONTH, lastDay);
        return calendar.getTime();
    }

    /**
     * 获取N天前/N天后日期
     *
     * @param day 指定天数
     * @return 日期
     */
    public static String getDay(int day) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, day);
        return new SimpleDateFormat("yyyy-MM-dd").format(cal.getTime());
    }

    /**
     * 获取指定日期的N天前/后的日期
     *
     * @param time       指定日期
     * @param day        N天
     * @param isHourFlag 是否为整点时间
     * @return 指定日期的N天前/后的日期
     * @throws ParseException 转换异常，由调用方法去try.catch.
     */
    public static String getAppointDay(String time, int day, boolean isHourFlag) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Calendar calendar = Calendar.getInstance();
        Date date = null;
        try {
            date = dateFormat.parse(time);
        } catch (ParseException parseException) {
            logger.error(parseException.getMessage());
        }
        calendar.setTime(date);
        calendar.add(Calendar.DATE, day);
        if (isHourFlag) {
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
        }
        return dateFormat.format(calendar.getTime());
    }

    /**
     * 获取指定日期的N小数前/后的日期
     *
     * @param time       指定日期
     * @param hours      N小时
     * @param isHourFlag 是否为整点时间
     * @return 指定日期的N天前/后的日期
     * @throws ParseException 转换异常，由调用方法去try.catch.
     */
    public static String getAppointTime(String time, int hours, boolean isHourFlag) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Calendar calendar = Calendar.getInstance();
        Date date = null;
        try {
            date = dateFormat.parse(time);
        } catch (ParseException parseException) {
            logger.error(parseException.getMessage());
        }
        calendar.setTime(date);
        calendar.add(Calendar.HOUR_OF_DAY, hours);
        if (isHourFlag) {
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
        }
        return dateFormat.format(calendar.getTime());
    }

    /**
     * 计算两个日期之间相差的天数
     *
     * @param startTime 较小的时间
     * @param endTime   较大的时间
     * @return 相差天数
     * @throws ParseException 异常
     */
    public static BigDecimal daysBetween(String startTime, String endTime) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date start = sdf.parse(startTime);
        Date end = sdf.parse(endTime);
        BigDecimal time1 = new BigDecimal(start.getTime());
        BigDecimal time2 = new BigDecimal(end.getTime());
        return time2.subtract(time1).divide(BigDecimal.valueOf(1000 * 60 * 60 * 24), 2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * 计算两个日期之间相差的时间（单位：小时）
     *
     * @param startTime 较小的时间
     * @param endTime   较大的时间
     * @return 相差天数
     * @throws ParseException 异常
     */
    public static BigDecimal hoursBetween(String startTime, String endTime) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date start = sdf.parse(startTime);
        Date end = sdf.parse(endTime);
        BigDecimal time1 = new BigDecimal(start.getTime());
        BigDecimal time2 = new BigDecimal(end.getTime());
        return time2.subtract(time1).divide(BigDecimal.valueOf(1000 * 60 * 60), 2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * 转换时间为yyyyMMddHHmmss格式
     *
     * @param dateStr 时间
     * @return String
     */
    public static String getDate(String dateStr) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
        Date date = dateToDate(dateStr);
        return dateFormat.format(date);
    }


    /**
     * 计算本次同步后的计划完成时间
     *
     * @param nowTime  本次同步时间
     * @param thisTimeCvss  cvss评分
     * @return String
     */
    public static String getIssuePlanCloseTime(String nowTime, Float thisTimeCvss) {
        if (ObjectUtils.isEmpty(thisTimeCvss)) { // 分数不存在默认为0
            thisTimeCvss = 0.0f;
        }
        BigDecimal nowCvss = new BigDecimal(String.valueOf(thisTimeCvss));
        BigDecimal nine = new BigDecimal(9);
        BigDecimal seven = new BigDecimal(7);
        if (nowCvss.compareTo(nine) >= 0) { // cvss评分>=9，修复时长<=7
            return getAppointDay(nowTime, 7, false);
        }
        if (nowCvss.compareTo(nine) < 0 && nowCvss.compareTo(seven) >= 0) { // 7<=cvss评分<9，修复时长<=14
            return getAppointDay(nowTime, 14, false);
        }
        return getAppointDay(nowTime, 30, false);
    }

    /**
     * 获取上个月的月份
     *
     * @param input  传入的月份
     * @return  上月份
     */
    public static String getLastMonth(String input) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM");
        try {
            Date date = format.parse(input);
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date); // 设置为当前时间
            calendar.add(Calendar.MONTH, -1);
            date = calendar.getTime();
            return format.format(date);
        } catch (ParseException parseException) {
            logger.error(parseException.getMessage());
        }
        return "";
    }

    /**
     * 转换年月日格式的日期
     *
     * @param dateStr 日期
     * @return Date
     */
    public static Date stringToDate(String dateStr) {
        Date parse = null;
        try {
            SimpleDateFormat dateFormat;
            dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            parse = dateFormat.parse(dateStr);
        } catch (ParseException e) {
            logger.error("format string to date error : {}", e.getMessage());
        }
        return parse;
    }

    /**
     * 比较两个时间差是否大于12小时
     *
     * @param date1 日期
     * @param date2 日期
     * @return Date
     */
    public static boolean betweenToDate(Date date1, Date date2) {
        long time1 = date1.getTime();
        long time2 = date2.getTime();
        return (time2 - time1) / (1000 * 60 * 60) >= 12;
    }
}
