package com.gdgp.metric.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gdgp.metric.entity.DataSourceConfig;
import com.gdgp.metric.service.DataSourceConfigService;
import com.gdgp.metric.util.AesEncryptUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 数据源配置Controller
 */
@RestController
@RequestMapping("/v1/datasource")
public class DataSourceConfigController {

    @Autowired
    private DataSourceConfigService dataSourceConfigService;

    private static final String ENCRYPTION_KEY = "12345678901234567890123456789012"; // 32字节
    private static final String ENCRYPTION_IV = "1234567890123456"; // 16字节

    /**
     * 分页查询
     */
    @GetMapping("/list")
    public IPage<DataSourceConfig> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String sourceName) {
        Page<DataSourceConfig> page = new Page<>(current, size);
        return dataSourceConfigService.queryPage(page, sourceName);
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/{id}")
    public DataSourceConfig getById(@PathVariable Long id) {
        DataSourceConfig config = dataSourceConfigService.getById(id);
        if (config != null && config.getPasswordEncrypted() != null && !config.getPasswordEncrypted().isEmpty()) {
            try {
                // 解密密码，设置到password字段供前端使用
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
        return config;
    }

    /**
     * 新增
     */
    @PostMapping
    public boolean create(@RequestBody DataSourceConfig config) {
        return dataSourceConfigService.create(config);
    }

    /**
     * 更新
     */
    @PutMapping
    public boolean update(@RequestBody DataSourceConfig config) {
        return dataSourceConfigService.update(config);
    }

    /**
     * 删除
     */
    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable Long id) {
        return dataSourceConfigService.delete(id);
    }

    /**
     * 测试连接（通过ID）
     */
    @PostMapping("/test/{id}")
    public boolean testConnection(@PathVariable Long id) {
        return dataSourceConfigService.testConnection(id);
    }

    /**
     * 测试连接（通过配置对象，用于新增前的测试）
     */
    @PostMapping("/test")
    public boolean testConnection(@RequestBody DataSourceConfig config) {
        return dataSourceConfigService.testConnectionByConfig(config);
    }

    /**
     * 获取数据源下的所有表
     * GET /v1/datasource/{id}/tables
     */
    @GetMapping("/{id}/tables")
    public java.util.List<java.util.Map<String, Object>> listTables(@PathVariable Long id) {
        return dataSourceConfigService.listTables(id);
    }
}
