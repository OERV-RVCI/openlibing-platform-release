package com.openlibing.platformrelease.common.utils;

import com.alibaba.fastjson2.JSONObject;
import com.openlibing.platformrelease.business.entity.decision.ProjectCommonAccountInfoEntity;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewDao;
import com.openlibing.platformrelease.openeuler.enums.SundryConstantName;
import com.openlibing.platformrelease.openeuler.mapper.UserRoleMapper;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


/**
 *  Git平台工具类
 *
 * @author lzl
 * @since 2025/10/23 17:04
 */
@Component
public class GitPlatformUtil {

    private static GitPlatformUtil gitPlatformUtil;

    @Resource
    private ReleaseReviewDao releaseReviewDao;
    @Resource
    private UserRoleMapper userRoleMapper;

    @Value("${git.platform.address}")
    private String gitPlatformAddress;

    @Value("${public.network.address}")
    private String publicNetworkAddress;

    private static volatile String staticGitPlatformAddress;
    private static volatile String staticPublicNetworkAddress;

    @PostConstruct
    public void init() {
        gitPlatformUtil = this;
        staticGitPlatformAddress = this.gitPlatformAddress;
        staticPublicNetworkAddress = this.publicNetworkAddress;
    }

    /**
     * 获取项目代码托管平台token
     *
     * @param projectId 项目id
     * @param projectName 项目名称
     * @param gitPlatform 项目代码托管平台
     * @return 项目代码托管平台token
     */
    public static String getGitPlatformToken(String projectId, String projectName, String gitPlatform) {
        if (StringUtils.isBlank(gitPlatform) || (StringUtils.isBlank(projectId) && StringUtils.isBlank(projectName))) {
            return null;
        }

        if (StringUtils.isNotBlank(projectName)) {
            projectId = gitPlatformUtil.userRoleMapper.queryProjectIdByProjectName(projectName);
        }

        ProjectCommonAccountInfoEntity projectCommonAccountInfoEntity = gitPlatformUtil.releaseReviewDao.queryProjectCommonAccountInfoEntity(projectId);

        if (projectCommonAccountInfoEntity != null) {
            String token = null;
            if (gitPlatform.contains(SundryConstantName.GITEE_KEY)) {
                token = SecurityManagerUtil.decrypt(projectCommonAccountInfoEntity.getGiteeToken());
            } else if (gitPlatform.contains(SundryConstantName.GITCODE_KEY)) {
                token = SecurityManagerUtil.decrypt(projectCommonAccountInfoEntity.getGitcodeToken());
            }
            return token;
        }
        return null;
    }

    /**
     * 获取项目代码托管平台地址
     *
     * @param gitPlatform 项目代码托管平台
     * @return 项目代码托管平台地址
     */
    public static String getGitPlatformAddress(String gitPlatform) {
        if (StringUtils.isBlank(gitPlatform)) {
            return null;
        }

        JSONObject jsonObject = JSONObject.parseObject(staticGitPlatformAddress);
        return jsonObject != null ? jsonObject.getString(gitPlatform) : null;
    }

    /**
     * 获取公网地址
     *
     * @return String 公网地址
     */
    public static String getPublicNetworkAddress(String key) {
        if (StringUtils.isBlank(key)) {
            return null;
        }

        JSONObject jsonObject = JSONObject.parseObject(staticPublicNetworkAddress);
        return jsonObject != null ? jsonObject.getString(key) : null;
    }
}
