package com.gdgp.metric.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gdgp.metric.entity.MetricCalcResult;
import com.gdgp.metric.service.MetricCalcResultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/metric/calc")
public class MetricCalcResultController {

    @Autowired
    private MetricCalcResultService metricCalcResultService;

    @PostMapping("/list")
    public IPage<MetricCalcResult> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String metricCode,
            @RequestParam(required = false) String metricName,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Page<MetricCalcResult> page = new Page<>(current, size);
        // TODO: 根据metricCode或metricName查询结果
        return metricCalcResultService.page(page);
    }

    @PostMapping("/calculate")
    public boolean calculate(
            @RequestParam String metricCode,
            @RequestParam(required = false) String etlDate) {
        return metricCalcResultService.calculate(metricCode, etlDate);
    }

    @PostMapping("/batch-calculate")
    public boolean batchCalculate(@RequestBody List<String> metricCodes) {
        return metricCalcResultService.batchCalculate(metricCodes);
    }

    @GetMapping("/result/{id}")
    public MetricCalcResult getResult(@PathVariable Long id) {
        return metricCalcResultService.getById(id);
    }

    @DeleteMapping("/result/{id}")
    public boolean deleteResult(@PathVariable Long id) {
        return metricCalcResultService.removeById(id);
    }
}
