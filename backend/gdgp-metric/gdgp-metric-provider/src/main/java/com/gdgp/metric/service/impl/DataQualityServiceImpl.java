package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gdgp.metric.dto.quality.DataQualityCheckRequest;
import com.gdgp.metric.dto.quality.DataQualityCheckResponse;
import com.gdgp.metric.entity.MetricCalcResult;
import com.gdgp.metric.mapper.MetricCalcResultMapper;
import com.gdgp.metric.service.DataQualityService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据质量检查服务实现
 */
@Service
public class DataQualityServiceImpl implements DataQualityService {

    private static final Logger logger = LoggerFactory.getLogger(DataQualityServiceImpl.class);

    @Autowired
    private MetricCalcResultMapper calcResultMapper;

    @Override
    public DataQualityCheckResponse checkDataQuality(DataQualityCheckRequest request) {
        logger.info("Starting data quality check for metrics: {}", request.getMetricCodes());

        DataQualityCheckResponse response = new DataQualityCheckResponse();
        response.setCheckTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        response.setMetricCount(request.getMetricCodes().size());

        List<DataQualityCheckResponse.QualityIssue> allIssues = new ArrayList<>();
        List<String> allRecommendations = new ArrayList<>();
        List<Integer> scores = new ArrayList<>();

        String checkType = request.getCheckType();
        if (checkType == null || "ALL".equals(checkType)) {
            // 执行所有检查
            DataQualityCheckResponse.CompletenessCheck completeness = checkCompleteness(request);
            response.setCompleteness(completeness);
            scores.add(completeness.getScore());

            DataQualityCheckResponse.DuplicationCheck duplication = checkDuplication(request);
            response.setDuplication(duplication);
            scores.add(duplication.getScore());

            DataQualityCheckResponse.OutlierCheck outlier = checkOutliers(request);
            response.setOutlier(outlier);
            scores.add(outlier.getScore());

            DataQualityCheckResponse.FreshnessCheck freshness = checkFreshness(request);
            response.setFreshness(freshness);
            scores.add(freshness.getScore());
        } else if ("COMPLETENESS".equals(checkType)) {
            DataQualityCheckResponse.CompletenessCheck completeness = checkCompleteness(request);
            response.setCompleteness(completeness);
            scores.add(completeness.getScore());
        } else if ("DUPLICATION".equals(checkType)) {
            DataQualityCheckResponse.DuplicationCheck duplication = checkDuplication(request);
            response.setDuplication(duplication);
            scores.add(duplication.getScore());
        } else if ("OUTLIERS".equals(checkType)) {
            DataQualityCheckResponse.OutlierCheck outlier = checkOutliers(request);
            response.setOutlier(outlier);
            scores.add(outlier.getScore());
        } else if ("FRESHNESS".equals(checkType)) {
            DataQualityCheckResponse.FreshnessCheck freshness = checkFreshness(request);
            response.setFreshness(freshness);
            scores.add(freshness.getScore());
        }

        // 计算总体评分（平均分）
        int overallScore = scores.isEmpty() ? 0 :
            scores.stream().mapToInt(Integer::intValue).sum() / scores.size();
        response.setOverallScore(overallScore);

        // 收集问题和建议
        if (!allIssues.isEmpty()) {
            response.setIssues(allIssues);
        }
        if (!allRecommendations.isEmpty()) {
            response.setRecommendations(allRecommendations);
        }

        logger.info("Data quality check completed, overall score: {}", overallScore);
        return response;
    }

    @Override
    public DataQualityCheckResponse.CompletenessCheck checkCompleteness(DataQualityCheckRequest request) {
        logger.info("Checking completeness for metrics: {}", request.getMetricCodes());

        DataQualityCheckResponse.CompletenessCheck result = new DataQualityCheckResponse.CompletenessCheck();
        Map<String, DataQualityCheckResponse.MetricNullStats> metricStats = new HashMap<>();

        long totalRecords = 0;
        long totalNullRecords = 0;

        for (String metricCode : request.getMetricCodes()) {
            LambdaQueryWrapper<MetricCalcResult> wrapper = buildQueryWrapper(request);
            wrapper.eq(MetricCalcResult::getMetricCode, metricCode);

            List<MetricCalcResult> records = calcResultMapper.selectList(wrapper);

            long recordCount = records.size();
            long nullCount = 0;

            DataQualityCheckResponse.MetricNullStats stats = new DataQualityCheckResponse.MetricNullStats();

            for (MetricCalcResult record : records) {
                if (record.getMetricValue() == null) {
                    nullCount++;
                }
            }

            stats.setNullCount(nullCount);
            stats.setNotNullCount(recordCount - nullCount);

            double nullRate = recordCount > 0 ? (double) nullCount / recordCount * 100 : 0;
            stats.setNullRate(Math.round(nullRate * 100.0) / 100.0);

            metricStats.put(metricCode, stats);

            totalRecords += recordCount;
            totalNullRecords += nullCount;
        }

        result.setTotalRecords(totalRecords);
        result.setNullRecords(totalNullRecords);

        double overallNullRate = totalRecords > 0 ? (double) totalNullRecords / totalRecords * 100 : 0;
        result.setNullRate(Math.round(overallNullRate * 100.0) / 100.0);

        // 完整性评分：空值率越低分数越高
        int score = overallNullRate < 1 ? 100 :
                   overallNullRate < 5 ? 90 :
                   overallNullRate < 10 ? 70 :
                   overallNullRate < 20 ? 50 : 30;
        result.setScore(score);

        result.setMetricStats(metricStats);

        logger.info("Completeness check completed: {}% null rate", overallNullRate);
        return result;
    }

