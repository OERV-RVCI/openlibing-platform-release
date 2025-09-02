package com.openlibing.platformrelease.openeuler.entity.bo.lts.issueowner;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lidebin11
 * @date 2025/2/27 10:26
 */


@Data
@AllArgsConstructor
@NoArgsConstructor
public class Enterprise {

    /**
     *id
     */
    private int id;

    /**
     *路径
     */
    private String path;

    /**
     *名称
     */
    private String name;

    /**
     *url
     */
    private String url;

    /**
     *头像url
     */
    @JsonProperty("avatar_url")
    private String avatarUrl;
}