package com.gdgp.metric.util;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import org.springframework.util.StringUtils;

/**
 * 通用查询构建器
 * <p>
 * 简化MyBatis-Plus的LambdaQueryWrapper构建过程
 * 提供链式调用，避免空值判断代码重复
 *
 * @author Claude Code
 * @since 2026-03-10
 */
public class QueryBuilder<T> {

    private final LambdaQueryWrapper<T> wrapper;

    private QueryBuilder() {
        this.wrapper = new LambdaQueryWrapper<>();
    }

    /**
     * 创建查询构建器
     */
    public static <T> QueryBuilder<T> of() {
        return new QueryBuilder<>();
    }

    /**
     * 模糊查询（LIKE）
     *
     * @param columnGetter Lambda表达式获取字段
     * @param value         查询值（为null或空时自动忽略）
     * @return this
     */
    public <F> QueryBuilder<T> like(SFunction<T, F> columnGetter, String value) {
        if (StringUtils.hasText(value)) {
            wrapper.like(columnGetter, value);
        }
        return this;
    }

    /**
     * 左模糊查询（LIKE %value）
     */
    public <F> QueryBuilder<T> likeLeft(SFunction<T, F> columnGetter, String value) {
        if (StringUtils.hasText(value)) {
            wrapper.likeLeft(columnGetter, value);
        }
        return this;
    }

    /**
     * 右模糊查询（LIKE value%）
     */
    public <F> QueryBuilder<T> likeRight(SFunction<T, F> columnGetter, String value) {
        if (StringUtils.hasText(value)) {
            wrapper.likeRight(columnGetter, value);
        }
        return this;
    }

    /**
     * 精确等于查询（=）
     */
    public <F> QueryBuilder<T> eq(SFunction<T, F> columnGetter, F value) {
        if (value != null) {
            wrapper.eq(columnGetter, value);
        }
        return this;
    }

    /**
     * 不等于查询（!=）
     */
    public <F> QueryBuilder<T> ne(SFunction<T, F> columnGetter, F value) {
        if (value != null) {
            wrapper.ne(columnGetter, value);
        }
        return this;
    }

    /**
     * IN查询
     */
    public <F> QueryBuilder<T> in(SFunction<T, F> columnGetter, Iterable<F> values) {
        if (values != null && values.iterator().hasNext()) {
            wrapper.in(columnGetter, values);
        }
        return this;
    }

    /**
     * IN查询（数组）
     */
    public <F> QueryBuilder<T> in(SFunction<T, F> columnGetter, F[] values) {
        if (values != null && values.length > 0) {
            wrapper.in(columnGetter, values);
        }
        return this;
    }

    /**
     * NOT IN查询
     */
    public <F> QueryBuilder<T> notIn(SFunction<T, F> columnGetter, Iterable<F> values) {
        if (values != null && values.iterator().hasNext()) {
            wrapper.notIn(columnGetter, values);
        }
        return this;
    }

    /**
     * NOT IN查询（数组）
     */
    public <F> QueryBuilder<T> notIn(SFunction<T, F> columnGetter, F[] values) {
        if (values != null && values.length > 0) {
            wrapper.notIn(columnGetter, values);
        }
        return this;
    }

    /**
     * 大于查询（>）
     */
    public <F> QueryBuilder<T> gt(SFunction<T, F> columnGetter, F value) {
        if (value != null) {
            wrapper.gt(columnGetter, value);
        }
        return this;
    }

    /**
     * 大于等于查询（>=）
     */
    public <F> QueryBuilder<T> ge(SFunction<T, F> columnGetter, F value) {
        if (value != null) {
            wrapper.ge(columnGetter, value);
        }
        return this;
    }

    /**
     * 小于查询（<）
     */
    public <F> QueryBuilder<T> lt(SFunction<T, F> columnGetter, F value) {
        if (value != null) {
            wrapper.lt(columnGetter, value);
        }
        return this;
    }

    /**
     * 小于等于查询（<=）
     */
    public <F> QueryBuilder<T> le(SFunction<T, F> columnGetter, F value) {
        if (value != null) {
            wrapper.le(columnGetter, value);
        }
        return this;
    }

    /**
     * BETWEEN查询
     */
    public <F> QueryBuilder<T> between(SFunction<T, F> columnGetter, F start, F end) {
        if (start != null && end != null) {
            wrapper.between(columnGetter, start, end);
        }
        return this;
    }

    /**
     * 排序（ASC）
     */
    public <F> QueryBuilder<T> orderByAsc(SFunction<T, F> columnGetter) {
        wrapper.orderByAsc(columnGetter);
        return this;
    }

    /**
     * 排序（DESC）
     */
    public <F> QueryBuilder<T> orderByDesc(SFunction<T, F> columnGetter) {
        wrapper.orderByDesc(columnGetter);
        return this;
    }

    /**
     * 添加自定义SQL片段（如LIMIT, IGNORE INDEX等）
     *
     * @param sql SQL片段
     * @return this
     */
    public QueryBuilder<T> last(String sql) {
        if (StringUtils.hasText(sql)) {
            wrapper.last(sql);
        }
        return this;
    }

    /**
     * 构建LambdaQueryWrapper
     */
    public LambdaQueryWrapper<T> build() {
        return wrapper;
    }
}
