package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gdgp.metric.entity.MetricBaseInfo;
import com.gdgp.metric.entity.MetricDimension;
import com.gdgp.metric.mapper.MetricBaseInfoMapper;
import com.gdgp.metric.service.MetricDimensionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 指标维度绑定Service实现（改为操作JSON字段）
 *
 * 注意：维度数据现在存储在 metric_base_info.dimensions JSON字段中
 * 格式：[{"dimension_type":"time","dim_table_code":"dim_date","dim_field_code":"date_id","priority":1}]
 */
@Service
@Deprecated // 标记为废弃，建议直接操作MetricBaseInfo的dimensions字段
public class MetricDimensionServiceImpl implements MetricDimensionService {

    @Autowired
    private MetricBaseInfoMapper metricBaseInfoMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    @Transactional
    public void batchSave(String metricCode, List<String> dimTableCodes) {
        // 1. 获取指标
        MetricBaseInfo metric = metricBaseInfoMapper.selectOne(
            new LambdaQueryWrapper<MetricBaseInfo>()
                .eq(MetricBaseInfo::getMetricCode, metricCode)
                .eq(MetricBaseInfo::getIsDeleted, 0)
        );

        if (metric == null) {
            return;
        }

        // 2. 构建维度JSON数组
        List<Map<String, Object>> dimensionsList = new ArrayList<>();
        if (dimTableCodes != null && !dimTableCodes.isEmpty()) {
            int priority = 1;
            for (String dimFieldCode : dimTableCodes) {
                Map<String, Object> dim = new HashMap<>();
                dim.put("dimension_type", "customized");
                // 根据字段编码推断维度表编码
                dim.put("dim_table_code", inferDimTableCode(dimFieldCode));
                dim.put("dim_field_code", dimFieldCode);  // ✅ 添加dim_field_code字段
                dim.put("priority", priority++);
                dim.put("dim_source", "MANUAL");
                dimensionsList.add(dim);
            }
        }

        // 3. 序列化为JSON并保存
        try {
            String dimensionsJson = objectMapper.writeValueAsString(dimensionsList);
            metric.setDimensions(dimensionsJson);
            metric.setUpdatedBy("system");
            metric.setUpdatedTime(LocalDateTime.now());
            metricBaseInfoMapper.updateById(metric);
        } catch (Exception e) {
            throw new RuntimeException("序列化维度配置失败", e);
        }
    }

    @Override
    public List<MetricDimension> listByMetricCode(String metricCode) {
        // 1. 获取指标
        MetricBaseInfo metric = metricBaseInfoMapper.selectOne(
            new LambdaQueryWrapper<MetricBaseInfo>()
                .eq(MetricBaseInfo::getMetricCode, metricCode)
                .eq(MetricBaseInfo::getIsDeleted, 0)
        );

        if (metric == null || metric.getDimensions() == null || metric.getDimensions().isEmpty()) {
            return Collections.emptyList();
        }

        // 2. 解析JSON - 支持两种格式
        try {
            List<MetricDimension> result = new ArrayList<>();
            long id = 1;

            // 尝试解析为对象数组格式: [{"dim_table_code":"dim_org","dim_field_code":"org_id"}]
            try {
                List<Map<String, Object>> dimensionsList = objectMapper.readValue(
                    metric.getDimensions(),
                    new TypeReference<List<Map<String, Object>>>() {}
                );

                for (Map<String, Object> dimMap : dimensionsList) {
                    MetricDimension dim = new MetricDimension();
                    dim.setId(id++);
                    dim.setMetricCode(metricCode);
                    dim.setDimensionType((String) dimMap.get("dimension_type"));
                    dim.setDimTableCode((String) dimMap.get("dim_table_code"));
                    dim.setDimFieldCode((String) dimMap.get("dim_field_code"));
                    dim.setPriority((Integer) dimMap.getOrDefault("priority", id));
                    dim.setIsActive(1);
                    result.add(dim);
                }
            } catch (Exception e) {
                // 如果解析为对象数组失败，尝试解析为字符串数组: ["org_id", "product_id"]
                List<String> dimFieldCodes = objectMapper.readValue(
                    metric.getDimensions(),
                    new TypeReference<List<String>>() {}
                );

                int priority = 1;
                for (String fieldCode : dimFieldCodes) {
                    MetricDimension dim = new MetricDimension();
                    dim.setId(id++);
                    dim.setMetricCode(metricCode);
                    dim.setDimensionType("customized");
                    // 根据字段编码推断维度表编码
                    dim.setDimTableCode(inferDimTableCode(fieldCode));
                    dim.setDimFieldCode(fieldCode);
                    dim.setPriority(priority++);
                    dim.setIsActive(1);
                    result.add(dim);
                }
            }

            return result;
        } catch (Exception e) {
            throw new RuntimeException("解析维度配置失败: " + e.getMessage(), e);
        }
    }

