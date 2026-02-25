package com.gdgp.metric.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gdgp.metric.entity.AuditLog;

/**
 * 操作审计服务接口
 */
public interface AuditLogService extends IService<AuditLog> {

    /**
     * 记录审计日志
     */
    void recordLog(String operationType, String resourceType,
                 String permissionCode, String result);
}
