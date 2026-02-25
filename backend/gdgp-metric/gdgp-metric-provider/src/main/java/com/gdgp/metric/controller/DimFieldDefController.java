package com.gdgp.metric.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gdgp.metric.entity.DimFieldDef;
import com.gdgp.metric.service.DimFieldDefService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 维度字段管理Controller
 */
@RestController
@RequestMapping("/v1/dimension/field")
public class DimFieldDefController {

    @Autowired
    private DimFieldDefService dimFieldDefService;

    /**
     * 查询维度字段列表
     */
    @GetMapping("/list")
    public IPage<DimFieldDef> list(
            @RequestParam(required = false) String tableCode,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<DimFieldDef> page = new Page<>(current, size);
        LambdaQueryWrapper<DimFieldDef> queryWrapper = new LambdaQueryWrapper<>();
        if (tableCode != null && !tableCode.isEmpty()) {
            queryWrapper.eq(DimFieldDef::getTableCode, tableCode);
        }
        queryWrapper.orderByAsc(DimFieldDef::getId);
        return dimFieldDefService.page(page, queryWrapper);
    }

    /**
     * 查询维度字段详情
     */
    @GetMapping("/{id}")
    public DimFieldDef getById(@PathVariable Long id) {
        return dimFieldDefService.getById(id);
    }

    /**
     * 创建维度字段
     */
    @PostMapping
    public boolean create(@RequestBody DimFieldDef dimFieldDef) {
        // 校验参数
        if (dimFieldDef.getTableCode() == null || dimFieldDef.getTableCode().isEmpty()) {
            throw new RuntimeException("维度表编码不能为空");
        }
        if (dimFieldDef.getFieldCode() == null || dimFieldDef.getFieldCode().isEmpty()) {
            throw new RuntimeException("字段编码不能为空");
        }

        // 如果columnName为空，自动使用fieldCode作为默认值
        if (dimFieldDef.getColumnName() == null || dimFieldDef.getColumnName().isEmpty()) {
            dimFieldDef.setColumnName(dimFieldDef.getFieldCode());
        }

        return dimFieldDefService.save(dimFieldDef);
    }

    /**
     * 修改维度字段
     */
    @PutMapping("/{id}")
    public boolean update(@PathVariable Long id, @RequestBody DimFieldDef dimFieldDef) {
        dimFieldDef.setId(id);
        return dimFieldDefService.updateById(dimFieldDef);
    }

    /**
     * 删除维度字段
     */
    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable Long id) {
        return dimFieldDefService.removeById(id);
    }

    /**
     * 批量保存维度字段
     */
    @PostMapping("/batch")
    public boolean batchSave(@RequestBody List<DimFieldDef> fieldList) {
        return dimFieldDefService.saveBatch(fieldList);
    }
}
