package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gdgp.metric.entity.DataFieldDef;
import com.gdgp.metric.mapper.DataFieldDefMapper;
import com.gdgp.metric.service.DataFieldDefService;
import com.gdgp.metric.service.FieldMappingCacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 数据字段服务实现
 */
@Service
public class DataFieldDefServiceImpl implements DataFieldDefService {

    @Autowired
    private DataFieldDefMapper dataFieldDefMapper;

    @Autowired
    private FieldMappingCacheService cacheService;

    @Override
    public IPage<DataFieldDef> page(Page<DataFieldDef> page, LambdaQueryWrapper<DataFieldDef> queryWrapper) {
        return dataFieldDefMapper.selectPage(page, queryWrapper);
    }

    @Override
    public DataFieldDef getById(Long id) {
        return dataFieldDefMapper.selectById(id);
    }

    @Override
    @Transactional
    public boolean save(DataFieldDef dataFieldDef) {
        // 设置默认值 - 修复field_type字段缺失问题
        if (dataFieldDef.getFieldType() == null || dataFieldDef.getFieldType().trim().isEmpty()) {
            dataFieldDef.setFieldType("COMMON");  // 默认为普通字段
        }

        if (dataFieldDef.getCreatedBy() == null) {
            dataFieldDef.setCreatedBy("admin");
        }
        if (dataFieldDef.getCreatedTime() == null) {
            dataFieldDef.setCreatedTime(LocalDateTime.now());
        }
        if (dataFieldDef.getIsActive() == null) {
            dataFieldDef.setIsActive(1);
        }
        if (dataFieldDef.getIsDeleted() == null) {
            dataFieldDef.setIsDeleted(0);
        }
        boolean result = dataFieldDefMapper.insert(dataFieldDef) > 0;
        if (result && dataFieldDef.getTableCode() != null) {
            cacheService.invalidate(dataFieldDef.getTableCode());
        }
        return result;
    }

    @Override
    @Transactional
    public boolean updateById(DataFieldDef dataFieldDef) {
        DataFieldDef existing = dataFieldDefMapper.selectById(dataFieldDef.getId());
        if (existing == null) {
            return false;
        }
        String oldTableCode = existing.getTableCode();
        dataFieldDef.setUpdatedBy("admin");
        dataFieldDef.setUpdatedTime(LocalDateTime.now());
        boolean result = dataFieldDefMapper.updateById(dataFieldDef) > 0;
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
        DataFieldDef existing = dataFieldDefMapper.selectById(id);
        if (existing == null) {
            return false;
        }
        existing.setIsDeleted(1);
        boolean result = dataFieldDefMapper.updateById(existing) > 0;
        if (result && existing.getTableCode() != null) {
            cacheService.invalidate(existing.getTableCode());
        }
        return result;
    }

    @Override
    public List<DataFieldDef> listByTableCode(String tableCode) {
        LambdaQueryWrapper<DataFieldDef> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DataFieldDef::getTableCode, tableCode);
        wrapper.eq(DataFieldDef::getIsDeleted, 0);
        return dataFieldDefMapper.selectList(wrapper);
    }
}
