package com.openlibing.platformrelease.common.aop.permissions;

import java.lang.annotation.*;

/**
 * @author lzl
 * @version 1.0.0
 * @ClassName RequiresPermissions.java
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresPermissions {

    // 角色名称
    String role() default "";

}
