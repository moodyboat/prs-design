package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gdgp.metric.entity.*;
import com.gdgp.metric.mapper.MetricCalcResultMapper;
import com.gdgp.metric.service.*;
import com.gdgp.metric.util.AesEncryptUtil;
import com.gdgp.metric.util.DataSourceUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MetricCalcResultServiceImpl extends ServiceImpl<MetricCalcResultMapper, MetricCalcResult>
        implements MetricCalcResultService {

    @Autowired
    private MetricBaseInfoService metricService;

    @Autowired
    private DataSourceConfigService dataSourceService;

    @Lazy
    @Autowired
    private ScriptGenerationService scriptGenerationService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    @Transactional
    public boolean batchCalculate(List<String> metricCodes) {
        boolean allSuccess = true;
        for (String metricCode : metricCodes) {
            try {
                calculate(metricCode, null);
            } catch (Exception e) {
                allSuccess = false;
                // Log error but continue with other metrics
                System.err.println("计算指标失败: " + metricCode + ", 错误: " + e.getMessage());
            }
        }
        return allSuccess;
    }

    @Override
    public boolean calculate(String metricCode, String etlDate) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            // 1. 获取指标定义
            MetricBaseInfo metric = metricService.getByCode(metricCode);
            if (metric == null) {
                throw new RuntimeException("指标不存在: " + metricCode);
            }

            // 2. 确定计算日期
            LocalDate dataDate = LocalDate.now();
            if (etlDate != null && !etlDate.isEmpty()) {
                dataDate = LocalDate.parse(etlDate);
            }

            // 3. 生成SQL
            String sql = scriptGenerationService.generateMetricSql(metricCode);
            if (sql == null || sql.trim().isEmpty()) {
                throw new RuntimeException("生成SQL失败: 指标 " + metricCode);
            }

            // 4. 获取数据源配置
            Long dataSourceId = metric.getDataSourceId();
            if (dataSourceId == null) {
                // 使用默认数据源
                DataSourceConfig defaultDs = dataSourceService.getOne(
                        new LambdaQueryWrapper<DataSourceConfig>()
                                .eq(DataSourceConfig::getIsDeleted, 0)
                                .last("LIMIT 1")
                );
                if (defaultDs == null) {
                    throw new RuntimeException("没有可用的数据源");
                }
                dataSourceId = defaultDs.getId();
            }

            DataSourceConfig dsConfig = dataSourceService.getById(dataSourceId);
            if (dsConfig == null) {
                throw new RuntimeException("数据源配置不存在");
            }

            // 5. 解密密码
            String password = AesEncryptUtil.decrypt(
                    dsConfig.getPasswordEncrypted(),
                    "12345678901234567890123456789012",
                    "1234567890123456"
            );

            // 6. 建立连接
            String jdbcUrl = String.format("jdbc:mysql://%s:%d/%s?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai",
                    dsConfig.getHost(),
                    dsConfig.getPort(),
                    dsConfig.getDatabaseName());
            conn = DataSourceUtil.getConnection(jdbcUrl, dsConfig.getUsername(), password);
            conn.setAutoCommit(false);  // Disable autocommit for transaction control
            System.out.println("✅ 数据库连接建立成功，autocommit=false");

            // 7. 替换参数并执行SQL
            String dateStr = dataDate.toString();
            // SQL模板中已经有引号包裹${etl_date}，如 CAST('${etl_date}' AS DATE)
            // 所以只需要替换参数值，不需要额外添加引号
            sql = sql.replace("${etl_date}", dateStr);
            sql = sql.replace("${data_date}", dateStr);

            System.out.println("=== Executing SQL for metric: " + metricCode + " ===");
            System.out.println(sql);
            System.out.println("==============================================");

            // 分割多个SQL语句（DELETE + INSERT）
            String[] sqlStatements = sql.split(";");
            System.out.println("📊 SQL语句分割结果: " + sqlStatements.length + " 个语句");

            // 过滤掉空语句
            List<String> validStatements = new ArrayList<>();
            for (int i = 0; i < sqlStatements.length; i++) {
                String sqlStmt = sqlStatements[i].trim();
                if (!sqlStmt.isEmpty()) {
                    validStatements.add(sqlStmt);
                    String stmt_preview = sqlStmt.substring(0, Math.min(50, sqlStmt.length()));
                    System.out.println("   语句" + validStatements.size() + ": " + stmt_preview + "... (长度:" + sqlStmt.length() + ")");
                }
            }

            System.out.println("📊 有效SQL语句: " + validStatements.size() + " 个");

            // 执行前N-1个语句（DELETE等不返回结果的）
            for (int i = 0; i < validStatements.size() - 1; i++) {
                String statement = validStatements.get(i);
                System.out.println("🔧 执行语句" + i + ": " + statement.substring(0, Math.min(100, statement.length())) + "...");
                try (Statement stmt1 = conn.createStatement()) {
                    stmt1.execute(statement);
                }
            }

            // 最后一个语句应该是INSERT...SELECT
            String lastSql = validStatements.get(validStatements.size() - 1);

            // 判断是INSERT还是SELECT
            boolean isInsertStatement = lastSql.toUpperCase().trim().startsWith("INSERT");

            if (isInsertStatement) {
                // INSERT语句使用executeUpdate
                System.out.println("🔧 执行INSERT语句: " + lastSql.substring(0, Math.min(100, lastSql.length())) + "...");
                try (PreparedStatement insertStmt = conn.prepareStatement(lastSql)) {
                    int rowsInserted = insertStmt.executeUpdate();
                    System.out.println("✅ 插入完成，影响行数: " + rowsInserted);
                }

                // INSERT后查询结果
                String querySql = "SELECT * FROM metric_calc_result WHERE metric_code = ? AND etl_date = ?";
                stmt = conn.prepareStatement(querySql);
                stmt.setString(1, metricCode);
                stmt.setString(2, dateStr);
                rs = stmt.executeQuery();
            } else {
                // SELECT语句使用executeQuery
                System.out.println("🔧 执行SELECT语句: " + lastSql.substring(0, Math.min(100, lastSql.length())) + "...");
                stmt = conn.prepareStatement(lastSql);
                rs = stmt.executeQuery();
            }

            // 8. 处理结果并保存
            int count = 0;
            while (rs.next()) {
                MetricCalcResult result = new MetricCalcResult();
                result.setMetricCode(metricCode);
                result.setMetricName(metric.getMetricName());
                result.setMetricLevel(metric.getMetricLevel());
                result.setMetricType(metric.getMetricType());
                result.setDataDate(dataDate); // dataDate已经从参数传入，对应etl_date

                // 构建维度值JSON
                Map<String, Object> dimValues = new HashMap<>();
                ResultSetMetaData metaData = rs.getMetaData();
                for (int i = 1; i <= metaData.getColumnCount(); i++) {
                    String columnName = metaData.getColumnName(i);
                    Object value = rs.getObject(i);

                    // 跳过非维度字段（移除data_date检查，因为表中没有此列）
                    if (!columnName.equalsIgnoreCase("metric_value") &&
                        !columnName.equals("id") &&
                        !columnName.equals("metric_code") &&
                        !columnName.equals("metric_name") &&
                        !columnName.equals("metric_level") &&
                        !columnName.equals("metric_type") &&
                        !columnName.equals("formula_expression") &&
                        !columnName.equals("component_metric_ids") &&
                        !columnName.equals("etl_date") &&
                        !columnName.equals("dimension_hash") &&
                        !columnName.equals("calc_time") &&
                        !columnName.equals("calc_batch_no") &&
                        !columnName.equals("data_source") &&
                        !columnName.equals("created_by") &&
                        !columnName.equals("created_time") &&
                        !columnName.equals("updated_by") &&
                        !columnName.equals("updated_time") &&
                        !columnName.equals("is_deleted")) {
                        dimValues.put(columnName, value);
                    }
                }
                result.setDimensionValues(objectMapper.writeValueAsString(dimValues));

                // 获取度量值
                BigDecimal metricValue = rs.getBigDecimal("metric_value");
                if (metricValue == null && metaData.getColumnCount() > 0) {
                    // 如果没有metric_value列，尝试获取最后一个数值列
                    for (int i = metaData.getColumnCount(); i >= 1; i--) {
                        String columnName = metaData.getColumnName(i);
                        // 移除data_date检查，因为表中没有此列
                        if (!dimValues.containsKey(columnName)) {
                            metricValue = rs.getBigDecimal(i);
                            break;
                        }
                    }
                }
                result.setMetricValue(metricValue);

                result.setCalcTime(LocalDateTime.now());
                result.setCalcBatchNo("BATCH_" + System.currentTimeMillis());
                result.setDataSource(dsConfig.getSourceCode());
                result.setCreatedBy("system");
                result.setCreatedTime(LocalDateTime.now());
                result.setIsDeleted(0);

                // Data is already inserted by the INSERT statement above, no need to save again
                // save(result);  // This would try to insert duplicate data
                count++;
            }

            // Commit the transaction
            conn.commit();
            System.out.println("✅ 事务提交成功");

            System.out.println("指标计算成功: " + metricCode + ", 日期: " + dataDate + ", 记录数: " + count);
            return true;

        } catch (Exception e) {
            // Rollback on error
            if (conn != null) {
                try {
                    conn.rollback();
                    System.err.println("⚠️  事务已回滚");
                } catch (SQLException ex) {
                    System.err.println("❌ 回滚失败: " + ex.getMessage());
                }
            }
            throw new RuntimeException("指标计算失败: " + metricCode + ", 错误: " + e.getMessage(), e);
        } finally {
            // 释放资源
            DataSourceUtil.close(conn, stmt, rs);
        }
    }
}
