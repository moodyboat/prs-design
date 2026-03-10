package com.gdgp.metric.service.impl;

import com.gdgp.metric.util.TwoLevelCacheManager;
import com.github.benmanes.caffeine.cache.stats.CacheStats;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 缓存监控服务
 * <p>
 * 监控缓存命中率、响应时间、容量使用等指标
 * 提供缓存性能分析和告警功能
 *
 * @author Claude Code
 * @since 2026-03-09
 */
@Service
public class CacheMonitorService {

    private static final Logger log = LoggerFactory.getLogger(CacheMonitorService.class);

    @Autowired
    private TwoLevelCacheManager cacheManager;

    /**
     * 缓存访问计数器
     */
    private final Map<String, AtomicLong> accessCounters = new ConcurrentHashMap<>();

    /**
     * 缓存命中计数器
     */
    private final Map<String, AtomicLong> hitCounters = new ConcurrentHashMap<>();

    /**
     * 缓存未命中计数器
     */
    private final Map<String, AtomicLong> missCounters = new ConcurrentHashMap<>();

    /**
     * 缓存响应时间统计（毫秒）
     */
    private final Map<String, AtomicLong> responseTimeTotal = new ConcurrentHashMap<>();
    private final Map<String, AtomicLong> responseTimeCount = new ConcurrentHashMap<>();

    /**
     * 缓存大小监控
     */
    private final Map<String, AtomicLong> cacheSize = new ConcurrentHashMap<>();

    /**
     * 最后统计时间
     */
    private volatile LocalDateTime lastStatsTime;

    /**
     * 记录缓存访问
     *
     * @param cacheName 缓存名称（如：fieldMapping, metricList）
     * @param hit       是否命中
     * @param responseTime 响应时间（毫秒）
     */
    public void recordAccess(String cacheName, boolean hit, long responseTime) {
        // 累加计数器
        accessCounters.computeIfAbsent(cacheName, k -> new AtomicLong(0)).incrementAndGet();
        if (hit) {
            hitCounters.computeIfAbsent(cacheName, k -> new AtomicLong(0)).incrementAndGet();
        } else {
            missCounters.computeIfAbsent(cacheName, k -> new AtomicLong(0)).incrementAndGet();
        }

        // 累加响应时间
        responseTimeTotal.computeIfAbsent(cacheName, k -> new AtomicLong(0)).addAndGet(responseTime);
        responseTimeCount.computeIfAbsent(cacheName, k -> new AtomicLong(0)).incrementAndGet();

        // 记录日志
        log.debug("[CacheMonitor] 缓存访问: cache={}, hit={}, time={}ms", cacheName, hit, responseTime);
    }

    /**
     * 记录缓存大小
     *
     * @param cacheName 缓存名称
     * @param size      缓存大小
     */
    public void recordCacheSize(String cacheName, long size) {
        cacheSize.put(cacheName, new AtomicLong(size));
    }

