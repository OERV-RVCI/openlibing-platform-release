package com.openlibing.platformrelease.openeuler.entity.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 租户info标签对象
 *
 * @author cqx
 * @since 2021/12/2910:17
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccountInfo {
    /**
     * 码云token
     */
    private String giteeAccesstToken;

    /**
     * 码云用户名称
     */
    private String giteeOwner;

    /**
     *  码云用户密码
     */
    private String giteePassword;
}

