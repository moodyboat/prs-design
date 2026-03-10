package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gdgp.metric.entity.MetricBaseInfo;
import com.gdgp.metric.entity.MetricVersion;
import com.gdgp.metric.mapper.MetricVersionMapper;
import com.gdgp.metric.service.MetricBaseInfoService;
import com.gdgp.metric.service.MetricVersionService;
import com.gdgp.metric.util.QueryBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import com.gdgp.metric.service.BaseService;
/**
 * 指标版本管理服务实现
 */
@Service
public class MetricVersionServiceImpl extends BaseService<MetricVersionMapper, MetricVersion>
        implements MetricVersionService {

    private static final Logger logger = LoggerFactory.getLogger(MetricVersionServiceImpl.class);

    @Autowired
    private MetricVersionMapper metricVersionMapper;

    @Autowired
    private MetricBaseInfoService metricBaseInfoService;

    @Override
    @Transactional
    public MetricVersion createVersion(MetricBaseInfo metric, String operationType, String versionComment, String operator) {
        // 1. 获取当前最大版本号
        Integer maxVersion = metricVersionMapper.selectMaxVersion(metric.getMetricCode());
        int newVersion = (maxVersion == null ? 0 : maxVersion) + 1;

        // 2. 如果是更新或删除操作，将之前的当前版本标记为非当前
        if (!"CREATE".equals(operationType)) {
            metricVersionMapper.update(null,
                new LambdaUpdateWrapper<MetricVersion>()
                    .eq(MetricVersion::getMetricCode, metric.getMetricCode())
                    .eq(MetricVersion::getIsCurrent, 1)
                    .set(MetricVersion::getIsCurrent, 0)
            );
        }

        // 3. 创建新版本记录
        MetricVersion version = new MetricVersion();
        BeanUtils.copyProperties(metric, version);
        version.setVersion(newVersion);
        version.setVersionComment(versionComment);
        version.setOperationType(operationType);
        version.setOperator(operator);
        version.setIsCurrent(1);
        version.setCreatedTime(LocalDateTime.now());
        version.setUpdatedTime(LocalDateTime.now());
        version.setIsDeleted(0);

        metricVersionMapper.insert(version);

        logger.info("Created version {} for metric: {}, operation: {}", newVersion, metric.getMetricCode(), operationType);

        return version;
    }

    @Override
    public List<MetricVersion> getVersionsByMetricCode(String metricCode) {
        return metricVersionMapper.selectVersionsByMetricCode(metricCode);
    }

    @Override
    public MetricVersion getCurrentVersion(String metricCode) {
        return metricVersionMapper.selectCurrentVersion(metricCode);
    }

    @Override
    public IPage<MetricVersion> versionHistory(Page<MetricVersion> page, String metricCode) {
        // 使用QueryBuilder简化代码：5行 → 4行
        LambdaQueryWrapper<MetricVersion> wrapper = QueryBuilder.<MetricVersion>of()
                .eq(MetricVersion::getMetricCode, metricCode)
                .eq(MetricVersion::getIsDeleted, 0)
                .orderByDesc(MetricVersion::getVersion)
                .build();

        return metricVersionMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional
    public MetricVersion rollbackToVersion(String metricCode, Integer version, String operator) {
        // 1. 查询目标版本（使用QueryBuilder简化代码：5行 → 4行）
        LambdaQueryWrapper<MetricVersion> wrapper = QueryBuilder.<MetricVersion>of()
                .eq(MetricVersion::getMetricCode, metricCode)
                .eq(MetricVersion::getVersion, version)
                .eq(MetricVersion::getIsDeleted, 0)
                .build();

        MetricVersion targetVersion = metricVersionMapper.selectOne(wrapper);
        if (targetVersion == null) {
            throw new RuntimeException("版本不存在: " + version);
        }

        // 2. 将目标版本的数据恢复到 MetricBaseInfo
        MetricBaseInfo metric = new MetricBaseInfo();
        BeanUtils.copyProperties(targetVersion, metric);
        metric.setId(null);  // 不设置ID，让数据库自动生成

        // 3. 删除或更新现有指标（使用QueryBuilder简化代码：4行 → 3行）
        MetricBaseInfo existingMetric = metricBaseInfoService.getOne(
            QueryBuilder.<MetricBaseInfo>of()
                .eq(MetricBaseInfo::getMetricCode, metricCode)
                .build()
        );
        if (existingMetric != null) {
            metric.setId(existingMetric.getId());
            metricBaseInfoService.updateById(metric);
        } else {
            metricBaseInfoService.save(metric);
        }

        // 4. 创建新的版本记录（记录回滚操作）
        MetricVersion rollbackVersion = new MetricVersion();
        BeanUtils.copyProperties(targetVersion, rollbackVersion);
        rollbackVersion.setId(null);

        // 获取当前最大版本号
        Integer maxVersion = metricVersionMapper.selectMaxVersion(metricCode);
        int newVersion = (maxVersion == null ? 0 : maxVersion) + 1;

        rollbackVersion.setVersion(newVersion);
        rollbackVersion.setVersionComment("回滚到版本 " + version);
        rollbackVersion.setOperationType("ROLLBACK");
        rollbackVersion.setOperator(operator);
        rollbackVersion.setIsCurrent(1);
        rollbackVersion.setCreatedTime(LocalDateTime.now());
        rollbackVersion.setUpdatedTime(LocalDateTime.now());
        rollbackVersion.setIsDeleted(0);

        // 将之前的当前版本标记为非当前
        metricVersionMapper.update(null,
            new LambdaUpdateWrapper<MetricVersion>()
                .eq(MetricVersion::getMetricCode, metricCode)
                .eq(MetricVersion::getIsCurrent, 1)
                .set(MetricVersion::getIsCurrent, 0)
        );

        metricVersionMapper.insert(rollbackVersion);

        logger.info("Rolled back metric: {} to version: {}, new version: {}", metricCode, version, newVersion);

        return rollbackVersion;
    }

    @Override
    public String compareVersions(String metricCode, Integer version1, Integer version2) {
        // 1. 查询两个版本（使用QueryBuilder简化代码：10行 → 8行）
        MetricVersion v1 = metricVersionMapper.selectOne(
            QueryBuilder.<MetricVersion>of()
                .eq(MetricVersion::getMetricCode, metricCode)
                .eq(MetricVersion::getVersion, version1)
                .eq(MetricVersion::getIsDeleted, 0)
                .build()
        );

        MetricVersion v2 = metricVersionMapper.selectOne(
            QueryBuilder.<MetricVersion>of()
                .eq(MetricVersion::getMetricCode, metricCode)
                .eq(MetricVersion::getVersion, version2)
                .eq(MetricVersion::getIsDeleted, 0)
                .build()
        );

        if (v1 == null || v2 == null) {
            throw new RuntimeException("版本不存在");
        }

        // 2. 比较差异
        StringBuilder diff = new StringBuilder();
        diff.append("版本差异对比:\n");
        diff.append(String.format("版本 %d vs 版本 %d:\n", version1, version2));

        // 比较各个字段
        compareField(diff, "指标名称", v1.getMetricName(), v2.getMetricName());
        compareField(diff, "指标类型", v1.getMetricType(), v2.getMetricType());
        compareField(diff, "事实表", v1.getFactTableCode(), v2.getFactTableCode());
        compareField(diff, "聚合类型", v1.getAggregationType(), v2.getAggregationType());
        compareField(diff, "公式表达式", v1.getFormulaExpression(), v2.getFormulaExpression());
        compareField(diff, "单位", v1.getMetricUnit(), v2.getMetricUnit());
        compareField(diff, "描述", v1.getDescription(), v2.getDescription());

        return diff.toString();
    }

    private void compareField(StringBuilder diff, String fieldName, Object value1, Object value2) {
        if (value1 == null && value2 == null) {
            return;
        }
        if (value1 == null || !value1.equals(value2)) {
            diff.append(String.format("  %s: '%s' -> '%s'\n", fieldName, value1, value2));
        }
    }

    @Override
    @Transactional
    public boolean deleteVersion(Long id) {
        MetricVersion version = metricVersionMapper.selectById(id);
        if (version == null) {
            throw new RuntimeException("版本不存在: " + id);
        }

        if (version.getIsCurrent() == 1) {
            throw new RuntimeException("无法删除当前版本");
        }

        version.setIsDeleted(1);
        version.setUpdatedTime(LocalDateTime.now());

        return metricVersionMapper.updateById(version) > 0;
    }

    @Override
    @Transactional
    public int cleanHistoryVersions(String metricCode) {
        // 逻辑删除所有非当前版本
        int deleted = metricVersionMapper.update(null,
            new LambdaUpdateWrapper<MetricVersion>()
                .eq(MetricVersion::getMetricCode, metricCode)
                .eq(MetricVersion::getIsCurrent, 0)
                .set(MetricVersion::getIsDeleted, 1)
                .set(MetricVersion::getUpdatedTime, LocalDateTime.now())
        );

        logger.info("Cleaned {} history versions for metric: {}", deleted, metricCode);

        return deleted;
    }

    @Override
    @Transactional
    public boolean updateVersionComment(Long id, String versionComment, String operator) {
        MetricVersion version = metricVersionMapper.selectById(id);
        if (version == null) {
            throw new RuntimeException("版本不存在: " + id);
        }

        version.setVersionComment(versionComment);
        version.setOperator(operator);
        version.setUpdatedTime(LocalDateTime.now());

        int updated = metricVersionMapper.updateById(version);
        logger.info("Updated version comment for version id: {}, result: {}", id, updated > 0);
        return updated > 0;
    }

    @Override
    @Transactional
    public boolean updateVersion(MetricVersion version) {
        if (version.getId() == null) {
            throw new RuntimeException("版本ID不能为空");
        }

        version.setUpdatedTime(LocalDateTime.now());
        int updated = metricVersionMapper.updateById(version);
        logger.info("Updated version id: {}, result: {}", version.getId(), updated > 0);
        return updated > 0;
    }
}
