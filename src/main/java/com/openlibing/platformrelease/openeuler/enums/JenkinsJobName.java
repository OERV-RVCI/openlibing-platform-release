package com.openlibing.platformrelease.openeuler.enums;

/**
 * JenkinsJobName
 *
 * @author jrsgxtc
 * @since 2022/12/1
 */
public class JenkinsJobName {
    /**
     * 获取待发布cve列表
     */
    public static final String START_MODULE = "start-module";

    /**
     * 操作测试repo源
     */
    public static final String OPERATE_REPO = "operate-repo";

    /**
     * 版本检查
     */
    public static final String CHECK_VERSIONS = "check-versions";

    /**
     * 发送转测邮件
     */
    public static final String SEND_EMAIL = "send-email";

    /**
     * 同步cvrf及updateinfo
     */
    public static final String CVRF_UPDATEINFO = "cvrf-updateinfo";

    /**
     * release-tools发布软件包地址
     */
    public static final String RELEASE_TOOLS_SOFTWARE = "release-tools-software";

    /**
     * 获取版本测试查询参数 milestone_name（里程碑名）
     */
    public static final String SEND_DATA = "send-data";

    /**
     * 获取AT测试查询参数 iso_url（构建出的镜像url）
     */
    public static final String AT_TEST_ISO = "at-test-iso";

    private JenkinsJobName() {
        throw new IllegalStateException("enums class");
    }
}