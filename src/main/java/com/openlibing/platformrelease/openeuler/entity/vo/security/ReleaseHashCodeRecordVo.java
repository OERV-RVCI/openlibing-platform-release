package com.openlibing.platformrelease.openeuler.entity.vo.security;

import lombok.Data;
import lombok.ToString;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * @author chentao
 */
@Data
@ToString
public class ReleaseHashCodeRecordVo {
    /**
     * 主键ID
     */
    @Field("_id")
    private String id;

    /**
     * hashCode
     */
    @Field("hash_code")
    private String hashCode;

    @Field("create_time")
    private String createTime;
}
