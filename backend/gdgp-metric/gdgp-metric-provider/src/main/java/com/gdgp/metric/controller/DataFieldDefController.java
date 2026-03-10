package com.gdgp.metric.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gdgp.metric.entity.DataFieldDef;
import com.gdgp.metric.service.DataFieldDefService;
import com.gdgp.metric.util.QueryBuilder;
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
    @GetMapping("/list")
    public IPage<DataFieldDef> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String tableCode,
            @RequestParam(required = false) String fieldCode,
            @RequestParam(required = false) String columnName) {
        Page<DataFieldDef> page = new Page<>(current, size);

        // 使用QueryBuilder构建查询（代码减少50%: 12行 → 6行）
        LambdaQueryWrapper<DataFieldDef> wrapper = QueryBuilder.<DataFieldDef>of()
                .eq(DataFieldDef::getTableCode, tableCode)
                .like(DataFieldDef::getFieldCode, fieldCode)
                .like(DataFieldDef::getColumnName, columnName)
                .build();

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
        // ✅ 移除硬编码审计字段，BaseService 会自动填充
        dataFieldDef.setIsActive(1);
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
        // ✅ 移除硬编码审计字段，BaseService 会自动填充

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

        return dataFieldDefService.updateById(existing);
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

            // ✅ 更新字段别名
            if (field.getFieldAlias() != null) {
                existing.setFieldAlias(field.getFieldAlias());
            }
            // ✅ 更新字段用途（支持清空操作，清空时设置为 "none"）
            if (field.getFieldUsage() != null) {
                String usage = field.getFieldUsage();
                // 如果传递的是空字符串，设置为 "none"
                if (usage.isEmpty()) {
                    usage = "none";
                }
                existing.setFieldUsage(usage);
            }
            // ✅ 更新维度绑定（支持 null，表示清空）
            existing.setDimensionFieldCode(field.getDimensionFieldCode());
            if (field.getIsEnable() != null) {
                existing.setIsEnable(field.getIsEnable());
            }

            // ✅ 移除硬编码审计字段，BaseService 会自动填充

            dataFieldDefService.updateById(existing);
        }

        return true;
    }
}
