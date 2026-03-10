package com.gdgp.metric.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gdgp.metric.converter.DataSourceConfigVoConverter;
import com.gdgp.metric.entity.DataSourceConfig;
import com.gdgp.metric.service.DataSourceConfigService;
import com.gdgp.metric.vo.datasource.DataSourceConfigVO;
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

    @Autowired
    private DataSourceConfigVoConverter dataSourceConfigVoConverter;

    /**
     * 分页查询
     */
    @GetMapping("/list")
    public IPage<DataSourceConfigVO> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String sourceName) {
        Page<DataSourceConfig> page = new Page<>(current, size);
        IPage<DataSourceConfig> entityPage = dataSourceConfigService.queryPage(page, sourceName);
        return dataSourceConfigVoConverter.toVoPage(entityPage);
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/{id}")
    public DataSourceConfigVO getById(@PathVariable Long id) {
        DataSourceConfig config = dataSourceConfigService.getById(id);
        return dataSourceConfigVoConverter.toVo(config);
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
