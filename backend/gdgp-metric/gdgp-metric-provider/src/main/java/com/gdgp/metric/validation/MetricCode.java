package com.gdgp.metric.validation;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

/**
 * 指标编码格式校验注解
 * <p>
 * 规则：必须以字母开头，只能包含字母、数字、下划线，长度2-50字符
 * </p>
 *
 * @author Claude Code
 * @since 2026-03-07
 */
@Documented
@Constraint(validatedBy = MetricCodeValidator.class)
@Target({ElementType.METHOD, ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface MetricCode {

    String message() default "指标编码格式不正确";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    /**
     * 是否允许为空
     */
    boolean nullable() default false;

    /**
     * 最小长度
     */
    int min() default 2;

    /**
     * 最大长度
     */
    int max() default 50;
}
