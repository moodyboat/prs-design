package com.gdgp.metric.controller;

import com.gdgp.metric.dto.cache.CacheStatsInfo;
import com.gdgp.metric.service.CacheStatsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 缓存统计 Controller
 */
@Api(tags = "缓存统计")
@RestController
@RequestMapping("/v1/cache")
public class CacheStatsController {

    private static final Logger logger = LoggerFactory.getLogger(CacheStatsController.class);

    @Autowired
    private CacheStatsService cacheStatsService;

    /**
     * 获取缓存统计信息
     *
     * API端点: GET /v1/cache/stats
     *
     * @return 缓存统计信息
     */
    @ApiOperation(value = "获取缓存统计信息", notes = "获取Caffeine本地缓存和Redis缓存的统计信息，包括命中率、使用情况等")
    @GetMapping("/stats")
    public CacheStatsInfo getCacheStats() {
        logger.info("Received request for cache statistics");
        CacheStatsInfo stats = cacheStatsService.getCacheStats();
        logger.info("Returned cache statistics, health score: {}", stats.getHealthScore());
        return stats;
    }

    /**
     * 清除Caffeine本地缓存
     *
     * API端点: POST /v1/cache/clear/caffeine
     *
     * @return 清除结果
     */
    @ApiOperation(value = "清除Caffeine本地缓存", notes = "清除所有Caffeine本地缓存的字段映射数据")
    @PostMapping("/clear/caffeine")
    public Map<String, Object> clearCaffeineCache() {
        logger.info("Received request to clear Caffeine cache");

        boolean success = cacheStatsService.clearCaffeineCache();

        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("message", success ? "Caffeine缓存清除成功" : "Caffeine缓存清除失败");

        logger.info("Caffeine cache clear result: {}", success);
        return result;
    }

    /**
     * 清除Redis缓存
     *
     * API端点: POST /v1/cache/clear/redis
     *
     * @return 清除结果
     */
    @ApiOperation(value = "清除Redis缓存", notes = "清除当前数据库的所有Redis缓存数据")
    @PostMapping("/clear/redis")
    public Map<String, Object> clearRedisCache() {
        logger.info("Received request to clear Redis cache");

        boolean success = cacheStatsService.clearRedisCache();

        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("message", success ? "Redis缓存清除成功" : "Redis缓存清除失败");

        logger.info("Redis cache clear result: {}", success);
        return result;
    }

    /**
     * 清除所有缓存
     *
     * API端点: POST /v1/cache/clear/all
     *
     * @return 清除结果
     */
    @ApiOperation(value = "清除所有缓存", notes = "清除Caffeine本地缓存和Redis缓存")
    @PostMapping("/clear/all")
    public Map<String, Object> clearAllCache() {
        logger.info("Received request to clear all cache");

        boolean caffeineSuccess = cacheStatsService.clearCaffeineCache();
        boolean redisSuccess = cacheStatsService.clearRedisCache();

        boolean overallSuccess = caffeineSuccess && redisSuccess;

        Map<String, Object> result = new HashMap<>();
        result.put("success", overallSuccess);
        result.put("caffeineCleared", caffeineSuccess);
        result.put("redisCleared", redisSuccess);
        result.put("message", overallSuccess ? "所有缓存清除成功" : "部分缓存清除失败");

        logger.info("All cache clear result - Caffeine: {}, Redis: {}", caffeineSuccess, redisSuccess);
        return result;
    }
}