    @Override
    public DataQualityCheckResponse.DuplicationCheck checkDuplication(DataQualityCheckRequest request) {
        logger.info("Checking duplication for metrics: {}", request.getMetricCodes());

        DataQualityCheckResponse.DuplicationCheck result = new DataQualityCheckResponse.DuplicationCheck();
        List<DataQualityCheckResponse.DuplicationDetail> details = new ArrayList<>();

        long totalRecords = 0;
        long duplicateRecords = 0;

        for (String metricCode : request.getMetricCodes()) {
            LambdaQueryWrapper<MetricCalcResult> wrapper = buildQueryWrapper(request);
            wrapper.eq(MetricCalcResult::getMetricCode, metricCode);

            List<MetricCalcResult> records = calcResultMapper.selectList(wrapper);
            totalRecords += records.size();

            // 使用dimensionHash分组检测重复
            Map<String, List<MetricCalcResult>> groupedByHash = records.stream()
                .filter(r -> r.getDimensionHash() != null)
                .collect(Collectors.groupingBy(MetricCalcResult::getDimensionHash));

            for (Map.Entry<String, List<MetricCalcResult>> entry : groupedByHash.entrySet()) {
                List<MetricCalcResult> group = entry.getValue();
                if (group.size() > 1) {
                    duplicateRecords += (group.size() - 1);

                    DataQualityCheckResponse.DuplicationDetail detail = new DataQualityCheckResponse.DuplicationDetail();
                    detail.setDimensionKey(group.get(0).getDimensionValues());
                    detail.setCount(group.size());
                    details.add(detail);
                }
            }
        }

        result.setDuplicateRecords(duplicateRecords);
        result.setDetails(details);

        double duplicateRate = totalRecords > 0 ? (double) duplicateRecords / totalRecords * 100 : 0;
        result.setDuplicateRate(Math.round(duplicateRate * 100.0) / 100.0);

        // 重复性评分：重复率越低分数越高
        int score = duplicateRate == 0 ? 100 :
                   duplicateRate < 1 ? 95 :
                   duplicateRate < 5 ? 80 :
                   duplicateRate < 10 ? 60 : 40;
        result.setScore(score);

        logger.info("Duplication check completed: {}% duplicate rate", duplicateRate);
        return result;
    }

    @Override
    public DataQualityCheckResponse.OutlierCheck checkOutliers(DataQualityCheckRequest request) {
        logger.info("Checking outliers for metrics: {}", request.getMetricCodes());

        DataQualityCheckResponse.OutlierCheck result = new DataQualityCheckResponse.OutlierCheck();
        List<DataQualityCheckResponse.OutlierDetail> details = new ArrayList<>();

        long totalRecords = 0;
        long outlierCount = 0;

        for (String metricCode : request.getMetricCodes()) {
            LambdaQueryWrapper<MetricCalcResult> wrapper = buildQueryWrapper(request);
            wrapper.eq(MetricCalcResult::getMetricCode, metricCode);
            wrapper.isNotNull(MetricCalcResult::getMetricValue);

            List<MetricCalcResult> records = calcResultMapper.selectList(wrapper);
            totalRecords += records.size();

            if (records.size() < 3) {
                // 样本太少，跳过异常值检测
                continue;
            }

            // 计算平均值和标准差
            double sum = 0;
            List<Double> values = new ArrayList<>();
            for (MetricCalcResult record : records) {
                double val = record.getMetricValue().doubleValue();
                sum += val;
                values.add(val);
            }

            double mean = sum / records.size();

            // 计算标准差（手动计算，避免Java 9+的Math.pow兼容性问题）
            double variance = 0;
            for (Double val : values) {
                double diff = val - mean;
                variance += diff * diff;
            }
            variance = variance / records.size();
            double stdDev = Math.sqrt(variance);

            // 检测异常值（超过3倍标准差）
            double threshold = stdDev * 3;

            for (MetricCalcResult record : records) {
                double value = record.getMetricValue().doubleValue();
                double deviation = Math.abs(value - mean);

                if (deviation > threshold && stdDev > 0) {
                    outlierCount++;

                    if (details.size() < 100) { // 限制详情数量
                        DataQualityCheckResponse.OutlierDetail detail = new DataQualityCheckResponse.OutlierDetail();
                        detail.setMetricCode(metricCode);
                        detail.setDimensionValues(record.getDimensionValues());
                        detail.setMetricValue(value);
                        detail.setDeviationRatio(Math.round(deviation / stdDev * 100.0) / 100.0);
                        details.add(detail);
                    }
                }
            }
        }

        result.setOutlierCount(outlierCount);
        result.setDetails(details);

        double outlierRate = totalRecords > 0 ? (double) outlierCount / totalRecords * 100 : 0;
        result.setOutlierRate(Math.round(outlierRate * 100.0) / 100.0);

        // 异常值评分：异常率越低分数越高
        int score = outlierRate == 0 ? 100 :
                   outlierRate < 1 ? 90 :
                   outlierRate < 5 ? 70 :
                   outlierRate < 10 ? 50 : 30;
        result.setScore(score);

        logger.info("Outlier check completed: {}% outlier rate", outlierRate);
        return result;
    }

