package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gdgp.metric.entity.*;
import com.gdgp.metric.mapper.MetricScriptMapper;
import com.gdgp.metric.service.*;
import com.gdgp.metric.util.AesEncryptUtil;
import com.gdgp.metric.util.DataSourceUtil;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class MetricScriptServiceImpl extends ServiceImpl<MetricScriptMapper, MetricScript>
        implements MetricScriptService {

    @Autowired
    private MetricBaseInfoService metricService;

    @Autowired
    private DataSourceConfigService dataSourceService;

    @Autowired
    private MetricCalcResultService calcResultService;

    @Autowired
    private MetricScriptExecLogService execLogService;

    @Autowired
    private DistributedLockService lockService;

    @Lazy
    @Autowired
    private ScriptGenerationService scriptGenerationService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String autoGenerateScript(String metricCode) {
        try {
            // 调用脚本生成服务生成SQL
            return scriptGenerationService.generateMetricSql(metricCode);
        } catch (Exception e) {
            // 发生错误时返回错误信息
            return "-- 错误: " + e.getMessage() + "\n-- 指标: " + metricCode;
        }
    }

    @Override
    public String calculateScriptHash(String scriptContent) {
        // 使用SHA256计算脚本哈希
        return DigestUtils.sha256Hex(scriptContent);
    }

    @Override
    @Transactional
    public boolean executeScript(String scriptCode) {
        return executeScript(scriptCode, "system", LocalDate.now());
    }

    /**
     * 执行脚本
     * @param scriptCode 脚本编码
     * @param executedBy 执行人
     * @param dataDate 数据日期
     * @return 是否成功
     */
    @Transactional
    public boolean executeScript(String scriptCode, String executedBy, LocalDate dataDate) {
        // 1. 获取分布式锁
        String lockKey = "script_execute:" + scriptCode;
        boolean locked = lockService.tryLock(lockKey, 600); // 10分钟超时
        if (!locked) {
            throw new RuntimeException("脚本正在执行中，请稍后再试");
        }

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            // 2. 获取脚本
            MetricScript script = getByScriptCode(scriptCode);
            if (script == null) {
                throw new RuntimeException("脚本不存在: " + scriptCode);
            }

            // 3. 创建执行日志
            MetricScriptExecLog log = new MetricScriptExecLog();
            log.setScriptCode(scriptCode);
            log.setExecStatus("RUNNING");
            log.setExecStartTime(LocalDateTime.now());
            log.setCreatedBy(executedBy);
            log.setCreatedTime(LocalDateTime.now());
            log.setIsDeleted(0);
            execLogService.save(log);

            try {
                // 4. 获取指标关联的数据源
                MetricBaseInfo metric = metricService.getByCode(script.getMetricCode());
                if (metric == null) {
                    throw new RuntimeException("指标不存在: " + script.getMetricCode());
                }

                // 获取数据源ID（从辅助字段或默认值）
                Long dataSourceId = metric.getDataSourceId();
                if (dataSourceId == null) {
                    // 默认使用第一个数据源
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

                // 7. 执行SQL - 支持多语句脚本
                String sqlContent = script.getScriptContent();
                // 替换${etl_date}参数
                String dateStr = dataDate.toString();
                sqlContent = sqlContent.replace("\\$\\{etl_date\\}", "'" + dateStr + "'");
                sqlContent = sqlContent.replace("\\$\\{data_date\\}", "'" + dateStr + "'");

                // 分割多个SQL语句（以分号分隔）
                String[] sqlStatements = sqlContent.split(";");

                // 执行前N-1个语句（DELETE等不返回结果的）
                for (int i = 0; i < sqlStatements.length - 1; i++) {
                    String sql = sqlStatements[i].trim();
                    if (!sql.isEmpty()) {
                        try (Statement stmt1 = conn.createStatement()) {
                            stmt1.execute(sql);
                        }
                    }
                }

                // 最后一个语句应该返回结果（INSERT ... SELECT或SELECT）
                String lastSql = sqlStatements[sqlStatements.length - 1].trim();
                stmt = conn.prepareStatement(lastSql);
                rs = stmt.executeQuery();

                // 8. 处理结果并保存
                int count = 0;
                while (rs.next()) {
                    MetricCalcResult result = new MetricCalcResult();
                    result.setMetricCode(script.getMetricCode());
                    result.setDataDate(dataDate);

                    // 构建维度值JSON
                    Map<String, Object> dimValues = new HashMap<>();
                    ResultSetMetaData metaData = rs.getMetaData();
                    for (int i = 1; i <= metaData.getColumnCount(); i++) {
                        String columnName = metaData.getColumnName(i);
                        Object value = rs.getObject(i);
                        if (!columnName.equals("data_date") &&
                                !columnName.equals("metric_value")) {
                            dimValues.put(columnName, value);
                        }
                    }
                    result.setDimensionValues(objectMapper.writeValueAsString(dimValues));

                    // 获取度量值（假设最后一列是度量值）
                    BigDecimal metricValue = rs.getBigDecimal("metric_value");
                    if (metricValue == null && metaData.getColumnCount() > 0) {
                        // 如果没有metric_value列，尝试获取最后一个数值列
                        for (int i = metaData.getColumnCount(); i >= 1; i--) {
                            String columnName = metaData.getColumnName(i);
                            if (!columnName.equals("data_date") && !dimValues.containsKey(columnName)) {
                                metricValue = rs.getBigDecimal(i);
                                break;
                            }
                        }
                    }
                    result.setMetricValue(metricValue);

                    result.setCalcTime(LocalDateTime.now());
                    result.setCalcBatchNo("BATCH_" + System.currentTimeMillis());
                    result.setDataSource(dsConfig.getSourceCode());
                    result.setCreatedBy(executedBy);
                    result.setCreatedTime(LocalDateTime.now());
                    result.setIsDeleted(0);

                    calcResultService.save(result);
                    count++;
                }

                // 9. 更新执行日志为成功
                log.setExecStatus("SUCCESS");
                log.setExecEndTime(LocalDateTime.now());
                log.setExecResult("成功执行，共" + count + "条记录");
                execLogService.updateById(log);

                return true;

            } catch (Exception e) {
                // 10. 更新执行日志为失败
                log.setExecStatus("FAILED");
                log.setErrorMessage(e.getMessage());
                log.setExecEndTime(LocalDateTime.now());
                execLogService.updateById(log);
                throw new RuntimeException("脚本执行失败: " + e.getMessage(), e);
            }

        } finally {
            // 11. 释放资源
            DataSourceUtil.close(conn, stmt, rs);

            // 12. 释放锁
            lockService.unlock(lockKey);
        }
    }

    /**
     * 根据脚本编码查询
     */
    private MetricScript getByScriptCode(String scriptCode) {
        return getOne(new LambdaQueryWrapper<MetricScript>()
                .eq(MetricScript::getScriptCode, scriptCode)
                .eq(MetricScript::getIsDeleted, 0));
    }
}
