package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gdgp.metric.entity.DataTableDef;
import com.gdgp.metric.entity.DataSourceConfig;
import com.gdgp.metric.entity.DataFieldDef;
import com.gdgp.metric.entity.DimFieldDef;
import com.gdgp.metric.entity.DimTableDef;
import com.gdgp.metric.mapper.DataTableDefMapper;
import com.gdgp.metric.mapper.DataSourceConfigMapper;
import com.gdgp.metric.mapper.DataFieldDefMapper;
import com.gdgp.metric.mapper.DimFieldDefMapper;
import com.gdgp.metric.mapper.DimTableDefMapper;
import com.gdgp.metric.service.DataTableDefService;
import com.gdgp.metric.service.DataFieldDefService;  // ✅ 新增
import com.gdgp.metric.util.AesEncryptUtil;
import com.gdgp.metric.util.DataSourceUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

import com.gdgp.metric.service.BaseService;
@Service
public class DataTableDefServiceImpl extends BaseService<DataTableDefMapper, DataTableDef>
        implements DataTableDefService {

    @Autowired
    private DataSourceConfigMapper dataSourceConfigMapper;

    @Autowired
    private DataFieldDefMapper dataFieldDefMapper;

    @Autowired
    private DataFieldDefService dataFieldDefService;  // ✅ 新增：使用 Service 以支持自动填充

    @Autowired
    private DimFieldDefMapper dimFieldDefMapper;

    @Autowired
    private DimTableDefMapper dimTableDefMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public IPage<DataTableDef> page(Page<DataTableDef> page, LambdaQueryWrapper<DataTableDef> queryWrapper) {
        IPage<DataTableDef> resultPage = baseMapper.selectPage(page, queryWrapper);

        // 填充数据源名称
        for (DataTableDef tableDef : resultPage.getRecords()) {
            if (tableDef.getDataSourceId() != null) {
                DataSourceConfig config = dataSourceConfigMapper.selectById(tableDef.getDataSourceId());
                if (config != null) {
                    tableDef.setSourceName(config.getSourceName());
                }
            }
        }

        return resultPage;
    }

    @Override
    @Transactional
    public boolean save(DataTableDef dataTableDef) {
        // 移除硬编码，让BaseService自动填充createdBy/createdTime
        if (dataTableDef.getIsActive() == null) {
            dataTableDef.setIsActive(1);
        }
        // 调用super.save()让BaseService自动填充字段
        return super.save(dataTableDef);
    }

    @Override
    @Transactional
    public boolean updateById(DataTableDef dataTableDef) {
        // 移除硬编码，让BaseService自动填充updatedBy/updatedTime
        // 调用super.updateById()让BaseService自动填充字段
        return super.updateById(dataTableDef);
    }

    @Override
    @Transactional
    public boolean removeById(Long id) {
        DataTableDef dataTableDef = baseMapper.selectById(id);
        if (dataTableDef == null) {
            return false;
        }

        // 1. 物理删除该事实表的所有字段记录（级联删除）
        LambdaQueryWrapper<DataFieldDef> fieldWrapper = new LambdaQueryWrapper<>();
        fieldWrapper.eq(DataFieldDef::getTableCode, dataTableDef.getTableCode());
        dataFieldDefMapper.delete(fieldWrapper);

        // 2. 物理删除事实表本身（使用JdbcTemplate绕过@TableLogic）
        int deletedRows = jdbcTemplate.update("DELETE FROM data_table_def WHERE id = ?", id);
        return deletedRows > 0;
    }

    @Override
    @Transactional
    public Map<String, Object> syncSchema(String tableCode) {
        try {
            // 1. 获取事实表配置
            DataTableDef tableDef = baseMapper.selectOne(
                new LambdaQueryWrapper<DataTableDef>()
                    .eq(DataTableDef::getTableCode, tableCode)
                    .eq(DataTableDef::getIsDeleted, 0)
            );

            if (tableDef == null) {
                java.util.Map<String, Object> errorResult = new java.util.HashMap<>();
                errorResult.put("error", "事实表不存在");
                errorResult.put("created", 0);
                errorResult.put("updated", 0);
                errorResult.put("total", 0);
                return errorResult;
            }

            // 2. 获取数据源配置
            DataSourceConfig dataSourceConfig = dataSourceConfigMapper.selectById(tableDef.getDataSourceId());
            if (dataSourceConfig == null) {
                throw new RuntimeException("数据源配置不存在");
            }

            // 3. 构建JDBC URL
            String jdbcUrl = buildJdbcUrl(dataSourceConfig);

            // 4. 连接数据库并读取表结构
            Connection conn = null;
            Statement stmt = null;
            ResultSet rs = null;
            try {
                // 获取密码（getPassword()会自动解密）
                String password = dataSourceConfig.getPassword();
                if (password == null) {
                    throw new RuntimeException("密码解密失败或密码为空");
                }

                conn = DataSourceUtil.getConnection(
                    jdbcUrl,
                    dataSourceConfig.getUsername(),
                    password
                );

                // 执行 SHOW FULL COLUMNS 获取字段注释
                stmt = conn.createStatement();
                rs = stmt.executeQuery("SHOW FULL COLUMNS FROM " + tableDef.getTableName());

                // 获取已存在的维度字段列表（用于维度绑定）
                List<DimFieldDef> dimensionFields = dimFieldDefMapper.selectList(
                    new LambdaQueryWrapper<DimFieldDef>()
                        .eq(DimFieldDef::getIsDeleted, 0)
                );
                Map<String, String> dimensionFieldMap = new HashMap<>();
                for (DimFieldDef dimField : dimensionFields) {
                    dimensionFieldMap.put(dimField.getFieldCode().toLowerCase(), dimField.getFieldCode());
                }

                // 5. 创建字段配置记录
                int createdCount = 0;
                int updatedCount = 0;
                while (rs.next()) {
                    String columnName = rs.getString("Field");
                    String dataType = rs.getString("Type");
                    String columnComment = rs.getString("Comment"); // 读取字段注释

                    // 生成字段编码（直接使用列名）
                    String fieldCode = columnName;

                    // 检查字段是否已存在
                    DataFieldDef existingField = dataFieldDefMapper.selectOne(
                        new LambdaQueryWrapper<DataFieldDef>()
                            .eq(DataFieldDef::getTableCode, tableCode)
                            .eq(DataFieldDef::getFieldCode, fieldCode)
                            .eq(DataFieldDef::getIsDeleted, 0)
                    );

                    if (existingField != null) {
                        // 更新现有字段
                        // ✅ 只更新字段类型，不覆盖用户已修改的 fieldAlias
                        existingField.setFieldType(dataType);
                        // ✅ 只在字段别名为空或等于字段名时，才更新为数据库注释
                        String currentAlias = existingField.getFieldAlias();
                        if (currentAlias == null || currentAlias.trim().isEmpty() || currentAlias.equals(fieldCode)) {
                            String newAlias = columnComment != null && !columnComment.trim().isEmpty()
                                ? columnComment
                                : columnName;
                            existingField.setFieldAlias(newAlias);
                        }
                        // ✅ 只在字段用途为 none 或 null 时，才自动识别（避免覆盖用户手动设置）
                        String currentUsage = existingField.getFieldUsage();
                        if (currentUsage == null || "none".equals(currentUsage)) {
                            String newUsage = identifyFieldUsageByType(dataType);
                            existingField.setFieldUsage(newUsage);
                        }
                        dataFieldDefService.updateById(existingField);
                        updatedCount++;
                    } else {
                        // 创建新字段
                        DataFieldDef fieldDef = new DataFieldDef();
                        fieldDef.setTableCode(tableCode);
                        fieldDef.setFieldCode(fieldCode);
                        fieldDef.setColumnName(columnName);
                        fieldDef.setFieldType(dataType);
                        // 优先使用数据库字段注释，如果为空则使用字段名
                        fieldDef.setFieldAlias(columnComment != null && !columnComment.trim().isEmpty()
                            ? columnComment
                            : columnName);

                        // ✅ 根据数据类型自动识别字段用途
                        String fieldUsage = identifyFieldUsageByType(dataType);
                        fieldDef.setFieldUsage(fieldUsage);
                        fieldDef.setDimensionFieldCode(null); // 初始为null，用户手动绑定
                        fieldDef.setDisplayOrder(0);
                        fieldDef.setIsEnable(1);
                        fieldDef.setIsActive(1);
                        // ✅ 设置字段说明为字段注释
                        fieldDef.setFieldComment(columnComment);
                        // ✅ 移除硬编码审计字段，Service 会自动填充

                        dataFieldDefService.save(fieldDef);
                        createdCount++;
                    }
                }

                // ✅ 返回详细的统计信息
                java.util.Map<String, Object> result = new java.util.HashMap<>();
                result.put("created", createdCount);
                result.put("updated", updatedCount);
                result.put("total", createdCount + updatedCount);
                return result;
            } finally {
                DataSourceUtil.close(conn, stmt, rs);
            }
        } catch (Exception e) {
            throw new RuntimeException("同步表结构失败: " + e.getMessage(), e);
        }
    }

    /**
     * 构建JDBC URL
     */
    private String buildJdbcUrl(DataSourceConfig dataSourceConfig) {
        if ("MySQL".equalsIgnoreCase(dataSourceConfig.getDbType())) {
            return String.format("jdbc:mysql://%s:%d/%s?useSSL=false&serverTimezone=Asia/Shanghai",
                dataSourceConfig.getHost(),
                dataSourceConfig.getPort(),
                dataSourceConfig.getDatabaseName()
            );
        }
        throw new RuntimeException("不支持的数据源类型: " + dataSourceConfig.getDbType());
    }

    /**
     * 智能识别字段用途（维度/度量）
     */
    private String identifyFieldUsage(String columnName, String dataType) {
        String lowerColumn = columnName.toLowerCase();

        // 日期字段 → 维度
        if (lowerColumn.contains("date") || lowerColumn.contains("time")) {
            return "dimension";
        }

        // ID字段 → 维度
        if (lowerColumn.endsWith("_id") || lowerColumn.endsWith("_no") ||
            lowerColumn.startsWith("id_") || lowerColumn.equals("id")) {
            return "dimension";
        }

        // 编码字段 → 维度
        if (lowerColumn.contains("code") || lowerColumn.contains("type")) {
            return "dimension";
        }

        // 金额/余额/数值字段 → 度量
        if (lowerColumn.contains("amount") || lowerColumn.contains("balance") ||
            lowerColumn.contains("rate") || lowerColumn.contains("price") ||
            lowerColumn.contains("value") || lowerColumn.contains("quantity")) {
            return "measure";
        }

        // 数值类型 → 度量
        if (dataType != null && dataType.toUpperCase().startsWith("INT") ||
            dataType.toUpperCase().startsWith("DECIMAL") ||
            dataType.toUpperCase().startsWith("NUMERIC") ||
            dataType.toUpperCase().startsWith("FLOAT") ||
            dataType.toUpperCase().startsWith("DOUBLE")) {
            return "measure";
        }

        // 默认 → 维度
        return "dimension";
    }

    /**
     * 根据数据类型识别字段用途（简化版）
     * decimal → measure（度量）
     * date, varchar → dimension（维度）
     * 其他 → none（用户手动选择）
     */
    private String identifyFieldUsageByType(String dataType) {
        if (dataType == null) {
            return "none";
        }

        String upperType = dataType.toUpperCase();

        // decimal 类型 → 度量
        if (upperType.contains("DECIMAL")) {
            return "measure";
        }

        // date 类型 → 维度
        if (upperType.contains("DATE")) {
            return "dimension";
        }

        // varchar 类型 → 维度
        if (upperType.contains("VARCHAR") || upperType.contains("CHAR")) {
            return "dimension";
        }

        // 其他类型 → none（由用户手动选择）
        return "none";
    }

    /**
     * 生成字段别名（智能识别常见列名并生成中文别名）
     */
    private String generateFieldAlias(String columnName) {
        if (columnName == null || columnName.trim().isEmpty()) {
            return columnName;
        }

        String lowerColumn = columnName.toLowerCase();

        // 常见字段别名映射表
        java.util.Map<String, String> aliasMap = new java.util.HashMap<>();

        // 客户相关
        aliasMap.put("customer_no", "客户编号");
        aliasMap.put("customer_name", "客户名称");
        aliasMap.put("customer_type", "客户类型");

        // 产品相关
        aliasMap.put("product_no", "产品编号");
        aliasMap.put("product_name", "产品名称");
        aliasMap.put("product_type", "产品类型");

        // 账户相关
        aliasMap.put("account_no", "账号");
        aliasMap.put("account_name", "账户名称");
        aliasMap.put("account_type", "账户类型");

        // 金额相关
        aliasMap.put("balance", "余额");
        aliasMap.put("dpst_bal", "存款余额");
        aliasMap.put("loan_bal", "贷款余额");
        aliasMap.put("principal_bal", "本金余额");
        aliasMap.put("interest_bal", "利息余额");
        aliasMap.put("amount", "金额");
        aliasMap.put("transaction_amount", "交易金额");
        aliasMap.put("dpst_amt", "存款金额");
        aliasMap.put("loan_amt", "贷款金额");
        aliasMap.put("principal_amt", "本金金额");
        aliasMap.put("interest_amt", "利息金额");

        // 利率相关
        aliasMap.put("rate", "利率");
        aliasMap.put("interest_rate", "利率");
        aliasMap.put("dpst_rate", "存款利率");
        aliasMap.put("loan_rate", "贷款利率");

        // 日期相关
        aliasMap.put("balance_date", "余额日期");
        aliasMap.put("biz_date", "业务日期");
        aliasMap.put("trans_date", "交易日期");
        aliasMap.put("data_date", "数据日期");
        aliasMap.put("etl_date", "ETL日期");
        aliasMap.put("start_date", "开始日期");
        aliasMap.put("end_date", "结束日期");
        aliasMap.put("open_date", "开户日期");
        aliasMap.put("maturity_date", "到期日期");

        // 期限相关
        aliasMap.put("term", "期限");
        aliasMap.put("deposit_term", "存款期限");
        aliasMap.put("loan_term", "贷款期限");

        // 科目相关
        aliasMap.put("subject_no", "科目编号");
        aliasMap.put("subject_name", "科目名称");
        aliasMap.put("subject_type", "科目类型");

        // 状态相关
        aliasMap.put("status", "状态");
        aliasMap.put("account_status", "账户状态");
        aliasMap.put("loan_status", "贷款状态");

        // 其他常见字段
        aliasMap.put("currency", "币种");
        aliasMap.put("branch_no", "网点编号");
        aliasMap.put("branch_name", "网点名称");
        aliasMap.put("teller_no", "柜员号");
        aliasMap.put("channel", "渠道");
        aliasMap.put("trans_type", "交易类型");
        aliasMap.put("voucher_no", "凭证号");

        // 如果映射表中存在，返回映射值
        if (aliasMap.containsKey(lowerColumn)) {
            return aliasMap.get(lowerColumn);
        }

        // 如果没有映射，尝试下划线转中文
        String[] parts = lowerColumn.split("_");
        if (parts.length > 1) {
            // 有下划线，可以尝试简单转换
            StringBuilder alias = new StringBuilder();
            for (String part : parts) {
                if (alias.length() > 0) {
                    alias.append(" ");
                }
                // 简单的驼峰转中文
                alias.append(convertSimpleWordToChinese(part));
            }
            return alias.toString();
        }

        // 默认返回原列名
        return columnName;
    }

    /**
     * 简单的单词转中文（仅处理常见简单单词）
     */
    private String convertSimpleWordToChinese(String word) {
        java.util.Map<String, String> wordMap = new java.util.HashMap<>();
        wordMap.put("no", "编号");
        wordMap.put("id", "ID");
        wordMap.put("code", "编码");
        wordMap.put("name", "名称");
        wordMap.put("type", "类型");
        wordMap.put("date", "日期");
        wordMap.put("amt", "金额");
        wordMap.put("amount", "金额");
        wordMap.put("bal", "余额");
        wordMap.put("balance", "余额");
        wordMap.put("rate", "利率");
        wordMap.put("status", "状态");
        wordMap.put("flag", "标识");

        return wordMap.getOrDefault(word, word);
    }

    @Override
    public Map<String, Object> previewFactTable(Long id) {
        Map<String, Object> result = new HashMap<>();

        // 1. 获取事实表定义
        DataTableDef tableDef = baseMapper.selectById(id);
        if (tableDef == null) {
            throw new RuntimeException("事实表不存在");
        }

        // 填充数据源名称
        if (tableDef.getDataSourceId() != null) {
            DataSourceConfig config = dataSourceConfigMapper.selectById(tableDef.getDataSourceId());
            if (config != null) {
                tableDef.setSourceName(config.getSourceName());
            }
        }

        result.put("tableDef", tableDef);

        // 2. 获取字段列表
        List<DataFieldDef> fields = dataFieldDefService.listByTableCode(tableDef.getTableCode());
        result.put("fields", fields);

        // 3. 查询实际表的记录数和示例数据
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        try {
            // 获取数据源配置
            DataSourceConfig dataSourceConfig = dataSourceConfigMapper.selectById(tableDef.getDataSourceId());
            if (dataSourceConfig == null) {
                throw new RuntimeException("数据源配置不存在: sourceId=" + tableDef.getDataSourceId());
            }

            // 构建JDBC连接URL
            String dbUrl = buildJdbcUrl(dataSourceConfig);

            // 获取密码（自动解密）
            String password = dataSourceConfig.getPassword();
            if (password == null) {
                throw new RuntimeException("密码解密失败或密码为空");
            }

            // 获取数据库连接
            conn = DataSourceUtil.getConnection(
                dbUrl,
                dataSourceConfig.getUsername(),
                password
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
    public Map<String, Object> qualityCheck(String tableCode) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 获取事实表定义
            DataTableDef tableDef = baseMapper.selectOne(
                new LambdaQueryWrapper<DataTableDef>()
                    .eq(DataTableDef::getTableCode, tableCode)
                    .eq(DataTableDef::getIsDeleted, 0)
            );

            if (tableDef == null) {
                throw new RuntimeException("事实表不存在: " + tableCode);
            }

            // 2. 获取所有维度字段（fieldUsage = 'dimension' 且绑定了 dimensionFieldCode）
            List<DataFieldDef> dimensionFields = dataFieldDefMapper.selectList(
                new LambdaQueryWrapper<DataFieldDef>()
                    .eq(DataFieldDef::getTableCode, tableCode)
                    .eq(DataFieldDef::getFieldUsage, "dimension")
                    .isNotNull(DataFieldDef::getDimensionFieldCode)
                    .eq(DataFieldDef::getIsDeleted, 0)
            );

            if (dimensionFields.isEmpty()) {
                result.put("summary", Map.of(
                    "totalFields", 0,
                    "issueFields", 0,
                    "hasIssue", false
                ));
                result.put("results", new ArrayList<>());
                return result;
            }

            // 3. 获取数据源配置
            DataSourceConfig dataSourceConfig = dataSourceConfigMapper.selectById(tableDef.getDataSourceId());
            if (dataSourceConfig == null) {
                throw new RuntimeException("数据源配置不存在");
            }

            // 4. 构建JDBC连接
            String jdbcUrl = buildJdbcUrl(dataSourceConfig);
            String password = dataSourceConfig.getPassword();
            if (password == null) {
                throw new RuntimeException("密码解密失败或密码为空");
            }

            List<Map<String, Object>> checkResults = new ArrayList<>();
            int totalFields = dimensionFields.size();
            int issueFields = 0;

            try (Connection conn = DataSourceUtil.getConnection(jdbcUrl, dataSourceConfig.getUsername(), password)) {
                for (DataFieldDef field : dimensionFields) {
                    Map<String, Object> fieldResult = new HashMap<>();
                    fieldResult.put("fieldCode", field.getFieldCode());
                    fieldResult.put("fieldAlias", field.getFieldAlias());
                    fieldResult.put("dimensionFieldCode", field.getDimensionFieldCode());

                    // 获取维度表信息（通过 fieldCode 查询）
                    DimFieldDef dimField = dimFieldDefMapper.selectOne(
                        new LambdaQueryWrapper<DimFieldDef>()
                            .eq(DimFieldDef::getFieldCode, field.getDimensionFieldCode())
                            .eq(DimFieldDef::getIsDeleted, 0)
                    );
                    if (dimField != null) {
                        fieldResult.put("dimensionName", dimField.getDimensionName());

                        // 检查空值
                        String nullCheckSql = String.format(
                            "SELECT COUNT(*) FROM %s WHERE %s IS NULL",
                            tableDef.getTableName(), field.getColumnName()
                        );
                        Integer nullCount = jdbcTemplate.queryForObject(nullCheckSql, Integer.class);
                        fieldResult.put("nullCount", nullCount != null ? nullCount : 0);

                        // 获取总记录数
                        String countSql = String.format("SELECT COUNT(*) FROM %s", tableDef.getTableName());
                        Integer totalCount = jdbcTemplate.queryForObject(countSql, Integer.class);
                        fieldResult.put("totalCount", totalCount != null ? totalCount : 0);

                        // 获取维度表的值范围（通过 tableCode 查询）
                        DimTableDef dimTable = dimTableDefMapper.selectOne(
                            new LambdaQueryWrapper<DimTableDef>()
                                .eq(DimTableDef::getTableCode, dimField.getTableCode())
                                .eq(DimTableDef::getIsDeleted, 0)
                        );
                        if (dimTable != null) {
                            String dimValueSql = String.format(
                                "SELECT DISTINCT %s FROM %s WHERE %s IS NOT NULL",
                                dimField.getColumnName(), dimTable.getTableName(), dimField.getColumnName()
                            );

                            Set<String> dimensionValues = new HashSet<>(
                                jdbcTemplate.queryForList(dimValueSql, String.class)
                            );

                            // 检查事实表字段的枚举值是否都在维度表范围内
                            String factValueSql = String.format(
                                "SELECT DISTINCT %s FROM %s WHERE %s IS NOT NULL",
                                field.getColumnName(), tableDef.getTableName(), field.getColumnName()
                            );

                            Set<String> factValues = new HashSet<>(
                                jdbcTemplate.queryForList(factValueSql, String.class)
                            );

                            // 找出超出范围的值
                            List<String> outOfRangeValues = new ArrayList<>();
                            for (String value : factValues) {
                                if (!dimensionValues.contains(value)) {
                                    outOfRangeValues.add(value);
                                }
                            }

                            // ✅ 新增统计信息
                            int dimensionValueCount = dimensionValues.size();
                            int factValueCount = factValues.size();
                            int outOfRangeCount = outOfRangeValues.size();
                            double outOfRangeRatio = factValueCount > 0
                                ? (double) outOfRangeCount / factValueCount * 100
                                : 0.0;

                            fieldResult.put("dimensionValueCount", dimensionValueCount);
                            fieldResult.put("factValueCount", factValueCount);
                            fieldResult.put("outOfRangeCount", outOfRangeCount);
                            fieldResult.put("outOfRangeRatio", String.format("%.2f%%", outOfRangeRatio));
                            fieldResult.put("outOfRangeValues", outOfRangeValues);

                            // 判断状态
                            if (nullCount > 0 || !outOfRangeValues.isEmpty()) {
                                fieldResult.put("status", "fail");
                                fieldResult.put("message", String.format(
                                    "发现%d个空值，%d个超出维度范围的值（%.2f%%）",
                                    nullCount, outOfRangeCount, outOfRangeRatio
                                ));
                                issueFields++;
                            } else {
                                fieldResult.put("status", "pass");
                                fieldResult.put("message", "数据质量良好");
                            }
                        } else {
                            fieldResult.put("status", "warning");
                            fieldResult.put("message", "未找到维度表定义");
                            issueFields++;
                        }
                    } else {
                        fieldResult.put("dimensionName", null);
                        fieldResult.put("status", "warning");
                        fieldResult.put("message", "未找到维度字段定义");
                        issueFields++;
                    }

                    checkResults.add(fieldResult);
                }
            }

            Map<String, Object> summary = new HashMap<>();
            summary.put("totalFields", totalFields);
            summary.put("issueFields", issueFields);
            summary.put("hasIssue", issueFields > 0);

            result.put("summary", summary);
            result.put("results", checkResults);

        } catch (Exception e) {
            throw new RuntimeException("数据质量检核失败: " + e.getMessage(), e);
        }

        return result;
    }
}
