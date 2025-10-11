package com.openlibing.platformrelease.openeuler.entity.po;

import lombok.Data;

import java.util.List;

/**
 * 评审专家
 *
 * @author chentao
 */
@Data
public class ReviewExpertsPO {
    /**
     * 用户id
     */
    private String userId;

    /**
     * 用户名
     */
    private String userName;

    /**
     * 用户角色
     */
    private List<String> roleType;
}
