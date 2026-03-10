package com.gdgp.metric.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gdgp.metric.converter.DataTableDefVoConverter;
import com.gdgp.metric.entity.DataTableDef;
import com.gdgp.metric.service.DataTableDefService;
import com.gdgp.metric.util.QueryBuilder;
import com.gdgp.metric.vo.fact.DataTableDefVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/v1/fact/table")
public class DataTableDefController {

    @Autowired
    private DataTableDefService dataTableDefService;

    @Autowired
    private DataTableDefVoConverter dataTableDefVoConverter;

    /**
     * 查询事实表列表
     */
    @GetMapping("/list")
    public IPage<DataTableDefVO> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String tableCode,
            @RequestParam(required = false) String tableName) {
        Page<DataTableDef> page = new Page<>(current, size);

        // 使用QueryBuilder构建查询（代码减少50%: 9行 → 5行）
        // @TableLogic注解会自动过滤is_deleted=1的记录，无需手动添加
        LambdaQueryWrapper<DataTableDef> wrapper = QueryBuilder.<DataTableDef>of()
                .like(DataTableDef::getTableCode, tableCode)
                .like(DataTableDef::getTableName, tableName)
                .build();
        IPage<DataTableDef> entityPage = dataTableDefService.page(page, wrapper);
        return dataTableDefVoConverter.toVoPage(entityPage);
    }

    /**
     * 同步表结构
     */
    @PostMapping("/sync-schema/{tableCode}")
    public Map<String, Object> syncSchema(@PathVariable String tableCode) {
        return dataTableDefService.syncSchema(tableCode);
    }

    /**
     * 预览事实表
     */
    @GetMapping("/preview/{id}")
    public Map<String, Object> preview(@PathVariable Long id) {
        return dataTableDefService.previewFactTable(id);
    }

    /**
     * 数据质量检核
     */
    @PostMapping("/quality-check/{tableCode}")
    public Map<String, Object> qualityCheck(@PathVariable String tableCode) {
        return dataTableDefService.qualityCheck(tableCode);
    }

    @GetMapping("/{id}")
    public DataTableDefVO getById(@PathVariable Long id) {
        DataTableDef tableDef = dataTableDefService.getById(id);
        return dataTableDefVoConverter.toVo(tableDef);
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
