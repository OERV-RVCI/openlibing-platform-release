package com.openlibing.platformrelease.business.entity.base;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @description 执行codecheck的仓库封装数据
 * @since: 2024/11/21 15:07
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class HwProjectEntity implements Serializable {
    /**
     * 主键id
     */
    private Integer id;

    /**
     * openlibing项目id
     */
    private Integer projectId;

    /**
     * 执行codecheck任务对应的华为云项目id
     */
    private String hwProjectId;

    /**
     * 华为云ak
     */
    private String ak;

    /**
     * 华为云sk
     */
    private String sk;

    /**
     * 华为云任务执行区域
     */
    private String region;

    /**
     * 租户名
     */
    private String accountName;

    /**
     * IAM用户名
     */
    private String userName;

    // 操作用户信息
    /**
     * 操作用户id
     */
    private String ownerUserId;

    /**
     * 操作用户三方账号id
     */
    private String ownerAccountId;

    /**
     * 操作用户三方账号平台
     */
    private String ownerAccountPlatform;
}
