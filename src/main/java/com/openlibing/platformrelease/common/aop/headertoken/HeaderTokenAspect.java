package com.openlibing.platformrelease.common.aop.headertoken;

import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
public class HeaderTokenAspect {


    @Pointcut("@annotation(com.openlibing.platformrelease.common.aop.headertoken.HeaderTokenApi)")
    public void pointcut() {
    }

    @Around(value = "pointcut()&&@annotation(headerTokenApi)")
    public Object pointcut(ProceedingJoinPoint point, HeaderTokenApi headerTokenApi) throws Throwable {
        // 使用 RequestContextHolder 获取当前请求
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return new MultiResponse()
                    .code(headerTokenApi.returnCode())
                    .message(headerTokenApi.returnMessage());
        }

        HttpServletRequest request = attributes.getRequest();
        String clientHeaderValue = request.getHeader(headerTokenApi.headerName());

        try {
            if (StringUtils.isBlank(clientHeaderValue) || !clientHeaderValue.equals("1")) {
                return new MultiResponse()
                        .code(headerTokenApi.returnCode())
                        .message(headerTokenApi.returnMessage());
            }
        } catch (Exception e) {
            return new MultiResponse()
                    .code(headerTokenApi.returnCode())
                    .message(headerTokenApi.returnMessage());
        }
        return point.proceed();
    }
}
