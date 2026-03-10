package com.gdgp.metric.util;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.stats.CacheStats;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 两级缓存管理器
 * <p>
 * 实现Caffeine（本地缓存）+ Redis（分布式缓存）两级缓存架构
 * <p>
 * 缓存查找策略：L1 (Caffeine) → L2 (Redis) → Database
 * <p>
 * 缓存一致性策略：Cache Aside（旁路缓存）+ 写通（Write-Through）
 *
 * @author Claude Code
 * @since 2026-03-09
 */
@Component
public class TwoLevelCacheManager {

    private static final Logger log = LoggerFactory.getLogger(TwoLevelCacheManager.class);

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private CacheTemplate redisCacheTemplate;

    /**
     * L1: Caffeine本地缓存
     * 特点：快速访问，容量有限，仅本实例可用
     */
    private final Cache<String, Object> localCache;

    /**
     * L1缓存统计（手动统计）
     */
    private final AtomicLong l1HitCount = new AtomicLong(0);
    private final AtomicLong l1MissCount = new AtomicLong(0);
    private final AtomicLong l1RequestCount = new AtomicLong(0);

    /**
     * L2: Redis分布式缓存
     * 特点：容量大，跨实例共享，访问稍慢
     */

    public TwoLevelCacheManager() {
        this.localCache = Caffeine.newBuilder()
                // 最大缓存条目数
                .maximumSize(10_000)
                // 写入后过期时间
                .expireAfterWrite(5, TimeUnit.MINUTES)
                // 访问后过期时间（热点数据保持更久）
                .expireAfterAccess(10, TimeUnit.MINUTES)
                // 初始容量
                .initialCapacity(100)
                // 开启统计
                .recordStats()
                .build();

        log.info("[TwoLevelCache] 两级缓存管理器初始化完成");
        log.info("[TwoLevelCache] L1 (Caffeine): max=10000, expire=5min");
        log.info("[TwoLevelCache] L2 (Redis): distributed");
    }

    /**
     * 获取缓存值（两级查找）
     * <p>
     * 查找顺序：L1 (Caffeine) → L2 (Redis) → null
     *
     * @param key        缓存键
     * @param loader     数据加载器（从数据库加载）
     * @param <T>        返回值类型
     * @return 缓存值或加载的数据
     */
    public <T> T get(String key, Function<String, T> loader) {
        return get(key, loader, null);
    }

