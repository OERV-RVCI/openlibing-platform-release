package com.openlibing.platformrelease.openeuler.entity.po;

import lombok.Data;
import lombok.ToString;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * UnfixedBugPO
 *
 * @author jrsgxtc
 * @since 2023/3/21
 */
@Data
@ToString
public class UnfixedBugPO {
    @Field("_id")
    private String id;

    @Field("review_id")
    private String reviewId;

    @Field("issue_id")
    private String issueId;

    @Field("title")
    private String title;

    @Field("software")
    private String software;

    @Field("sig")
    private String sig;

    @Field("milestone")
    private String milestone;
}
