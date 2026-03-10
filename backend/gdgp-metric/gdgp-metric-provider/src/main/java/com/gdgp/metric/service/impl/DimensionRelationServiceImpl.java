package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gdgp.metric.entity.DimensionRelation;
import com.gdgp.metric.mapper.DimensionRelationMapper;
import com.gdgp.metric.service.DimensionRelationService;
import org.springframework.stereotype.Service;

import com.gdgp.metric.service.BaseService;
/**
 * 维度关联关系服务实现
 */
@Service
public class DimensionRelationServiceImpl extends BaseService<DimensionRelationMapper, DimensionRelation>
        implements DimensionRelationService {
}
