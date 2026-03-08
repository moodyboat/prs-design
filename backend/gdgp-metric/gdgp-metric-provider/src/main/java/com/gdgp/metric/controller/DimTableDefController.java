package com.gdgp.metric.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gdgp.metric.entity.DataSourceConfig;
import com.gdgp.metric.entity.DimTableDef;
import com.gdgp.metric.service.DimTableDefService;
import com.gdgp.metric.service.DataSourceConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/v1/dimension/table")
public class DimTableDefController {

    @Autowired
    private DimTableDefService dimTableDefService;

    @Autowired
    private DataSourceConfigService dataSourceConfigService;

    @GetMapping("/list")
    public IPage<DimTableDef> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String tableCode,
            @RequestParam(required = false) String tableName,
            @RequestParam(required = false) String tableComment,
            @RequestParam(required = false) String tableType) {
        Page<DimTableDef> page = new Page<>(current, size);
        return dimTableDefService.queryPage(page, tableCode, tableName, tableComment, tableType);
    }

    @GetMapping("/{id}")
    public DimTableDef getById(@PathVariable Long id) {
        DimTableDef tableDef = dimTableDefService.getById(id);
        if (tableDef != null && tableDef.getSourceId() != null) {
            DataSourceConfig config = dataSourceConfigService.getById(tableDef.getSourceId());
            if (config != null) {
                tableDef.setSourceName(config.getSourceName());
            }
        }
        return tableDef;
    }

    @GetMapping("/preview/{id}")
    public Map<String, Object> preview(@PathVariable Long id) {
        return dimTableDefService.previewDimensionTable(id);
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
