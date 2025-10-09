package com.openlibing.platformrelease.openeuler.entity.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 租户user标签实体类
 *
 * @author cqx
 * @since 2021/12/2910:28
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
public class AccountUser {
    /**
     * 华为租户
     */
    private String userName;

    /**
     * 租户密码
     */
    private String password;

    /**
     * 租户domain
     */
    private String domainName;

    /**
     * 租户区域
     */
    private String region;
}
