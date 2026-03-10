package com.gdgp.metric.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;

@TableName("metric_script")
public class MetricScript extends BaseEntity {

        private String scriptCode;
    private String scriptName;
    private String metricCode;
    private String scriptContent;
    private String scriptType;
    private String scriptHash;
    private Integer metricLevel;
    private String batchCode;
    private Long layerScriptId;
    private Integer isActive;
                        // Getters and Setters
        public String getScriptCode() { return scriptCode; }
    public void setScriptCode(String scriptCode) { this.scriptCode = scriptCode; }
    public String getScriptName() { return scriptName; }
    public void setScriptName(String scriptName) { this.scriptName = scriptName; }
    public String getMetricCode() { return metricCode; }
    public void setMetricCode(String metricCode) { this.metricCode = metricCode; }
    public String getScriptContent() { return scriptContent; }
    public void setScriptContent(String scriptContent) { this.scriptContent = scriptContent; }
    public String getScriptType() { return scriptType; }
    public void setScriptType(String scriptType) { this.scriptType = scriptType; }
    public String getScriptHash() { return scriptHash; }
    public void setScriptHash(String scriptHash) { this.scriptHash = scriptHash; }
    public Integer getIsActive() { return isActive; }
    public void setIsActive(Integer isActive) { this.isActive = isActive; }
                        public Integer getMetricLevel() { return metricLevel; }
    public void setMetricLevel(Integer metricLevel) { this.metricLevel = metricLevel; }

    public String getBatchCode() { return batchCode; }
    public void setBatchCode(String batchCode) { this.batchCode = batchCode; }

    public Long getLayerScriptId() { return layerScriptId; }
    public void setLayerScriptId(Long layerScriptId) { this.layerScriptId = layerScriptId; }
}
