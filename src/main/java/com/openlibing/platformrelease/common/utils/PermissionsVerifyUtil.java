package com.openlibing.platformrelease.common.utils;

import com.openlibing.platformrelease.openeuler.entity.po.GiteeRepoPermissionPO;
import com.openlibing.platformrelease.openeuler.enums.CommonCollectionName;
import com.openlibing.platformrelease.openeuler.enums.SundryConstantName;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 权限校验
 */
@Component
public class PermissionsVerifyUtil {

    @Autowired
    @Qualifier("platformReleaseMongoTemplate")
    private MongoTemplate mongoTemplate;

    private static PermissionsVerifyUtil permissionVerifyUtil;

    @PostConstruct
    public void init() {
        permissionVerifyUtil = this;
        permissionVerifyUtil.mongoTemplate = this.mongoTemplate;
    }

    /**
     * 权限校验
     * @param userId 用户ID
     * @param repoFullName 社区名称
     * @param type 角色类型
     * @return
     */
    public static boolean permissionsVerify(String userId, String repoFullName, String type) {
        Criteria criteria = new Criteria();
        criteria.and("userId").is(userId)
                .and("repoFullName").is(repoFullName)
                .and("type").is(type);
        List<GiteeRepoPermissionPO> giteeUserList = permissionVerifyUtil.mongoTemplate
                .find(new Query(criteria), GiteeRepoPermissionPO.class, CommonCollectionName.GITEE_REPOS);
        return giteeUserList.isEmpty();
    }

    /**
     * 权限校验 openeuler/版本经理
     * @param userId
     * @return
     */
    public static boolean permissionsVerifyByOpenEuler(String userId) {
        return permissionsVerify(userId, "openeuler", SundryConstantName.COMMUNITY_VERSION_MANAGER);
    }
}
