package com.gdgp.metric.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gdgp.metric.entity.DataFieldDef;
import com.gdgp.metric.entity.DimFieldDef;
import com.gdgp.metric.mapper.DataFieldDefMapper;
import com.gdgp.metric.mapper.DimFieldDefMapper;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 字段映射缓存服务
 * 使用Caffeine本地缓存维度字段映射
 */
@Service
public class FieldMappingCacheService {

    @Autowired
    private DimFieldDefMapper dimFieldDefMapper;

    @Autowired
    private DataFieldDefMapper dataFieldDefMapper;

    /**
     * 字段映射缓存
     * Key: tableCode (维度表编码)
     * Value: Map<fieldCode, columnName> (字段编码 -> 数据库列名)
     */
    private final LoadingCache<String, Map<String, String>> fieldMappingCache;

    /**
     * 字段反向映射缓存
     * Key: tableCode (维度表编码)
     * Value: Map<columnName, fieldCode> (数据库列名 -> 字段编码)
     */
    private final Cache<String, Map<String, String>> reverseFieldMappingCache;

    public FieldMappingCacheService() {
        this.fieldMappingCache = Caffeine.newBuilder()
                .maximumSize(1000)
                .expireAfterWrite(30, TimeUnit.MINUTES)
                .build(this::loadFieldMappings);

        this.reverseFieldMappingCache = Caffeine.newBuilder()
                .maximumSize(1000)
                .expireAfterWrite(30, TimeUnit.MINUTES)
                .build();
    }

    /**
     * 获取字段映射（fieldCode -> columnName）
     * @param tableCode 维度表编码
     * @return 字段映射Map
     */
    public Map<String, String> getFieldMappings(String tableCode) {
        return fieldMappingCache.get(tableCode);
    }

    /**
     * 获取反向字段映射（columnName -> fieldCode）
     * @param tableCode 维度表编码
     * @return 反向字段映射Map
     */
    public Map<String, String> getReverseFieldMappings(String tableCode) {
        return reverseFieldMappingCache.get(tableCode, k -> {
            Map<String, String> fieldMappings = getFieldMappings(tableCode);
            // 反转映射
            return fieldMappings.entrySet().stream()
                    .collect(Collectors.toMap(
                            Map.Entry::getValue,
                            Map.Entry::getKey
                    ));
        });
    }

    /**
     * 根据fieldCode获取columnName
     * @param tableCode 维度表编码
     * @param fieldCode 字段编码
     * @return 数据库列名
     */
    public String getColumnName(String tableCode, String fieldCode) {
        Map<String, String> mappings = getFieldMappings(tableCode);
        return mappings != null ? mappings.get(fieldCode) : null;
    }

    /**
     * 根据columnName获取fieldCode
     * @param tableCode 维度表编码
     * @param columnName 数据库列名
     * @return 字段编码
     */
    public String getFieldCode(String tableCode, String columnName) {
        Map<String, String> reverseMappings = getReverseFieldMappings(tableCode);
        return reverseMappings != null ? reverseMappings.get(columnName) : null;
    }

    /**
     * 加载字段映射（从数据库）
     * @param tableCode 表编码（维度表或事实表）
     * @return 字段映射Map
     */
    private Map<String, String> loadFieldMappings(String tableCode) {
        Map<String, String> mapping = new HashMap<>();

        // 1. 加载维度字段映射
        List<DimFieldDef> dimFields = dimFieldDefMapper.selectList(
                new LambdaQueryWrapper<DimFieldDef>()
                        .eq(DimFieldDef::getTableCode, tableCode)
                        .eq(DimFieldDef::getIsDeleted, 0)
        );
        for (DimFieldDef field : dimFields) {
            mapping.put(field.getFieldCode(), field.getColumnName());
        }

        // 2. 加载事实字段映射
        List<DataFieldDef> dataFields = dataFieldDefMapper.selectList(
                new LambdaQueryWrapper<DataFieldDef>()
                        .eq(DataFieldDef::getTableCode, tableCode)
                        .eq(DataFieldDef::getIsDeleted, 0)
        );
        for (DataFieldDef field : dataFields) {
            mapping.put(field.getFieldCode(), field.getColumnName());
        }

        return mapping;
    }

    /**
     * 失效缓存
     * @param tableCode 维度表编码
     */
    public void invalidate(String tableCode) {
        fieldMappingCache.invalidate(tableCode);
        reverseFieldMappingCache.invalidate(tableCode);
    }

    /**
     * 清空所有缓存
     */
    public void invalidateAll() {
        fieldMappingCache.invalidateAll();
        reverseFieldMappingCache.invalidateAll();
    }
}
