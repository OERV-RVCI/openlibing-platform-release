package com.openlibing.platformrelease.common.aop.headertoken;

import java.lang.annotation.*;

@Target(value = ElementType.METHOD)
@Documented
@Retention(value = RetentionPolicy.RUNTIME)
public @interface HeaderTokenApi {

    /**
     * 前端请求头名称
     */
    String headerName() default "header-token";


    /**
     * 切面返回code
     */
    int returnCode() default 400;

    /**
     * 切面返回message
     */
    String returnMessage() default "访问受限";

}

