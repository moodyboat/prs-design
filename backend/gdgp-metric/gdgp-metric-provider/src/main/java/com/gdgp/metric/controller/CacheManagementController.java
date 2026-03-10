package com.gdgp.metric.controller;

import com.gdgp.metric.common.Result;
import com.gdgp.metric.service.impl.CacheWarmUpService;
import com.gdgp.metric.service.impl.CacheMonitorService;
import com.gdgp.metric.util.TwoLevelCacheManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 缓存管理API Controller
 * <p>
 * 提供缓存统计、监控、预热、清理等管理接口
 *
 * @author Claude Code
 * @since 2026-03-09
 */
@RestController
@RequestMapping("/v1/cache")
public class CacheManagementController {

    private static final Logger log = LoggerFactory.getLogger(CacheManagementController.class);

    @Autowired
    private TwoLevelCacheManager cacheManager;

    @Autowired
    private CacheMonitorService cacheMonitorService;

    @Autowired
    private CacheWarmUpService cacheWarmUpService;

    /**
     * 获取所有缓存统计
     */
    @GetMapping("/stats")
    public Result<Map<String, Map<String, Object>>> getAllCacheStats() {
        try {
            Map<String, Map<String, Object>> stats = cacheMonitorService.getAllCacheStats();
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取缓存统计失败", e);
            return Result.error("获取缓存统计失败: " + e.getMessage());
        }
    }

    /**
     * 获取指定缓存统计
     */
    @GetMapping("/stats/{cacheName}")
    public Result<Map<String, Object>> getCacheStats(@PathVariable String cacheName) {
        try {
            Map<String, Object> stats = cacheMonitorService.getCacheStats(cacheName);
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取缓存统计失败: cacheName={}", cacheName, e);
            return Result.error("获取缓存统计失败: " + e.getMessage());
        }
    }

    /**
     * 获取缓存健康状态
     */
    @GetMapping("/health/{cacheName}")
    public Result<Map<String, Object>> checkHealth(@PathVariable String cacheName) {
        try {
            Map<String, Object> health = cacheMonitorService.checkHealth(cacheName);
            return Result.success(health);
        } catch (Exception e) {
            log.error("检查缓存健康状态失败: cacheName={}", cacheName, e);
            return Result.error("检查缓存健康状态失败: " + e.getMessage());
        }
    }

    /**
     * 获取L1缓存统计
     */
    @GetMapping("/stats/l1")
    public Result<String> getL1Stats() {
        try {
            String stats = cacheManager.getStats();
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取L1缓存统计失败", e);
            return Result.error("获取L1缓存统计失败: " + e.getMessage());
        }
    }

    /**
     * 清除指定缓存
     */
    @DeleteMapping("/clear/{cacheName}")
    public Result<String> clearCache(@PathVariable String cacheName) {
        try {
            cacheManager.delete(cacheName);
            cacheMonitorService.resetStats(cacheName);
            log.info("[CacheAPI] 缓存已清除: {}", cacheName);
            return Result.success("缓存清除成功: " + cacheName);
        } catch (Exception e) {
            log.error("清除缓存失败: cacheName={}", cacheName, e);
            return Result.error("清除缓存失败: " + e.getMessage());
        }
    }

    /**
     * 清除所有L1缓存
     */
    @DeleteMapping("/clear/l1")
    public Result<String> clearL1Cache() {
        try {
            cacheManager.clear();
            cacheMonitorService.resetStats(null);
            log.info("[CacheAPI] L1缓存已清空");
            return Result.success("L1缓存清空成功");
        } catch (Exception e) {
            log.error("清空L1缓存失败", e);
            return Result.error("清空L1缓存失败: " + e.getMessage());
        }
    }

    /**
     * 按前缀清除L2缓存
     */
    @DeleteMapping("/clear/l2/{prefix}")
    public Result<String> clearL2CacheByPrefix(@PathVariable String prefix) {
        try {
            cacheManager.deleteByPrefix(prefix);
            log.info("[CacheAPI] L2缓存已清除: prefix={}", prefix);
            return Result.success("L2缓存清除成功: prefix=" + prefix);
        } catch (Exception e) {
            log.error("清除L2缓存失败: prefix={}", prefix, e);
            return Result.error("清除L2缓存失败: " + e.getMessage());
        }
    }

    /**
     * 触发缓存预热
     */
    @PostMapping("/warmup")
    public Result<String> triggerWarmUp() {
        try {
            cacheWarmUpService.triggerWarmUp();
            return Result.success("缓存预热已触发");
        } catch (Exception e) {
            log.error("触发缓存预热失败", e);
            return Result.error("触发缓存预热失败: " + e.getMessage());
        }
    }

    /**
     * 重置缓存统计
     */
    @PostMapping("/stats/reset")
    public Result<String> resetStats(@RequestParam(required = false) String cacheName) {
        try {
            cacheMonitorService.resetStats(cacheName);
            String message = cacheName == null ? "所有统计已重置" : "缓存统计已重置: " + cacheName;
            log.info("[CacheAPI] {}", message);
            return Result.success(message);
        } catch (Exception e) {
            log.error("重置缓存统计失败: cacheName={}", cacheName, e);
            return Result.error("重置缓存统计失败: " + e.getMessage());
        }
    }

    /**
     * 测试缓存性能
     */
    @GetMapping("/test")
    public Result<Map<String, Object>> testCachePerformance() {
        try {
            // 模拟1000次缓存访问
            int accessCount = 1000;
            long startTime = System.currentTimeMillis();

            for (int i = 0; i < accessCount; i++) {
                cacheManager.get("test_key_" + i, k -> "test_value_" + k);
            }

            long totalTime = System.currentTimeMillis() - startTime;
            double avgTime = (double) totalTime / accessCount;

            Map<String, Object> result = Map.of(
                    "accessCount", accessCount,
                    "totalTime", totalTime + "ms",
                    "avgTime", String.format("%.2fms", avgTime),
                    "ops", String.format("%.2f ops/s", accessCount * 1000.0 / totalTime)
            );

            return Result.success(result);
        } catch (Exception e) {
            log.error("缓存性能测试失败", e);
            return Result.error("缓存性能测试失败: " + e.getMessage());
        }
    }
}
