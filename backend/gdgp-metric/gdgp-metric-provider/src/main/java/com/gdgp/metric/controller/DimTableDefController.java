package com.gdgp.metric.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gdgp.metric.entity.DimTableDef;
import com.gdgp.metric.service.DimTableDefService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/dimension/table")
public class DimTableDefController {

    @Autowired
    private DimTableDefService dimTableDefService;

    @PostMapping("/list")
    public IPage<DimTableDef> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<DimTableDef> page = new Page<>(current, size);
        return dimTableDefService.page(page);
    }

    @GetMapping("/{id}")
    public DimTableDef getById(@PathVariable Long id) {
        return dimTableDefService.getById(id);
    }

    @PostMapping
    public boolean create(@RequestBody DimTableDef tableDef) {
        // 默认维度表不允许删除
        if ("default".equals(tableDef.getTableType())) {
            throw new RuntimeException("不允许创建默认维度表");
        }
        return dimTableDefService.save(tableDef);
    }

    @PutMapping
    public boolean update(@RequestBody DimTableDef tableDef) {
        // 默认维度表不允许修改
        DimTableDef existing = dimTableDefService.getById(tableDef.getId());
        if ("default".equals(existing.getTableType())) {
            throw new RuntimeException("默认维度表不允许修改");
        }
        return dimTableDefService.updateById(tableDef);
    }

    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable Long id) {
        // 默认维度表不允许删除
        DimTableDef existing = dimTableDefService.getById(id);
        if ("default".equals(existing.getTableType())) {
            throw new RuntimeException("默认维度表不允许删除");
        }
        return dimTableDefService.removeById(id);
    }
}
