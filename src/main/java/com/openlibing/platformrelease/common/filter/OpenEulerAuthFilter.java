package com.openlibing.platformrelease.common.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.platformrelease.openeuler.mapper.UserRoleMapper;
import jakarta.annotation.Resource;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * @description: openEuler权限过滤器
 */
@Component
public class OpenEulerAuthFilter implements Filter {

    @Resource
    private UserRoleMapper userRoleMapper;

    private static final List<String> PROTECTED_PATHS = Arrays.asList(
            "/publish/ltsBaseInfo/",
            "/publish/ltsConfig/",
            "/publish/ltsReviewItem/",
            "/publish/ltsRound/",
            "/publish/ltsSafeScan/",
            "/publish/manyframeworkrelease/",
            "/publish/jenkins/",
            "/publish/platformBoard/",
            "/publish/platformRelease/",
            "/publish/review/",
            "/publish/releaseConfiguration/"
    );

    private static final DataResult<Void> USER_NOT_AUTHORIZED = DataResult.userNotAuthorized();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String requestURI = httpRequest.getRequestURI();

        if (shouldIntercept(requestURI) && !checkPermission(httpRequest)) {
            returnUnauthorizedResponse(httpResponse);
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean shouldIntercept(String requestURI) {
        return PROTECTED_PATHS.stream().anyMatch(requestURI::startsWith);
    }

    // 权限校验逻辑
    private boolean checkPermission(HttpServletRequest request) {
        String userId = request.getParameter("userId");

        if (userId == null || userId.trim().isEmpty()) {
            return false;
        }

        try {
            // 获取用户所有角色
            List<String> userRoles = userRoleMapper.queryUserRoleListByProjectIdAndUserId(null, userId);
            if (userRoles.contains("admin")) {
                return true;
            }
            // 获取openEuler项目的projectId
            String projectId = userRoleMapper.queryProjectIdByProjectName("openEuler");
            // 如果项目存在且用户在该项目中有角色，则授权
            if (projectId != null && !projectId.isEmpty()) {
                List<String> projectRoles = userRoleMapper.queryUserRoleListByProjectIdAndUserId(projectId, userId);
                return !projectRoles.isEmpty();
            }

            return false;
        } catch (Exception e) {
            return false;
        }
    }

    private void returnUnauthorizedResponse(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        // 使用 ObjectMapper 序列化对象
        ObjectMapper objectMapper = new ObjectMapper();
        String jsonResponse = objectMapper.writeValueAsString(USER_NOT_AUTHORIZED);
        response.getWriter().write(jsonResponse);
        response.getWriter().flush();
    }
}
