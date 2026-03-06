package com.gdgp.metric.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gdgp.metric.entity.MetricBaseInfo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * MetricBaseInfoService 单元测试
 */
@SpringBootTest
@Transactional
class MetricBaseInfoServiceTest {

    @Autowired
    private MetricBaseInfoService metricBaseInfoService;

    @Test
    void testQueryPage_WithKeyword() {
        // Arrange
        Page<MetricBaseInfo> page = new Page<>(1, 10);
        String keyword = "LOAN";
        String metricType = null;

        // Act
        IPage<MetricBaseInfo> result = metricBaseInfoService.queryPage(page, keyword, metricType);

        // Assert
        assertNotNull(result);
        assertTrue(result.getRecords().size() >= 0);
        assertEquals(1, result.getCurrent());
        assertEquals(10, result.getSize());
    }

    @Test
    void testQueryPage_WithMetricType() {
        // Arrange
        Page<MetricBaseInfo> page = new Page<>(1, 10);
        String keyword = null;
        String metricType = "BASE";

        // Act
        IPage<MetricBaseInfo> result = metricBaseInfoService.queryPage(page, keyword, metricType);

        // Assert
        assertNotNull(result);
        assertTrue(result.getRecords().size() >= 0);
        // 验证所有记录都是BASE类型
        result.getRecords().forEach(metric -> {
            assertEquals("BASE", metric.getMetricType());
        });
    }

    @Test
    void testQueryPage_WithBothFilters() {
        // Arrange
        Page<MetricBaseInfo> page = new Page<>(1, 5);
        String keyword = "LOAN";
        String metricType = "BASE";

        // Act
        IPage<MetricBaseInfo> result = metricBaseInfoService.queryPage(page, keyword, metricType);

        // Assert
        assertNotNull(result);
        assertTrue(result.getRecords().size() >= 0);
        assertEquals(1, result.getCurrent());
        assertEquals(5, result.getSize());
    }

    @Test
    void testQueryPage_NoFilters() {
        // Arrange
        Page<MetricBaseInfo> page = new Page<>(1, 10);
        String keyword = null;
        String metricType = null;

        // Act
        IPage<MetricBaseInfo> result = metricBaseInfoService.queryPage(page, keyword, metricType);

        // Assert
        assertNotNull(result);
        assertTrue(result.getRecords().size() >= 0);
    }

    @Test
    void testGetMetricDimensions_ExistingMetric() {
        // Arrange - 使用已知的测试指标
        String metricCode = "M_LOAN_BALANCE";

        // Act
        List<String> dimensions = metricBaseInfoService.getMetricDimensions(metricCode);

        // Assert
        assertNotNull(dimensions);
        // 注意：具体维度数量取决于测试数据
        assertTrue(dimensions.size() >= 0);
    }

    @Test
    void testGetMetricDimensions_NonExistingMetric() {
        // Arrange
        String metricCode = "NON_EXISTING_METRIC";

        // Act
        List<String> dimensions = metricBaseInfoService.getMetricDimensions(metricCode);

        // Assert
        assertNotNull(dimensions);
        assertEquals(0, dimensions.size());
    }

    @Test
    void testGetMetricDimensions_EmptyMetricCode() {
        // Arrange
        String metricCode = "";

        // Act
        List<String> dimensions = metricBaseInfoService.getMetricDimensions(metricCode);

        // Assert
        assertNotNull(dimensions);
        assertEquals(0, dimensions.size());
    }

    @Test
    void testGetMetricDimensions_NullMetricCode() {
        // Arrange
        String metricCode = null;

        // Act
        List<String> dimensions = metricBaseInfoService.getMetricDimensions(metricCode);

        // Assert
        assertNotNull(dimensions);
        assertEquals(0, dimensions.size());
    }

    @Test
    void testGetByCode_ExistingMetric() {
        // Arrange
        String metricCode = "M_LOAN_BALANCE";

        // Act
        MetricBaseInfo metric = metricBaseInfoService.getByCode(metricCode);

        // Assert
        assertNotNull(metric);
        assertEquals(metricCode, metric.getMetricCode());
    }

    @Test
    void testGetByCode_NonExistingMetric() {
        // Arrange
        String metricCode = "NON_EXISTING";

        // Act
        MetricBaseInfo metric = metricBaseInfoService.getByCode(metricCode);

        // Assert
        assertNull(metric);
    }

    @Test
    void testListByType_BaseMetrics() {
        // Arrange
        String metricType = "BASE";

        // Act
        List<MetricBaseInfo> metrics = metricBaseInfoService.listByType(metricType);

        // Assert
        assertNotNull(metrics);
        assertTrue(metrics.size() >= 0);
        metrics.forEach(metric -> assertEquals("BASE", metric.getMetricType()));
    }

    @Test
    void testListByType_CompoundMetrics() {
        // Arrange
        String metricType = "COMPOUND";

        // Act
        List<MetricBaseInfo> metrics = metricBaseInfoService.listByType(metricType);

        // Assert
        assertNotNull(metrics);
        assertTrue(metrics.size() >= 0);
        metrics.forEach(metric -> assertEquals("COMPOUND", metric.getMetricType()));
    }
}
