package com.gdgp.metric.controller;

import com.gdgp.metric.entity.DataFieldDef;
import com.gdgp.metric.service.DataFieldDefService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 字段用途配置
 */
@RestController
@RequestMapping("/v1/data-table/field/usage")
public class FieldUsageController {

    @Autowired
    private DataFieldDefService dataFieldDefService;

    /**
     * 查询字段用途列表
     */
    @GetMapping("/list")
    public List<DataFieldDef> list(@RequestParam String tableCode) {
        return dataFieldDefService.listByTableCode(tableCode);
    }

    /**
     * 查询字段详情
     */
    @GetMapping("/{id}")
    public DataFieldDef getById(@PathVariable Long id) {
        return dataFieldDefService.getById(id);
    }

    /**
     * 保存字段用途配置
     */
    @PostMapping
    public boolean save(@RequestBody DataFieldDef fieldDef) {
        DataFieldDef existing = dataFieldDefService.getById(fieldDef.getId());
        if (existing == null) {
            return false;
        }
        existing.setFieldUsage(fieldDef.getFieldUsage());
        // ✅ 移除硬编码审计字段，BaseService 会自动填充
        return dataFieldDefService.updateById(existing);
    }

    /**
     * 删除字段用途配置
     */
    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable Long id) {
        return dataFieldDefService.removeById(id);
    }
}
