package com.openlibing.platformrelease.openeuler.enums;

import java.util.regex.Pattern;

/**
 * @author chentao
 * @since 2022/12/1
 */
public class SundryConstantName {
    public static final String YES_TAG = "是";

    /**
     * 返回的发布结果明细json字符串字段
     */
    public static final String FIELD_PUBLISH_RESULT_DETAIL = "publishResultDetail";

    public static final String MIDDLE_LINE_TAG = "-";

    public static final String CVE_OPERATIONS_ACCEPT = "accept";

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
     * build openeuler地址
     */
    public static final String BUILD_OPENEULER_KEY = "buildOpeneuler";

    /**
     * openeuler项目代码托管平台
     */
    public static final String OPEN_EULER_GIT_PLATFORM = "gitee";

    /**
     * gitee公网地址
     */
    public static final String GITEE_KEY = "gitee";

    /**
     * gitcode公网地址
     */
    public static final String GITCODE_KEY = "gitcode";

    /**
     * openeuler发布地址
     */
    public static final String OPENEULER_REPO_KEY = "openeulerRepo";

    /**
     * PR链接格式正则表达式
     */
    public static final Pattern PR_FORMAT = Pattern.compile("gitee\\.com/([^/]+)/([^/]+)/[^/]+/([^/]+)");

    /**
     * GITCODE PR链接格式正则表达式
     */
    public static final Pattern GITCODE_PR_FORMAT = Pattern.compile("gitcode\\.com/([^/]+)/([^/]+)/[^/]+/([^/]+)");

    /**
     * GITCODE ISSUE链接格式正则表达式
     */
    public static final Pattern GITCODE_ISSUE_FORMAT = Pattern.compile(
        "https://gitcode\\.com/([\\w.-]+)/([\\w.-]+)/issues/(\\d+)");

    /**
     * ATOMGIT ISSUE链接格式正则表达式
     */
    public static final Pattern ATOMGIT_ISSUE_FORMAT = Pattern.compile(
        "https://atomgit\\.com/([\\w.-]+)/([\\w.-]+)/issues/(\\d+)");

    /**
     * 提取issue样式一
     */
    public static final Pattern ISSUE_STYLE_ONE = Pattern.compile("#[A-Z0-9]+:");

    /**
     * 提取issue样式二
     */
    public static final Pattern ISSUE_STYLE_TWO = Pattern.compile("/issues/([A-Z0-9]+)");

    /**
     * 提取issue样式三
     */
    public static final Pattern ISSUE_STYLE_THREE = Pattern.compile("src-openeuler/kernel/pulls/\\d+");

    /**
     * 提取issue样式三_gitcode
     */
    public static final Pattern ISSUE_STYLE_THREE_GITCODE = Pattern.compile("src-openeuler/kernel/pull/\\d+");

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

    /**
     * 影响版本排查正则
     */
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

    public static final Pattern REPO_URL_REGEX = Pattern.compile("repo.openeuler.org(/.*)");

    /**
     * 邮箱正则
     */
    public static final Pattern MANY_EMAIL_REGEX =
            Pattern.compile("\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Z|a-z]{2,}\\b");

    private SundryConstantName() {
        throw new IllegalStateException("enums class");
    }
}
