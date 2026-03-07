package com.gdgp.metric.dto.metric;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;
import java.util.Map;

/**
 * 指标下钻分析响应DTO
 */
@ApiModel(description = "指标下钻分析响应")
public class MetricDrillDownResponse {

    @ApiModelProperty(value = "当前层级数据")
    private List<DrillDownDataRow> records;

    @ApiModelProperty(value = "下钻层级信息")
    private DrillDownLevelInfo levelInfo;

    @ApiModelProperty(value = "可下钻的下一级维度")
    private List<NextLevelDimension> nextLevels;

    @ApiModelProperty(value = "聚合统计信息")
    private AggregationStatistics statistics;

    /**
     * 下钻数据行
     */
    public static class DrillDownDataRow {
        @ApiModelProperty(value = "维度值")
        private Map<String, Object> dimensionValues;

        @ApiModelProperty(value = "指标值")
        private Double metricValue;

        @ApiModelProperty(value = "占比（相对于总计）")
        private Double percentage;

        @ApiModelProperty(value = "环比增长")
        private Double yoyGrowth;

        @ApiModelProperty(value = "可下钻的子项数量")
        private Integer childCount;

        @ApiModelProperty(value = "是否有下级数据")
        private Boolean hasChildren;

        public Map<String, Object> getDimensionValues() {
            return dimensionValues;
        }

        public void setDimensionValues(Map<String, Object> dimensionValues) {
            this.dimensionValues = dimensionValues;
        }

        public Double getMetricValue() {
            return metricValue;
        }

        public void setMetricValue(Double metricValue) {
            this.metricValue = metricValue;
        }

        public Double getPercentage() {
            return percentage;
        }

        public void setPercentage(Double percentage) {
            this.percentage = percentage;
        }

        public Double getYoyGrowth() {
            return yoyGrowth;
        }

        public void setYoyGrowth(Double yoyGrowth) {
            this.yoyGrowth = yoyGrowth;
        }

        public Integer getChildCount() {
            return childCount;
        }

        public void setChildCount(Integer childCount) {
            this.childCount = childCount;
        }

        public Boolean getHasChildren() {
            return hasChildren;
        }

        public void setHasChildren(Boolean hasChildren) {
            this.hasChildren = hasChildren;
        }
    }

    /**
     * 下钻层级信息
     */
    public static class DrillDownLevelInfo {
        @ApiModelProperty(value = "当前层级索引")
        private Integer currentLevel;

        @ApiModelProperty(value = "当前层级名称")
        private String currentLevelName;

        @ApiModelProperty(value = "总层级数")
        private Integer totalLevels;

        @ApiModelProperty(value = "层级路径")
        private List<String> levelPath;

        @ApiModelProperty(value = "是否可以继续下钻")
        private Boolean canDrillDown;

        public Integer getCurrentLevel() {
            return currentLevel;
        }

        public void setCurrentLevel(Integer currentLevel) {
            this.currentLevel = currentLevel;
        }

        public String getCurrentLevelName() {
            return currentLevelName;
        }

        public void setCurrentLevelName(String currentLevelName) {
            this.currentLevelName = currentLevelName;
        }

        public Integer getTotalLevels() {
            return totalLevels;
        }

        public void setTotalLevels(Integer totalLevels) {
            this.totalLevels = totalLevels;
        }

        public List<String> getLevelPath() {
            return levelPath;
        }

        public void setLevelPath(List<String> levelPath) {
            this.levelPath = levelPath;
        }

        public Boolean getCanDrillDown() {
            return canDrillDown;
        }

        public void setCanDrillDown(Boolean canDrillDown) {
            this.canDrillDown = canDrillDown;
        }
    }

    /**
     * 下一级维度信息
     */
    public static class NextLevelDimension {
        @ApiModelProperty(value = "维度编码")
        private String dimensionCode;

        @ApiModelProperty(value = "维度名称")
        private String dimensionName;

        @ApiModelProperty(value = "子项数量")
        private Integer itemCount;

        public String getDimensionCode() {
            return dimensionCode;
        }

        public void setDimensionCode(String dimensionCode) {
            this.dimensionCode = dimensionCode;
        }

        public String getDimensionName() {
            return dimensionName;
        }

        public void setDimensionName(String dimensionName) {
            this.dimensionName = dimensionName;
        }

        public Integer getItemCount() {
            return itemCount;
        }

        public void setItemCount(Integer itemCount) {
            this.itemCount = itemCount;
        }
    }

    /**
     * 聚合统计信息
     */
    public static class AggregationStatistics {
        @ApiModelProperty(value = "总计值")
        private Double totalValue;

        @ApiModelProperty(value = "平均值")
        private Double avgValue;

        @ApiModelProperty(value = "最大值")
        private Double maxValue;

        @ApiModelProperty(value = "最小值")
        private Double minValue;

        @ApiModelProperty(value = "记录数")
        private Long recordCount;

        public Double getTotalValue() {
            return totalValue;
        }

        public void setTotalValue(Double totalValue) {
            this.totalValue = totalValue;
        }

        public Double getAvgValue() {
            return avgValue;
        }

        public void setAvgValue(Double avgValue) {
            this.avgValue = avgValue;
        }

        public Double getMaxValue() {
            return maxValue;
        }

        public void setMaxValue(Double maxValue) {
            this.maxValue = maxValue;
        }

        public Double getMinValue() {
            return minValue;
        }

        public void setMinValue(Double minValue) {
            this.minValue = minValue;
        }

        public Long getRecordCount() {
            return recordCount;
        }

        public void setRecordCount(Long recordCount) {
            this.recordCount = recordCount;
        }
    }

    // Getters and Setters
    public List<DrillDownDataRow> getRecords() {
        return records;
    }

    public void setRecords(List<DrillDownDataRow> records) {
        this.records = records;
    }

    public DrillDownLevelInfo getLevelInfo() {
        return levelInfo;
    }

    public void setLevelInfo(DrillDownLevelInfo levelInfo) {
        this.levelInfo = levelInfo;
    }

    public List<NextLevelDimension> getNextLevels() {
        return nextLevels;
    }

    public void setNextLevels(List<NextLevelDimension> nextLevels) {
        this.nextLevels = nextLevels;
    }

    public AggregationStatistics getStatistics() {
        return statistics;
    }

    public void setStatistics(AggregationStatistics statistics) {
        this.statistics = statistics;
    }
}
