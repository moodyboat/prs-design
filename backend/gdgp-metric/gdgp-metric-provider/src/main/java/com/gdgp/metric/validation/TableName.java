package com.gdgp.metric.validation;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

/**
 * 表名格式校验注解
 * <p>
 * 规则：
 * 1. 必须以字母开头
 * 2. 只能包含字母、数字、下划线
 * 3. 长度2-50字符
 * 4. 建议使用表前缀（如dim_, fact_, metric_等）
 * </p>
 *
 * @author Claude Code
 * @since 2026-03-07
 */
@Documented
@Constraint(validatedBy = TableNameValidator.class)
@Target({ElementType.METHOD, ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface TableName {

    String message() default "表名格式不正确，必须以字母开头，只能包含字母、数字、下划线";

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

    /**
     * 必须的前缀（可选）
     */
    String[] prefix() default {};
}
