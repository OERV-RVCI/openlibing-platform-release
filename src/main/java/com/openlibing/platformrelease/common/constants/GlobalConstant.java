/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2020-2020. All rights reserved.
 *
 */

package com.openlibing.platformrelease.common.constants;

import java.util.Locale;

/**
 * 全局常量
 *
 * @author kanghaijun
 * @since 2020-03-12
 */
public class GlobalConstant {
    /**
     * 项目名称
     */
    public static final String SYSTEM_NAME = "sysName";

    /**
     * PREFIX
     */
    public static final String PREFIX = "prefix";

    /**
     * 服务IP
     */
    public static final String SERVER_IP = "sIP";

    /**
     * ENV
     */
    public static final String ENV = "env";

    /**
     * TRACE_ID
     */
    public static final String TRACE_ID = "traceID";

    /**
     * 系统编码
     */
    public static final String SYSTEM_CODE = "system.code";

    /**
     * 开放平台API 调用签名secret配置key
     */
    public static final String OPEN_SECRET_CONFIG_KEY = "system.open.secret";

    /**
     * ERROR_CODE
     */
    public static final String ERROR_CODE = "errorCode";

    /**
     * ERROR_MSG
     */
    public static final String ERROR_MSG = "errorMsg";

    /**
     * ADVICE_MSG
     */
    public static final String ADVICE_MSG = "adviceMsg";

    /**
     * USE_TIME
     */
    public static final String USE_TIME = "useTime";

    /**
     * 日志分隔符
     */
    public static final String SEPARATOR = "#";

    /**
     * 日志格式拆分符号
     */
    public static final String SPLIT = ":";

    /**
     * 请求RUI
     */
    public static final String requestURI = "requestURI";

    /**
     * 成功状态码
     */
    public static final Integer SUCCESS_CODE = 200;

    /**
     * 成功message
     */
    public static final String SUCCESS_MESSAGE = "success";

    /**
     * 环境信息
     */
    public static final String ENV_VALUE = "--spring.profiles.active";

    /**
     * 仓库类型gitee
     */
    public static final String GITEE = "gitee.com";

    /**
     * 仓库类型gitcode
     */
    public static final String GITCODE = "gitcode.com";

    /**
     * 病毒扫描发布包以及上传发布包存储路径
     */
    public static final String LOCAL_FOLDER = "/opt/app/openlibing/scan/";
}
