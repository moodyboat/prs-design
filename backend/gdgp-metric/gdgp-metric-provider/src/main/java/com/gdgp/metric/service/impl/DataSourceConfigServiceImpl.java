package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gdgp.metric.entity.DataSourceConfig;
import com.gdgp.metric.entity.DataTableDef;
import com.gdgp.metric.mapper.DataSourceConfigMapper;
import com.gdgp.metric.service.DataSourceConfigService;
import com.gdgp.metric.service.DataTableDefService;
import com.gdgp.metric.util.AesEncryptUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.sql.*;
import java.util.*;

/**
 * 数据源配置Service实现
 */
@Service
public class DataSourceConfigServiceImpl extends ServiceImpl<DataSourceConfigMapper, DataSourceConfig>
        implements DataSourceConfigService {

    private static final String ENCRYPTION_KEY = "12345678901234567890123456789012"; // 32字节
    private static final String ENCRYPTION_IV = "1234567890123456"; // 16字节

    @Autowired
    private DataTableDefService dataTableDefService;

    @Override
    public IPage<DataSourceConfig> queryPage(Page<DataSourceConfig> page, String sourceName) {
        LambdaQueryWrapper<DataSourceConfig> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(sourceName)) {
            wrapper.like(DataSourceConfig::getSourceName, sourceName);
        }
        wrapper.orderByDesc(DataSourceConfig::getCreatedTime);
        IPage<DataSourceConfig> resultPage = page(page, wrapper);

        // 解密每条记录的密码，设置到password字段供前端使用
        resultPage.getRecords().forEach(config -> {
            if (config.getPasswordEncrypted() != null && !config.getPasswordEncrypted().isEmpty()) {
                try {
                    String decryptedPassword = AesEncryptUtil.decrypt(
                            config.getPasswordEncrypted(),
                            ENCRYPTION_KEY,
                            ENCRYPTION_IV
                    );
                    config.setPassword(decryptedPassword);
                } catch (Exception e) {
                    // 解密失败，保持password为null
                    config.setPassword(null);
                }
            }
        });

        return resultPage;
    }

    @Override
    public boolean testConnection(Long id) {
        // 1. 获取数据源配置
        DataSourceConfig config = getById(id);
        if (config == null) {
            throw new RuntimeException("数据源不存在");
        }

        return testConnectionByConfig(config);
    }

    @Override
    public boolean testConnectionByConfig(DataSourceConfig config) {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        try {
            // 1. 获取密码（支持password和passwordEncrypted两种情况）
            String password;
            if (config.getPassword() != null && !config.getPassword().isEmpty()) {
                // 使用password字段（明文，来自前端表单或已解密）
                password = config.getPassword();
            } else {
                // 尝试解密passwordEncrypted字段（来自数据库的加密密码）
                try {
                    password = AesEncryptUtil.decrypt(
                            config.getPasswordEncrypted(),
                            ENCRYPTION_KEY,
                            ENCRYPTION_IV
                    );
                } catch (Exception e) {
                    // 解密失败，说明可能就是明文（直接使用）
                    password = config.getPasswordEncrypted();
                }
            }

            // 2. 构建JDBC URL
            String jdbcUrl = buildJdbcUrl(config);

            // 3. 建立数据库连接
            conn = com.gdgp.metric.util.DataSourceUtil.getConnection(
                    jdbcUrl,
                    config.getUsername(),
                    password
            );

            // 4. 执行测试查询验证连接
            stmt = conn.createStatement();
            rs = stmt.executeQuery("SELECT 1");

            // 5. 验证查询结果
            if (rs.next()) {
                return true;  // 连接测试成功
            } else {
                throw new RuntimeException("连接测试失败：无法执行测试查询");
            }

        } catch (Exception e) {
            // 6. 连接失败，提供详细的错误信息
            String errorMsg = "连接测试失败：";
            if (e.getMessage() != null) {
                errorMsg += e.getMessage();
            } else {
                errorMsg += e.getClass().getSimpleName();
            }
            throw new RuntimeException(errorMsg, e);
        } finally {
            // 7. 关闭数据库资源
            com.gdgp.metric.util.DataSourceUtil.close(conn, stmt, rs);
        }
    }

    /**
     * 构建JDBC URL
     */
    private String buildJdbcUrl(DataSourceConfig config) {
        if ("MySQL".equalsIgnoreCase(config.getSourceType())) {
            return String.format("jdbc:mysql://%s:%d/%s?useSSL=false&serverTimezone=Asia/Shanghai",
                    config.getHost(),
                    config.getPort(),
                    config.getDatabaseName()
            );
        }
        throw new RuntimeException("不支持的数据源类型: " + config.getSourceType());
    }

    @Override
    public boolean create(DataSourceConfig config) {
        // 密码加密：使用password字段（明文）
        if (config.getPassword() != null && !config.getPassword().isEmpty()) {
            String encryptedPassword = AesEncryptUtil.encrypt(
                    config.getPassword(),
                    ENCRYPTION_KEY,
                    ENCRYPTION_IV
            );
            config.setPasswordEncrypted(encryptedPassword);
        }
        return save(config);
    }

    @Override
    public boolean update(DataSourceConfig config) {
        // 获取旧配置
        DataSourceConfig oldConfig = getById(config.getId());
        if (oldConfig == null) {
            throw new RuntimeException("数据源不存在");
        }

        // 如果用户修改了密码（password字段有值），重新加密
        if (config.getPassword() != null && !config.getPassword().isEmpty()) {
            String encryptedPassword = AesEncryptUtil.encrypt(
                    config.getPassword(),
                    ENCRYPTION_KEY,
                    ENCRYPTION_IV
            );
            config.setPasswordEncrypted(encryptedPassword);
        } else {
            // 用户没有修改密码，保持原来的加密密码
            config.setPasswordEncrypted(oldConfig.getPasswordEncrypted());
        }
        return updateById(config);
    }

    @Override
    public boolean delete(Long id) {
        // 级联检查1: 检查事实表是否使用该数据源
        long factTableCount = dataTableDefService.count(
                new LambdaQueryWrapper<DataTableDef>()
                        .eq(DataTableDef::getSourceId, id)
        );

        if (factTableCount > 0) {
            throw new RuntimeException(
                    "该数据源正在被 " + factTableCount + " 个事实表使用，无法删除。请先删除相关事实表或修改其数据源配置。"
            );
        }

        // TODO: 级联检查2: 可以添加对维度表的检查（如果维度表也支持多数据源）
        // TODO: 级联检查3: 可以添加对指标计算结果的检查

        return removeById(id);
    }

    @Override
    public List<Map<String, Object>> listTables(Long sourceId) {
        // 1. 获取数据源配置
        DataSourceConfig config = getById(sourceId);
        if (config == null) {
            throw new RuntimeException("数据源不存在");
        }

        // 2. 构建JDBC URL
        String jdbcUrl = buildJdbcUrl(config);

        // 3. 连接数据库并查询所有表
        Connection conn = null;
        ResultSet rs = null;
        try {
            // 解密密码
            String password = AesEncryptUtil.decrypt(
                    config.getPasswordEncrypted(),
                    ENCRYPTION_KEY,
                    ENCRYPTION_IV
            );

            // 建立连接
            conn = com.gdgp.metric.util.DataSourceUtil.getConnection(
                    jdbcUrl,
                    config.getUsername(),
                    password
            );

            // 查询所有表（限制在指定数据库范围内）
            DatabaseMetaData metaData = conn.getMetaData();
            // MySQL中，catalog参数对应数据库名，schemaPattern通常为null
            rs = metaData.getTables(config.getDatabaseName(), null, "%", new String[]{"TABLE"});

            List<Map<String, Object>> tables = new ArrayList<>();
            while (rs.next()) {
                Map<String, Object> tableInfo = new HashMap<>();
                tableInfo.put("tableName", rs.getString("TABLE_NAME"));
                tableInfo.put("tableType", rs.getString("TABLE_TYPE"));
                tableInfo.put("remarks", rs.getString("REMARKS"));
                tables.add(tableInfo);
            }

            return tables;

        } catch (Exception e) {
            throw new RuntimeException("获取数据源表清单失败: " + e.getMessage(), e);
        } finally {
            com.gdgp.metric.util.DataSourceUtil.close(conn, null, rs);
        }
    }
}
