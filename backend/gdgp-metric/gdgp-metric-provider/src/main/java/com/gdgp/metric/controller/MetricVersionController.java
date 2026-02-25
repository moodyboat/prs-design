package com.gdgp.metric.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gdgp.metric.entity.MetricVersion;
import com.gdgp.metric.service.MetricVersionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/v1/metric/version")
public class MetricVersionController {

    @Autowired
    private MetricVersionService metricVersionService;

    @PostMapping("/list")
    public IPage<MetricVersion> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<MetricVersion> page = new Page<>(current, size);
        return metricVersionService.page(page);
    }

    @GetMapping("/{id}")
    public MetricVersion getById(@PathVariable Long id) {
        return metricVersionService.getById(id);
    }

    @PostMapping("/snapshot")
    public MetricVersion createSnapshot(
            @RequestParam String versionName,
            @RequestParam(required = false) String versionDesc) {
        return metricVersionService.createSnapshot(versionName, versionDesc);
    }

    @PostMapping("/compare")
    public Map<String, Object> compareVersions(
            @RequestParam String versionNo1,
            @RequestParam String versionNo2) {
        return metricVersionService.compareVersions(versionNo1, versionNo2);
    }

    @PostMapping("/rollback/{versionNo}")
    public boolean rollbackToVersion(@PathVariable String versionNo) {
        return metricVersionService.rollbackToVersion(versionNo);
    }

    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable Long id) {
        return metricVersionService.removeById(id);
    }
}
