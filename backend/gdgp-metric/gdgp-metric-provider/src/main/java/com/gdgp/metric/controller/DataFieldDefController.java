package com.gdgp.metric.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gdgp.metric.entity.DataFieldDef;
import com.gdgp.metric.service.DataFieldDefService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 数据字段管理
 */
@RestController
@RequestMapping("/v1/data-table/field")
public class DataFieldDefController {

    @Autowired
    private DataFieldDefService dataFieldDefService;

    /**
     * 查询字段列表
     */
    @PostMapping("/list")
    public IPage<DataFieldDef> list(@RequestBody DataFieldDef query) {
        Page<DataFieldDef> page = new Page<>(query.getCurrent(), query.getSize());
        LambdaQueryWrapper<DataFieldDef> wrapper = new LambdaQueryWrapper<>();

        // tableCode 必须精确匹配（主查询条件）
        wrapper.eq(DataFieldDef::getTableCode, query.getTableCode())
                .eq(DataFieldDef::getIsDeleted, 0);

        // fieldCode 和 columnName 只有在提供了非空值时才使用 LIKE（搜索条件）
        if (query.getFieldCode() != null && !query.getFieldCode().isEmpty()) {
            wrapper.like(DataFieldDef::getFieldCode, query.getFieldCode());
        }
        if (query.getColumnName() != null && !query.getColumnName().isEmpty()) {
            wrapper.like(DataFieldDef::getColumnName, query.getColumnName());
        }

        dataFieldDefService.page(page, wrapper);
        return page;
    }

    /**
     * 查询字段详情
     */
    @GetMapping("/{id}")
    public DataFieldDef getById(@PathVariable Long id) {
        return dataFieldDefService.getById(id);
    }

    /**
     * 创建字段
     */
    @PostMapping
    public boolean create(@RequestBody DataFieldDef dataFieldDef) {
        dataFieldDef.setCreatedBy("admin");
        dataFieldDef.setCreatedTime(LocalDateTime.now());
        dataFieldDef.setIsActive(1);
        dataFieldDef.setIsDeleted(0);
        // 设置默认的field_usage值
        if (dataFieldDef.getFieldUsage() == null || dataFieldDef.getFieldUsage().isEmpty()) {
            dataFieldDef.setFieldUsage("none");
        }
        return dataFieldDefService.save(dataFieldDef);
    }

    /**
     * 更新字段
     */
    @PutMapping
    public boolean update(@RequestBody DataFieldDef dataFieldDef) {
        DataFieldDef existing = dataFieldDefService.getById(dataFieldDef.getId());
        if (existing == null) {
            return false;
        }
        dataFieldDef.setUpdatedBy("admin");
        dataFieldDef.setUpdatedTime(LocalDateTime.now());

        // 更新允许的字段
        if (dataFieldDef.getTableCode() != null) {
            existing.setTableCode(dataFieldDef.getTableCode());
        }
        if (dataFieldDef.getColumnName() != null) {
            existing.setColumnName(dataFieldDef.getColumnName());
        }
        if (dataFieldDef.getFieldAlias() != null) {
            existing.setFieldAlias(dataFieldDef.getFieldAlias());
        }
        if (dataFieldDef.getFieldType() != null) {
            existing.setFieldType(dataFieldDef.getFieldType());
        }
        if (dataFieldDef.getDataType() != null) {
            existing.setDataType(dataFieldDef.getDataType());
        }
        if (dataFieldDef.getFieldLength() != null) {
            existing.setFieldLength(dataFieldDef.getFieldLength());
        }
        if (dataFieldDef.getFieldUsage() != null) {
            existing.setFieldUsage(dataFieldDef.getFieldUsage());
        }
        if (dataFieldDef.getFieldComment() != null) {
            existing.setFieldComment(dataFieldDef.getFieldComment());
        }
        if (dataFieldDef.getIsActive() != null) {
            existing.setIsActive(dataFieldDef.getIsActive());
        }
        if (dataFieldDef.getIsEnable() != null) {
            existing.setIsEnable(dataFieldDef.getIsEnable());
        }

        return dataFieldDefService.updateById(dataFieldDef);
    }

    /**
     * 删除字段
     */
    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable Long id) {
        return dataFieldDefService.removeById(id);
    }

    /**
     * 批量更新字段
     */
    @PostMapping("/batch")
    public boolean batchUpdate(@RequestBody List<DataFieldDef> fields) {
        if (fields == null || fields.isEmpty()) {
            return false;
        }

        for (DataFieldDef field : fields) {
            if (field.getId() == null) {
                continue;
            }

            DataFieldDef existing = dataFieldDefService.getById(field.getId());
            if (existing == null) {
                continue;
            }

            // Update allowed fields
            if (field.getFieldAlias() != null) {
                existing.setFieldAlias(field.getFieldAlias());
            }
            if (field.getFieldUsage() != null) {
                existing.setFieldUsage(field.getFieldUsage());
            }
            if (field.getDimensionFieldCode() != null) {
                existing.setDimensionFieldCode(field.getDimensionFieldCode());
            }
            if (field.getIsEnable() != null) {
                existing.setIsEnable(field.getIsEnable());
            }

            existing.setUpdatedBy("admin");
            existing.setUpdatedTime(LocalDateTime.now());

            dataFieldDefService.updateById(existing);
        }

        return true;
    }
}
