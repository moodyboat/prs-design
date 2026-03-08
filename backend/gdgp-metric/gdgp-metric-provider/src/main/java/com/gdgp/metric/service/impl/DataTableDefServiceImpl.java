package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gdgp.metric.entity.DataTableDef;
import com.gdgp.metric.entity.DataSourceConfig;
import com.gdgp.metric.entity.DataFieldDef;
import com.gdgp.metric.entity.DimFieldDef;
import com.gdgp.metric.mapper.DataTableDefMapper;
import com.gdgp.metric.mapper.DataSourceConfigMapper;
import com.gdgp.metric.mapper.DataFieldDefMapper;
import com.gdgp.metric.mapper.DimFieldDefMapper;
import com.gdgp.metric.service.DataTableDefService;
import com.gdgp.metric.util.AesEncryptUtil;
import com.gdgp.metric.util.DataSourceUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class DataTableDefServiceImpl extends ServiceImpl<DataTableDefMapper, DataTableDef>
        implements DataTableDefService {

    @Autowired
    private DataSourceConfigMapper dataSourceConfigMapper;

    @Autowired
    private DataFieldDefMapper dataFieldDefMapper;

    @Autowired
    private DimFieldDefMapper dimFieldDefMapper;

    @Override
    public IPage<DataTableDef> page(Page<DataTableDef> page, LambdaQueryWrapper<DataTableDef> queryWrapper) {
        IPage<DataTableDef> resultPage = baseMapper.selectPage(page, queryWrapper);

        // 填充数据源名称
        for (DataTableDef tableDef : resultPage.getRecords()) {
            if (tableDef.getSourceId() != null) {
                DataSourceConfig config = dataSourceConfigMapper.selectById(tableDef.getSourceId());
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
        if (dataTableDef.getCreatedBy() == null) {
            dataTableDef.setCreatedBy("admin");
        }
        if (dataTableDef.getCreatedTime() == null) {
            dataTableDef.setCreatedTime(LocalDateTime.now());
        }
        if (dataTableDef.getIsActive() == null) {
            dataTableDef.setIsActive(1);
        }
        if (dataTableDef.getIsDeleted() == null) {
            dataTableDef.setIsDeleted(0);
        }
        return baseMapper.insert(dataTableDef) > 0;
    }

    @Override
    @Transactional
    public boolean updateById(DataTableDef dataTableDef) {
        DataTableDef existing = baseMapper.selectById(dataTableDef.getId());
        if (existing == null) {
            return false;
        }
        dataTableDef.setUpdatedBy("admin");
        dataTableDef.setUpdatedTime(LocalDateTime.now());
        return baseMapper.updateById(dataTableDef) > 0;
    }

    @Override
    @Transactional
    public boolean removeById(Long id) {
        DataTableDef dataTableDef = baseMapper.selectById(id);
        if (dataTableDef == null) {
            return false;
        }
        dataTableDef.setIsDeleted(1);
        return baseMapper.updateById(dataTableDef) > 0;
    }

    @Override
    @Transactional
    public boolean syncSchema(String tableCode) {
        try {
            // 1. 获取事实表配置
            DataTableDef tableDef = baseMapper.selectOne(
                new LambdaQueryWrapper<DataTableDef>()
                    .eq(DataTableDef::getTableCode, tableCode)
                    .eq(DataTableDef::getIsDeleted, 0)
            );

            if (tableDef == null) {
                return false;
            }

            // 2. 获取数据源配置
            DataSourceConfig dataSourceConfig = dataSourceConfigMapper.selectById(tableDef.getSourceId());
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

                // 执行DESCRIBE TABLE
                stmt = conn.createStatement();
                rs = stmt.executeQuery("DESCRIBE " + tableDef.getTableName());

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
                        updatedCount++;
                    } else {
                        // 创建新字段
                        DataFieldDef fieldDef = new DataFieldDef();
                        fieldDef.setTableCode(tableCode);
                        fieldDef.setFieldCode(fieldCode);
                        fieldDef.setColumnName(columnName);
                        fieldDef.setFieldType(dataType);
                        fieldDef.setFieldAlias(generateFieldAlias(columnName));
                        fieldDef.setFieldUsage(identifyFieldUsage(columnName, dataType));
                        fieldDef.setDimensionFieldCode(null); // 初始为null，用户手动绑定
                        fieldDef.setDisplayOrder(0);
                        fieldDef.setIsEnable(1);
                        fieldDef.setIsActive(1);
                        fieldDef.setCreatedBy("system");
                        fieldDef.setCreatedTime(LocalDateTime.now());
                        fieldDef.setIsDeleted(0);

                        dataFieldDefMapper.insert(fieldDef);
                        createdCount++;
                    }
                }

                return true;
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
        if ("MySQL".equalsIgnoreCase(dataSourceConfig.getSourceType())) {
            return String.format("jdbc:mysql://%s:%d/%s?useSSL=false&serverTimezone=Asia/Shanghai",
                dataSourceConfig.getHost(),
                dataSourceConfig.getPort(),
                dataSourceConfig.getDatabaseName()
            );
        }
        throw new RuntimeException("不支持的数据源类型: " + dataSourceConfig.getSourceType());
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
     * 生成字段别名
     */
    private String generateFieldAlias(String columnName) {
        // 简单的列名转别名逻辑
        // 可以根据需要优化
        return columnName;
    }
}
