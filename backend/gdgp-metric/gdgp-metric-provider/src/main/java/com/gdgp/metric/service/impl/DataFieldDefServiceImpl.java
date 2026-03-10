package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gdgp.metric.entity.DataFieldDef;
import com.gdgp.metric.mapper.DataFieldDefMapper;
import com.gdgp.metric.service.BaseService;
import com.gdgp.metric.service.DataFieldDefService;
import com.gdgp.metric.service.FieldMappingCacheService;
import com.gdgp.metric.util.QueryBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 数据字段服务实现
 *
 * 重构说明：
 * 1. 继承BaseService以自动处理字段填充（createdBy, updatedBy, createdTime, updatedTime）
 * 2. 移除重复的字段设置代码
 * 3. 保留业务逻辑（缓存失效、字段类型默认值）
 *
 * @author Claude Code
 * @since 2026-03-10
 */
@Service
public class DataFieldDefServiceImpl extends BaseService<DataFieldDefMapper, DataFieldDef> implements DataFieldDefService {

    @Autowired
    private FieldMappingCacheService cacheService;

    @Override
    public IPage<DataFieldDef> page(Page<DataFieldDef> page, LambdaQueryWrapper<DataFieldDef> queryWrapper) {
        return super.page(page, queryWrapper);  // 使用父类方法
    }

    @Override
    public DataFieldDef getById(Long id) {
        return super.getById(id);  // 使用父类方法
    }

    @Override
    @Transactional
    public boolean save(DataFieldDef dataFieldDef) {
        // 设置默认值 - 修复field_type字段缺失问题
        if (dataFieldDef.getFieldType() == null || dataFieldDef.getFieldType().trim().isEmpty()) {
            dataFieldDef.setFieldType("COMMON");  // 默认为普通字段
        }

        // ✅ 设置fieldUsage默认值（数据库列要求非空）
        if (dataFieldDef.getFieldUsage() == null || dataFieldDef.getFieldUsage().trim().isEmpty()) {
            dataFieldDef.setFieldUsage("UNUSED");  // 默认为未使用
        }

        // 设置默认状态值（BaseService会自动填充createdBy/createdTime）
        if (dataFieldDef.getIsActive() == null) {
            dataFieldDef.setIsActive(1);
        }
        if (dataFieldDef.getIsDeleted() == null) {
            dataFieldDef.setIsDeleted(0);
        }

        // 调用父类save（自动填充createdBy/createdTime）
        boolean result = super.save(dataFieldDef);

        // 业务逻辑：失效缓存
        if (result && dataFieldDef.getTableCode() != null) {
            cacheService.invalidate(dataFieldDef.getTableCode());
        }
        return result;
    }

    @Override
    @Transactional
    public boolean updateById(DataFieldDef dataFieldDef) {
        DataFieldDef existing = super.getById(dataFieldDef.getId());
        if (existing == null) {
            return false;
        }
        String oldTableCode = existing.getTableCode();

        // 调用父类updateById（自动填充updatedBy/updatedTime）
        boolean result = super.updateById(dataFieldDef);

        // 业务逻辑：失效缓存
        if (result) {
            // 失效旧表和新表的缓存
            if (oldTableCode != null) {
                cacheService.invalidate(oldTableCode);
            }
            if (dataFieldDef.getTableCode() != null &&
                    (oldTableCode == null || !dataFieldDef.getTableCode().equals(oldTableCode))) {
                cacheService.invalidate(dataFieldDef.getTableCode());
            }
        }
        return result;
    }

    @Override
    @Transactional
    public boolean removeById(Long id) {
        DataFieldDef existing = super.getById(id);
        if (existing == null) {
            return false;
        }
        existing.setIsDeleted(1);
        boolean result = super.updateById(existing);
        if (result && existing.getTableCode() != null) {
            cacheService.invalidate(existing.getTableCode());
        }
        return result;
    }

    @Override
    public List<DataFieldDef> listByTableCode(String tableCode) {
        // 使用QueryBuilder简化代码：4行 → 3行
        LambdaQueryWrapper<DataFieldDef> wrapper = QueryBuilder.<DataFieldDef>of()
                .eq(DataFieldDef::getTableCode, tableCode)
                .eq(DataFieldDef::getIsDeleted, 0)
                .build();
        return baseMapper.selectList(wrapper);  // 使用继承的baseMapper
    }
}
