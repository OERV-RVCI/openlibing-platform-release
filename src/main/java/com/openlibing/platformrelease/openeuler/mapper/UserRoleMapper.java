package com.openlibing.platformrelease.openeuler.mapper;

import com.openlibing.platformrelease.openeuler.entity.po.GiteeRepoPermissionPO;
import com.openlibing.platformrelease.openeuler.entity.po.ReviewExpertsPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserRoleMapper {

    /**
     * 根据用户ID查询用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    List<GiteeRepoPermissionPO> queryUserInfoByUserId(@Param("userId") String userId);

    /**
     * 根据项目名称查询项目ID
     *
     * @param projectName 项目名称
     * @return 项目ID
     */
    String queryProjectIdByProjectName(@Param("projectName") String projectName);

    /**
     * 根据项目ID查询项目下的用户
     *
     * @param projectId 项目ID
     * @return 用户信息
     */
    List<ReviewExpertsPO> queryUserListByProjectId(@Param("projectId") String projectId);

    /**
     * 根据项目ID和用户ID查询用户角色
     *
     * @param projectId 项目ID
     * @param userId 用户ID
     * @return 用户角色
     */
    List<String> queryUserRoleListByProjectIdAndUserId(@Param("projectId") String projectId,
                                                       @Param("userId") String userId);

}