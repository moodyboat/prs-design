package com.gdgp.metric.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gdgp.metric.entity.DataTableDef;
import com.gdgp.metric.service.DataTableDefService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/v1/fact/table")
public class DataTableDefController {

    @Autowired
    private DataTableDefService dataTableDefService;

    /**
     * 查询事实表列表
     */
    @PostMapping("/list")
    public IPage<DataTableDef> list(@RequestBody DataTableDef query) {
        Page<DataTableDef> page = new Page<>(query.getCurrent(), query.getSize());
        LambdaQueryWrapper<DataTableDef> wrapper = new LambdaQueryWrapper<>();
        // Only apply LIKE filter if parameter is not null/empty
        if (query.getTableCode() != null && !query.getTableCode().isEmpty()) {
            wrapper.like(DataTableDef::getTableCode, query.getTableCode());
        }
        if (query.getTableName() != null && !query.getTableName().isEmpty()) {
            wrapper.like(DataTableDef::getTableName, query.getTableName());
        }
        wrapper.eq(DataTableDef::getIsDeleted, 0);
        return dataTableDefService.page(page, wrapper);
    }

    /**
     * 同步表结构
     */
    @PostMapping("/sync-schema/{tableCode}")
    public boolean syncSchema(@PathVariable String tableCode) {
        return dataTableDefService.syncSchema(tableCode);
    }

    @GetMapping("/{id}")
    public DataTableDef getById(@PathVariable Long id) {
        return dataTableDefService.getById(id);
    }

    @PostMapping
    public boolean create(@RequestBody DataTableDef tableDef) {
        return dataTableDefService.save(tableDef);
    }

    @PutMapping
    public boolean update(@RequestBody DataTableDef tableDef) {
        return dataTableDefService.updateById(tableDef);
    }

    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable Long id) {
        return dataTableDefService.removeById(id);
    }
}
