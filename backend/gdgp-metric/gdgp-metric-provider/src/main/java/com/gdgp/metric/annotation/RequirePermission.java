package com.gdgp.metric.annotation;

import java.lang.annotation.*;

/**
 * 权限验证注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequirePermission {

    /**
     * 需要的权限编码
     */
    String value();

    /**
     * 资源类型
     */
    String resource() default "";
}
