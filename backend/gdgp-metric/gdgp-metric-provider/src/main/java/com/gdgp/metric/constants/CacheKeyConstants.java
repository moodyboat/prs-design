package com.gdgp.metric.constants;

/**
 * 缓存Key常量统一管理类
 * <p>
 * 避免缓存Key硬编码分散在各个Service中，便于统一管理和维护
 * <p>
 * 命名规范：
 * - 使用冒号(:)分隔层级
 * - 格式：{module}:{entity}:{action}:{param}
 * - 示例：metric:list:all, dim:field:table_code
 *
 * @author Claude Code
 * @since 2026-03-10
 */
public final class CacheKeyConstants {

    private CacheKeyConstants() {
        // 工具类不允许实例化
    }

    // ==================== 指标相关 ====================

    /**
     * 指标列表缓存
     */
    public static final String METRIC_LIST = "metric:list:";

    /**
     * 指标详情缓存
     */
    public static final String METRIC_DETAIL = "metric:detail:";

    /**
     * 指标SQL缓存
     */
    public static final String METRIC_SQL = "metric:sql:";

    /**
     * 指标脚本缓存
     */
    public static final String METRIC_SCRIPT = "metric:script:";

    /**
     * 指标计算结果缓存
     */
    public static final String METRIC_CALC_RESULT = "metric:calc:";

    // ==================== 维度相关 ====================

    /**
     * 维度字段映射缓存
     */
    public static final String DIM_FIELD_MAPPING = "dim:field:";

    /**
     * 维度表列表缓存
     */
    public static final String DIM_TABLE_LIST = "dim:table:";

    /**
     * 维度列表缓存（所有维度和属性）
     */
    public static final String DIM_LIST = "dim:all:";

    /**
     * 维度关系缓存
     */
    public static final String DIM_RELATION = "dim:relation:";

    /**
     * 维度脊柱SQL缓存
     */
    public static final String DIM_SPINE_SQL = "dim:spine:";

    // ==================== 事实表相关 ====================

    /**
     * 事实表字段映射缓存
     */
    public static final String FACT_FIELD_MAPPING = "fact:field:";

    /**
     * 事实表列表缓存
     */
    public static final String FACT_TABLE_LIST = "fact:table:";

    // ==================== 数据源相关 ====================

    /**
     * 数据源配置缓存
     */
    public static final String DATASOURCE_CONFIG = "datasource:config:";

    /**
     * 数据源表列表缓存
     */
    public static final String DATASOURCE_TABLES = "datasource:tables:";

    // ==================== 样式配置相关 ====================

    /**
     * 样式配置（所有）
     */
    public static final String STYLE_CONFIG_ALL = "style:all";

    /**
     * 样式配置分组
     */
    public static final String STYLE_CONFIG_GROUPS = "style:groups";

    /**
     * 样式配置CSS变量
     */
    public static final String STYLE_CONFIG_CSS_VARS = "style:css_vars";

    // ==================== 系统配置相关 ====================

    /**
     * 聚合函数配置缓存
     */
    public static final String AGG_FUNCTION_CONFIG = "config:agg:function";

    /**
     * 数据类型配置缓存
     */
    public static final String DATA_TYPE_CONFIG = "config:data:type";

    /**
     * 字段用途配置缓存
     */
    public static final String FIELD_USAGE_CONFIG = "config:field:usage";

    // ==================== 缓存过期时间常量（秒）====================

    /**
     * 短期缓存：5分钟
     */
    public static final int TTL_SHORT = 300;

    /**
     * 中期缓存：30分钟
     */
    public static final int TTL_MEDIUM = 1800;

    /**
     * 长期缓存：1小时
     */
    public static final int TTL_LONG = 3600;

    /**
     * 永久缓存：24小时
     */
    public static final int TTL_PERMANENT = 86400;

    /**
     * 构建带参数的缓存Key
     *
     * @param prefix 前缀（如METRIC_LIST）
     * @param params 参数
     * @return 完整的缓存Key
     */
    public static String buildKey(String prefix, Object... params) {
        if (params == null || params.length == 0) {
            return prefix;
        }
        StringBuilder key = new StringBuilder(prefix);
        for (Object param : params) {
            key.append(":").append(param);
        }
        return key.toString();
    }
}
