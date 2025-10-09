package com.openlibing.platformrelease.openeuler.enums;

/**
 * 评审发布相关
 *
 * @author chentao
 * @since 2022/4/26 20:10
 */
public final class PublishReviewCollectionName {
    /**
     * 发布评审单表
     */
    public static final String REVIEW_ITEMS = "review_items";

    /**
     * 领域表
     */
    public static final String REVIEW_FIELDS = "review_fields";

    /**
     * 领域评审项表
     */
    public static final String REVIEW_FIELD_ITEMS = "review_field_items";

    /**
     * 评审项
     */
    public static final String REVIEW_FIELD_ITEMS_IN_REVIEW = "review_field_items_in_review";

    /**
     * 文件表
     */
    public static final String REVIEW_FILES = "review_files";

    /**
     * 线下评审
     */
    public static final String REVIEW_TYPE_OFFLINE = "线下评审";

    /**
     * 社区级配置
     */
    public static final String PUBLISH_REVIEW_CONFIG = "publish_review_config";

    /**
     * 评审单中评审项历史记录
     */
    public static final String REVIEW_HISTORY = "review_history";

    /**
     * openeuler jenkins job配置表
     */
    public static final String OPENEULER_JENKINS_JOBCONFIG = "openeuler_jenkins_jobConfig";

    /**
     * 待发布cve and bugfixes信息
     */
    public static final String CVE_AND_BUGFIXES = "cve_and_bugfixes";

    /**
     * jenkins job和评审单关系
     */
    public static final String JENKINS_JOB_REVIEW_RELATION = "jenkins_job_review_relation";

    /**
     * 测试repo地址
     */
    public static final String TESTING_REPO_INFO = "testing_repo_info";

    /**
     * radiaTest上的AT测试结果
     */
    public static final String RADIA_TEST_RESULT = "radia_test_result";

    /**
     * openeuler jenkins job执行的状态
     */
    public static final String JENKINS_JOB_EXEC_STATUS = "jenkins_job_exec_status";

    /**
     * mindspore 评审材料清单表
     */
    public static final String REVIEW_MATERIAL = "review_material";

    /**
     * 专家评审详情表
     */
    public static final String REVIEW_COMMENT = "review_comment";

    /**
     * 待修复问题详情表
     */
    public static final String UNFIXED_BUG = "unfixed_bug";

    /**
     * 发布jenkins任务日志表
     */
    public static final String PUBLISH_JENKINS_JOB_LOG = "publish_jenkins_job_log";

    /**
     * 发布jenkins任务日志表
     */
    public static final String PLATFORM_RELEASE_HASH_CODE_RECORD = "platform_release_hash_code_record";

    /**
     * 发布病毒扫描明细
     */
    public static final String REVIEW_VIRUS_SCAN_DETAILS = "review_virus_scan_details";

    /**
     * 责任田&仓库匹配表
     */
    public static final String RELEASE_RESPONSIBILITY = "release_responsibility";

    /**
     * 源码包&仓库匹配表
     */
    public static final String SOFTWARE_RELATION = "software_relation";

    /**
     * 软件包仓库管理表
     */
    public static final String SOFTWARE_REPO_MANAGE = "software_repo_manage";

    /**
     * 发布转测邮箱地址表
     */
    public static final String RELEASE_TRANSFER_TEST_EMAIL_ADDRESS = "release_transfer_test_email_address";

    /**
     * 发布转测邮件历史表
     */
    public static final String RELEASE_TRANSFER_TEST_EMAIL_HISTORY = "release_transfer_test_email_history";

    /**
     * 发布版本信息
     */
    public static final String RELEASE_VERSION_INFO = "release_version_info";

    /**
     * 发布版本里程碑
     */
    public static final String RELEASE_VERSION_INFO_MILESTONE = "release_version_info_milestone";

    /**
     * 发布版本信息
     */
    public static final String GITEE_REPOS = "gitee_repos";

    /**
     * 多架构评测单
     */
    public static final String MANY_FRAMEWORK_REVIEWS = "many_framework_reviews";

    /**
     * 多架构评测单状态
     */
    public static final String MANY_FRAMEWORK_STATUS = "many_framework_status";

    /**
     * 多架构cve&bugfix信息
     */
    public static final String MANY_FRAMEWORK_CVE_AND_BUGFIXES = "many_framework_cve_and_bugfixes";

    /**
     * 多架构评测单历史
     */
    public static final String MANY_FRAMEWORK_REVIEWS_HISTORY = "many_framework_reviews_history";

    /**
     * 多架构评测单测试repo信息
     */
    public static final String MANY_FRAMEWORK_TESTING_REPO_INFO = "many_framework_testing_repo_info";

    private PublishReviewCollectionName() {
        throw new IllegalStateException("enums class");
    }
}
