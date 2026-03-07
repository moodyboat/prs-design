package com.gdgp.metric.service;

import com.gdgp.metric.dto.cache.CacheStatsInfo;

/**
 * 缓存统计服务接口
 */
public interface CacheStatsService {

    /**
     * 获取缓存统计信息
     *
     * @return 缓存统计信息
     */
    CacheStatsInfo getCacheStats();

    /**
     * 清除Caffeine本地缓存
     *
     * @return 是否成功
     */
    boolean clearCaffeineCache();

    /**
     * 清除Redis缓存
     *
     * @return 是否成功
     */
    boolean clearRedisCache();
}
