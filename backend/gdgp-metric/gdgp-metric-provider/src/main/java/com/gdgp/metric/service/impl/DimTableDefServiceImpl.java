package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gdgp.metric.entity.DataSourceConfig;
import com.gdgp.metric.entity.DimFieldDef;
import com.gdgp.metric.entity.DimTableDef;
import com.gdgp.metric.mapper.DimTableDefMapper;
import com.gdgp.metric.service.DataSourceConfigService;
import com.gdgp.metric.service.DimFieldDefService;
import com.gdgp.metric.service.DimTableDefService;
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
            // 获取数据库连接（使用默认数据源配置）
            String jdbcUrl = "jdbc:mysql://localhost:3306/ads?useSSL=false&serverTimezone=Asia/Shanghai";
            conn = DriverManager.getConnection(jdbcUrl, "root", "900110");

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
}
