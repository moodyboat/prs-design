package com.gdgp.metric.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;

@TableName("metric_script_exec_log")
public class MetricScriptExecLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String scriptCode;
    private String execStatus;
    private LocalDateTime execStartTime;
    private LocalDateTime execEndTime;
    private String execResult;
    private String errorMessage;
    private String createdBy;
    private LocalDateTime createdTime;
    @TableLogic
    private Integer isDeleted;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getScriptCode() { return scriptCode; }
    public void setScriptCode(String scriptCode) { this.scriptCode = scriptCode; }
    public String getExecStatus() { return execStatus; }
    public void setExecStatus(String execStatus) { this.execStatus = execStatus; }
    public LocalDateTime getExecStartTime() { return execStartTime; }
    public void setExecStartTime(LocalDateTime execStartTime) { this.execStartTime = execStartTime; }
    public LocalDateTime getExecEndTime() { return execEndTime; }
    public void setExecEndTime(LocalDateTime execEndTime) { this.execEndTime = execEndTime; }
    public String getExecResult() { return execResult; }
    public void setExecResult(String execResult) { this.execResult = execResult; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public LocalDateTime getCreatedTime() { return createdTime; }
    public void setCreatedTime(LocalDateTime createdTime) { this.createdTime = createdTime; }
    public Integer getIsDeleted() { return isDeleted; }
    public void setIsDeleted(Integer isDeleted) { this.isDeleted = isDeleted; }
}
