package com.openlibing.platformrelease.business.enums;

import org.apache.commons.collections4.CollectionUtils;

import java.util.Set;

/**
 * @Describe
 **/
public enum ExecuteStatusEnum {
    WAIT(0, "待执行"),
    EXECUTING(1, "执行中"),
    SUCCESS(2, "执行成功"),
    FAIL(3, "执行失败");

    ExecuteStatusEnum(Integer code, String value) {
        this.code = code;
        this.value = value;
    }

    private Integer code;
    private String value;

    public Integer getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }

    /**
     * 根据评审项状态集合计算评审单最终状态
     * @param itemStatuses 评审项状态集合
     * @return 状态码
     */
    public static Integer calculateStatus(Set<Integer> itemStatuses) {
        if (CollectionUtils.isEmpty(itemStatuses)) {
            return WAIT.getCode();
        }

        if (itemStatuses.contains(2)) {
            return FAIL.getCode();
        } else if (itemStatuses.contains(1)) {
            if (itemStatuses.size() == 1) {
                return SUCCESS.getCode();
            } else {
                return EXECUTING.getCode();
            }
        } else {
            return WAIT.getCode();
        }
    }
}
