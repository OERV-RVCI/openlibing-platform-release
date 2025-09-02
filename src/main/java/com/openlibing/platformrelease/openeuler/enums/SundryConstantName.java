package com.openlibing.platformrelease.openeuler.enums;

import java.util.regex.Pattern;

/**
 * @author chentao
 * @since 2022/12/1
 */
public class SundryConstantName {
    public static final String YES_TAG = "是";

    /**
     * 返回码字段
     */
    public static final String FIELD_CODE = "code";

    /**
     * 返回消息字段
     */
    public static final String FIELD_MSG = "msg";

    /**
     * 返回cve字段
     */
    public static final String FIELD_CVE = "cve";

    /**
     * 发布任务执行开始
     */
    public static final String PUBLISH_START = "Start publish task success.";

    /**
     * 触发cve-manager生成安全公告body返回错误信息标签
     */
    public static final String GENERATE_SECURITY_ERROR_TAG = "Error";

    /**
     * 返回的发布结果明细json字符串字段
     */
    public static final String FIELD_PUBLISH_RESULT_DETAIL = "publishResultDetail";

    /**
     * 文件路径节点
     */
    public static final String X86_64_NODE_TAG = "/x86_64/";

    public static final String AARCH64_NODE_TAG = "/aarch64/";

    public static final String SOURCE_NODE_TAG = "/source/";

    public static final String ISSUES_NODE_TAG = "/issues/";

    /**
     * 下划线标签
     */
    public static final String UNDERLINE_TAG = "_";

    public static final String MIDDLE_LINE_TAG = "-";

    public static final String FIELD_ERROR_CODE = "error_code";

    public static final String FIELD_ERROR_MSG = "error_msg";

    /**
     * radiaTest 类型
     */
    public static final String AT_TEST = "AT测试";

    public static final String VERSION_TEST = "版本测试";

    /**
     * radia AT测试结果
     */
    public static final String AT_TEST_RESULT_PASSED = "passed";

    public static final String AT_TEST_RESULT_NO_TRIGGERED = "no triggered";

    public static final String AT_TEST_RESULT_FAILED = "failed";

    public static final String AT_TEST_RESULT_IN_PROCESS = "in process";

    /**
     * 正在爬取
     */
    public static final String AT_TEST_RESULT_IN_CRAWLING = "in crawling";

    public static final String MESSAGE_TAG = "message";

    /**
     * 评审通过标签
     */
    public static final String REVIEW_PASSED_TAG = "通过";

    public static final int INDEX_SIZE_14 = 14;

    public static final String ASC_TAG = "asc";

    public static final String YAML_TAG = "yaml";

    public static final String RPM_TAG = "rpm";

    public static final String CVE_OPERATIONS_ACCEPT = "accept";

    /**
     * 自动发布bot
     */
    public static final String RELEASE_BOT = "release-bot";

    /**
     * 评审项状态: 00-评审中
     */
    public static final String REVIEW_ITEMS_UNDER_REVIEW = "00";

    /**
     * 评审项状态: 01-通过
     */
    public static final String REVIEW_ITEMS_PASSED = "01";

    /**
     * 评审项状态: 02-不通过
     */
    public static final String REVIEW_ITEMS_NOT_PASSED = "02";

    /**
     * 评审项状态: 03-不涉及
     */
    public static final String REVIEW_ITEMS_NOT_INVOLVED = "03";

    /**
     * 字符串0
     */
    public static final String STR_ZERO = "0";
    /**
     * 字符串1
     */
    public static final String STR_ONE = "1";

    /**
     * 添加状态为已完成的issue
     */
    public static final String ISSUE_STATUS_COMPLETED = "已完成";

    /**
     * 发布成功结果
     */
    public static final String RESULT_SUCCESS = "success";

    /**
     * 版本测试milestone does not exist
     */
    public static final String MILESTONE_DOES_NOT_EXIST = "milestone does not exist";

    /**
     *  发布版本号 openEuler-22.03-LTS
     */
    public static final String BRANCH_OPENEULER_2203_LTS = "openEuler-22.03-LTS";

    /**
     *  发布版本号 openEuler-22.03-LTS-SP1
     */
    public static final String BRANCH_OPENEULER_2203_LTS_SP1 = "openEuler-22.03-LTS-SP1";

