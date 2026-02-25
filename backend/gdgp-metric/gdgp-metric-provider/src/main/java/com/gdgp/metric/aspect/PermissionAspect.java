package com.gdgp.metric.aspect;

import com.gdgp.metric.annotation.RequirePermission;
import com.gdgp.metric.service.AuditLogService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 权限验证AOP
 */
@Aspect
@Component
public class PermissionAspect {

    @Autowired
    private AuditLogService auditLogService;

    @Around("@annotation(requirePermission)")
    public Object checkPermission(ProceedingJoinPoint point, RequirePermission requirePermission) throws Throwable {
        String permission = requirePermission.value();
        String resource = requirePermission.resource();

        // TODO: 实现权限验证逻辑
        // 1. 从上下文获取当前用户
        // 2. 查询用户权限列表
        // 3. 检查是否包含所需权限
        // 4. 记录审计日志
        auditLogService.recordLog("PERMISSION_CHECK", resource, permission, "success");

        return point.proceed();
    }
}
