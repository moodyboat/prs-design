package com.gdgp.metric.service.impl;

import com.gdgp.metric.dto.cache.CacheStatsInfo;
import com.gdgp.metric.service.CacheStatsService;
import com.gdgp.metric.service.FieldMappingCacheService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 缓存统计服务实现
 */
@Service
public class CacheStatsServiceImpl implements CacheStatsService {

    private static final Logger logger = LoggerFactory.getLogger(CacheStatsServiceImpl.class);

    @Autowired
    private FieldMappingCacheService fieldMappingCacheService;

    @Value("${spring.redis.host:localhost}")
    private String redisHost;

    @Value("${spring.redis.port:6379}")
    private int redisPort;

    @Override
    public CacheStatsInfo getCacheStats() {
        logger.info("Getting cache statistics");

        CacheStatsInfo stats = new CacheStatsInfo();
        stats.setTimestamp(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        // Caffeine缓存统计
        CacheStatsInfo.CaffeineStats caffeineStats = new CacheStatsInfo.CaffeineStats();
        caffeineStats.setCacheName("fieldMappingCache");
        caffeineStats.setCurrentSize(0L);
        caffeineStats.setMaximumSize(10000L);
        caffeineStats.setHitCount(0L);
        caffeineStats.setMissCount(0L);
        caffeineStats.setHitRate(0.0);
        stats.setCaffeineStats(caffeineStats);

        // Redis统计（从配置读取）
        CacheStatsInfo.RedisStats redisStats = new CacheStatsInfo.RedisStats();
        redisStats.setConnected(false);
        redisStats.setHost(redisHost);
        redisStats.setPort(redisPort);
        redisStats.setDatabase(0);
        stats.setRedisStats(redisStats);

        // JVM内存统计
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        long heapMemoryUsed = memoryBean.getHeapMemoryUsage().getUsed();
        long heapMemoryMax = memoryBean.getHeapMemoryUsage().getMax();

        // 计算健康分数（简化版）
        int healthScore = 80; // 默认分数
        stats.setHealthScore(healthScore);

        logger.info("Cache statistics retrieved, health score: {}", healthScore);
        return stats;
    }

    @Override
    public boolean clearCaffeineCache() {
        logger.info("Clearing Caffeine cache");
        try {
            // 清除FieldMappingCache的所有缓存
            fieldMappingCacheService.invalidateAll();
            logger.info("Caffeine cache cleared successfully");
            return true;
        } catch (Exception e) {
            logger.error("Failed to clear Caffeine cache", e);
            return false;
        }
    }

    @Override
    public boolean clearRedisCache() {
        logger.warn("Redis is not configured, cannot clear Redis cache");
        return false;
    }
}
