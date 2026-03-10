package com.gdgp.metric.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 指标系统统一配置类
 * 使用 @ConfigurationProperties 从 application.yml 读取配置
 *
 * 功能：
 * - 消除硬编码
 * - 支持环境特定配置（dev/test/prod）
 * - 配置热更新
 *
 * 使用方式：
 * 在 application.yml 中配置：
 * metric:
 *   config:
 *     date-field:
 *       priority: [balance_date, biz_date, ...]
 *     cache:
 *       ttl: 30
 *       time-unit: MINUTES
 *       max-size: 1000
 */
@Component
@ConfigurationProperties(prefix = "metric.config")
public class MetricConfig {

    /**
     * 日期字段配置
     */
    private DateFieldConfig dateField = new DateFieldConfig();

    /**
     * 缓存配置
     */
    private CacheConfig cache = new CacheConfig();

    /**
     * 用户配置
     */
    private UserConfig user = new UserConfig();

    /**
     * 数据源配置
     */
    private DataSourceConfig dataSource = new DataSourceConfig();

    // ========== Getters and Setters (手动添加，确保编译通过) ==========

    public DateFieldConfig getDateField() {
        return dateField;
    }

    public void setDateField(DateFieldConfig dateField) {
        this.dateField = dateField;
    }

    public CacheConfig getCache() {
        return cache;
    }

    public void setCache(CacheConfig cache) {
        this.cache = cache;
    }

    public UserConfig getUser() {
        return user;
    }

    public void setUser(UserConfig user) {
        this.user = user;
    }

    public DataSourceConfig getDataSource() {
        return dataSource;
    }

    public void setDataSource(DataSourceConfig dataSource) {
        this.dataSource = dataSource;
    }

    @Data
    public static class DateFieldConfig {
        /**
         * 日期字段优先级列表
         * 从高到低优先级匹配
         */
        private List<String> priority = new ArrayList<>();

        public DateFieldConfig() {
            // 默认优先级
            priority.add("balance_date");
            priority.add("biz_date");
            priority.add("trans_date");
            priority.add("data_date");
            priority.add("etl_date");
            priority.add("date");
        }

        // ========== Getters and Setters ==========

        public List<String> getPriority() {
            return priority;
        }

        public void setPriority(List<String> priority) {
            this.priority = priority;
        }
    }

    @Data
    public static class CacheConfig {
        /**
         * 缓存过期时间（默认 30 分钟）
         */
        private Long ttl = 30L;

        /**
         * 时间单位（默认 MINUTES）
         */
        private String timeUnit = "MINUTES";

        /**
         * 缓存最大数量（默认 1000）
         */
        private Integer maxSize = 1000;
    }

    @Data
    public static class UserConfig {
        /**
         * 默认用户名（当无法从上下文获取时使用）
         */
        private String defaultUsername = "system";
    }

    @Data
    public static class DataSourceConfig {
        /**
         * 默认数据源主机
         * 从 application.yml 读取：metric.config.data-source.host
         * 默认值：localhost（可通过环境变量 METRIC_DS_HOST 覆盖）
         */
        private String host;  // 移除硬编码，使用配置文件

        /**
         * 默认数据源端口
         */
        private Integer port = 3306;

        /**
         * 默认数据库名称
         */
        private String database = "ads";
    }
}
