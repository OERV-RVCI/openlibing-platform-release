package com.openlibing.platformrelease.openeuler.entity.po;

import com.openlibing.platformrelease.openeuler.enums.PublishReviewCollectionName;
import lombok.Data;
import lombok.ToString;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * radiaTest上测试结果
 *
 * @Author chentao
 * @since 2022/11/18
 */
@Data
@ToString
@Document(collection = PublishReviewCollectionName.RADIA_TEST_RESULT)
public class RadiaTestPO {
    @Field("_id")
    private String id;

    @Field("review_id")
    private String reviewId;

    @Field("test_type")
    private String testType;

    @Field("test_result_url")
    private String testResultUrl;

    @Field("test_msg")
    private String testMsg;
}
