package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gdgp.metric.entity.DimFieldDef;
import com.gdgp.metric.mapper.DimFieldDefMapper;
import com.gdgp.metric.service.DimFieldDefService;
import com.gdgp.metric.service.FieldMappingCacheService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.Serializable;

/**
 * 维度字段服务实现
 */
@Service
public class DimFieldDefServiceImpl extends ServiceImpl<DimFieldDefMapper, DimFieldDef>
        implements DimFieldDefService {

    private static final Logger logger = LoggerFactory.getLogger(DimFieldDefServiceImpl.class);

    @Autowired
    private FieldMappingCacheService cacheService;

    @Override
    public boolean save(DimFieldDef entity) {
        // 设置默认值 - 修复field_type字段缺失问题
        if (entity.getFieldType() == null || entity.getFieldType().trim().isEmpty()) {
            entity.setFieldType("ATTRIBUTE");  // 默认为属性字段
        }

        boolean result = super.save(entity);
        if (result && entity.getTableCode() != null) {
            cacheService.invalidate(entity.getTableCode());
        }
        return result;
    }

    @Override
    public boolean updateById(DimFieldDef entity) {
        logger.info("[updateById] 开始更新 ID={}, fieldCode={}, displayFieldCode={}",
            entity.getId(), entity.getFieldCode(), entity.getDisplayFieldCode());

        DimFieldDef oldEntity = getById(entity.getId());

        if (oldEntity != null) {
            logger.info("[updateById] 更新前: displayFieldCode={}", oldEntity.getDisplayFieldCode());
        }

        boolean result = super.updateById(entity);

        if (result) {
            logger.info("[updateById] 更新成功");

            // 失效旧表和新表的缓存
            if (oldEntity != null && oldEntity.getTableCode() != null) {
                cacheService.invalidate(oldEntity.getTableCode());
            }
            if (entity.getTableCode() != null &&
                    (oldEntity == null || !entity.getTableCode().equals(oldEntity.getTableCode()))) {
                cacheService.invalidate(entity.getTableCode());
            }

            // 立即查询验证
            DimFieldDef updated = getById(entity.getId());
            logger.info("[updateById] 更新后查询: displayFieldCode={}", updated != null ? updated.getDisplayFieldCode() : "NULL");
        } else {
            logger.warn("[updateById] 更新失败");
        }

        return result;
    }

    @Override
    public boolean removeById(Serializable id) {
        DimFieldDef entity = getById(id);
        boolean result = super.removeById(id);
        if (result && entity != null && entity.getTableCode() != null) {
            cacheService.invalidate(entity.getTableCode());
        }
        return result;
    }
}
