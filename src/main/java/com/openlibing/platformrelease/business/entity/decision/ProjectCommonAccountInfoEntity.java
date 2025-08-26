package com.openlibing.platformrelease.business.entity.decision;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 项目代码托管平台公共账号表
 *
 * @since: 2025/3/11 11:09
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProjectCommonAccountInfoEntity {
    /**
     * 主键
     */
    private int id;

    /**
     * 项目id
     */
    private int projectId;

    /**
     * gitee账号唯一标识
     */
    private String giteeLogin;

    /**
     * gitee账号令牌
     */
    private String giteeToken;

    /**
     * gitcode账号唯一标识
     */
    private String gitcodeLogin;

    /**
     * gitcode账号令牌
     */
    private String gitcodeToken;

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
