package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gdgp.metric.entity.MetricBaseInfo;
import com.gdgp.metric.entity.MetricComponent;
import com.gdgp.metric.mapper.MetricBaseInfoMapper;
import com.gdgp.metric.service.MetricComponentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 复合指标组件Service实现（改为操作JSON字段）
 *
 * 注意：组件数据现在存储在 metric_base_info.components JSON字段中
 * 格式：[{"base_metric_code":"M001","component_alias":"A","time_shift_type":"CURRENT","currency_conversion":"CNY","display_order":0}]
 */
@Service
@Deprecated // 标记为废弃，建议直接操作MetricBaseInfo的components字段
public class MetricComponentServiceImpl implements MetricComponentService {

    @Autowired
    private MetricBaseInfoMapper metricBaseInfoMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 安全地从Map中获取字符串值
     * 处理String、Integer等类型，避免ClassCastException
     */
    private String getStringValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof String) {
            return (String) value;
        }
        // 处理数字类型（如Integer、Long等）
        return value.toString();
    }

    @Override
    public List<MetricComponent> getByCompoundMetricCode(String compoundMetricCode) {
        // 1. 获取复合指标
        MetricBaseInfo metric = metricBaseInfoMapper.selectOne(
            new LambdaQueryWrapper<MetricBaseInfo>()
                .eq(MetricBaseInfo::getMetricCode, compoundMetricCode)
                .eq(MetricBaseInfo::getIsDeleted, 0)
        );

        if (metric == null || metric.getComponents() == null || metric.getComponents().isEmpty()) {
            return Collections.emptyList();
        }

        // 2. 解析JSON
        try {
            List<Map<String, Object>> componentsList = objectMapper.readValue(
                metric.getComponents(),
                new TypeReference<List<Map<String, Object>>>() {}
            );

            // 3. 转换为MetricComponent对象（为了兼容性）
            List<MetricComponent> result = new ArrayList<>();
            long id = 1;
            for (Map<String, Object> compMap : componentsList) {
                MetricComponent component = new MetricComponent();
                component.setId(id++);
                component.setCompoundMetricCode(compoundMetricCode);
                component.setBaseMetricCode(getStringValue(compMap, "base_metric_code"));
                component.setComponentAlias(getStringValue(compMap, "component_alias"));
                component.setTimeShiftType(getStringValue(compMap, "time_shift_type"));
                component.setCurrencyConversion(getStringValue(compMap, "currency_conversion"));

                // 处理display_order（可能是Integer或String）
                Object displayOrderObj = compMap.get("display_order");
                if (displayOrderObj instanceof Integer) {
                    component.setDisplayOrder((Integer) displayOrderObj);
                } else if (displayOrderObj instanceof String) {
                    try {
                        component.setDisplayOrder(Integer.parseInt((String) displayOrderObj));
                    } catch (NumberFormatException e) {
                        component.setDisplayOrder(0);
                    }
                } else {
                    component.setDisplayOrder(0);
                }

                component.setIsDeleted(0);
                result.add(component);
            }

            // 按display_order排序
            result.sort((a, b) -> {
                if (a.getDisplayOrder() == null) return 1;
                if (b.getDisplayOrder() == null) return -1;
                return a.getDisplayOrder().compareTo(b.getDisplayOrder());
            });

            return result;
        } catch (Exception e) {
            throw new RuntimeException("解析组件配置失败", e);
        }
    }

    @Override
    @Transactional
    public void saveComponents(String compoundMetricCode, List<MetricComponent> components) {
        // 1. 获取复合指标
        MetricBaseInfo metric = metricBaseInfoMapper.selectOne(
            new LambdaQueryWrapper<MetricBaseInfo>()
                .eq(MetricBaseInfo::getMetricCode, compoundMetricCode)
                .eq(MetricBaseInfo::getIsDeleted, 0)
        );

        if (metric == null) {
            return;
        }

        // 2. 构建组件JSON数组
        List<Map<String, Object>> componentsList = new ArrayList<>();
        if (components != null && !components.isEmpty()) {
            for (int i = 0; i < components.size(); i++) {
                MetricComponent comp = components.get(i);
                Map<String, Object> compMap = new java.util.HashMap<>();
                compMap.put("base_metric_code", comp.getBaseMetricCode());
                compMap.put("component_alias", comp.getComponentAlias());
                compMap.put("time_shift_type", comp.getTimeShiftType());
                compMap.put("currency_conversion", comp.getCurrencyConversion());
                compMap.put("display_order", i);
                componentsList.add(compMap);
            }
        }

        // 3. 序列化为JSON并保存
        try {
            String componentsJson = objectMapper.writeValueAsString(componentsList);
            metric.setComponents(componentsJson);
            metric.setUpdatedBy("system");
            metric.setUpdatedTime(LocalDateTime.now());
            metricBaseInfoMapper.updateById(metric);
        } catch (Exception e) {
            throw new RuntimeException("序列化组件配置失败", e);
        }
    }

    @Override
    @Transactional
    public void deleteByCompoundMetricCode(String compoundMetricCode) {
        // 清空components字段
        MetricBaseInfo metric = metricBaseInfoMapper.selectOne(
            new LambdaQueryWrapper<MetricBaseInfo>()
                .eq(MetricBaseInfo::getMetricCode, compoundMetricCode)
                .eq(MetricBaseInfo::getIsDeleted, 0)
        );

        if (metric != null) {
            metric.setComponents(null);
            metric.setUpdatedBy("system");
            metric.setUpdatedTime(LocalDateTime.now());
            metricBaseInfoMapper.updateById(metric);
        }
    }
}