    /**
     *  发布版本号 openEuler-20.03-LTS-SP1
     */
    public static final String BRANCH_OPENEULER_2003_LTS_SP1 = "openEuler-20.03-LTS-SP1";

    /**
     *  发布版本号 openEuler-20.03-LTS-SP3
     */
    public static final String BRANCH_OPENEULER_2003_LTS_SP3 = "openEuler-20.03-LTS-SP3";

    /**
     * map负载因子
     */
    public static final double MAP_LOAD_FACTOR = 0.75;


    /**
     * build openeuler地址
     */
    public static final String BUILD_OPENEULER_KEY = "buildOpeneuler";

    /**
     * gitee公网地址
     */
    public static final String GITEE_KEY = "gitee";

    /**
     * gitee企业版公网地址
     */
    public static final String GITEE_ENTERPRISE_KEY = "giteeEnterprise";

    /**
     * openeuler发布地址
     */
    public static final String OPENEULER_REPO_KEY = "openeulerRepo";

    /**
     * majun发布地址
     */
    public static final String MAJUN_RELEASE_KEY = "majunRelease";

    /**
     * 社区版本经理
     */
    public static final String COMMUNITY_VERSION_MANAGER ="version_manager";

    /**
     * standard
     */
    public static final String TESTING_REPO_TYPE_STANDARD = "standard";

    /**
     * epol
     */
    public static final String TESTING_REPO_TYPE_EPOL = "epol";

    /**
     *
     */
    public static final String URL_SPLIT = "/";

    public static final String VIRUS_SCAN_TEMP = "/app-publish/scan/temp";

    /**
     * PR链接格式正则表达式
     */
    public static final Pattern PR_FORMAT = Pattern.compile("gitee\\.com/([^/]+)/([^/]+)/[^/]+/([^/]+)");

    /**
     * 提取issue样式一
     */
    public static final Pattern ISSUE_STYLE_ONE =  Pattern.compile("#[A-Z0-9]+:");
    /**
     * 提取issue样式二
     */
    public static final Pattern ISSUE_STYLE_TWO = Pattern.compile("/issues/([A-Z0-9]+)");
    /**
     * 提取issue样式三
     */
    public static final Pattern ISSUE_STYLE_THREE = Pattern.compile("src-openeuler/kernel/pulls/\\d+");
    /**
     * 提取issue样式四
     */
    public static final Pattern ISSUE_STYLE_FOUR = Pattern.compile("issue:\\s*#([A-Z0-9]+)");
    /**
     * 提取issue样式五
     */
    public static final Pattern ISSUE_STYLE_FIVE = Pattern.compile("issue：\\s*#([A-Z0-9]+)");

    /**
     * 提取issue样式六
     */
    public static final Pattern ISSUE_STYLE_SIX = Pattern.compile("issue=([A-Z0-9]+)");

    public static final Pattern UPDATE_FORMAT = Pattern.compile("update_\\d{8}");

    /**
     * cve格式校验CVE-2023-123456
     */
    public static final Pattern CVE_FORMAT = Pattern.compile("^CVE-\\d{4}-\\d+$");

    public static final Pattern VERSION_IMPACT = Pattern.compile("(?s)受影响版本排查(.*)(?=修复是否涉及abi变化)");

    /**
     * 邮箱正则
     */
    public static final Pattern EMAIL_REGEX = Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");

    /**
     * 转测repo源地址 update路径截取正则update_20220915_riscv64
     */
    public static final Pattern REPO_URL_UPDATE = Pattern.compile("update_[^/]+");

    /**
     * BaseScore正则表达式匹配 "BaseScore：数字"
     */
    public static final Pattern BASE_SCORE_REGEX = Pattern.compile("BaseScore：([\\d\\.]+)");

    /**
     * 正则表达式匹配 CVSS 向量字符串，支持 CVSS 2.0 或 CVSS 3.0
     */
    public static final Pattern VECTOR_SCORE_REGEX = Pattern.compile("Vector：CVSS：(2\\.0|3\\.0)/([A-Za-z0-9:/-]+)");

    private SundryConstantName() {
        throw new IllegalStateException("enums class");
    }
}
