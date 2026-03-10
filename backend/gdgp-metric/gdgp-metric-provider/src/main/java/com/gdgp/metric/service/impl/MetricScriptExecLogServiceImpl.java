package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gdgp.metric.entity.MetricScriptExecLog;
import com.gdgp.metric.mapper.MetricScriptExecLogMapper;
import com.gdgp.metric.service.MetricScriptExecLogService;
import org.springframework.stereotype.Service;

import com.gdgp.metric.service.BaseService;
/**
 * 脚本执行日志Service实现
 */
@Service
public class MetricScriptExecLogServiceImpl extends BaseService<MetricScriptExecLogMapper, MetricScriptExecLog>
        implements MetricScriptExecLogService {
}
