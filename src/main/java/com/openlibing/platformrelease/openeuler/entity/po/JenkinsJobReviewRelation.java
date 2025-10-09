package com.openlibing.platformrelease.openeuler.entity.po;

import com.openlibing.platformrelease.openeuler.enums.PublishReviewCollectionName;
import lombok.Data;
import lombok.ToString;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * JenkinsJobReviewRelation
 *
 * @author jrsgxtc
 * @since 2022/11/16
 */
@Data
@ToString
@Document(collection = PublishReviewCollectionName.JENKINS_JOB_REVIEW_RELATION)
public class JenkinsJobReviewRelation {
    @Field("_id")
    private String id;

    /**
     * review_id
     */
    @Field("review_id")
    private String reviewId;

    /**
     * job_uuid
     */
    @Field("job_uuid")
    private String jobUuid;

    /**
     * job_name
     */
    @Field("job_name")
    private String jobName;

    /**
     * 针对operate-repo任务
     */
    @Field("action")
    private String action;
}
