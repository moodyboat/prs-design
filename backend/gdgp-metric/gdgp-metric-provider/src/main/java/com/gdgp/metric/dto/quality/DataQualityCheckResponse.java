package com.gdgp.metric.dto.quality;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;
import java.util.Map;

/**
 * 数据质量检查响应DTO
 */
@ApiModel(description = "数据质量检查响应")
public class DataQualityCheckResponse {

    @ApiModelProperty(value = "总体评分（0-100）")
    private Integer overallScore;

    @ApiModelProperty(value = "检查时间戳")
    private String checkTime;

    @ApiModelProperty(value = "检查的指标数量")
    private Integer metricCount;

    @ApiModelProperty(value = "完整性检查结果")
    private CompletenessCheck completeness;

    @ApiModelProperty(value = "重复性检查结果")
    private DuplicationCheck duplication;

    @ApiModelProperty(value = "异常值检查结果")
    private OutlierCheck outlier;

    @ApiModelProperty(value = "新鲜度检查结果")
    private FreshnessCheck freshness;

    @ApiModelProperty(value = "质量问题列表")
    private List<QualityIssue> issues;

    @ApiModelProperty(value = "改进建议")
    private List<String> recommendations;

    /**
     * 完整性检查结果
     */
    public static class CompletenessCheck {
        @ApiModelProperty(value = "完整性得分")
        private Integer score;

        @ApiModelProperty(value = "总记录数")
        private Long totalRecords;

        @ApiModelProperty(value = "空值记录数")
        private Long nullRecords;

        @ApiModelProperty(value = "空值率")
        private Double nullRate;

        @ApiModelProperty(value = "各指标空值统计")
        private Map<String, MetricNullStats> metricStats;

        public Integer getScore() { return score; }
        public void setScore(Integer score) { this.score = score; }

        public Long getTotalRecords() { return totalRecords; }
        public void setTotalRecords(Long totalRecords) { this.totalRecords = totalRecords; }

        public Long getNullRecords() { return nullRecords; }
        public void setNullRecords(Long nullRecords) { this.nullRecords = nullRecords; }

        public Double getNullRate() { return nullRate; }
        public void setNullRate(Double nullRate) { this.nullRate = nullRate; }

        public Map<String, MetricNullStats> getMetricStats() { return metricStats; }
        public void setMetricStats(Map<String, MetricNullStats> metricStats) { this.metricStats = metricStats; }
    }

    /**
     * 指标空值统计
     */
    public static class MetricNullStats {
        @ApiModelProperty(value = "空值数量")
        private Long nullCount;

        @ApiModelProperty(value = "非空值数量")
        private Long notNullCount;

        @ApiModelProperty(value = "空值率")
        private Double nullRate;

        public Long getNullCount() { return nullCount; }
        public void setNullCount(Long nullCount) { this.nullCount = nullCount; }

        public Long getNotNullCount() { return notNullCount; }
        public void setNotNullCount(Long notNullCount) { this.notNullCount = notNullCount; }

        public Double getNullRate() { return nullRate; }
        public void setNullRate(Double nullRate) { this.nullRate = nullRate; }
    }

    /**
     * 重复性检查结果
     */
    public static class DuplicationCheck {
        @ApiModelProperty(value = "重复性得分")
        private Integer score;

        @ApiModelProperty(value = "重复记录数")
        private Long duplicateRecords;

        @ApiModelProperty(value = "重复率")
        private Double duplicateRate;

        @ApiModelProperty(value = "重复详情")
        private List<DuplicationDetail> details;

        public Integer getScore() { return score; }
        public void setScore(Integer score) { this.score = score; }

        public Long getDuplicateRecords() { return duplicateRecords; }
        public void setDuplicateRecords(Long duplicateRecords) { this.duplicateRecords = duplicateRecords; }

        public Double getDuplicateRate() { return duplicateRate; }
        public void setDuplicateRate(Double duplicateRate) { this.duplicateRate = duplicateRate; }

        public List<DuplicationDetail> getDetails() { return details; }
        public void setDetails(List<DuplicationDetail> details) { this.details = details; }
    }

    /**
     * 重复详情
     */
    public static class DuplicationDetail {
        @ApiModelProperty(value = "维度值组合")
        private String dimensionKey;

        @ApiModelProperty(value = "重复次数")
        private Integer count;

        public String getDimensionKey() { return dimensionKey; }
        public void setDimensionKey(String dimensionKey) { this.dimensionKey = dimensionKey; }

        public Integer getCount() { return count; }
        public void setCount(Integer count) { this.count = count; }
    }

    /**
     * 异常值检查结果
     */
    public static class OutlierCheck {
        @ApiModelProperty(value = "异常值得分")
        private Integer score;

        @ApiModelProperty(value = "异常值数量")
        private Long outlierCount;

        @ApiModelProperty(value = "异常率")
        private Double outlierRate;

        @ApiModelProperty(value = "异常详情")
        private List<OutlierDetail> details;

