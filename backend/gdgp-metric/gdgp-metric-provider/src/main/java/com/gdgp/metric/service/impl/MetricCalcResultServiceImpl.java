package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gdgp.metric.entity.*;
import com.gdgp.metric.mapper.MetricCalcResultMapper;
import com.gdgp.metric.service.*;
import com.gdgp.metric.util.AesEncryptUtil;
import com.gdgp.metric.util.DataSourceUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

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

import com.gdgp.metric.service.BaseService;
@Service
public class MetricCalcResultServiceImpl extends BaseService<MetricCalcResultMapper, MetricCalcResult>
        implements MetricCalcResultService {

    private static final Logger log = LoggerFactory.getLogger(MetricCalcResultServiceImpl.class);

    /**
     * 非维度字段列表（硬编码常量，避免重复定义）
     * 这些字段不属于维度数据，在构建 dimension_values JSON 时需要排除
     */
    private static final List<String> NON_DIMENSION_FIELDS = List.of(
        "metric_value",       // 度量值
        "metric_code",        // 指标编码
        "metric_name",        // 指标名称
        "metric_level",       // 指标层级
        "metric_type",        // 指标类型
        "formula_expression", // 公式表达式
        "component_metric_ids", // 子指标ID列表
        "etl_date",           // ETL日期
        "dimension_hash",     // 维度哈希
        "calc_time",          // 计算时间
        "calc_batch_no",      // 计算批次号
        "data_source",        // 数据源
        "id",                 // 主键ID
        "created_by",         // 审计字段
        "created_time",       // 审计字段
        "updated_by",         // 审计字段
        "updated_time",       // 审计字段
        "is_deleted"          // 逻辑删除标记
    );

    @Autowired
    private MetricBaseInfoService metricService;

    @Autowired
    private DataSourceConfigService dataSourceService;

    @Autowired
    private ScriptGenerationService scriptGenerationService;

    @Autowired
    private TransactionTemplate transactionTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    // 注意：此方法不使用 @Transactional 注解
    // 原因：调用的 calculate() 方法使用手动事务管理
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
    @Transactional(rollbackFor = Exception.class)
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

            // 5. 获取密码（getPassword()会自动解密）
            String password = dsConfig.getPassword();
            if (password == null) {
                throw new RuntimeException("密码解密失败或密码为空");
            }

            // 6. 建立连接
            String jdbcUrl = String.format("jdbc:mysql://%s:%d/%s?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai",
                    dsConfig.getHost(),
                    dsConfig.getPort(),
                    dsConfig.getDatabaseName());
            conn = DataSourceUtil.getConnection(jdbcUrl, dsConfig.getUsername(), password);
            // 注意：不使用setAutoCommit(false)，让Spring的@Transactional管理事务
            log.info("✅ 数据库连接建立成功");

            // 7. 替换参数并执行SQL
            String dateStr = dataDate.toString();
            // SQL模板中已经有引号包裹${etl_date}，如 CAST('${etl_date}' AS DATE)
            // 所以只需要替换参数值，不需要额外添加引号
            sql = sql.replace("${etl_date}", dateStr);
            sql = sql.replace("${data_date}", dateStr);

            log.info("=== Executing SQL for metric: {} ===", metricCode);
            log.info("{}", sql);
            log.info("==============================================");

            // 分割多个SQL语句（DELETE + INSERT）
            String[] sqlStatements = sql.split(";");
            log.info("📊 SQL语句分割结果: {} 个语句", sqlStatements.length);

            // 过滤掉空语句
            List<String> validStatements = new ArrayList<>();
            for (int i = 0; i < sqlStatements.length; i++) {
                String sqlStmt = sqlStatements[i].trim();
                if (!sqlStmt.isEmpty()) {
                    validStatements.add(sqlStmt);
                    String stmt_preview = sqlStmt.substring(0, Math.min(50, sqlStmt.length()));
                    log.info("   语句{}: {}... (长度:{})", validStatements.size(), stmt_preview, sqlStmt.length());
                }
            }

            log.info("📊 有效SQL语句: {} 个", validStatements.size());

            // 执行前N-1个语句（DELETE等不返回结果的）
            for (int i = 0; i < validStatements.size() - 1; i++) {
                String statement = validStatements.get(i);
                log.info("🔧 执行语句{}: {}...", i, statement.substring(0, Math.min(100, statement.length())));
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
                log.info("🔧 执行INSERT语句: {}...", lastSql.substring(0, Math.min(100, lastSql.length())));
                try (PreparedStatement insertStmt = conn.prepareStatement(lastSql)) {
                    int rowsInserted = insertStmt.executeUpdate();
                    log.info("✅ 插入完成，影响行数: {}", rowsInserted);
                }

                // INSERT后查询结果
                String querySql = "SELECT * FROM metric_calc_result WHERE metric_code = ? AND etl_date = ?";
                stmt = conn.prepareStatement(querySql);
                stmt.setString(1, metricCode);
                stmt.setString(2, dateStr);
                rs = stmt.executeQuery();
            } else {
                // SELECT语句使用executeQuery
                log.info("🔧 执行SELECT语句: {}...", lastSql.substring(0, Math.min(100, lastSql.length())));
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

                    // 跳过非维度字段（使用常量列表，避免重复硬编码）
                    if (!NON_DIMENSION_FIELDS.contains(columnName.toLowerCase())) {
                        dimValues.put(columnName, value);
                    }
                }
                result.setDimensionValues(objectMapper.writeValueAsString(dimValues));

                // 获取度量值
                BigDecimal metricValue = rs.getBigDecimal("metric_value");
                if (metricValue == null && metaData.getColumnCount() > 0) {
                    // 如果没有metric_value列，尝试获取最后一个非维度数值列
                    for (int i = metaData.getColumnCount(); i >= 1; i--) {
                        String columnName = metaData.getColumnName(i);
                        // 跳过维度字段（已经在dimValues中的字段）和非维度字段
                        if (!dimValues.containsKey(columnName) &&
                            !NON_DIMENSION_FIELDS.contains(columnName.toLowerCase())) {
                            metricValue = rs.getBigDecimal(i);
                            break;
                        }
                    }
                }
                result.setMetricValue(metricValue);

                result.setCalcTime(LocalDateTime.now());
                result.setCalcBatchNo("BATCH_" + System.currentTimeMillis());
                result.setDataSource(dsConfig.getSourceCode());
                // ✅ 移除硬编码审计字段（数据已通过 INSERT 语句插入，包含这些字段）
                // 注意：这些字段由 SQL INSERT 语句自动填充

                // Data is already inserted by the INSERT statement above, no need to save again
                // save(result);  // This would try to insert duplicate data
                count++;
            }

            // Spring @Transactional会自动提交事务
            log.info("✅ 事务将由Spring自动提交");

            log.info("指标计算成功: {}, 日期: {}, 记录数: {}", metricCode, dataDate, count);
            return true;

        } catch (Exception e) {
            // Spring @Transactional会自动回滚事务
            log.error("❌ 指标计算失败: {}, 错误: {}", metricCode, e.getMessage(), e);
            throw new RuntimeException("指标计算失败: " + metricCode + ", 错误: " + e.getMessage(), e);
        } finally {
            // 释放资源
            DataSourceUtil.close(conn, stmt, rs);
        }
    }
}
