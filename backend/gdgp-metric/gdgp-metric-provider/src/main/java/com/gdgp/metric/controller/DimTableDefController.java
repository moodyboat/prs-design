package com.gdgp.metric.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gdgp.metric.dto.DimensionFieldDto;
import com.gdgp.metric.entity.DataSourceConfig;
import com.gdgp.metric.entity.DimTableDef;
import com.gdgp.metric.service.DimTableDefService;
import com.gdgp.metric.service.DataSourceConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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

    /**
     * 查询维度列表（包括维度和属性）
     */
    @GetMapping("/dimension-list")
    public List<Map<String, Object>> getDimensionList() {
        return dimTableDefService.getDimensionList();
    }

    /**
     * 生成维度查询SQL
     */
    @PostMapping("/generate-sql")
    public Map<String, Object> generateDimensionSql(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();

        try {
            String tableCode = (String) params.get("tableCode");
            String columnName = (String) params.get("columnName");
            String dimensionName = (String) params.get("dimensionName");

            if (tableCode == null || tableCode.isEmpty()) {
                throw new RuntimeException("表编码不能为空");
            }

            if (columnName == null || columnName.isEmpty()) {
                throw new RuntimeException("列名不能为空");
            }

            // 调用Service动态生成SQL
            String sql = dimTableDefService.generateDimensionSql(tableCode, columnName, dimensionName);

            result.put("success", true);
            result.put("sql", sql);

        } catch (Exception e) {
            result.put("success", false);
            result.put("sql", null);
            result.put("message", "生成SQL失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 执行维度SQL查询
     */
    @PostMapping("/execute-query")
    public Map<String, Object> executeDimensionQuery(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();

        try {
            String sql = (String) params.get("sql");
            String tableCode = (String) params.get("tableCode");

            if (sql == null || sql.isEmpty()) {
                throw new RuntimeException("SQL不能为空");
            }

            // 执行查询
            List<Map<String, Object>> data = dimTableDefService.executeQuery(tableCode, sql);

            result.put("success", true);
            result.put("data", data);
            result.put("message", "查询成功");

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
            result.put("data", new ArrayList<>());
        }

        return result;
    }

    /**
     * 生成维度脊柱SQL
     */
    @PostMapping("/generate-spine-sql")
    public Map<String, Object> generateDimensionSpineSql(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();

        try {
            List<Map<String, Object>> dimensionFieldsList =
                (List<Map<String, Object>>) params.get("dimensionFields");

            if (dimensionFieldsList == null || dimensionFieldsList.isEmpty()) {
                throw new RuntimeException("维度字段列表不能为空");
            }

            // 转换为DTO对象
            List<DimensionFieldDto> dimensionFields = new ArrayList<>();
            for (Map<String, Object> fieldMap : dimensionFieldsList) {
                String tableCode = (String) fieldMap.get("tableCode");
                String columnName = (String) fieldMap.get("columnName");
                String dimensionName = (String) fieldMap.get("dimensionName");

                if (tableCode == null || tableCode.isEmpty()) {
                    throw new RuntimeException("表编码不能为空");
                }

                if (columnName == null || columnName.isEmpty()) {
                    throw new RuntimeException("列名不能为空");
                }

                dimensionFields.add(new DimensionFieldDto(tableCode, columnName, dimensionName));
            }

            // 调用Service生成维度脊柱SQL
            String sql = dimTableDefService.generateDimensionSpineSql(dimensionFields);

            result.put("success", true);
            result.put("sql", sql);
            result.put("dimensionCount", dimensionFields.size());

        } catch (Exception e) {
            result.put("success", false);
            result.put("sql", null);
            result.put("message", "生成维度脊柱SQL失败: " + e.getMessage());
        }

        return result;
    }
}
