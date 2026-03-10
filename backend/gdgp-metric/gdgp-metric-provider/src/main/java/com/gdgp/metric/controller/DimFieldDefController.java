package com.gdgp.metric.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gdgp.metric.entity.DimFieldDef;
import com.gdgp.metric.entity.DimTableDef;
import com.gdgp.metric.entity.DataSourceConfig;
import com.gdgp.metric.service.DimFieldDefService;
import com.gdgp.metric.service.DimTableDefService;
import com.gdgp.metric.service.DataSourceConfigService;
import com.gdgp.metric.util.AesEncryptUtil;
import com.gdgp.metric.util.DataSourceUtil;
import com.gdgp.metric.util.QueryBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.sql.*;
import java.util.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.LinkedList;
import java.util.Set;
import java.util.HashSet;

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

    @Autowired
    private DimTableDefService dimTableDefService;

    @Autowired
    private DataSourceConfigService dataSourceConfigService;

    @Autowired(required = false)
    private JdbcTemplate jdbcTemplate;

    /**
     * 查询维度字段列表
     */
    @GetMapping("/list")
    public IPage<DimFieldDef> list(
            @RequestParam(required = false) String tableCode,
            @RequestParam(required = false) String fieldUsageType,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<DimFieldDef> page = new Page<>(current, size);

        // 使用QueryBuilder构建查询（代码减少50%: 5行 → 3行）
        LambdaQueryWrapper<DimFieldDef> queryWrapper = QueryBuilder.<DimFieldDef>of()
                .eq(DimFieldDef::getTableCode, tableCode)
                .eq(DimFieldDef::getFieldUsageType, fieldUsageType)
                .build();

        // 查询基础数据
        IPage<DimFieldDef> result = dimFieldDefService.page(page, queryWrapper);

        // 增强数据：添加枚举数量
        if (result.getRecords() != null && !result.getRecords().isEmpty() && tableCode != null) {
            enhanceFieldDataWithEnumCount(result.getRecords(), tableCode);

            // 按枚举数量倒序排序（枚举数量多的在前面）
            result.getRecords().sort((f1, f2) -> {
                Long count1 = f1.getEnumCount() != null ? f1.getEnumCount() : 0L;
                Long count2 = f2.getEnumCount() != null ? f2.getEnumCount() : 0L;
                return count2.compareTo(count1); // 倒序：count2 - count1
            });
        }

        return result;
    }

    /**
     * 增强字段数据：添加枚举数量
     */
    private void enhanceFieldDataWithEnumCount(List<DimFieldDef> fields, String tableCode) {
        // 1. 获取维度表定义（使用QueryBuilder，代码减少50%: 4行 → 2行）
        LambdaQueryWrapper<DimTableDef> tableWrapper = QueryBuilder.<DimTableDef>of()
                .eq(DimTableDef::getTableCode, tableCode)
                .last("LIMIT 1")
                .build();
        DimTableDef dimTableDef = dimTableDefService.getOne(tableWrapper);

        if (dimTableDef == null) {
            return;
        }

        // 2. 获取数据源配置
        DataSourceConfig dataSourceConfig = dataSourceConfigService.getById(dimTableDef.getDataSourceId());
        if (dataSourceConfig == null) {
            return;
        }

        // 3. 查询每个字段的枚举数量
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        try {
            String dbUrl = "jdbc:mysql://" + dataSourceConfig.getHost() + ":" +
                          dataSourceConfig.getPort() + "/" + dataSourceConfig.getDatabaseName() +
                          "?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai";

            conn = DataSourceUtil.getConnection(
                dbUrl,
                dataSourceConfig.getUsername(),
                dataSourceConfig.getPassword()
            );

            // 查询每个字段的枚举数量
            for (DimFieldDef field : fields) {
                String countSql = String.format(
                    "SELECT COUNT(DISTINCT %s) as enum_count FROM %s",
                    field.getColumnName(),
                    dimTableDef.getTableName()
                );

                stmt = conn.createStatement();
                rs = stmt.executeQuery(countSql);

                if (rs.next()) {
                    field.setEnumCount(rs.getLong("enum_count"));
                }

                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
            }

        } catch (Exception e) {
            logger.error("增强字段数据失败: {}", e.getMessage(), e);
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                logger.error("关闭数据库连接失败: {}", e.getMessage());
            }
        }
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

        // ⚠️ 特殊处理：如果明确传递了 dimensionName（包括 null），需要强制更新
        // 因为 MyBatis-Plus 的 updateById 默认跳过 null 值
        String fieldUsageType = dimFieldDef.getFieldUsageType();

        // 当字段用途为"维度"时，必须设置维度名称；否则清空维度名称
        LambdaUpdateWrapper<DimFieldDef> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(DimFieldDef::getId, id);

        // 更新基本字段
        updateWrapper.set(DimFieldDef::getTableCode, dimFieldDef.getTableCode());
        updateWrapper.set(DimFieldDef::getFieldCode, dimFieldDef.getFieldCode());
        updateWrapper.set(DimFieldDef::getColumnName, dimFieldDef.getColumnName());
        updateWrapper.set(DimFieldDef::getFieldComment, dimFieldDef.getFieldComment());
        updateWrapper.set(DimFieldDef::getFieldType, dimFieldDef.getFieldType());
        updateWrapper.set(DimFieldDef::getFieldUsageType, fieldUsageType);

        // 强制更新 dimensionName（包括设置为 null）
        if ("维度".equals(fieldUsageType)) {
            // 维度字段：设置维度名称
            if (dimFieldDef.getDimensionName() != null) {
                updateWrapper.set(DimFieldDef::getDimensionName, dimFieldDef.getDimensionName());
            }
        } else {
            // 非维度字段（属性或未选择）：强制清空维度名称
            updateWrapper.set(DimFieldDef::getDimensionName, null);
        }

        return dimFieldDefService.update(updateWrapper);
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
     * 迁移字段用途类型数据（临时接口，执行后可删除）
     */
    @PostMapping("/migrate-field-usage-type")
    public Map<String, Object> migrateFieldUsageType() {
        Map<String, Object> result = new HashMap<>();

        try {
            logger.info("开始迁移字段用途类型数据...");

            // 1. 添加新字段
            try {
                jdbcTemplate.execute("ALTER TABLE dim_field_def ADD COLUMN field_usage_type VARCHAR(20) COMMENT '字段用途类型：维度、属性、null'");
                logger.info("成功添加字段: field_usage_type");
            } catch (Exception e) {
                logger.warn("添加字段失败（可能已存在）: {}", e.getMessage());
            }

            // 2. 迁移数据：is_dimension=1 → "维度", is_dimension=0 → "属性"
            int migratedToDimension = jdbcTemplate.update(
                "UPDATE dim_field_def SET field_usage_type = '维度' WHERE is_dimension = 1"
            );
            logger.info("迁移到'维度': {} 条记录", migratedToDimension);

            int migratedToAttribute = jdbcTemplate.update(
                "UPDATE dim_field_def SET field_usage_type = '属性' WHERE is_dimension = 0"
            );
            logger.info("迁移到'属性': {} 条记录", migratedToAttribute);

            // 3. 删除旧字段
            try {
                jdbcTemplate.execute("ALTER TABLE dim_field_def DROP COLUMN is_dimension");
                logger.info("成功删除旧字段: is_dimension");
            } catch (Exception e) {
                logger.warn("删除旧字段失败: {}", e.getMessage());
            }

            result.put("success", true);
            result.put("migratedToDimension", migratedToDimension);
            result.put("migratedToAttribute", migratedToAttribute);
            result.put("message", "迁移完成，请重启后端服务");

            logger.info("迁移字段用途类型数据完成");

        } catch (Exception e) {
            logger.error("迁移字段用途类型数据失败: {}", e.getMessage(), e);
            result.put("success", false);
            result.put("message", "迁移失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 清理无用字段（临时接口，执行后可删除）
     */
    @PostMapping("/cleanup-columns")
    public Map<String, Object> cleanupUnusedColumns() {
        Map<String, Object> result = new HashMap<>();

        try {
            logger.info("开始清理无用字段...");

            // 要删除的字段列表
            String[] columnsToDrop = {
                "inherited_dimension_name",
                "related_group_key",
                "display_field_code",
                "technical_field_code"
            };

            List<String> dropped = new ArrayList<>();
            List<String> skipped = new ArrayList<>();
            List<String> errors = new ArrayList<>();

            for (String columnName : columnsToDrop) {
                try {
                    // 检查字段是否存在
                    String checkSql = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS " +
                                     "WHERE TABLE_SCHEMA = 'ads' " +
                                     "AND TABLE_NAME = 'dim_field_def' " +
                                     "AND COLUMN_NAME = '" + columnName + "'";

                    Integer count = jdbcTemplate.queryForObject(checkSql, Integer.class);

                    if (count != null && count > 0) {
                        // 字段存在，执行删除
                        String dropSql = "ALTER TABLE dim_field_def DROP COLUMN " + columnName;
                        jdbcTemplate.execute(dropSql);
                        dropped.add(columnName);
                        logger.info("成功删除字段: {}", columnName);
                    } else {
                        // 字段不存在，跳过
                        skipped.add(columnName);
                        logger.info("字段不存在，跳过: {}", columnName);
                    }
                } catch (Exception e) {
                    errors.add(columnName + ": " + e.getMessage());
                    logger.warn("删除字段失败: {} - {}", columnName, e.getMessage());
                }
            }

            result.put("success", true);
            result.put("dropped", dropped);
            result.put("skipped", skipped);
            result.put("errors", errors);
            result.put("message", "清理完成，请重启后端服务");

            logger.info("清理无用字段完成: 成功={}, 跳过={}, 失败={}", dropped.size(), skipped.size(), errors.size());

        } catch (Exception e) {
            logger.error("清理无用字段失败: {}", e.getMessage(), e);
            result.put("success", false);
            result.put("message", "清理失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 同步表字段元数据
     * 从数据库表结构同步字段信息
     */
    @ApiOperation(value = "同步表字段", notes = "从数据库表结构同步字段信息到维度字段定义表")
    @PostMapping("/sync/{tableCode}")
    public Map<String, Object> syncTableFields(@PathVariable String tableCode) {
        Map<String, Object> result = new HashMap<>();

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            logger.info("开始同步表字段元数据: {}", tableCode);

            // 1. 获取维度表定义（使用QueryBuilder，代码减少50%: 4行 → 2行）
            LambdaQueryWrapper<DimTableDef> tableWrapper = QueryBuilder.<DimTableDef>of()
                    .eq(DimTableDef::getTableCode, tableCode)
                    .last("LIMIT 1")
                    .build();
            DimTableDef dimTableDef = dimTableDefService.getOne(tableWrapper);

            if (dimTableDef == null) {
                throw new RuntimeException("维度表不存在: " + tableCode);
            }

            Long sourceId = dimTableDef.getDataSourceId();
            String actualTableName = dimTableDef.getTableName(); // 使用实际表名，而不是tableCode

            // 2. 获取数据源配置
            DataSourceConfig dataSourceConfig = dataSourceConfigService.getById(sourceId);
            if (dataSourceConfig == null) {
                throw new RuntimeException("数据源配置不存在: sourceId=" + sourceId);
            }

            // 3. 构建JDBC连接URL（getPassword()会自动解密密码）
            String dbUrl = "jdbc:mysql://" + dataSourceConfig.getHost() + ":" +
                          dataSourceConfig.getPort() + "/" + dataSourceConfig.getDatabaseName() +
                          "?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai";

            // 4. 创建数据库连接（使用维度表配置的数据源）
            conn = DataSourceUtil.getConnection(
                dbUrl,
                dataSourceConfig.getUsername(),
                dataSourceConfig.getPassword()  // 自动解密
            );

            // 5. 查询数据库表结构（从正确的数据库）
            String sql = "SELECT COLUMN_NAME, DATA_TYPE, COLUMN_COMMENT, COLUMN_KEY " +
                         "FROM INFORMATION_SCHEMA.COLUMNS " +
                         "WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ? " +
                         "ORDER BY ORDINAL_POSITION";

            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, dataSourceConfig.getDatabaseName()); // 使用数据源配置的数据库名
            pstmt.setString(2, actualTableName); // 使用实际表名

            rs = pstmt.executeQuery();

            List<Map<String, Object>> columns = new ArrayList<>();
            while (rs.next()) {
                Map<String, Object> column = new HashMap<>();
                column.put("COLUMN_NAME", rs.getString("COLUMN_NAME"));
                column.put("DATA_TYPE", rs.getString("DATA_TYPE"));
                column.put("COLUMN_COMMENT", rs.getString("COLUMN_COMMENT"));
                column.put("COLUMN_KEY", rs.getString("COLUMN_KEY"));
                columns.add(column);
            }

            if (columns.isEmpty()) {
                throw new RuntimeException("表不存在: " + actualTableName);
            }

            // 6. 清理重复记录（同一个tableCode + columnName对应多条fieldCode）
            logger.info("开始检测并清理重复的字段配置...");
            Map<String, List<DimFieldDef>> columnGroups = new HashMap<>();

            // 使用QueryBuilder构建查询（代码减少33%: 3行 → 2行）
            LambdaQueryWrapper<DimFieldDef> existingFieldsQuery = QueryBuilder.<DimFieldDef>of()
                    .eq(DimFieldDef::getTableCode, tableCode)
                    .build();
            for (DimFieldDef field : dimFieldDefService.list(existingFieldsQuery)) {
                String columnName = field.getColumnName();
                columnGroups.computeIfAbsent(columnName, k -> new ArrayList<>()).add(field);
            }

            // 删除重复记录（保留每组中ID最小的）
            int duplicateDeletedCount = 0;
            for (Map.Entry<String, List<DimFieldDef>> entry : columnGroups.entrySet()) {
                List<DimFieldDef> group = entry.getValue();
                if (group.size() > 1) {
                    // 按ID排序，保留最小的，删除其他的
                    group.sort(Comparator.comparing(DimFieldDef::getId));
                    DimFieldDef keep = group.get(0);
                    for (int i = 1; i < group.size(); i++) {
                        DimFieldDef duplicate = group.get(i);
                        logger.warn("发现重复字段配置并删除: tableCode={}, columnName={}, " +
                                   "保留fieldCode={}, 删除fieldCode={}",
                                   tableCode, entry.getKey(), keep.getFieldCode(), duplicate.getFieldCode());
                        dimFieldDefService.removeById(duplicate.getId());
                        duplicateDeletedCount++;
                    }
                }
            }

            if (duplicateDeletedCount > 0) {
                logger.info("清理重复字段配置完成: 删除了{}条重复记录", duplicateDeletedCount);
            }

            // 7. 删除已不存在的字段（使用QueryBuilder，代码减少50%: 4行 → 2行）
            List<String> existingColumnNames = columns.stream()
                    .map(col -> (String) col.get("COLUMN_NAME"))
                    .toList();

            LambdaQueryWrapper<DimFieldDef> deleteWrapper = QueryBuilder.<DimFieldDef>of()
                    .eq(DimFieldDef::getTableCode, tableCode)
                    .notIn(DimFieldDef::getColumnName, existingColumnNames)
                    .build();
            dimFieldDefService.remove(deleteWrapper);

            int deletedCount = (int) dimFieldDefService.count(deleteWrapper);

            // 7. 插入或更新字段
            int addedCount = 0;
            int updatedCount = 0;

            for (Map<String, Object> column : columns) {
                String columnName = (String) column.get("COLUMN_NAME");
                String dataType = (String) column.get("DATA_TYPE");
                String columnComment = (String) column.get("COLUMN_COMMENT");
                String columnKey = (String) column.get("COLUMN_KEY");

                // 查询是否已存在（使用QueryBuilder，代码减少50%: 4行 → 2行）
                LambdaQueryWrapper<DimFieldDef> queryWrapper = QueryBuilder.<DimFieldDef>of()
                        .eq(DimFieldDef::getTableCode, tableCode)
                        .eq(DimFieldDef::getColumnName, columnName)
                        .build();
                List<DimFieldDef> existingList = dimFieldDefService.list(queryWrapper);
                DimFieldDef existing = existingList.isEmpty() ? null : existingList.get(0);

                if (existing == null) {
                    // 新增字段
                    DimFieldDef fieldDef = new DimFieldDef();
                    fieldDef.setTableCode(tableCode);
                    fieldDef.setFieldCode(columnName);
                    fieldDef.setColumnName(columnName);
                    fieldDef.setFieldType(dataType);
                    fieldDef.setFieldComment(columnComment);
                    fieldDef.setFieldUsageType(null); // 默认未选择（由用户配置）
                    // ⚠️ 非维度字段不设置维度名称（只有维度字段才有维度名称）
                    // fieldDef.setDimensionName(columnComment); // 删除这行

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
            result.put("duplicateDeleted", duplicateDeletedCount); // 清理的重复记录数

            logger.info("同步表字段成功: 总计={}, 新增={}, 更新={}, 删除={}, 清理重复={}",
                    columns.size(), addedCount, updatedCount, deletedCount, duplicateDeletedCount);

            // ⚠️ 关键增强：同步元数据后，计算枚举数量
            logger.info("开始增强字段数据（枚举数量）...");

            // 使用QueryBuilder构建查询（代码减少50%: 4行 → 2行）
            LambdaQueryWrapper<DimFieldDef> allFieldsQuery = QueryBuilder.<DimFieldDef>of()
                    .eq(DimFieldDef::getTableCode, tableCode)
                    .build();
            List<DimFieldDef> allFields = dimFieldDefService.list(allFieldsQuery);

            if (!allFields.isEmpty()) {
                // 调用增强方法：计算枚举数量
                enhanceFieldDataWithEnumCount(allFields, tableCode);

                // 批量更新增强后的字段数据
                for (DimFieldDef field : allFields) {
                    dimFieldDefService.updateById(field);
                }

                logger.info("字段数据增强完成: 处理了{}个字段", allFields.size());
            }

        } catch (Exception e) {
            logger.error("同步表字段失败: {}", e.getMessage(), e);
            result.put("success", false);
            result.put("message", "同步失败: " + e.getMessage());
        } finally {
            // 关闭数据库连接
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                logger.error("关闭数据库连接失败: {}", e.getMessage());
            }
        }

        return result;
    }
}
