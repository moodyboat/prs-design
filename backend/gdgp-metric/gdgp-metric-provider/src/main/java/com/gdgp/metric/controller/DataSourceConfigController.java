package com.gdgp.metric.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gdgp.metric.entity.DataSourceConfig;
import com.gdgp.metric.service.DataSourceConfigService;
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

    /**
     * 分页查询
     */
    @PostMapping("/list")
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
        return dataSourceConfigService.getById(id);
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
     * 测试连接
     */
    @PostMapping("/test/{id}")
    public boolean testConnection(@PathVariable Long id) {
        return dataSourceConfigService.testConnection(id);
    }
}
