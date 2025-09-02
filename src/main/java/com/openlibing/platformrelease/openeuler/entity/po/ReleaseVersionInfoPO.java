package com.openlibing.platformrelease.openeuler.entity.po;

import com.openlibing.platformrelease.openeuler.entity.model.ReviewVersionMilestoneModel;
import com.openlibing.platformrelease.openeuler.enums.PublishReviewCollectionName;
import lombok.Data;
import lombok.ToString;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;

/**
 * 发布版本信息
 * @author chentao
 */
@Data
@ToString
@Document(collection = PublishReviewCollectionName.RELEASE_VERSION_INFO)
public class ReleaseVersionInfoPO {
    @Id
    @Field("_id")
    private String id;

    /**
     * 版本号
     */
    @Field("version_number")
    private String versionNumber;

    /**
     * 社区名
     */
    @Field("project_id")
    private String projectId;

    /**
     * 是否有tag流程(0-否,1-是)
     */
    @Field("has_tag")
    private String hasTag;

    /**
     *
     */
    @Field("is_multi_version")
    private String isMultiVersion;


    private List<ReviewVersionMilestoneModel> milestoneList;
}
