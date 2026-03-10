package com.gdgp.metric.service.sql;

import com.gdgp.metric.enums.MetricType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * SQL 生成器工厂
 * 负责创建和管理不同类型的 SQL 生成器
 *
 * 设计模式：Factory Pattern（工厂模式）
 * - 根据指标类型返回对应的 SQL 生成器
 * - 自动注册所有 SqlGenerator 实现类
 */
@Component
public class SqlGeneratorFactory {

    /**
     * SQL 生成器注册表
     * Key: 指标类型（BASE, COMPOUND, DERIVED）
     * Value: 对应的 SQL 生成器
     */
    private final Map<String, SqlGenerator> generators = new HashMap<>();

    /**
     * 自动注入所有 SqlGenerator 实现类
     */
    @Autowired
    private List<SqlGenerator> generatorList;

    /**
     * 初始化方法
     * 在 Spring 容器启动时自动调用
     * 注册所有 SQL 生成器
     */
    @PostConstruct
    public void init() {
        for (SqlGenerator generator : generatorList) {
            String type = generator.getSupportedType();
            generators.put(type, generator);
        }
    }

    /**
     * 根据指标类型获取对应的 SQL 生成器
     *
     * @param metricType 指标类型（BASE, COMPOUND, DERIVED）
     * @return SQL 生成器
     * @throws IllegalArgumentException 不支持的指标类型
     */
    public SqlGenerator getGenerator(String metricType) {
        SqlGenerator generator = generators.get(metricType);
        if (generator == null) {
            throw new IllegalArgumentException("不支持的指标类型: " + metricType);
        }
        return generator;
    }

    /**
     * 检查是否支持指定的指标类型
     *
     * @param metricType 指标类型
     * @return 如果支持返回 true，否则返回 false
     */
    public boolean isSupported(String metricType) {
        return generators.containsKey(metricType);
    }
}
