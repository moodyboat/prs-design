package com.gdgp.metric.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * 缓存配置类
 * 从application.yml读取缓存配置
 *
 * @author Claude Code
 * @since 2026-03-09
 */
@Component
@ConfigurationProperties(prefix = "cache")
@Data
public class CacheConfig {

    /**
     * 是否启用两级缓存
     */
    private boolean twoLevelEnabled = true;

    /**
     * L1本地缓存配置
     */
    private LocalCache localCache = new LocalCache();

    /**
     * L2 Redis缓存配置
     */
    private RedisCache redisCache = new RedisCache();

    /**
     * 缓存预热配置
     */
    private WarmUp warmUp = new WarmUp();

    /**
     * 缓存保护配置
     */
    private Protection protection = new Protection();

    @Data
    public static class LocalCache {
        /**
         * 最大缓存条目数
         */
        private long maximumSize = 10_000;

        /**
         * 写入后过期时间（秒）
         */
        private long expireAfterWriteSeconds = 300; // 5分钟

        /**
         * 访问后过期时间（秒）
         */
        private long expireAfterAccessSeconds = 600; // 10分钟

        /**
         * 初始容量
         */
        private int initialCapacity = 100;

        /**
         * 是否启用统计
         */
        private boolean recordStats = true;

        /**
         * 是否启用弱引用键
         */
        private boolean weakKeys = false;

        /**
         * 是否启用软引用值
         */
        private boolean softValues = false;
    }

    @Data
    public static class RedisCache {
        /**
         * 默认过期时间（秒）
         */
        private long defaultExpireSeconds = 1800; // 30分钟

        /**
         * 随机过期时间偏移（秒）防止缓存雪崩
         */
        private long randomExpireOffsetSeconds = 300; // 5分钟

        /**
         * 是否启用压缩
         */
        private boolean compressionEnabled = false;

        /**
         * 最大内存使用（MB）
         */
        private long maxMemoryMB = 500;

        /**
         * 驱逐策略
         */
        private String evictionPolicy = "allkeys-lru";
    }

    @Data
    public static class WarmUp {
        /**
         * 是否启用缓存预热
         */
        private boolean enabled = false;

        /**
         * 预热延迟（秒）
         */
        private long delaySeconds = 30;

        /**
         * 预热数据源类型
         */
        private String dataSource = "config"; // config, database

        /**
         * 预热数据量限制
         */
        private int maxItems = 1000;
    }

    @Data
    public static class Protection {
        /**
         * 是否启用缓存穿透保护（空值缓存）
         */
        private boolean cacheNullValue = true;

        /**
         * 空值缓存过期时间（秒）
         */
        private long nullValueExpireSeconds = 60; // 1分钟

        /**
         * 是否启用缓存雪崩保护（随机TTL）
         */
        private boolean randomTTL = true;

        /**
         * 是否启用布隆过滤器（防止缓存穿透）
         */
        private boolean bloomFilter = false;

        /**
         * BigKey监控阈值（KB）
         */
        private long bigKeyThresholdKB = 10;

        /**
         * BigKey监控告警阈值
         */
        private long bigKeyAlarmThresholdKB = 100;
    }

    /**
     * 获取L1缓存过期时间（TimeUnit）
     */
    public TimeUnit getLocalCacheExpireUnit() {
        return TimeUnit.SECONDS;
    }

    /**
     * 获取L1缓存过期时间（Duration）
     */
    public Duration getLocalCacheExpireDuration() {
        return Duration.ofSeconds(localCache.expireAfterWriteSeconds);
    }
}
