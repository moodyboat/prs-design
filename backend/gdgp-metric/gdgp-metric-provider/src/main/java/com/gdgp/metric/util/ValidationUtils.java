package com.gdgp.metric.util;

import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 通用验证工具类
 * <p>
 * 提供常用的数据验证方法，避免重复编写验证逻辑
 * 支持链式调用和自定义异常消息
 *
 * @author Claude Code
 * @since 2026-03-10
 */
public class ValidationUtils {

    private ValidationUtils() {
        // 工具类，禁止实例化
    }

    // ========== 字符串验证 ==========

    /**
     * 验证字符串不为空（null或空字符串）
     *
     * @param value   待验证值
     * @param fieldName 字段名称（用于错误消息）
     * @throws IllegalArgumentException 验证失败时抛出
     */
    public static void notEmpty(String value, String fieldName) {
        if (!StringUtils.hasText(value)) {
            throw new IllegalArgumentException(fieldName + "不能为空");
        }
    }

    /**
     * 验证字符串长度
     */
    public static void length(String value, int min, int max, String fieldName) {
        if (value != null && (value.length() < min || value.length() > max)) {
            throw new IllegalArgumentException(fieldName + "长度必须在" + min + "到" + max + "之间");
        }
    }

    /**
     * 验证字符串最大长度
     */
    public static void maxLength(String value, int max, String fieldName) {
        if (value != null && value.length() > max) {
            throw new IllegalArgumentException(fieldName + "长度不能超过" + max);
        }
    }

    // ========== 数字验证 ==========