        public Integer getScore() { return score; }
        public void setScore(Integer score) { this.score = score; }

        public Long getOutlierCount() { return outlierCount; }
        public void setOutlierCount(Long outlierCount) { this.outlierCount = outlierCount; }

        public Double getOutlierRate() { return outlierRate; }
        public void setOutlierRate(Double outlierRate) { this.outlierRate = outlierRate; }

        public List<OutlierDetail> getDetails() { return details; }
        public void setDetails(List<OutlierDetail> details) { this.details = details; }
    }

    /**
     * 异常值详情
     */
    public static class OutlierDetail {
        @ApiModelProperty(value = "指标编码")
        private String metricCode;

        @ApiModelProperty(value = "维度值")
        private String dimensionValues;

        @ApiModelProperty(value = "指标值")
        private Double metricValue;

        @ApiModelProperty(value = "偏差倍数（标准差）")
        private Double deviationRatio;

        public String getMetricCode() { return metricCode; }
        public void setMetricCode(String metricCode) { this.metricCode = metricCode; }

        public String getDimensionValues() { return dimensionValues; }
        public void setDimensionValues(String dimensionValues) { this.dimensionValues = dimensionValues; }

        public Double getMetricValue() { return metricValue; }
        public void setMetricValue(Double metricValue) { this.metricValue = metricValue; }

        public Double getDeviationRatio() { return deviationRatio; }
        public void setDeviationRatio(Double deviationRatio) { this.deviationRatio = deviationRatio; }
    }

    /**
     * 新鲜度检查结果
     */
    public static class FreshnessCheck {
        @ApiModelProperty(value = "新鲜度得分")
        private Integer score;

        @ApiModelProperty(value = "最新ETL时间")
        private String latestEtlTime;

        @ApiModelProperty(value = "数据延迟（天）")
        private Integer dataLagDays;

        @ApiModelProperty(value = "过期记录数")
        private Long staleRecords;

        @ApiModelProperty(value = "过期记录率")
        private Double staleRate;

        public Integer getScore() { return score; }
        public void setScore(Integer score) { this.score = score; }

        public String getLatestEtlTime() { return latestEtlTime; }
        public void setLatestEtlTime(String latestEtlTime) { this.latestEtlTime = latestEtlTime; }

        public Integer getDataLagDays() { return dataLagDays; }
        public void setDataLagDays(Integer dataLagDays) { this.dataLagDays = dataLagDays; }

        public Long getStaleRecords() { return staleRecords; }
        public void setStaleRecords(Long staleRecords) { this.staleRecords = staleRecords; }

        public Double getStaleRate() { return staleRate; }
        public void setStaleRate(Double staleRate) { this.staleRate = staleRate; }
    }

    /**
     * 质量问题
     */
    public static class QualityIssue {
        @ApiModelProperty(value = "问题类型")
        private String type; // COMPLETENESS, DUPLICATION, OUTLIER, FRESHNESS

        @ApiModelProperty(value = "严重程度")
        private String severity; // HIGH, MEDIUM, LOW

        @ApiModelProperty(value = "问题描述")
        private String description;

        @ApiModelProperty(value = "影响指标")
        private List<String> affectedMetrics;

        @ApiModelProperty(value = "建议措施")
        private String recommendation;

        public String getType() { return type; }
        public void setType(String type) { this.type = type; }

        public String getSeverity() { return severity; }
        public void setSeverity(String severity) { this.severity = severity; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public List<String> getAffectedMetrics() { return affectedMetrics; }
        public void setAffectedMetrics(List<String> affectedMetrics) { this.affectedMetrics = affectedMetrics; }

        public String getRecommendation() { return recommendation; }
        public void setRecommendation(String recommendation) { this.recommendation = recommendation; }
    }

    // Getters and Setters for main class
    public Integer getOverallScore() { return overallScore; }
    public void setOverallScore(Integer overallScore) { this.overallScore = overallScore; }

    public String getCheckTime() { return checkTime; }
    public void setCheckTime(String checkTime) { this.checkTime = checkTime; }

    public Integer getMetricCount() { return metricCount; }
    public void setMetricCount(Integer metricCount) { this.metricCount = metricCount; }

    public CompletenessCheck getCompleteness() { return completeness; }
    public void setCompleteness(CompletenessCheck completeness) { this.completeness = completeness; }

    public DuplicationCheck getDuplication() { return duplication; }
    public void setDuplication(DuplicationCheck duplication) { this.duplication = duplication; }

    public OutlierCheck getOutlier() { return outlier; }
    public void setOutlier(OutlierCheck outlier) { this.outlier = outlier; }

    public FreshnessCheck getFreshness() { return freshness; }
    public void setFreshness(FreshnessCheck freshness) { this.freshness = freshness; }

    public List<QualityIssue> getIssues() { return issues; }
    public void setIssues(List<QualityIssue> issues) { this.issues = issues; }

    public List<String> getRecommendations() { return recommendations; }
    public void setRecommendations(List<String> recommendations) { this.recommendations = recommendations; }
}
