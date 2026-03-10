package com.gdgp.metric.vo;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 基础VO类
 * <p>
 * 所有VO（View Object）的基类
 * <p>
 * 用途：
 * 1. 返回给前端的数据对象
 * 2. 不包含敏感字段（密码、密钥等）
 * 3. 可以包含格式化后的数据
 * 4. 可以包含组合数据（来自多个Entity）
 *
 * @author Claude Code
 * @since 2026-03-09
 */
public class BaseVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 创建时间
     */
    protected LocalDateTime createdTime;

    /**
     * 更新时间
     */
    protected LocalDateTime updatedTime;

    /**
     * 创建人
     */
    protected String createdBy;

    /**
     * 更新人
     */
    protected String updatedBy;

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }

    public LocalDateTime getUpdatedTime() {
        return updatedTime;
    }

    public void setUpdatedTime(LocalDateTime updatedTime) {
        this.updatedTime = updatedTime;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }
}