    /**
     * 获取缓存统计信息
     *
     * @param cacheName 缓存名称
     * @return 统计信息Map
     */
    public Map<String, Object> getCacheStats(String cacheName) {
        Map<String, Object> stats = new HashMap<>();

        // 访问统计
        long accessCount = accessCounters.getOrDefault(cacheName, new AtomicLong(0)).get();
        long hitCount = hitCounters.getOrDefault(cacheName, new AtomicLong(0)).get();
        long missCount = missCounters.getOrDefault(cacheName, new AtomicLong(0)).get();
        double hitRate = accessCount > 0 ? (double) hitCount / accessCount * 100 : 0.0;

        stats.put("cacheName", cacheName);
        stats.put("accessCount", accessCount);
        stats.put("hitCount", hitCount);
        stats.put("missCount", missCount);
        stats.put("hitRate", String.format("%.2f%%", hitRate));
        stats.put("missRate", String.format("%.2f%%", 100 - hitRate));

        // 响应时间统计
        long totalTime = responseTimeTotal.getOrDefault(cacheName, new AtomicLong(0)).get();
        long count = responseTimeCount.getOrDefault(cacheName, new AtomicLong(0)).get();
        double avgResponseTime = count > 0 ? (double) totalTime / count : 0.0;

        stats.put("avgResponseTime", String.format("%.2fms", avgResponseTime));
        stats.put("totalResponseTime", String.format("%.2fms", (double) totalTime));
        stats.put("requestCount", count);

        // 大小统计
        long size = cacheSize.getOrDefault(cacheName, new AtomicLong(0)).get();
        stats.put("size", size);
        stats.put("sizeKB", String.format("%.2fKB", size / 1024.0));

        stats.put("lastUpdateTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        return stats;
    }

    /**
     * 获取所有缓存统计
     *
     * @return 统计信息Map
     */
    public Map<String, Map<String, Object>> getAllCacheStats() {
        Map<String, Map<String, Object>> allStats = new HashMap<>();

        // 收集所有缓存名称
        accessCounters.keySet().forEach(cacheName -> {
            allStats.put(cacheName, getCacheStats(cacheName));
        });

        // 添加L1缓存统计
        CacheStats l1Stats = cacheManager.getLocalCache().stats();
        Map<String, Object> l1StatsMap = new HashMap<>();
        l1StatsMap.put("hitCount", l1Stats.hitCount());
        l1StatsMap.put("missCount", l1Stats.missCount());
        l1StatsMap.put("hitRate", String.format("%.2f%%", calculateHitRate(l1Stats)));
        l1StatsMap.put("loadSuccessCount", l1Stats.loadSuccessCount());
        l1StatsMap.put("loadFailureCount", l1Stats.loadFailureCount());
        l1StatsMap.put("evictionCount", l1Stats.evictionCount());
        l1StatsMap.put("totalRequestCount", l1Stats.requestCount());
        allStats.put("L1_Caffeine", l1StatsMap);

        return allStats;
    }

    /**
     * 定时打印缓存统计（每5分钟）
     */
    @Scheduled(fixedRate = 300000) // 5分钟
    public void printStatsScheduled() {
        try {
            Map<String, Map<String, Object>> stats = getAllCacheStats();
            log.info("╔══════════════════════════════════════════════════╗");
            log.info("║          缓存性能统计报告                              ║");
            log.info("╚══════════════════════════════════════════════════╝");
            log.info(cacheManager.getStats());
            log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

            stats.forEach((cacheName, cacheStats) -> {
                log.info("📊 缓存: {}", cacheName);
                log.info("   访问次数: {}", cacheStats.get("accessCount"));
                log.info("   命中率: {}", cacheStats.get("hitRate"));
                log.info("   平均响应: {}", cacheStats.get("avgResponseTime"));
                log.info("   缓存大小: {}", cacheStats.get("size"));
            });

            lastStatsTime = LocalDateTime.now();
        } catch (Exception e) {
            log.error("打印缓存统计失败: {}", e.getMessage());
        }
    }

    /**
     * 检查缓存健康状态
     *
     * @param cacheName 缓存名称
     * @return 健康状态
     */
    public Map<String, Object> checkHealth(String cacheName) {
        Map<String, Object> health = new HashMap<>();

        Map<String, Object> stats = getCacheStats(cacheName);
        String hitRateStr = (String) stats.get("hitRate");
        double hitRate = Double.parseDouble(hitRateStr.replace("%", ""));

        // 评估缓存健康状态
        if (hitRate >= 80) {
            health.put("status", "HEALTHY");
            health.put("message", "缓存命中率优秀");
        } else if (hitRate >= 50) {
            health.put("status", "WARNING");
            health.put("message", "缓存命中率一般，建议优化");
        } else {
            health.put("status", "CRITICAL");
            health.put("message", "缓存命中率过低，需要优化");
        }

        health.put("cacheName", cacheName);
        health.put("hitRate", hitRateStr);
        health.put("recommendations", getRecommendations(hitRate));

        return health;
    }

    /**
     * 获取优化建议
     */
    private String[] getRecommendations(double hitRate) {
        if (hitRate < 50) {
            return new String[]{
                    "建议增加L1缓存容量",
                    "检查缓存失效策略是否合理",
                    "考虑启用缓存预热"
            };
        } else if (hitRate < 80) {
            return new String[]{
                    "建议优化缓存失效时间",
                    "检查热点数据是否被缓存"
            };
        } else {
            return new String[]{
                    "缓存性能良好，保持当前配置"
            };
        }
    }

    /**
     * 重置统计计数器
     */
    public void resetStats(String cacheName) {
        if (cacheName == null || cacheName.isEmpty()) {
            // 重置所有统计
            accessCounters.clear();
            hitCounters.clear();
            missCounters.clear();
            responseTimeTotal.clear();
            responseTimeCount.clear();
            cacheSize.clear();
            log.info("[CacheMonitor] 所有统计已重置");
        } else {
            // 重置指定缓存的统计
            accessCounters.remove(cacheName);
            hitCounters.remove(cacheName);
            missCounters.remove(cacheName);
            responseTimeTotal.remove(cacheName);
            responseTimeCount.remove(cacheName);
            cacheSize.remove(cacheName);
            log.info("[CacheMonitor] 缓存统计已重置: {}", cacheName);
        }
    }

    /**
     * 计算命中率
     */
    private double calculateHitRate(CacheStats stats) {
        long requests = stats.requestCount();
        if (requests == 0) return 0.0;
        return (double) stats.hitCount() / requests * 100;
    }
}
