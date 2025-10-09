package com.openlibing.platformrelease.openeuler.entity.po;

import com.openlibing.platformrelease.openeuler.enums.PublishReviewCollectionName;
import lombok.Data;
import lombok.ToString;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * JenkinsJob配置类
 *
 * @author jrsgxtc
 * @since 2022/11/1
 */
@Data
@ToString
@Document(collection = PublishReviewCollectionName.OPENEULER_JENKINS_JOBCONFIG)
public class JenkinsJobConfig {
    @Field("_id")
    private String id;

    /**
     * jenkins地址
     */
    @Field("jenkins_url")
    private String jenkinsUrl;

    /**
     * jenkins job令牌
     */
    @Field("token_name")
    private String tokenName;

    /**
     * jenkins job任务名
     */
    @Field("job_name")
    private String jobName;

    /**
     * jenkins地址对应地址
     */
    @Field("jenkins_mate_url")
    private String jenkinsMateUrl;

    @Field("jenkins_mate_addr")
    private String jenkinsMateAddr;
}
