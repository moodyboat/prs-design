package com.gdgp.metric.service.sql;

import com.gdgp.metric.entity.MetricBaseInfo;

/**
 * SQL 生成器接口
 * 用于生成不同类型指标的 SQL 语句
 *
 * 设计模式：Strategy Pattern（策略模式）
 * - 不同类型的指标使用不同的 SQL 生成策略
 * - 工厂模式负责创建对应的生成器
 *
 * 支持的指标类型：
 * - BASE: 基础指标（L0 层）
 * - COMPOUND: 复合指标（L1+ 层）
 * - DERIVED: 衍生指标
 */
public interface SqlGenerator {

    /**
     * 生成指标 SQL
     *
     * @param metric 指标信息
     * @return 生成的 SQL 语句
     * @throws RuntimeException SQL 生成失败
     */
    String generate(MetricBaseInfo metric);

    /**
     * 获取支持的指标类型
     *
     * @return 指标类型（BASE, COMPOUND, DERIVED）
     */
    String getSupportedType();
}
