package com.openlibing.platformrelease.openeuler.operation;

import com.openlibing.platformrelease.openeuler.entity.po.GiteeRepoPermissionPO;
import com.openlibing.platformrelease.openeuler.entity.po.ReviewExpertsPO;
import com.openlibing.platformrelease.openeuler.mapper.UserRoleMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 码云相关
 */
@Component
public class GiteeRepoOperation {

    @Resource
    private UserRoleMapper userRoleMapper;

    /**
     * 通过userid查询用户信息
     *
     * @param userId 用户id
     * @return GiteeRepoVo
     */
    public List<GiteeRepoPermissionPO> findGiteeById(String userId) {
        return userRoleMapper.queryUserInfoByUserId(userId);
    }

    /**
     * 根据社区名评审专家
     *
     * @param projectName 社区名
     * @return List<ReviewExpertsPO> 社区下用户信息列表
     */
    public List<ReviewExpertsPO> queryReviewExperts(String projectName) {
        String projectId = userRoleMapper.queryProjectIdByProjectName(projectName);
        return userRoleMapper.queryUserListByProjectId(projectId);
    }

    /**
     * 查询当前用户角色信息
     *
     * @param userId 用户id
     * @param projectName 社区名称
     * @return 角色信息
     */
    public Set<String> queryUserInfo(String userId, String projectName) {
        Set<String> roles = new HashSet<>();

        // 获取所有相关角色
        List<String> rolesForUser = userRoleMapper.queryUserRoleListByProjectIdAndUserId(null, userId);
        if (rolesForUser.contains("admin")) {
            roles.add("version_manager");
        }

        // 获取指定 projectId 的角色列表
        String projectId = userRoleMapper.queryProjectIdByProjectName(projectName);
        List<String> rolesForProject = userRoleMapper.queryUserRoleListByProjectIdAndUserId(projectId, userId);
        if (!rolesForProject.isEmpty()) {
            roles.add("version_manager");
        }

        return roles;
    }
}
