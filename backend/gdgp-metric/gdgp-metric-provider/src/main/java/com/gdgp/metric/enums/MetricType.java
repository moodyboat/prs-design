package com.gdgp.metric.enums;

/**
 * 指标类型枚举
 * <p>
 * 用于替换硬编码的指标类型字符串，提供类型安全和统一管理
 * </p>
 *
 * @author Claude Code
 * @since 2026-03-07
 */
public enum MetricType {

    /**
     * 基础指标（L0层）
     * 直接从事实表聚合计算得出
     */
    BASE("BASE", "基础指标"),

    /**
     * 复合指标（L1层）
     * 基于其他指标通过公式计算得出
     */
    COMPOUND("COMPOUND", "复合指标"),

    /**
     * 派生指标
     * 基于基础或复合指标的派生计算
     */
    DERIVED("DERIVED", "派生指标");

    private final String code;
    private final String description;

    MetricType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据代码获取枚举值
     *
     * @param code 指标类型代码
     * @return 对应的枚举值，如果不存在返回null
     */
    public static MetricType fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (MetricType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }

    /**
     * 验证指标类型代码是否有效
     *
     * @param code 指标类型代码
     * @return 如果有效返回true，否则返回false
     */
    public static boolean isValid(String code) {
        return fromCode(code) != null;
    }

    @Override
    public String toString() {
        return code;
    }
}
