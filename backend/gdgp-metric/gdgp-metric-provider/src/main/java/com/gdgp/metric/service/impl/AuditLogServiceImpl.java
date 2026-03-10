package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gdgp.metric.entity.AuditLog;
import com.gdgp.metric.mapper.AuditLogMapper;
import com.gdgp.metric.service.AuditLogService;
import org.springframework.stereotype.Service;

import com.gdgp.metric.service.BaseService;
@Service
public class AuditLogServiceImpl extends BaseService<AuditLogMapper, AuditLog>
        implements AuditLogService {

    @Override
    public void recordLog(String operationType, String resourceType,
                      String permissionCode, String result) {
        AuditLog log = new AuditLog();
        log.setOperationType(operationType);
        log.setResourceType(resourceType);
        log.setPermissionCode(permissionCode);
        log.setOperationResult(result);
        save(log);
    }
}
