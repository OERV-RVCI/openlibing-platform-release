package com.openlibing.platformrelease.openeuler.enums;

/**
 * @author chentao
 * @since 2022/12/1
 */
public class CommonCollectionName {
    /**
     * 码云读取各个仓库的用户权限
     */
    public static final String GITEE_REPOS = "gitee_repos";

    /**
     * 社区区域表
     */
    public static final String PROJECT_DOMAIN = "project_domain";

    /**
     * openMajun projectName
     */
    public static final String OPEN_MAJUN = "openMajun";

    /**
     * 平台发布日志表
     */
    public static final String PLATFORM_RELEASE_LOG = "platform_release_log";

    /**
     * 平台发布日志表-lts
     */
    public static final String PLATFORM_RELEASE_LTS_LOG = "platform_release_lts_log";

    private CommonCollectionName() {
        throw new IllegalStateException("enums class");
    }
}
