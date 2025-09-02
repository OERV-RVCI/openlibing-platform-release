package com.openlibing.platformrelease.openeuler.entity.po;

import com.openlibing.platformrelease.openeuler.enums.CommonCollectionName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * 社区区域信息实体
 *
 * @author cqx
 * @since 2021/11/1214:04
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = CommonCollectionName.PROJECT_DOMAIN)
public class ProjectDomainPO {
    @Field("_id")
    private String id;

    /**
     * 区域
     */
    @Field("domain")
    private String domain;

    /**
     * 社区名称
     */
    @Field("project_name")
    private String projectName;

    /**
     * 拉取用户信息方式
     */
    @Field("committer_type")
    private String committerType;

    /**
     * is_cve
     */
    @Field("is_cve")
    private Boolean isCve;

    /**
     * 社区类型
     */
    @Field("community_type")
    private String communityType;

    /**
     *  企业名称
     */
    @Field("enterprise_name")
    private String enterpriseName;

    /**
     * 企业id
     */
    @Field("enterprise_id")
    private String enterpriseId;

    /**
     * 社区别名
     */
    @Field("community_alias")
    private String communityAlias;

    /**
     * 社区所在序号
     */
    @Field("community_num")
    private Integer communityNum;

    /**
     * 测试平台所属id
     */
    @Field("radia_org_id")
    private Integer radiaOrgId;

    /**
     * 是否是sbom社区
     */
    @Field("is_sob")
    private Boolean isSob;

    private Integer pageNum = null;

    private Integer pageSize = null;
}

