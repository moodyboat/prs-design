package com.gdgp.metric.validation;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

/**
 * 表名格式校验器
 *
 * @author Claude Code
 * @since 2026-03-07
 */
public class TableNameValidator implements ConstraintValidator<TableName, String> {

    private static final Pattern PATTERN = Pattern.compile("^[a-zA-Z][a-zA-Z0-9_]*$");

    private int min = 1;
    private int max = 100;
    private boolean nullable = true;
    private String[] prefixes = new String[0];

    @Override
    public void initialize(TableName constraintAnnotation) {
        if (constraintAnnotation != null) {
            this.min = constraintAnnotation.min();
            this.max = constraintAnnotation.max();
            this.nullable = constraintAnnotation.nullable();
            this.prefixes = constraintAnnotation.prefix();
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
        if (!PATTERN.matcher(value).matches()) {
            return false;
        }

        // 检查前缀
        if (prefixes != null && prefixes.length > 0) {
            boolean hasValidPrefix = false;
            for (String prefix : prefixes) {
                if (value.startsWith(prefix)) {
                    hasValidPrefix = true;
                    break;
                }
            }
            if (!hasValidPrefix) {
                return false;
            }
        }

        return true;
    }
}
