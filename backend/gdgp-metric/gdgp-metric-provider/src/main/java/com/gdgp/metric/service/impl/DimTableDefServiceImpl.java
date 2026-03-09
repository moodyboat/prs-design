package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gdgp.metric.dto.DimensionFieldDto;
import com.gdgp.metric.entity.DataSourceConfig;
import com.gdgp.metric.entity.DimFieldDef;
import com.gdgp.metric.entity.DimTableDef;
import com.gdgp.metric.mapper.DimTableDefMapper;
import com.gdgp.metric.service.DataSourceConfigService;
import com.gdgp.metric.service.DimFieldDefService;
import com.gdgp.metric.service.DimTableDefService;
import com.gdgp.metric.util.DataSourceUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.sql.*;
import java.util.*;

@Service
public class DimTableDefServiceImpl extends ServiceImpl<DimTableDefMapper, DimTableDef>
        implements DimTableDefService {

    @Autowired
    private DimFieldDefService dimFieldDefService;

    @Autowired
    private DataSourceConfigService dataSourceConfigService;

    @Override
    public IPage<DimTableDef> queryPage(Page<DimTableDef> page, String tableCode, String tableName, String tableComment, String tableType) {
        LambdaQueryWrapper<DimTableDef> wrapper = new LambdaQueryWrapper<>();

        // 表编码模糊查询
        if (StringUtils.hasText(tableCode)) {
            wrapper.like(DimTableDef::getTableCode, tableCode);
        }

        // 表名称模糊查询
        if (StringUtils.hasText(tableName)) {
            wrapper.like(DimTableDef::getTableName, tableName);
        }

        // 表中文名模糊查询
        if (StringUtils.hasText(tableComment)) {
            wrapper.like(DimTableDef::getTableComment, tableComment);
        }

        // 表类型精确查询
        if (StringUtils.hasText(tableType)) {
            wrapper.eq(DimTableDef::getTableType, tableType);
        }

        // 按表编码排序
        wrapper.orderByAsc(DimTableDef::getTableCode);

        IPage<DimTableDef> resultPage = page(page, wrapper);

        // 填充数据源名称
        for (DimTableDef tableDef : resultPage.getRecords()) {
            if (tableDef.getSourceId() != null) {
                DataSourceConfig config = dataSourceConfigService.getById(tableDef.getSourceId());
                if (config != null) {
                    tableDef.setSourceName(config.getSourceName());
                }
            }
        }

        return resultPage;
    }

    @Override
    public Map<String, Object> previewDimensionTable(Long id) {
        Map<String, Object> result = new HashMap<>();

        // 1. 获取维度表定义
        DimTableDef tableDef = getById(id);
        if (tableDef == null) {
            throw new RuntimeException("维度表不存在");
        }

        // 填充数据源名称
        if (tableDef.getSourceId() != null) {
            DataSourceConfig config = dataSourceConfigService.getById(tableDef.getSourceId());
            if (config != null) {
                tableDef.setSourceName(config.getSourceName());
            }
        }

        result.put("tableDef", tableDef);

        // 2. 获取字段列表
        List<DimFieldDef> fields = dimFieldDefService.list(
                new LambdaQueryWrapper<DimFieldDef>()
                        .eq(DimFieldDef::getTableCode, tableDef.getTableCode())
                        .orderByAsc(DimFieldDef::getId)
        );
        result.put("fields", fields);

        // 3. 查询实际表的记录数和示例数据
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        try {
            // 获取数据源配置
            DataSourceConfig dataSourceConfig = dataSourceConfigService.getById(tableDef.getSourceId());
            if (dataSourceConfig == null) {
                throw new RuntimeException("数据源配置不存在: sourceId=" + tableDef.getSourceId());
            }

            // 构建JDBC连接URL
            String dbUrl = "jdbc:mysql://" + dataSourceConfig.getHost() + ":" +
                          dataSourceConfig.getPort() + "/" + dataSourceConfig.getDatabaseName() +
                          "?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai";

            // 获取数据库连接
            conn = DataSourceUtil.getConnection(
                dbUrl,
                dataSourceConfig.getUsername(),
                dataSourceConfig.getPassword()
            );

            // 查询记录数
            stmt = conn.createStatement();
            rs = stmt.executeQuery("SELECT COUNT(*) as cnt FROM " + tableDef.getTableName());
            if (rs.next()) {
                result.put("recordCount", rs.getLong("cnt"));
            }
            rs.close();

            // 查询示例数据（前10条）
            rs = stmt.executeQuery("SELECT * FROM " + tableDef.getTableName() + " LIMIT 10");
            List<Map<String, Object>> sampleData = new ArrayList<>();
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 1; i <= columnCount; i++) {
                    // 预览数据使用原始列名（因为没有别名）
                    String columnName = metaData.getColumnName(i);
                    Object value = rs.getObject(i);
                    row.put(columnName, value);
                }
                sampleData.add(row);
            }
            result.put("sampleData", sampleData);

        } catch (Exception e) {
            result.put("error", "查询表数据失败: " + e.getMessage());
            result.put("recordCount", 0);
            result.put("sampleData", new ArrayList<>());
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                // ignore
            }
        }

        return result;
    }

    @Override
    public List<Map<String, Object>> getDimensionList() {
        List<Map<String, Object>> resultList = new ArrayList<>();

        try {
            // 1. 查询所有维度表
            LambdaQueryWrapper<DimTableDef> tableWrapper = new LambdaQueryWrapper<>();
            tableWrapper.eq(DimTableDef::getIsDeleted, 0);
            tableWrapper.orderByAsc(DimTableDef::getTableCode);
            List<DimTableDef> tables = list(tableWrapper);

            // 2. 遍历每个维度表，查询字段
            for (DimTableDef table : tables) {
                String tableCode = table.getTableCode();
                String tableName = table.getTableName();
                String tableComment = table.getTableComment();

                // 查询该表的所有字段
                LambdaQueryWrapper<DimFieldDef> fieldWrapper = new LambdaQueryWrapper<>();
                fieldWrapper.eq(DimFieldDef::getTableCode, tableCode);
                fieldWrapper.eq(DimFieldDef::getIsDeleted, 0);
                fieldWrapper.orderByDesc(DimFieldDef::getFieldUsageType); // 维度在前，属性在后
                List<DimFieldDef> fields = dimFieldDefService.list(fieldWrapper);

                // 分离维度和属性
                List<Map<String, Object>> dimensions = new ArrayList<>();
                List<Map<String, Object>> attributes = new ArrayList<>();

                for (DimFieldDef field : fields) {
                    Map<String, Object> fieldInfo = new HashMap<>();
                    fieldInfo.put("fieldCode", field.getFieldCode());
                    fieldInfo.put("columnName", field.getColumnName());
                    fieldInfo.put("fieldComment", field.getFieldComment());
                    fieldInfo.put("fieldType", field.getFieldType());
                    fieldInfo.put("dimensionName", field.getDimensionName());
                    fieldInfo.put("enumCount", field.getEnumCount());

                    if ("维度".equals(field.getFieldUsageType())) {
                        dimensions.add(fieldInfo);
                    } else if ("属性".equals(field.getFieldUsageType())) {
                        attributes.add(fieldInfo);
                    }
                }

                // 只添加有维度或属性的表
                if (!dimensions.isEmpty() || !attributes.isEmpty()) {
                    Map<String, Object> tableInfo = new HashMap<>();
                    tableInfo.put("tableCode", tableCode);
                    tableInfo.put("tableName", tableName);
                    tableInfo.put("tableComment", tableComment);
                    tableInfo.put("dimensions", dimensions);
                    tableInfo.put("attributes", attributes);
                    tableInfo.put("dimensionCount", dimensions.size());
                    tableInfo.put("attributeCount", attributes.size());

                    resultList.add(tableInfo);
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("查询维度列表失败: " + e.getMessage(), e);
        }

        return resultList;
    }

    @Override
    public String generateDimensionSql(String tableCode, String columnName, String dimensionName) {
        try {
            // 1. 获取维度表定义
            LambdaQueryWrapper<DimTableDef> tableWrapper = new LambdaQueryWrapper<>();
            tableWrapper.eq(DimTableDef::getTableCode, tableCode);
            tableWrapper.eq(DimTableDef::getIsDeleted, 0);
            tableWrapper.last("LIMIT 1");
            DimTableDef dimTableDef = getOne(tableWrapper);

            if (dimTableDef == null) {
                throw new RuntimeException("维度表不存在: " + tableCode);
            }

            // 2. 获取数据源配置以获取数据库名
            DataSourceConfig dataSourceConfig = dataSourceConfigService.getById(dimTableDef.getSourceId());
            if (dataSourceConfig == null) {
                throw new RuntimeException("数据源配置不存在: sourceId=" + dimTableDef.getSourceId());
            }

            // 3. 动态生成SQL（不硬编码任何数据源、库名、表名）
            StringBuilder sql = new StringBuilder();
            sql.append("SELECT ");
            sql.append(columnName);

            // 如果有维度名称，添加别名（特殊字符需要转义）
            if (dimensionName != null && !dimensionName.isEmpty()) {
                if (dimensionName.matches(".*[()\\s].*")) {
                    sql.append(" AS `").append(dimensionName).append("`");
                } else {
                    sql.append(" AS ").append(dimensionName);
                }
            }

            // 使用完整表名：database.table
            String fullTableName = dataSourceConfig.getDatabaseName() + "." + dimTableDef.getTableName();
            sql.append(" FROM ").append(fullTableName);
            sql.append(" ORDER BY ").append(columnName);
            sql.append(" LIMIT 100"); // 可以配置化

            return sql.toString();

        } catch (Exception e) {
            throw new RuntimeException("生成SQL失败: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Map<String, Object>> executeQuery(String tableCode, String sql) {
        List<Map<String, Object>> result = new ArrayList<>();

        try {
            // 1. 获取维度表定义
            LambdaQueryWrapper<DimTableDef> tableWrapper = new LambdaQueryWrapper<>();
            tableWrapper.eq(DimTableDef::getTableCode, tableCode);
            tableWrapper.eq(DimTableDef::getIsDeleted, 0);
            tableWrapper.last("LIMIT 1");
            DimTableDef dimTableDef = getOne(tableWrapper);

            if (dimTableDef == null) {
                throw new RuntimeException("维度表不存在: " + tableCode);
            }

            // 2. 获取数据源配置
            DataSourceConfig dataSourceConfig = dataSourceConfigService.getById(dimTableDef.getSourceId());
            if (dataSourceConfig == null) {
                throw new RuntimeException("数据源配置不存在: sourceId=" + dimTableDef.getSourceId());
            }

            // 3. 构建JDBC连接URL
            String dbUrl = "jdbc:mysql://" + dataSourceConfig.getHost() + ":" +
                          dataSourceConfig.getPort() + "/" + dataSourceConfig.getDatabaseName() +
                          "?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai";

            // 4. 创建数据库连接
            Connection conn = null;
            Statement stmt = null;
            ResultSet rs = null;

            try {
                conn = DataSourceUtil.getConnection(
                    dbUrl,
                    dataSourceConfig.getUsername(),
                    dataSourceConfig.getPassword()
                );

                stmt = conn.createStatement();
                rs = stmt.executeQuery(sql);

                // 获取结果集元数据
                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();

                // 遍历结果集
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= columnCount; i++) {
                        // 使用getColumnLabel()获取SQL别名（如"日期"、"客户"），而不是原始列名
                        String columnLabel = metaData.getColumnLabel(i);
                        Object value = rs.getObject(i);
                        row.put(columnLabel, value);
                    }
                    result.add(row);
                }

            } finally {
                    if (rs != null) rs.close();
                    if (stmt != null) stmt.close();
                    if (conn != null) conn.close();
                }

        } catch (Exception e) {
            throw new RuntimeException("执行SQL查询失败: " + e.getMessage(), e);
        }

        return result;
    }

    @Override
    public String generateDimensionSpineSql(List<DimensionFieldDto> dimensionFields) {
        if (dimensionFields == null || dimensionFields.isEmpty()) {
            throw new RuntimeException("维度字段列表不能为空");
        }

        try {
            StringBuilder sql = new StringBuilder();

            // 1. 按tableCode分组，每个维度表只JOIN一次
            Map<String, List<DimensionFieldDto>> fieldsByTable = new LinkedHashMap<>();
            for (DimensionFieldDto field : dimensionFields) {
                fieldsByTable
                    .computeIfAbsent(field.getTableCode(), k -> new ArrayList<>())
                    .add(field);
            }

            // 2. 生成SELECT子句（包含所有维度和属性字段）
            sql.append("SELECT\n");

            List<String> selectItems = new ArrayList<>();
            int tableIndex = 0;
            for (Map.Entry<String, List<DimensionFieldDto>> entry : fieldsByTable.entrySet()) {
                String tableCode = entry.getKey();
                List<DimensionFieldDto> fields = entry.getValue();
                String tableAlias = tableIndex == 0 ? "DIM" : "DIM" + (tableIndex + 1);

                for (DimensionFieldDto field : fields) {
                    if (StringUtils.hasText(field.getDimensionName())) {
                        // 如果别名包含特殊字符（括号、空格等），使用反引号包裹
                        String alias = field.getDimensionName();
                        if (alias.matches(".*[()\\s].*")) {
                            selectItems.add(String.format("    %s.%s AS `%s`",
                                tableAlias, field.getColumnName(), alias));
                        } else {
                            selectItems.add(String.format("    %s.%s AS %s",
                                tableAlias, field.getColumnName(), alias));
                        }
                    } else {
                        selectItems.add(String.format("    %s.%s",
                            tableAlias, field.getColumnName()));
                    }
                }
                tableIndex++;
            }
            sql.append(String.join(",\n", selectItems));
            sql.append("\n");

            // 3. 生成FROM子句（使用CROSS JOIN连接所有维度表）
            sql.append("FROM\n");

            List<String> fromItems = new ArrayList<>();
            tableIndex = 0;
            for (String tableCode : fieldsByTable.keySet()) {
                // 获取维度表定义
                LambdaQueryWrapper<DimTableDef> tableWrapper = new LambdaQueryWrapper<>();
                tableWrapper.eq(DimTableDef::getTableCode, tableCode);
                tableWrapper.eq(DimTableDef::getIsDeleted, 0);
                tableWrapper.last("LIMIT 1");
                DimTableDef dimTableDef = getOne(tableWrapper);

                if (dimTableDef == null) {
                    throw new RuntimeException("维度表不存在: " + tableCode);
                }

                // 获取数据源配置以获取数据库名
                DataSourceConfig dataSourceConfig = dataSourceConfigService.getById(dimTableDef.getSourceId());
                if (dataSourceConfig == null) {
                    throw new RuntimeException("数据源配置不存在: sourceId=" + dimTableDef.getSourceId());
                }

                // 使用完整表名：database.table
                String fullTableName = dataSourceConfig.getDatabaseName() + "." + dimTableDef.getTableName();
                String tableAlias = tableIndex == 0 ? "DIM" : "DIM" + (tableIndex + 1);

                if (tableIndex == 0) {
                    fromItems.add(String.format("    %s %s",
                        fullTableName, tableAlias));
                } else {
                    fromItems.add(String.format("    CROSS JOIN %s %s",
                        fullTableName, tableAlias));
                }
                tableIndex++;
            }
            sql.append(String.join("\n", fromItems));
            sql.append("\n");

            // 4. 生成GROUP BY子句（使用所有选择的字段）
            if (!selectItems.isEmpty()) {
                sql.append("GROUP BY\n");
                List<String> groupByItems = new ArrayList<>();
                tableIndex = 0;  // 重置索引
                for (Map.Entry<String, List<DimensionFieldDto>> entry : fieldsByTable.entrySet()) {
                    List<DimensionFieldDto> fields = entry.getValue();
                    String tableAlias = tableIndex == 0 ? "DIM" : "DIM" + (tableIndex + 1);

                    for (DimensionFieldDto field : fields) {
                        if (StringUtils.hasText(field.getDimensionName())) {
                            groupByItems.add(String.format("    %s.%s",
                                tableAlias, field.getColumnName()));
                        } else {
                            groupByItems.add(String.format("    %s.%s",
                                tableAlias, field.getColumnName()));
                        }
                    }
                    tableIndex++;
                }
                sql.append(String.join(",\n", groupByItems));
                sql.append("\n");
            }

            // 5. 添加LIMIT限制
            sql.append("LIMIT 1000");

            return sql.toString();

        } catch (Exception e) {
            throw new RuntimeException("生成维度脊柱SQL失败: " + e.getMessage(), e);
        }
    }
}