    /**
     * 根据字段编码推断维度表编码
     */
    private String inferDimTableCode(String fieldCode) {
        // 字段编码到维度表编码的映射规则
        Map<String, String> fieldToTableMap = new HashMap<>();
        fieldToTableMap.put("org_id", "dim_organization");
        fieldToTableMap.put("product_id", "dim_product");
        fieldToTableMap.put("customer_id", "dim_customer");
        fieldToTableMap.put("region_id", "dim_region");
        fieldToTableMap.put("industry_id", "dim_industry");
        fieldToTableMap.put("currency", "dim_currency");
        fieldToTableMap.put("trans_date", "dim_date");
        fieldToTableMap.put("date_id", "dim_date");

        return fieldToTableMap.getOrDefault(fieldCode, "dim_" + fieldCode);
    }

    @Override
    @Transactional
    public void deleteByMetricCode(String metricCode) {
        // 清空dimensions字段
        MetricBaseInfo metric = metricBaseInfoMapper.selectOne(
            new LambdaQueryWrapper<MetricBaseInfo>()
                .eq(MetricBaseInfo::getMetricCode, metricCode)
                .eq(MetricBaseInfo::getIsDeleted, 0)
        );

        if (metric != null) {
            metric.setDimensions(null);
            metric.setUpdatedBy("system");
            metric.setUpdatedTime(LocalDateTime.now());
            metricBaseInfoMapper.updateById(metric);
        }
    }

    @Override
    @Transactional
    public List<String> calculateAndSaveCommonDimensions(String compoundMetricCode, List<String> componentMetricCodes) {
        if (componentMetricCodes == null || componentMetricCodes.isEmpty()) {
            return Collections.emptyList();
        }

        // 1. 计算公共维度
        List<String> commonDimFields = getCommonDimensions(compoundMetricCode, componentMetricCodes);

        // 2. 获取复合指标
        MetricBaseInfo compoundMetric = metricBaseInfoMapper.selectOne(
            new LambdaQueryWrapper<MetricBaseInfo>()
                .eq(MetricBaseInfo::getMetricCode, compoundMetricCode)
                .eq(MetricBaseInfo::getIsDeleted, 0)
        );

        if (compoundMetric == null) {
            return commonDimFields;
        }

        // 3. 解析现有dimensions（如果有）
        List<Map<String, Object>> dimensionsList = new ArrayList<>();
        if (compoundMetric.getDimensions() != null && !compoundMetric.getDimensions().isEmpty()) {
            try {
                dimensionsList = objectMapper.readValue(
                    compoundMetric.getDimensions(),
                    new TypeReference<List<Map<String, Object>>>() {}
                );
            } catch (Exception e) {
                // 解析失败，使用空列表
            }
        }

        // 4. 移除旧的AUTO类型维度
        dimensionsList.removeIf(dim -> "AUTO".equals(dim.get("dim_source")));

        // 5. 添加新的公共维度
        int maxPriority = dimensionsList.stream()
            .mapToInt(dim -> (Integer) dim.getOrDefault("priority", 0))
            .max()
            .orElse(0);

        for (String dimFieldCode : commonDimFields) {
            Map<String, Object> dim = new HashMap<>();
            dim.put("dimension_type", "auto");
            dim.put("dim_field_code", dimFieldCode);
            dim.put("priority", ++maxPriority);
            dim.put("dim_source", "AUTO");
            dimensionsList.add(dim);
        }

        // 6. 保存到JSON字段
        try {
            String dimensionsJson = objectMapper.writeValueAsString(dimensionsList);
            compoundMetric.setDimensions(dimensionsJson);
            compoundMetric.setUpdatedBy("system");
            compoundMetric.setUpdatedTime(LocalDateTime.now());
            metricBaseInfoMapper.updateById(compoundMetric);
        } catch (Exception e) {
            throw new RuntimeException("保存公共维度失败", e);
        }

        return commonDimFields;
    }

    @Override
    public List<String> getCommonDimensions(String compoundMetricCode, List<String> componentMetricCodes) {
        if (componentMetricCodes == null || componentMetricCodes.isEmpty()) {
            return Collections.emptyList();
        }

        // 查询所有子指标的dimensions JSON字段
        List<MetricBaseInfo> componentMetrics = metricBaseInfoMapper.selectList(
            new LambdaQueryWrapper<MetricBaseInfo>()
                .in(MetricBaseInfo::getMetricCode, componentMetricCodes)
                .eq(MetricBaseInfo::getIsDeleted, 0)
        );

        if (componentMetrics.isEmpty()) {
            return Collections.emptyList();
        }

        // 收集所有维度字段编码
        Map<String, Integer> dimFieldCount = new HashMap<>();

        for (MetricBaseInfo metric : componentMetrics) {
            if (metric.getDimensions() == null || metric.getDimensions().isEmpty()) {
                continue;
            }

            try {
                List<Map<String, Object>> dimensionsList = objectMapper.readValue(
                    metric.getDimensions(),
                    new TypeReference<List<Map<String, Object>>>() {}
                );

                // 统计每个维度字段出现的次数
                Set<String> uniqueDimFields = dimensionsList.stream()
                    .map(dim -> (String) dim.get("dim_field_code"))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

                for (String dimField : uniqueDimFields) {
                    dimFieldCount.merge(dimField, 1, Integer::sum);
                }
            } catch (Exception e) {
                // 解析失败，跳过
            }
        }

        // 返回在所有子指标中都出现的维度（交集）
        int totalComponents = componentMetrics.size();
        return dimFieldCount.entrySet().stream()
            .filter(entry -> entry.getValue() == totalComponents)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
    }
}
