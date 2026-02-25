package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gdgp.metric.entity.DimTableDef;
import com.gdgp.metric.mapper.DimTableDefMapper;
import com.gdgp.metric.service.DimTableDefService;
import org.springframework.stereotype.Service;

@Service
public class DimTableDefServiceImpl extends ServiceImpl<DimTableDefMapper, DimTableDef>
        implements DimTableDefService {
}
