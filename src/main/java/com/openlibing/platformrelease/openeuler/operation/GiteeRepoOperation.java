package com.openlibing.platformrelease.openeuler.operation;

import com.openlibing.platformrelease.common.utils.RegexUtils;
import com.openlibing.platformrelease.openeuler.entity.po.GiteeRepoPermissionPO;
import com.openlibing.platformrelease.openeuler.entity.po.ReviewExpertsPO;
import com.openlibing.platformrelease.openeuler.enums.CommonCollectionName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 码云相关
 *
 * @author chentao
 * @since 2021-6-4
 */
@Component
public class GiteeRepoOperation {
    @Autowired
    @Qualifier("platformReleaseMongoTemplate")
    private MongoTemplate mongoTemplate;

    /**
     * 通过userid查询用户信息
     *
     * @param userId 用户id
     * @return GiteeRepoVo
     */
    public List<GiteeRepoPermissionPO> findGiteeById(String userId) {
        Query query = Query.query(Criteria.where("userId").is(userId));
        return mongoTemplate.find(query, GiteeRepoPermissionPO.class, CommonCollectionName.GITEE_REPOS);
    }

    /**
     * 根据条件查询用户信息
     *
     * @param criteria 查询语句
     * @return List<GiteeRepoPermissionPO>
     */
    public List<GiteeRepoPermissionPO> findGiteeByCriteria(Criteria criteria) {
        Criteria cri = new Criteria();
        if (criteria != null) {
            cri.andOperator(criteria);
        }
        Query query = Query.query(cri);
        return mongoTemplate.find(query, GiteeRepoPermissionPO.class, CommonCollectionName.GITEE_REPOS);
    }

    /**
     * 根据社区名评审专家
     *
     * @param projectName 社区名
     * @return List<ReviewExpertsPO> 社区下用户信息列表
     */
    public List<ReviewExpertsPO> queryReviewExperts(String projectName) {
        // 社区名模糊匹配repoFullName
        Query query = Query.query(Criteria.where("repoFullName").regex(RegexUtils.escapeRegExp(projectName), "i"));
        List<GiteeRepoPermissionPO> giteeRepoPermissions = mongoTemplate
            .find(query, GiteeRepoPermissionPO.class, CommonCollectionName.GITEE_REPOS);
        Map<String , ReviewExpertsPO> processingData = new HashMap<>();
        for (GiteeRepoPermissionPO giteeRepoPermission : giteeRepoPermissions) {
            if (processingData.containsKey(giteeRepoPermission.getUserId())) {
                List<String> roleType = processingData.get(giteeRepoPermission.getUserId()).getRoleType();
                roleType.add(giteeRepoPermission.getType());
                continue;
            }
            ReviewExpertsPO reviewExpert = new ReviewExpertsPO();
            reviewExpert.setUserName(giteeRepoPermission.getUserName());
            reviewExpert.setUserId(giteeRepoPermission.getUserId());
            List<String> roleType = new ArrayList<>();
            roleType.add(giteeRepoPermission.getType());
            reviewExpert.setRoleType(roleType);
            processingData.put(giteeRepoPermission.getUserId(), reviewExpert);
        }
        return new ArrayList<>(processingData.values());
    }

    /**
     *
     * 查询当前用户角色信息
     * @param userId 用户id
     * @param projectName 社区名称
     * @return 角色信息
     */
    public List<GiteeRepoPermissionPO> queryUserInfo(String userId, String projectName) {
        // 社区名模糊匹配repoFullName
        Criteria criteria = new Criteria();
        criteria.and("repoFullName").regex(RegexUtils.escapeRegExp(projectName), "i");
        criteria.and("userId").is(userId);
        return mongoTemplate
            .find(new Query(criteria), GiteeRepoPermissionPO.class, CommonCollectionName.GITEE_REPOS);
    }
}
