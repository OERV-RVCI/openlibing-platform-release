package com.openlibing.platformrelease.openeuler.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;

/**
 *
 * 发布二进制扫描信息表
 *
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ReleaseVo {

    /**
     * 主键ID
     */
    private String id;

    /**
     * 文件下载集
     */
    @Field("rpm_url")
    private List<String> rpmUrl;

    /**
     * 用户名
     */
    @Field("user_name")
    private String userName;

    /**
     * 用户id
     */
    @Field("user_id")
    private String userId;

    /**
     * 是否是发布流水线任务
     */
    @Field("is_release")
    private String isRelease;

    /**
     * 发布版本
     */
    @Field("version")
    private String version;
}