    @Override
    public DataQualityCheckResponse.FreshnessCheck checkFreshness(DataQualityCheckRequest request) {
        logger.info("Checking freshness for metrics: {}", request.getMetricCodes());

        DataQualityCheckResponse.FreshnessCheck result = new DataQualityCheckResponse.FreshnessCheck();

        LocalDateTime latestCalcTime = null;
        long staleRecords = 0;
        long totalRecords = 0;

        for (String metricCode : request.getMetricCodes()) {
            LambdaQueryWrapper<MetricCalcResult> wrapper = buildQueryWrapper(request);
            wrapper.eq(MetricCalcResult::getMetricCode, metricCode);

            List<MetricCalcResult> records = calcResultMapper.selectList(wrapper);
            totalRecords += records.size();

            for (MetricCalcResult record : records) {
                if (record.getCalcTime() != null) {
                    if (latestCalcTime == null || record.getCalcTime().isAfter(latestCalcTime)) {
                        latestCalcTime = record.getCalcTime();
                    }

                    // 检查数据是否超过7天未更新
                    long daysSinceUpdate = ChronoUnit.DAYS.between(
                        record.getCalcTime(),
                        LocalDateTime.now()
                    );

                    if (daysSinceUpdate > 7) {
                        staleRecords++;
                    }
                }
            }
        }

        if (latestCalcTime != null) {
            result.setLatestEtlTime(latestCalcTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

            long dataLagDays = ChronoUnit.DAYS.between(
                latestCalcTime,
                LocalDateTime.now()
            );
            result.setDataLagDays((int) dataLagDays);
        }

        result.setStaleRecords(staleRecords);

        double staleRate = totalRecords > 0 ? (double) staleRecords / totalRecords * 100 : 0;
        result.setStaleRate(Math.round(staleRate * 100.0) / 100.0);

        // 新鲜度评分：数据延迟越小分数越高
        int score = result.getDataLagDays() == null ? 100 :
                   result.getDataLagDays() == 0 ? 100 :
                   result.getDataLagDays() == 1 ? 95 :
                   result.getDataLagDays() <= 2 ? 90 :
                   result.getDataLagDays() <= 7 ? 70 :
                   result.getDataLagDays() <= 30 ? 50 : 30;
        result.setScore(score);

        logger.info("Freshness check completed: {} days lag", result.getDataLagDays());
        return result;
    }

    /**
     * 构建查询条件
     */
    private LambdaQueryWrapper<MetricCalcResult> buildQueryWrapper(DataQualityCheckRequest request) {
        LambdaQueryWrapper<MetricCalcResult> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MetricCalcResult::getIsDeleted, 0);

        // 应用日期范围过滤
        if (StringUtils.hasText(request.getStartDate())) {
            try {
                LocalDateTime startDate = LocalDateTime.parse(
                    request.getStartDate() + " 00:00:00",
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                );
                // 转换为LocalDate进行比较
                wrapper.ge(MetricCalcResult::getDataDate,
                    startDate.atZone(ZoneId.systemDefault()).toLocalDate());
            } catch (Exception e) {
                logger.warn("Invalid start date format: {}", request.getStartDate());
            }
        }

        if (StringUtils.hasText(request.getEndDate())) {
            try {
                LocalDateTime endDate = LocalDateTime.parse(
                    request.getEndDate() + " 23:59:59",
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                );
                wrapper.le(MetricCalcResult::getDataDate,
                    endDate.atZone(ZoneId.systemDefault()).toLocalDate());
            } catch (Exception e) {
                logger.warn("Invalid end date format: {}", request.getEndDate());
            }
        }

        return wrapper;
    }
}
