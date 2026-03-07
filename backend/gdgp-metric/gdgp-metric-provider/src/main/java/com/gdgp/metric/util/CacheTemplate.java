package com.gdgp.metric.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.concurrent.TimeUnit;

/**
 * Redis缓存操作工具类
 * <p>
 * 提供统一的缓存操作接口，简化Redis使用，避免重复代码
 * </p>
 *
 * @author Claude Code
 * @since 2026-03-07
 */
@Component
public class CacheTemplate {

    private static final Logger log = LoggerFactory.getLogger(CacheTemplate.class);

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 默认过期时间（秒）
     */
    private static final long DEFAULT_EXPIRE_SECONDS = 3600; // 1小时

    /**
     * 设置缓存
     *
     * @param key   缓存键
     * @param value 缓存值
     */
    public void set(String key, Object value) {
        set(key, value, DEFAULT_EXPIRE_SECONDS, TimeUnit.SECONDS);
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
        try {
            redisTemplate.opsForValue().set(key, value, timeout, timeUnit);
            log.debug("缓存设置成功: key={}, timeout={} {}", key, timeout, timeUnit);
        } catch (Exception e) {
            log.error("缓存设置失败: key={}, error={}", key, e.getMessage());
        }
    }

    /**
     * 获取缓存值
     *
     * @param key 缓存键
     * @return 缓存值，如果不存在或出错返回null
     */
    public Object get(String key) {
        try {
            Object value = redisTemplate.opsForValue().get(key);
            log.debug("缓存获取: key={}, found={}", key, value != null);
            return value;
        } catch (Exception e) {
            log.error("缓存获取失败: key={}, error={}", key, e.getMessage());
            return null;
        }
    }

    /**
     * 获取缓存值并指定类型
     *
     * @param key  缓存键
     * @param type 返回值类型
     * @param <T>  泛型类型
     * @return 缓存值，如果不存在或出错返回null
     */
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> type) {
        try {
            Object value = redisTemplate.opsForValue().get(key);
            if (value != null && type.isInstance(value)) {
                return (T) value;
            }
            return null;
        } catch (Exception e) {
            log.error("缓存获取失败: key={}, error={}", key, e.getMessage());
            return null;
        }
    }

    /**
     * 删除缓存
     *
     * @param key 缓存键
     * @return 是否删除成功
     */
    public boolean delete(String key) {
        try {
            Boolean result = redisTemplate.delete(key);
            log.debug("缓存删除: key={}, success={}", key, result);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("缓存删除失败: key={}, error={}", key, e.getMessage());
            return false;
        }
    }

    /**
     * 批量删除缓存
     *
     * @param keys 缓存键集合
     * @return 删除的数量
     */
    public long delete(Collection<String> keys) {
        try {
            Long count = redisTemplate.delete(keys);
            log.debug("批量删除缓存: count={}", count);
            return count != null ? count : 0;
        } catch (Exception e) {
            log.error("批量删除缓存失败: error={}", e.getMessage());
            return 0;
        }
    }

    /**
     * 判断缓存是否存在
     *
     * @param key 缓存键
     * @return 是否存在
     */
    public boolean exists(String key) {
        try {
            Boolean result = redisTemplate.hasKey(key);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("判断缓存是否存在失败: key={}, error={}", key, e.getMessage());
            return false;
        }
    }

    /**
     * 设置过期时间
     *
     * @param key     缓存键
     * @param timeout 过期时间
     * @param unit    时间单位
     * @return 是否设置成功
     */
    public boolean expire(String key, long timeout, TimeUnit unit) {
        try {
            Boolean result = redisTemplate.expire(key, timeout, unit);
            log.debug("设置过期时间: key={}, timeout={} {}", key, timeout, unit);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("设置过期时间失败: key={}, error={}", key, e.getMessage());
            return false;
        }
    }

    /**
     * 获取剩余过期时间
     *
     * @param key 缓存键
     * @param unit 时间单位
     * @return 剩余过期时间，-1表示永不过期，-2表示key不存在
     */
    public long getExpire(String key, TimeUnit unit) {
        try {
            Long expire = redisTemplate.getExpire(key, unit);
            return expire != null ? expire : -2;
        } catch (Exception e) {
            log.error("获取过期时间失败: key={}, error={}", key, e.getMessage());
            return -2;
        }
    }

    /**
     * 如果不存在则设置（原子操作）
     *
     * @param key   缓存键
     * @param value 缓存值
     * @return 是否设置成功（如果key已存在返回false）
     */
    public boolean setIfAbsent(String key, Object value) {
        return setIfAbsent(key, value, DEFAULT_EXPIRE_SECONDS, TimeUnit.SECONDS);
    }

    /**
     * 如果不存在则设置并指定过期时间（原子操作）
     *
     * @param key      缓存键
     * @param value    缓存值
     * @param timeout  过期时间
     * @param timeUnit 时间单位
     * @return 是否设置成功（如果key已存在返回false）
     */
    public boolean setIfAbsent(String key, Object value, long timeout, TimeUnit timeUnit) {
        try {
            Boolean result = redisTemplate.opsForValue().setIfAbsent(key, value, timeout, timeUnit);
            log.debug("原子设置缓存: key={}, success={}", key, result);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("原子设置缓存失败: key={}, error={}", key, e.getMessage());
            return false;
        }
    }

    /**
     * 获取并删除缓存
     *
     * @param key 缓存键
     * @return 缓存值，如果不存在返回null
     */
    public Object getAndDelete(String key) {
        try {
            Object value = redisTemplate.opsForValue().getAndDelete(key);
            log.debug("获取并删除缓存: key={}, found={}", key, value != null);
            return value;
        } catch (Exception e) {
            log.error("获取并删除缓存失败: key={}, error={}", key, e.getMessage());
            return null;
        }
    }

    /**
     * 自增操作（原子操作）
     *
     * @param key  缓存键
     * @param delta 增量
     * @return 自增后的值
     */
    public long increment(String key, long delta) {
        try {
            Long result = redisTemplate.opsForValue().increment(key, delta);
            log.debug("自增操作: key={}, delta={}, result={}", key, delta, result);
            return result != null ? result : 0;
        } catch (Exception e) {
            log.error("自增操作失败: key={}, error={}", key, e.getMessage());
            return 0;
        }
    }

    /**
     * 自减操作（原子操作）
     *
     * @param key  缓存键
     * @param delta 减量
     * @return 自减后的值
     */
    public long decrement(String key, long delta) {
        try {
            Long result = redisTemplate.opsForValue().decrement(key, delta);
            log.debug("自减操作: key={}, delta={}, result={}", key, delta, result);
            return result != null ? result : 0;
        } catch (Exception e) {
            log.error("自减操作失败: key={}, error={}", key, e.getMessage());
            return 0;
        }
    }
}
