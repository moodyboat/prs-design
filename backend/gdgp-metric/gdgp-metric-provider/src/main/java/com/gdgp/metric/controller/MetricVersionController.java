package com.gdgp.metric.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gdgp.metric.entity.MetricVersion;
import com.gdgp.metric.service.MetricVersionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 指标版本管理 Controller
 */
@Api(tags = "指标版本管理")
@RestController
@RequestMapping("/v1/metric/version")
public class MetricVersionController {

    private static final Logger logger = LoggerFactory.getLogger(MetricVersionController.class);

    @Autowired
    private MetricVersionService metricVersionService;

    /**
     * 查询指标的所有版本
     */
    @ApiOperation(value = "查询指标版本历史", notes = "获取指定指标的所有版本列表")
    @GetMapping("/history/{metricCode}")
    public List<MetricVersion> getVersionsByMetricCode(
            @ApiParam(value = "指标编码", required = true)
            @PathVariable String metricCode) {

        logger.info("Querying version history for metric: {}", metricCode);
        List<MetricVersion> versions = metricVersionService.getVersionsByMetricCode(metricCode);
        logger.info("Found {} versions", versions.size());
        return versions;
    }

    /**
     * 分页查询指标版本
     */
    @ApiOperation(value = "分页查询指标版本", notes = "分页获取指定指标的版本历史")
    @GetMapping("/page")
    public IPage<MetricVersion> versionHistory(
            @ApiParam(value = "页码", example = "1")
            @RequestParam(defaultValue = "1") Integer current,
            @ApiParam(value = "每页大小", example = "10")
            @RequestParam(defaultValue = "10") Integer size,
            @ApiParam(value = "指标编码", required = true)
            @RequestParam String metricCode) {

        logger.info("Querying version history for metric: {}, page: {}, size: {}", metricCode, current, size);
        Page<MetricVersion> page = new Page<>(current, size);
        IPage<MetricVersion> result = metricVersionService.versionHistory(page, metricCode);
        logger.info("Found {} versions", result.getRecords().size());
        return result;
    }

    /**
     * 查询指标的当前版本
     */
    @ApiOperation(value = "查询当前版本", notes = "获取指定指标的当前版本")
    @GetMapping("/current/{metricCode}")
    public MetricVersion getCurrentVersion(
            @ApiParam(value = "指标编码", required = true)
            @PathVariable String metricCode) {

        logger.info("Querying current version for metric: {}", metricCode);
        MetricVersion version = metricVersionService.getCurrentVersion(metricCode);
        return version;
    }

    /**
     * 回滚到指定版本
     */
    @ApiOperation(value = "回滚到指定版本", notes = "将指标回滚到指定的历史版本")
    @PostMapping("/rollback")
    public MetricVersion rollbackToVersion(
            @RequestBody Map<String, Object> params) {

        String metricCode = (String) params.get("metricCode");
        Integer version = (Integer) params.get("version");
        String operator = (String) params.getOrDefault("operator", "system");

        logger.info("Rolling back metric: {} to version: {}, operator: {}", metricCode, version, operator);

        MetricVersion result = metricVersionService.rollbackToVersion(metricCode, version, operator);

        logger.info("Rollback completed, new version: {}", result.getVersion());
        return result;
    }

    /**
     * 比较两个版本的差异
     */
    @ApiOperation(value = "比较版本差异", notes = "比较两个指定版本之间的差异")
    @GetMapping("/compare")
    public String compareVersions(
            @ApiParam(value = "指标编码", required = true)
            @RequestParam String metricCode,
            @ApiParam(value = "版本1", required = true)
            @RequestParam Integer version1,
            @ApiParam(value = "版本2", required = true)
            @RequestParam Integer version2) {

        logger.info("Comparing versions for metric: {}, v{} vs v{}", metricCode, version1, version2);
        String diff = metricVersionService.compareVersions(metricCode, version1, version2);
        return diff;
    }

    /**
     * 删除指定版本
     */
    @ApiOperation(value = "删除版本", notes = "逻辑删除指定的历史版本（不能删除当前版本）")
    @DeleteMapping("/{id}")
    public boolean deleteVersion(
            @ApiParam(value = "版本ID", required = true)
            @PathVariable Long id) {

        logger.info("Deleting version: {}", id);
        boolean success = metricVersionService.deleteVersion(id);
        logger.info("Version {} deleted: {}", id, success);
        return success;
    }

    /**
     * 清理历史版本
     */
    @ApiOperation(value = "清理历史版本", notes = "删除指标的所有历史版本，保留当前版本")
    @DeleteMapping("/clean/{metricCode}")
    public int cleanHistoryVersions(
            @ApiParam(value = "指标编码", required = true)
            @PathVariable String metricCode) {

        logger.info("Cleaning history versions for metric: {}", metricCode);
        int count = metricVersionService.cleanHistoryVersions(metricCode);
        logger.info("Cleaned {} history versions", count);
        return count;
    }

    /**
     * 更新版本说明（新增 - F6）
     */
    @ApiOperation(value = "更新版本说明", notes = "更新指定版本的说明文字")
    @PatchMapping("/comment/{id}")
    public boolean updateVersionComment(
            @ApiParam(value = "版本ID", required = true)
            @PathVariable Long id,
            @RequestBody Map<String, String> params) {

        String versionComment = params.get("versionComment");
        String operator = params.getOrDefault("operator", "system");

        logger.info("Updating version comment for id: {}, operator: {}", id, operator);
        boolean success = metricVersionService.updateVersionComment(id, versionComment, operator);
        logger.info("Version comment updated: {}", success);
        return success;
    }

    /**
     * 更新版本信息（新增 - F6）
     */
    @ApiOperation(value = "更新版本信息", notes = "更新指定版本的完整信息")
    @PutMapping("/{id}")
    public boolean updateVersion(
            @ApiParam(value = "版本ID", required = true)
            @PathVariable Long id,
            @RequestBody MetricVersion version) {

        logger.info("Updating version: {}", id);
        version.setId(id);
        boolean success = metricVersionService.updateVersion(version);
        logger.info("Version updated: {}", success);
        return success;
    }
}
