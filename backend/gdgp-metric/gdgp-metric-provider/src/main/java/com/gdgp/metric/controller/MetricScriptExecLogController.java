package com.gdgp.metric.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gdgp.metric.entity.MetricScriptExecLog;
import com.gdgp.metric.service.MetricScriptExecLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

/**
 * 脚本执行日志Controller
 */
@RestController
@RequestMapping("/v1/metric/script-exec-log")
public class MetricScriptExecLogController {

    @Autowired
    private MetricScriptExecLogService metricScriptExecLogService;

    /**
     * 分页查询脚本执行日志
     */
    @PostMapping("/list")
    public IPage<MetricScriptExecLog> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String scriptCode,
            @RequestParam(required = false) String execStatus,
            @RequestParam(required = false) String createdBy) {

        Page<MetricScriptExecLog> page = new Page<>(current, size);
        LambdaQueryWrapper<MetricScriptExecLog> wrapper = new LambdaQueryWrapper<>();

        // 筛选条件
        if (StringUtils.hasText(scriptCode)) {
            wrapper.eq(MetricScriptExecLog::getScriptCode, scriptCode);
        }
        if (StringUtils.hasText(execStatus)) {
            wrapper.eq(MetricScriptExecLog::getExecStatus, execStatus);
        }
        if (StringUtils.hasText(createdBy)) {
            wrapper.eq(MetricScriptExecLog::getCreatedBy, createdBy);
        }

        // 按创建时间倒序
        wrapper.orderByDesc(MetricScriptExecLog::getCreatedTime);

        return metricScriptExecLogService.page(page, wrapper);
    }

    /**
     * 根据ID查询执行日志详情
     */
    @GetMapping("/{id}")
    public MetricScriptExecLog getById(@PathVariable Long id) {
        return metricScriptExecLogService.getById(id);
    }
}
