package com.openlibing.platformrelease.openeuler.enums;

/**
 * 项目常量接口
 *
 * @author chentao
 * @since 2021-10-1
 */
public interface ProjectConstants {
    /**
     * 用户相关类
     */
    class User {
        /**
         * name
         */
        public static final String NAME = "name";

        /**
         * userId
         */
        public static final String ID = "id";
    }

    /**
     * 魔鬼数字
     */
    class CommonNumber {
        /**
         * 数字0
         */
        public static final String NUMBER_ZERO = "0";

        /**
         * 字符串1
         */
        public static final String ONE = "1";

        /**
         * 字符串2
         */
        public static final String TWO = "2";

        /**
         * 成功状态码
         */
        public static final int SUCCESS_CODE = 200;

        /**
         * 成功状态码
         */
        public static final int ERROR_CODE = 500;
    }

    /**
     * 漏洞扫面状态相关类
     */
    class CveScanState {

        /**
         * 等待中
         */
        public static final String WAIT = "W";

        /**
         * 扫描中
         */
        public static final String SCAN = "B";

        /**
         * 已完成
         */
        public static final String RIGHT = "R";

        /**
         * 已失败
         */
        public static final String FAIL = "F";

        /**
         * 已终止
         */
        public static final String STOP = "S";
    }

    /**
     * VSS报告状态相关类
     */
    class VssReportState {

        /**
         * 等待中
         */
        public static final String WAIT = "W";

        /**
         * 创建中
         */
        public static final String BUSY = "B";

        /**
         * 已创建
         */
        public static final String READY = "R";

        /**
         * 已失败
         */
        public static final String FAIL = "F";
    }
}
