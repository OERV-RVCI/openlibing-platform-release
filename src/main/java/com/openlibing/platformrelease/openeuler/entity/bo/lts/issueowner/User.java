package com.openlibing.platformrelease.openeuler.entity.bo.lts.issueowner;


/**
 * @author lidebin11
 * @date 2025/2/27 10:38
 */

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;



@Data
@AllArgsConstructor
@NoArgsConstructor
public class User {

    /**
     * 用户id
     */
    private int id;

    /**
     * 用户唯一标识
     */
    private String login;

    /**
     * 用户名
     */
    private String name;

    /**
     * 头像地址
     */
    @JsonProperty("avatar_url")
    private String avatarUrl;

    /**
     * 用户主页地址
     */
    private String url;

    /**
     * 用户主页地址
     */
    @JsonProperty("html_url")
    private String htmlUrl;

    /**
     * 备注
     */
    private String remark;
}