    /**
     * 验证数字不为null
     */
    public static void notNull(Number value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + "不能为空");
        }
    }

    /**
     * 验证数字范围（闭区间）
     */
    public static void range(Number value, Number min, Number max, String fieldName) {
        if (value != null) {
            double doubleValue = value.doubleValue();
            if (doubleValue < min.doubleValue() || doubleValue > max.doubleValue()) {
                throw new IllegalArgumentException(fieldName + "必须在" + min + "到" + max + "之间");
            }
        }
    }

    /**
     * 验证数字大于最小值
     */
    public static void min(Number value, Number min, String fieldName) {
        if (value != null && value.doubleValue() < min.doubleValue()) {
            throw new IllegalArgumentException(fieldName + "必须大于等于" + min);
        }
    }

    /**
     * 验证数字小于最大值
     */
    public static void max(Number value, Number max, String fieldName) {
        if (value != null && value.doubleValue() > max.doubleValue()) {
            throw new IllegalArgumentException(fieldName + "必须小于等于" + max);
        }
    }

    /**
     * 验证正整数
     */
    public static void positive(Number value, String fieldName) {
        if (value != null && value.longValue() <= 0) {
            throw new IllegalArgumentException(fieldName + "必须是正整数");
        }
    }

    /**
     * 验证非负整数
     */
    public static void nonNegative(Number value, String fieldName) {
        if (value != null && value.longValue() < 0) {
            throw new IllegalArgumentException(fieldName + "必须是非负整数");
        }
    }

    // ========== 集合验证 ==========

    /**
     * 验证集合不为空
     */
    public static void notEmpty(Collection<?> collection, String fieldName) {
        if (collection == null || collection.isEmpty()) {
            throw new IllegalArgumentException(fieldName + "不能为空");
        }
    }

    /**
     * 验证集合大小
     */
    public static void size(Collection<?> collection, int min, int max, String fieldName) {
        if (collection != null && (collection.size() < min || collection.size() > max)) {
            throw new IllegalArgumentException(fieldName + "大小必须在" + min + "到" + max + "之间");
        }
    }

    /**
     * 验证Map不为空
     */
    public static void notEmpty(Map<?, ?> map, String fieldName) {
        if (map == null || map.isEmpty()) {
            throw new IllegalArgumentException(fieldName + "不能为空");
        }
    }

    // ========== 对象验证 ==========

    /**
     * 验证对象不为null
     */
    public static void notNull(Object value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + "不能为空");
        }
    }

    // ========== 条件验证 ==========

    /**
     * 条件验证：当条件为真时验证
     */
    public static void validateIf(boolean condition, Runnable validation) {
        if (condition) {
            validation.run();
        }
    }

    /**
     * 条件验证：当条件为真时验证，支持自定义异常消息
     */
    public static void validateIf(boolean condition, String errorMessage) {
        if (condition) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    /**
     * 条件验证：使用Supplier提供错误消息（延迟计算）
     */
    public static void validateIf(boolean condition, Supplier<String> errorMessageSupplier) {
        if (condition) {
            throw new IllegalArgumentException(errorMessageSupplier.get());
        }
    }

    // ========== 断言方法（返回boolean，不抛异常） ==========

    /**
     * 检查字符串是否为空（不抛异常）
     */
    public static boolean isEmpty(String value) {
        return !StringUtils.hasText(value);
    }

    /**
     * 检查集合是否为空（不抛异常）
     */
    public static boolean isEmpty(Collection<?> collection) {
        return collection == null || collection.isEmpty();
    }

    /**
     * 检查对象是否为null（不抛异常）
     */
    public static boolean isNull(Object value) {
        return value == null;
    }

    /**
     * 检查数字是否为正数（不抛异常）
     */
    public static boolean isPositive(Number value) {
        return value != null && value.longValue() > 0;
    }

    /**
     * 检查数字是否在范围内（不抛异常）
     */
    public static boolean isInRange(Number value, Number min, Number max) {
        if (value == null) {
            return false;
        }
        double doubleValue = value.doubleValue();
        return doubleValue >= min.doubleValue() && doubleValue <= max.doubleValue();
    }

    // ========== 业务验证辅助方法 ==========

    /**
     * 验证指标编码格式
     * 规则：大写字母、数字、下划线，2-50字符
     */
    public static void isValidMetricCode(String metricCode) {
        notEmpty(metricCode, "指标编码");
        if (!metricCode.matches("^[A-Z0-9_]{2,50}$")) {
            throw new IllegalArgumentException("指标编码格式不正确，应为2-50位大写字母、数字或下划线");
        }
    }

    /**
     * 验证表编码格式
     * 规则：小写字母、数字、下划线，2-50字符，以字母开头
     */
    public static void isValidTableCode(String tableCode) {
        notEmpty(tableCode, "表编码");
        if (!tableCode.matches("^[a-z][a-z0-9_]{1,49}$")) {
            throw new IllegalArgumentException("表编码格式不正确，应为2-50位小写字母、数字或下划线，且以字母开头");
        }
    }

    /**
     * 验证字段编码格式
     */
    public static void isValidFieldCode(String fieldCode) {
        notEmpty(fieldCode, "字段编码");
        if (!fieldCode.matches("^[a-z][a-z0-9_]{1,49}$")) {
            throw new IllegalArgumentException("字段编码格式不正确，应为2-50位小写字母、数字或下划线，且以字母开头");
        }
    }

    /**
     * 验证层级编号（0-9）
     */
    public static void isValidMetricLevel(Integer level) {
        if (level == null || level < 0 || level > 9) {
            throw new IllegalArgumentException("指标层级必须在0-9之间");
        }
    }

    /**
     * 验证日期字符串格式（YYYY-MM-DD）
     */
    public static void isValidDateString(String dateString) {
        notEmpty(dateString, "日期");
        if (!dateString.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            throw new IllegalArgumentException("日期格式不正确，应为YYYY-MM-DD");
        }
    }

    /**
     * 验证JSON字符串格式
     */
    public static void isValidJson(String jsonString) {
        notEmpty(jsonString, "JSON字符串");
        if (!jsonString.trim().startsWith("{") && !jsonString.trim().startsWith("[")) {
            throw new IllegalArgumentException("JSON格式不正确");
        }
    }
}
