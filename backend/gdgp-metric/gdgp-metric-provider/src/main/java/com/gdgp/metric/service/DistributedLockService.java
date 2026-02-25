package com.gdgp.metric.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 分布式锁服务
 * 使用Redis实现分布式锁，防止脚本并发执行
 */
@Service
public class DistributedLockService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    /**
     * 默认锁过期时间（分钟）
     */
    private static final long DEFAULT_LOCK_TIMEOUT = 10;

    /**
     * 尝试获取锁
     *
     * @param lockKey 锁的key
     * @return 是否成功获取锁
     */
    public boolean tryLock(String lockKey) {
        return tryLock(lockKey, DEFAULT_LOCK_TIMEOUT);
    }

    /**
     * 尝试获取锁
     *
     * @param lockKey 锁的key
     * @param timeoutMinutes 锁过期时间（分钟）
     * @return 是否成功获取锁
     */
    public boolean tryLock(String lockKey, long timeoutMinutes) {
        Boolean result = redisTemplate.opsForValue()
                .setIfAbsent(lockKey, "1", timeoutMinutes, TimeUnit.MINUTES);
        return Boolean.TRUE.equals(result);
    }

    /**
     * 释放锁
     *
     * @param lockKey 锁的key
     */
    public void unlock(String lockKey) {
        redisTemplate.delete(lockKey);
    }

    /**
     * 检查锁是否存在
     *
     * @param lockKey 锁的key
     * @return 锁是否存在
     */
    public boolean isLocked(String lockKey) {
        String value = redisTemplate.opsForValue().get(lockKey);
        return value != null;
    }

    /**
     * 生成脚本执行锁的key
     *
     * @param scriptCode 脚本编码
     * @return 锁的key
     */
    public String generateScriptLockKey(String scriptCode) {
        return "script:execute:lock:" + scriptCode;
    }
}
