package com.openlibing.platformrelease.openeuler.entity.po;

import com.openlibing.platformrelease.openeuler.enums.CommonCollectionName;
import lombok.Data;
import lombok.ToString;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * public IssuePO
 *
 * @Author xiongfengbo
 * @since 2022/06/01
 */
@Data
@ToString
@Document(collection = CommonCollectionName.GITEE_REPOS)
public class GiteeRepoPermissionPO {
    @Field("_id")
    private String id = null;

    @Field("repoFullName")
    private String repoFullName = null;

    @Field("userId")
    private String userId = null;

    @Field("userLogin")
    private String userLogin = null;

    @Field("userName")
    private String userName = null;

    @Field("userUrl")
    private String userUrl = null;

    @Field("type")
    private String type = null;

    @Field("source")
    private String source = null;

    @Field("createTime")
    private String createTime = null;

    @Field("email")
    private String email = null;
}