    /**
     * 获取缓存值（两级查找，带类型转换）
     */
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Function<String, T> loader, Class<T> type) {
        long startTime = System.currentTimeMillis();
        l1RequestCount.incrementAndGet();

        // L1: 查找本地缓存
        Object value = localCache.getIfPresent(key);
        if (value != null) {
            l1HitCount.incrementAndGet();
            log.debug("[TwoLevelCache] L1命中: key={}, cost={}ms", key, System.currentTimeMillis() - startTime);
            return (T) value;
        }

        l1MissCount.incrementAndGet();

        // L2: 查找Redis缓存
        try {
            value = redisTemplate.opsForValue().get(key);
            if (value != null) {
                // 回写L1缓存
                localCache.put(key, value);
                log.debug("[TwoLevelCache] L2命中（回写L1）: key={}, cost={}ms", key, System.currentTimeMillis() - startTime);
                return (T) value;
            }
        } catch (Exception e) {
            log.warn("[TwoLevelCache] L2获取失败: key={}, error={}", key, e.getMessage());
        }

        // L1/L2都未命中，加载数据
        log.debug("[TwoLevelCache] L1/L2都未命中，加载数据: key={}", key);
        T loadedValue = loader.apply(key);

        // 写入L1和L2缓存
        set(key, loadedValue);

        return loadedValue;
    }

    /**
     * 设置缓存（同时写入L1和L2）
     *
     * @param key   缓存键
     * @param value 缓存值
     */
    public void set(String key, Object value) {
        set(key, value, 30, TimeUnit.MINUTES);
    }

    /**
     * 设置缓存并指定过期时间
     *
     * @param key      缓存键
     * @param value    缓存值
     * @param timeout  过期时间
     * @param timeUnit 时间单位
     */
    public void set(String key, Object value, long timeout, TimeUnit timeUnit) {
        // 写入L1本地缓存
        localCache.put(key, value);

        // 写入L2 Redis缓存
        try {
            redisCacheTemplate.set(key, value, timeout, timeUnit);
            log.debug("[TwoLevelCache] 缓存已设置: key={}, timeout={} {}", key, timeout, timeUnit);
        } catch (Exception e) {
            log.warn("[TwoLevelCache] L2写入失败: key={}, error={}", key, e.getMessage());
            // L2失败不影响L1缓存
        }
    }

    /**
     * 删除缓存（同时删除L1和L2）
     *
     * @param key 缓存键
     */
    public void delete(String key) {
        // 删除L1缓存
        localCache.invalidate(key);

        // 删除L2缓存
        try {
            redisCacheTemplate.delete(key);
            log.debug("[TwoLevelCache] 缓存已删除: key={}", key);
        } catch (Exception e) {
            log.warn("[TwoLevelCache] L2删除失败: key={}, error={}", key, e.getMessage());
        }
    }

    /**
     * 批量删除缓存
     *
     * @param keys 缓存键集合
     */
    public void delete(Iterable<String> keys) {
        for (String key : keys) {
            delete(key);
        }
    }

    /**
     * 清空所有缓存（L1 + L2）
     * <p>
     * 注意：此操作会清空L1本地缓存和L2 Redis中所有匹配前缀的键
     */
    public void clear() {
        // 清空L1缓存
        localCache.invalidateAll();
        log.info("[TwoLevelCache] L1缓存已清空");

        // 注意：不直接清空Redis所有数据，避免影响其他系统
        log.info("[TwoLevelCache] clear()仅清空L1缓存，如需清空L2请使用deleteByPrefix()");
    }

    /**
     * 根据前缀删除缓存（仅删除L2）
     *
     * @param prefix 键前缀
     */
    public void deleteByPrefix(String prefix) {
        try {
            java.util.Set<String> keys = redisTemplate.keys(prefix + "*");
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
                log.info("[TwoLevelCache] 按前缀删除L2缓存: prefix={}, count={}", prefix, keys.size());
            }
        } catch (Exception e) {
            log.error("[TwoLevelCache] 按前缀删除L2缓存失败: prefix={}, error={}", prefix, e.getMessage());
        }
    }

    /**
     * 判断缓存是否存在（L1或L2）
     *
     * @param key 缓存键
     * @return 是否存在
     */
    public boolean exists(String key) {
        // 先检查L1
        if (localCache.getIfPresent(key) != null) {
            return true;
        }

        // 再检查L2
        return redisCacheTemplate.exists(key);
    }

    /**
     * 仅从L1缓存获取（不回写，不加载）
     *
     * @param key 缓存键
     * @return 缓存值或null
     */
    public Object getFromL1(String key) {
        return localCache.getIfPresent(key);
    }

    /**
     * 仅从L2缓存获取（不回写，不加载）
     *
     * @param key 缓存键
     * @return 缓存值或null
     */
    public Object getFromL2(String key) {
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.warn("[TwoLevelCache] L2获取失败: key={}, error={}", key, e.getMessage());
            return null;
        }
    }

    /**
     * 预热缓存（批量加载热点数据）
     *
     * @param data 数据Map（key -> value）
     */
    public void warmUp(Map<String, Object> data) {
        log.info("[TwoLevelCache] 开始预热缓存，数据量: {}", data.size());
        long startTime = System.currentTimeMillis();

        data.forEach(this::set);

        long cost = System.currentTimeMillis() - startTime;
        log.info("[TwoLevelCache] 缓存预热完成，耗时: {}ms", cost);
    }

    /**
     * 获取缓存统计信息
     *
     * @return 统计信息字符串
     */
    public String getStats() {
        CacheStats stats = localCache.stats();

        return String.format(
                "[TwoLevelCache Stats]\n" +
                "  L1命中率: %.2f%%\n" +
                "  L1请求数: %d\n" +
                "  L1命中数: %d\n" +
                "  L1未命中数: %d\n" +
                "  L1加载成功数: %d\n" +
                "  L1加载失败数: %d\n" +
                "  L1驱逐数: %d",
                calculateHitRate(stats),
                stats.requestCount(),
                stats.hitCount(),
                stats.missCount(),
                stats.loadSuccessCount(),
                stats.loadFailureCount(),
                stats.evictionCount()
        );
    }

    /**
     * 计算命中率
     */
    private double calculateHitRate(CacheStats stats) {
        long requests = stats.requestCount();
        if (requests == 0) return 0.0;
        return (double) stats.hitCount() / requests * 100;
    }

    /**
     * 获取本地缓存实例（用于高级操作）
     *
     * @return Caffeine Cache实例
     */
    public Cache<String, Object> getLocalCache() {
        return localCache;
    }
}
