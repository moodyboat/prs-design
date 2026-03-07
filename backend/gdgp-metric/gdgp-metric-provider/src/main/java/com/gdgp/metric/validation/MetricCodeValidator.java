package com.gdgp.metric.validation;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

/**
 * 指标编码格式校验器
 *
 * @author Claude Code
 * @since 2026-03-07
 */
public class MetricCodeValidator implements ConstraintValidator<MetricCode, String> {

    private static final Pattern PATTERN = Pattern.compile("^[a-zA-Z][a-zA-Z0-9_]*$");

    private int min = 1;
    private int max = 100;
    private boolean nullable = true;

    @Override
    public void initialize(MetricCode constraintAnnotation) {
        if (constraintAnnotation != null) {
            this.min = constraintAnnotation.min();
            this.max = constraintAnnotation.max();
            this.nullable = constraintAnnotation.nullable();
        }
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // 如果允许为null且值为null，则通过校验
        if (nullable && value == null) {
            return true;
        }

        // 如果不允许为null但值为null，则校验失败
        if (value == null) {
            return false;
        }

        // 检查长度
        if (value.length() < min || value.length() > max) {
            return false;
        }

        // 检查格式
        return PATTERN.matcher(value).matches();
    }
}
