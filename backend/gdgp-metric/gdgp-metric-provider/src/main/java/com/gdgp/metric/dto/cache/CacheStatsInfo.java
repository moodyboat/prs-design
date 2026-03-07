package com.gdgp.metric.dto.cache;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.Map;

/**
 * 缓存统计信息DTO
 */
@ApiModel(description = "缓存统计信息")
public class CacheStatsInfo {

    @ApiModelProperty(value = "Caffeine本地缓存统计")
    private CaffeineStats caffeineStats;

    @ApiModelProperty(value = "Redis缓存统计")
    private RedisStats redisStats;

    @ApiModelProperty(value = "缓存健康度评分（0-100）")
    private Integer healthScore;

    @ApiModelProperty(value = "统计时间戳")
    private String timestamp;

    /**
     * Caffeine缓存统计
     */
    public static class CaffeineStats {
        @ApiModelProperty(value = "缓存名称")
        private String cacheName;

        @ApiModelProperty(value = "当前缓存大小")
        private Long currentSize;

        @ApiModelProperty(value = "最大缓存大小")
        private Long maximumSize;

        @ApiModelProperty(value = "缓存命中率")
        private Double hitRate;

        @ApiModelProperty(value = "缓存命中次数")
        private Long hitCount;

        @ApiModelProperty(value = "缓存未命中次数")
        private Long missCount;

        @ApiModelProperty(value = "缓存加载次数")
        private Long loadCount;

        @ApiModelProperty(value = "缓存加载失败次数")
        private Long loadFailureCount;

        @ApiModelProperty(value = "缓存加载总耗时（毫秒）")
        private Long totalLoadTime;

        @ApiModelProperty(value = "缓存驱逐次数")
        private Long evictionCount;

        @ApiModelProperty(value = "缓存项统计（按表）")
        private Map<String, Long> itemStats;

        // Getters and Setters
        public String getCacheName() { return cacheName; }
        public void setCacheName(String cacheName) { this.cacheName = cacheName; }

        public Long getCurrentSize() { return currentSize; }
        public void setCurrentSize(Long currentSize) { this.currentSize = currentSize; }

        public Long getMaximumSize() { return maximumSize; }
        public void setMaximumSize(Long maximumSize) { this.maximumSize = maximumSize; }

        public Double getHitRate() { return hitRate; }
        public void setHitRate(Double hitRate) { this.hitRate = hitRate; }

        public Long getHitCount() { return hitCount; }
        public void setHitCount(Long hitCount) { this.hitCount = hitCount; }

        public Long getMissCount() { return missCount; }
        public void setMissCount(Long missCount) { this.missCount = missCount; }

        public Long getLoadCount() { return loadCount; }
        public void setLoadCount(Long loadCount) { this.loadCount = loadCount; }

        public Long getLoadFailureCount() { return loadFailureCount; }
        public void setLoadFailureCount(Long loadFailureCount) { this.loadFailureCount = loadFailureCount; }

        public Long getTotalLoadTime() { return totalLoadTime; }
        public void setTotalLoadTime(Long totalLoadTime) { this.totalLoadTime = totalLoadTime; }

        public Long getEvictionCount() { return evictionCount; }
        public void setEvictionCount(Long evictionCount) { this.evictionCount = evictionCount; }

        public Map<String, Long> getItemStats() { return itemStats; }
        public void setItemStats(Map<String, Long> itemStats) { this.itemStats = itemStats; }
    }

    /**
     * Redis缓存统计
     */
    public static class RedisStats {
        @ApiModelProperty(value = "Redis连接状态")
        private Boolean connected;

        @ApiModelProperty(value = "Redis主机")
        private String host;

        @ApiModelProperty(value = "Redis端口")
        private Integer port;

        @ApiModelProperty(value = "数据库编号")
        private Integer database;

        @ApiModelProperty(value = "内存使用量（字节）")
        private Long usedMemory;

        @ApiModelProperty(value = "内存使用峰值（字节）")
        private Long usedMemoryPeak;

        @ApiModelProperty(value = "键总数")
        private Long totalKeys;

        @ApiModelProperty(value = "过期键数量")
        private Long expiredKeys;

        @ApiModelProperty(value = "平均存活时间（秒）")
        private Long avgTtl;

        @ApiModelProperty(value = "每秒命令数")
        private Double instantaneousOpsPerSec;

        @ApiModelProperty(value = "键空间命中率")
        private Double keyspaceHits;

        @ApiModelProperty(value = "键空间未命中数")
        private Long keyspaceMisses;

        // Getters and Setters
        public Boolean getConnected() { return connected; }
        public void setConnected(Boolean connected) { this.connected = connected; }

        public String getHost() { return host; }
        public void setHost(String host) { this.host = host; }

        public Integer getPort() { return port; }
        public void setPort(Integer port) { this.port = port; }

        public Integer getDatabase() { return database; }
        public void setDatabase(Integer database) { this.database = database; }

        public Long getUsedMemory() { return usedMemory; }
        public void setUsedMemory(Long usedMemory) { this.usedMemory = usedMemory; }

        public Long getUsedMemoryPeak() { return usedMemoryPeak; }
        public void setUsedMemoryPeak(Long usedMemoryPeak) { this.usedMemoryPeak = usedMemoryPeak; }

        public Long getTotalKeys() { return totalKeys; }
        public void setTotalKeys(Long totalKeys) { this.totalKeys = totalKeys; }

        public Long getExpiredKeys() { return expiredKeys; }
        public void setExpiredKeys(Long expiredKeys) { this.expiredKeys = expiredKeys; }

        public Long getAvgTtl() { return avgTtl; }
        public void setAvgTtl(Long avgTtl) { this.avgTtl = avgTtl; }

        public Double getInstantaneousOpsPerSec() { return instantaneousOpsPerSec; }
        public void setInstantaneousOpsPerSec(Double instantaneousOpsPerSec) { this.instantaneousOpsPerSec = instantaneousOpsPerSec; }

        public Double getKeyspaceHits() { return keyspaceHits; }
        public void setKeyspaceHits(Double keyspaceHits) { this.keyspaceHits = keyspaceHits; }

        public Long getKeyspaceMisses() { return keyspaceMisses; }
        public void setKeyspaceMisses(Long keyspaceMisses) { this.keyspaceMisses = keyspaceMisses; }
    }

    // Getters and Setters for main class
    public CaffeineStats getCaffeineStats() { return caffeineStats; }
    public void setCaffeineStats(CaffeineStats caffeineStats) { this.caffeineStats = caffeineStats; }

    public RedisStats getRedisStats() { return redisStats; }
    public void setRedisStats(RedisStats redisStats) { this.redisStats = redisStats; }

    public Integer getHealthScore() { return healthScore; }
    public void setHealthScore(Integer healthScore) { this.healthScore = healthScore; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
}
