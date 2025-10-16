package com.openlibing.platformrelease.common.aop.permissions;

import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewDao;
import com.openlibing.common.pojo.response.DataResult;
import lombok.extern.log4j.Log4j2;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.annotation.Resource;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;

/**
 * @author lzl
 * @version 1.0.0
 * @ClassName RequiresPermissionsAspect.java
 */
@Log4j2
@Aspect
@Component
public class RequiresPermissionsAspect {

    @Resource
    private ReleaseReviewDao releaseReviewDao;

    private static final DataResult<Void> USER_NOT_AUTHORIZED = DataResult.userNotAuthorized();

    @Pointcut("@annotation(com.openlibing.platformrelease.common.aop.permissions.RequiresPermissions)")
    public void RequiresPermissions() {
    }

    @Around("RequiresPermissions()")
    public Object RequiresPermissionsRequests(ProceedingJoinPoint joinPoint) throws Throwable {
        if (!(joinPoint.getSignature() instanceof MethodSignature)) {
            return joinPoint.proceed();
        }

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        RequiresPermissions requiresPermissions = AnnotationUtils.findAnnotation(method, RequiresPermissions.class);

        if (requiresPermissions == null) {
            return joinPoint.proceed();
        }

        // 获取方法参数名和参数值
        Parameter[] parameters = method.getParameters();
        Object[] args = joinPoint.getArgs();

        String userId = null;
        String projectId = null;

        // 遍历参数，根据 @RequestParam 注解匹配
        for (int i = 0; i < parameters.length; i++) {
            Parameter parameter = parameters[i];
            RequestParam requestParam = parameter.getAnnotation(RequestParam.class);
            if (requestParam != null) {
                String paramName = requestParam.value();
                if ("userId".equals(paramName)) {
                    if (args[i] instanceof String) {
                        userId = (String) args[i];
                    } else {
                        log.error("Expected String type for userId");
                    }
                } else if ("projectId".equals(paramName)) {
                    if (args[i] instanceof String) {
                        projectId = (String) args[i];
                    } else {
                        log.error("Expected String type for projectId");
                    }
                }
            }
        }

        Boolean isAdmin = releaseReviewDao.isAdmin(userId);
        if (isAdmin) {
            return joinPoint.proceed();
        }

        Boolean hasPermissions = releaseReviewDao.queryHasPermissions(userId, projectId, requiresPermissions.role());

        if (!hasPermissions) {
            return USER_NOT_AUTHORIZED;
        }

        return joinPoint.proceed();
    }

}
