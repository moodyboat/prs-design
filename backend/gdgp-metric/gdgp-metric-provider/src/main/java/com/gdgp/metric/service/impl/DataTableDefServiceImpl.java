package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gdgp.metric.entity.DataTableDef;
import com.gdgp.metric.mapper.DataTableDefMapper;
import com.gdgp.metric.service.DataTableDefService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class DataTableDefServiceImpl extends ServiceImpl<DataTableDefMapper, DataTableDef>
        implements DataTableDefService {

    @Override
    public IPage<DataTableDef> page(Page<DataTableDef> page, LambdaQueryWrapper<DataTableDef> queryWrapper) {
        return baseMapper.selectPage(page, queryWrapper);
    }

    @Override
    @Transactional
    public boolean save(DataTableDef dataTableDef) {
        if (dataTableDef.getCreatedBy() == null) {
            dataTableDef.setCreatedBy("admin");
        }
        if (dataTableDef.getCreatedTime() == null) {
            dataTableDef.setCreatedTime(LocalDateTime.now());
        }
        if (dataTableDef.getIsActive() == null) {
            dataTableDef.setIsActive(1);
        }
        if (dataTableDef.getIsDeleted() == null) {
            dataTableDef.setIsDeleted(0);
        }
        return baseMapper.insert(dataTableDef) > 0;
    }

    @Override
    @Transactional
    public boolean updateById(DataTableDef dataTableDef) {
        DataTableDef existing = baseMapper.selectById(dataTableDef.getId());
        if (existing == null) {
            return false;
        }
        dataTableDef.setUpdatedBy("admin");
        dataTableDef.setUpdatedTime(LocalDateTime.now());
        return baseMapper.updateById(dataTableDef) > 0;
    }

    @Override
    @Transactional
    public boolean removeById(Long id) {
        DataTableDef dataTableDef = baseMapper.selectById(id);
        if (dataTableDef == null) {
            return false;
        }
        dataTableDef.setIsDeleted(1);
        return baseMapper.updateById(dataTableDef) > 0;
    }

    @Override
    public boolean syncSchema(String tableCode) {
        // TODO: Implement schema synchronization logic
        // This would query the database schema and sync fields to data_field_def table
        return true;
    }
}
