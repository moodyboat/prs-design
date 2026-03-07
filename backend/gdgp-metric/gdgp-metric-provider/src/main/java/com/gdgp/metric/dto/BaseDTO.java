package com.gdgp.metric.dto;

import com.gdgp.metric.validation.MetricCode;
import com.gdgp.metric.validation.TableName;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 通用DTO基类
 * <p>
 * 提供常用的分页参数校验，供其他DTO继承使用
 * </p>
 *
 * @author Claude Code
 * @since 2026-03-07
 */
public class BaseDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 分页查询参数DTO
     */
    public static class PageQueryDTO implements Serializable {
        private static final long serialVersionUID = 1L;

        @Min(value = 1, message = "页码必须大于0")
        private Integer current = 1;

        @Min(value = 1, message = "每页数量必须大于0")
        @Max(value = 100, message = "每页数量不能超过100")
        private Integer size = 10;

        @Size(max = 100, message = "关键词长度不能超过100")
        private String keyword;

        @Size(max = 50, message = "排序字段长度不能超过50")
        private String sortBy;

        @Pattern(regexp = "^(asc|desc)$", message = "排序方式只能是asc或desc")
        private String sortOrder = "desc";

        public Integer getCurrent() {
            return current;
        }

        public void setCurrent(Integer current) {
            this.current = current;
        }

        public Integer getSize() {
            return size;
        }

        public void setSize(Integer size) {
            this.size = size;
        }

        public String getKeyword() {
            return keyword;
        }

        public void setKeyword(String keyword) {
            this.keyword = keyword;
        }

        public String getSortBy() {
            return sortBy;
        }

        public void setSortBy(String sortBy) {
            this.sortBy = sortBy;
        }

        public String getSortOrder() {
            return sortOrder;
        }

        public void setSortOrder(String sortOrder) {
            this.sortOrder = sortOrder;
        }
    }

    /**
     * 指标查询参数DTO
     */
    public static class MetricQueryDTO extends PageQueryDTO implements Serializable {
        private static final long serialVersionUID = 1L;

        @Size(max = 100, message = "指标编码长度不能超过100")
        private String metricCode;

        @Size(max = 200, message = "指标名称长度不能超过200")
        private String metricName;

        @Size(max = 50, message = "指标类型长度不能超过50")
        private String metricType;

        @Min(value = 0, message = "指标层级必须大于等于0")
        private Integer metricLevel;

        @Size(max = 100, message = "事实表编码长度不能超过100")
        private String factTableCode;

        public String getMetricCode() {
            return metricCode;
        }

        public void setMetricCode(String metricCode) {
            this.metricCode = metricCode;
        }

        public String getMetricName() {
            return metricName;
        }

        public void setMetricName(String metricName) {
            this.metricName = metricName;
        }

        public String getMetricType() {
            return metricType;
        }

        public void setMetricType(String metricType) {
            this.metricType = metricType;
        }

        public Integer getMetricLevel() {
            return metricLevel;
        }

        public void setMetricLevel(Integer metricLevel) {
            this.metricLevel = metricLevel;
        }

        public String getFactTableCode() {
            return factTableCode;
        }

        public void setFactTableCode(String factTableCode) {
            this.factTableCode = factTableCode;
        }
    }

    /**
     * 维度查询参数DTO
     */
    public static class DimensionQueryDTO extends PageQueryDTO implements Serializable {
        private static final long serialVersionUID = 1L;

        @Size(max = 100, message = "维度表编码长度不能超过100")
        private String dimTableCode;

        @Size(max = 200, message = "维度表名称长度不能超过200")
        private String dimTableName;

        private Integer dimensionType;

        public String getDimTableCode() {
            return dimTableCode;
        }

        public void setDimTableCode(String dimTableCode) {
            this.dimTableCode = dimTableCode;
        }

        public String getDimTableName() {
            return dimTableName;
        }

        public void setDimTableName(String dimTableName) {
            this.dimTableName = dimTableName;
        }

        public Integer getDimensionType() {
            return dimensionType;
        }

        public void setDimensionType(Integer dimensionType) {
            this.dimensionType = dimensionType;
        }
    }
}
