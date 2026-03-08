package com.gdgp.metric.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gdgp.metric.entity.DimFieldDef;
import com.gdgp.metric.service.DimFieldDefService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 维度字段管理Controller
 */
@Api(tags = "维度字段管理")
@RestController
@RequestMapping("/v1/dimension/field")
public class DimFieldDefController {

    private static final Logger logger = LoggerFactory.getLogger(DimFieldDefController.class);

    @Autowired
    private DimFieldDefService dimFieldDefService;

    @Autowired(required = false)
    private JdbcTemplate jdbcTemplate;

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

    /**
     * 同步表字段元数据
     * 从数据库表结构同步字段信息
     */
    @ApiOperation(value = "同步表字段", notes = "从数据库表结构同步字段信息到维度字段定义表")
    @PostMapping("/sync/{tableCode}")
    public Map<String, Object> syncTableFields(@PathVariable String tableCode) {
        Map<String, Object> result = new HashMap<>();

        try {
            logger.info("开始同步表字段元数据: {}", tableCode);

            // 1. 查询数据库表结构
            String sql = "SELECT COLUMN_NAME, DATA_TYPE, COLUMN_COMMENT, COLUMN_KEY " +
                         "FROM INFORMATION_SCHEMA.COLUMNS " +
                         "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? " +
                         "ORDER BY ORDINAL_POSITION";

            List<Map<String, Object>> columns = jdbcTemplate.queryForList(sql, tableCode);

            if (columns.isEmpty()) {
                throw new RuntimeException("表不存在: " + tableCode);
            }

            // 2. 删除已不存在的字段
            List<String> existingColumnNames = columns.stream()
                    .map(col -> (String) col.get("COLUMN_NAME"))
                    .toList();

            LambdaQueryWrapper<DimFieldDef> deleteWrapper = new LambdaQueryWrapper<>();
            deleteWrapper.eq(DimFieldDef::getTableCode, tableCode);
            deleteWrapper.notIn(DimFieldDef::getColumnName, existingColumnNames);
            dimFieldDefService.remove(deleteWrapper);

            int deletedCount = (int) dimFieldDefService.count(deleteWrapper);

            // 3. 插入或更新字段
            int addedCount = 0;
            int updatedCount = 0;

            for (Map<String, Object> column : columns) {
                String columnName = (String) column.get("COLUMN_NAME");
                String dataType = (String) column.get("DATA_TYPE");
                String columnComment = (String) column.get("COLUMN_COMMENT");
                String columnKey = (String) column.get("COLUMN_KEY");

                // 查询是否已存在
                LambdaQueryWrapper<DimFieldDef> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(DimFieldDef::getTableCode, tableCode);
                queryWrapper.eq(DimFieldDef::getColumnName, columnName);
                DimFieldDef existing = dimFieldDefService.getOne(queryWrapper);

                if (existing == null) {
                    // 新增字段
                    DimFieldDef fieldDef = new DimFieldDef();
                    fieldDef.setTableCode(tableCode);
                    fieldDef.setFieldCode(columnName);
                    fieldDef.setColumnName(columnName);
                    fieldDef.setFieldType(dataType);
                    fieldDef.setFieldComment(columnComment);
                    fieldDef.setIsPrimaryKey("PRI".equals(columnKey) ? 1 : 0);
                    fieldDef.setIsDimension(0); // 默认不为维度
                    fieldDef.setDimensionName(columnComment); // 维度名称默认使用列注释

                    dimFieldDefService.save(fieldDef);
                    addedCount++;
                } else {
                    // 更新字段（保留用户的配置）
                    existing.setColumnName(columnName);
                    existing.setFieldType(dataType);
                    // 不更新fieldComment，保留用户配置
                    // 不更新isDimension和dimensionName，保留用户配置

                    dimFieldDefService.updateById(existing);
                    updatedCount++;
                }
            }

            result.put("success", true);
            result.put("message", "同步成功");
            result.put("total", columns.size());
            result.put("added", addedCount);
            result.put("updated", updatedCount);
            result.put("deleted", deletedCount);

            logger.info("同步表字段成功: 总计={}, 新增={}, 更新={}, 删除={}",
                    columns.size(), addedCount, updatedCount, deletedCount);

        } catch (Exception e) {
            logger.error("同步表字段失败: {}", e.getMessage(), e);
            result.put("success", false);
            result.put("message", "同步失败: " + e.getMessage());
        }

        return result;
    }
}
