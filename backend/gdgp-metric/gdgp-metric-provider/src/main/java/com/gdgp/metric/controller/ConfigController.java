package com.gdgp.metric.controller;

import com.gdgp.metric.entity.AggregationFunctionConfig;
import com.gdgp.metric.entity.DataTypeConfig;
import com.gdgp.metric.entity.FieldUsageConfig;
import com.gdgp.metric.service.AggregationFunctionConfigService;
import com.gdgp.metric.service.DataTypeConfigService;
import com.gdgp.metric.service.FieldUsageConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

/**
 * 系统配置Controller
 * 提供所有配置项的统一查询接口
 */
@RestController
@RequestMapping("/v1/config")
public class ConfigController {

    @Autowired
    private AggregationFunctionConfigService aggregationFunctionConfigService;

    @Autowired
    private DataTypeConfigService dataTypeConfigService;

    @Autowired
    private FieldUsageConfigService fieldUsageConfigService;

    /**
     * 获取所有配置（推荐使用，减少HTTP请求）
     * 前端应用启动时调用一次，缓存到Pinia Store
     */
    @GetMapping("/all")
    public Map<String, Object> getAllConfigs() {
        Map<String, Object> configs = new HashMap<>();

        // 聚合函数配置（10种：SUM, AVG, COUNT等）
        List<AggregationFunctionConfig> aggregationFunctions = aggregationFunctionConfigService.getAllActive();
        configs.put("aggregationFunctions", aggregationFunctions);

        // 数据类型配置（13种：VARCHAR, INT, DECIMAL等）
        List<DataTypeConfig> dataTypes = dataTypeConfigService.getAllActive();
        configs.put("dataTypes", dataTypes);

        // 字段用途配置（3种：维度、度量、通用）
        List<FieldUsageConfig> fieldUsages = fieldUsageConfigService.getAllActive();
        configs.put("fieldUsages", fieldUsages);

        // 指标类型配置（直接返回硬编码列表，只有BASE和COMPOUND两种）
        configs.put("metricTypes", getMetricTypes());

        return configs;
    }

    /**
     * 单独获取聚合函数配置
     */
    @GetMapping("/aggregation-functions")
    public List<AggregationFunctionConfig> getAggregationFunctions() {
        return aggregationFunctionConfigService.getAllActive();
    }

    /**
     * 单独获取数据类型配置
     */
    @GetMapping("/data-types")
    public List<DataTypeConfig> getDataTypes() {
        return dataTypeConfigService.getAllActive();
    }

    /**
     * 单独获取字段用途配置
     */
    @GetMapping("/field-usages")
    public List<FieldUsageConfig> getFieldUsages() {
        return fieldUsageConfigService.getAllActive();
    }

    /**
     * 获取指标类型配置
     * 直接返回硬编码列表，只有两种类型：BASE和COMPOUND
     */
    @GetMapping("/metric-types")
    public List<Map<String, Object>> getMetricTypes() {
        List<Map<String, Object>> metricTypes = new ArrayList<>();

        Map<String, Object> base = new HashMap<>();
        base.put("typeCode", "BASE");
        base.put("typeName", "基础指标");
        base.put("level", 0);
        base.put("description", "直接从事实表聚合计算的基础指标");
        base.put("displayOrder", 1);
        metricTypes.add(base);

        Map<String, Object> compound = new HashMap<>();
        compound.put("typeCode", "COMPOUND");
        compound.put("typeName", "复合指标");
        compound.put("level", 1);
        compound.put("description", "由基础指标组合计算的复合指标");
        compound.put("displayOrder", 2);
        metricTypes.add(compound);

        return metricTypes;
    }
}
