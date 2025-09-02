package com.openlibing.platformrelease.openeuler.enums;

/**
 * lts相关表名
 */
public final class LtsReviewCollectionName {
    /**
     * lts版本评审单表
     */
    public static final String LTS_REVIEW_ITEMS = "lts_review_items";

    /**
     * lts版本评审SIG表
     */
    public static final String LTS_REVIEW_SIG = "lts_review_sig";

    /**
     * lts版本评审SIG成员表
     */
    public static final String LTS_REVIEW_SIG_MEMBER = "lts_review_sig_member";

    /**
     * lts版本评审领域表
     */
    public static final String LTS_REVIEW_FIELD = "lts_review_field";

    /**
     * lts版本评审领域评审项表
     */
    public static final String LTS_REVIEW_FIELD_ITEM = "lts_review_field_item";

    /**
     * lts版本评审单版本表
     */
    public static final String LTS_REVIEW_VERSION = "lts_review_version";

    /**
     * lts版本评审单轮次名称表
     */
    public static final String LTS_REVIEW_ROUND_NAME = "lts_review_round_name";

    /**
     * lts版本评审单轮次表
     */
    public static final String LTS_REVIEW_ROUND = "lts_review_round";

    /**
     * lts版本评审单轮次里程碑表
     */
    public static final String LTS_REVIEW_ROUND_MILESTONE = "lts_review_round_milestone";

    /**
     * lts版本评审单轮次评审领域评审项表
     */
    public static final String LTS_REVIEW_FIELD_ROUND = "lts_review_field_round";

    /**
     * lts版本评审单轮次评审领域评审项表
     */
    public static final String LTS_REVIEW_FIELD_ITEM_ROUND = "lts_review_field_item_round";

    /**
     * lts版本评审单安全扫描轮次表
     */
    public static final String LTS_REVIEW_ROUND_SCAN = "lts_review_round_scan";

    /**
     * lts版本评审单安全扫描轮次地址表
     */
    public static final String LTS_REVIEW_ROUND_SCAN_ADDRESS = "lts_review_round_scan_address";

    /**
     * lts版本评审单发布包表
     */
    public static final String LTS_REVIEW_SCAN_SOFTWARE = "lts_review_scan_software";

    /**
     * lts版本评审单发布包扫描任务表
     */
    public static final String LTS_REVIEW_SCAN_TASK = "lts_review_scan_task";

    /**
     * lts版本评审单at测试配置表
     */
    public static final String LTS_AT_TEST_CONFIG = "lts_at_test_config";

    /**
     * lts版本评审单发布包扫描任务表
     */
    public static final String LTS_AT_TEST_RESULT = "lts_at_test_result";

    /**
     * lts版本评审单构建结果配置表
     */
    public static final String LTS_BUILDING_CONFIG = "lts_building_config";

    /**
     * lts版本评审单构建结果表
     */
    public static final String LTS_BUILDING_RESULT = "lts_building_result";

    /**
     * lts版本issue责任人表
     */
    public static final String LTS_ISSUE_OWNER = "lts_issue_owner";

    /**
     * lts版本评审项操作历史表
     */
    public static final String LTS_REVIEW_ITEM_HISTORY = "lts_review_item_history";


    private LtsReviewCollectionName() {
        throw new IllegalStateException("enums class");
    }
}
