package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gdgp.metric.dto.StyleConfigDTO.*;
import com.gdgp.metric.entity.StyleConfigGroup;
import com.gdgp.metric.entity.StyleConfigItem;
import com.gdgp.metric.entity.StyleConfigValue;
import com.gdgp.metric.mapper.StyleConfigGroupMapper;
import com.gdgp.metric.mapper.StyleConfigItemMapper;
import com.gdgp.metric.mapper.StyleConfigValueMapper;
import com.gdgp.metric.service.StyleConfigService;
import com.gdgp.metric.util.CacheTemplate;
import com.gdgp.metric.constants.CacheKeyConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import com.gdgp.metric.service.BaseService;
import com.gdgp.metric.util.QueryBuilder;
/**
 * 样式配置Service实现
 */
@Service
public class StyleConfigServiceImpl extends BaseService<StyleConfigValueMapper, StyleConfigValue>
        implements StyleConfigService {

    private static final Logger log = LoggerFactory.getLogger(StyleConfigServiceImpl.class);

    @Autowired
    private StyleConfigGroupMapper groupMapper;

    @Autowired
    private StyleConfigItemMapper itemMapper;

    @Autowired
    private StyleConfigValueMapper valueMapper;

    @Autowired
    private CacheTemplate cacheTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    // 缓存Key过期时间（30分钟）
    private static final long CACHE_EXPIRE_MINUTES = 30;

    // ==================== 分组管理 ====================

    @Override
    public List<StyleConfigGroup> getAllGroups() {
        try {
            // 先从缓存获取（使用统一的缓存Key常量）
            Object cached = cacheTemplate.get(CacheKeyConstants.STYLE_CONFIG_GROUPS);
            if (cached != null) {
                return (List<StyleConfigGroup>) cached;
            }

            // 从数据库查询（使用QueryBuilder简化代码：6行 → 4行）
            // 注意：StyleConfigGroup表没有is_deleted字段，不查询isDeleted条件
            LambdaQueryWrapper<StyleConfigGroup> wrapper = QueryBuilder.<StyleConfigGroup>of()
                    .eq(StyleConfigGroup::getIsActive, 1)
                    .orderByAsc(StyleConfigGroup::getDisplayOrder)
                    .build();

            List<StyleConfigGroup> groups = groupMapper.selectList(wrapper);

            // 缓存结果（使用统一的缓存Key常量和TTL）
            cacheTemplate.set(CacheKeyConstants.STYLE_CONFIG_GROUPS, groups,
                CacheKeyConstants.TTL_MEDIUM, TimeUnit.SECONDS);

            return groups;
        } catch (Exception e) {
            log.error("获取所有分组失败: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    @Override
    public List<StyleConfigGroup> getGroupsByCategory(String category) {
        return getAllGroups().stream()
                .filter(group -> category.equals(group.getGroupCategory()))
                .collect(Collectors.toList());
    }

    @Override
    public StyleConfigGroup getGroupByCode(String groupCode) {
        return getAllGroups().stream()
                .filter(group -> groupCode.equals(group.getGroupCode()))
                .findFirst()
                .orElse(null);
    }

    // ==================== 配置项管理 ====================

    @Override
    public List<StyleConfigItem> getAllItems() {
        try {
            // 使用QueryBuilder简化代码：4行 → 3行
            // 注意：StyleConfigItem表没有is_deleted字段
            LambdaQueryWrapper<StyleConfigItem> wrapper = QueryBuilder.<StyleConfigItem>of()
                    .orderByAsc(StyleConfigItem::getDisplayOrder)
                    .build();

            return itemMapper.selectList(wrapper);
        } catch (Exception e) {
            log.error("获取所有配置项失败: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    @Override
    public List<StyleConfigItem> getItemsByGroup(String groupCode) {
        return getAllItems().stream()
                .filter(item -> groupCode.equals(item.getGroupCode()))
                .collect(Collectors.toList());
    }

    @Override
    public StyleConfigItem getItemByCode(String itemCode) {
        try {
            // 使用QueryBuilder简化代码：4行 → 3行
            // 注意：StyleConfigItem表没有is_deleted字段
            LambdaQueryWrapper<StyleConfigItem> wrapper = QueryBuilder.<StyleConfigItem>of()
                    .eq(StyleConfigItem::getItemCode, itemCode)
                    .build();

            return itemMapper.selectOne(wrapper);
        } catch (Exception e) {
            log.error("获取配置项失败: itemCode={}, error={}", itemCode, e.getMessage(), e);
            return null;
        }
    }

    // ==================== 配置值管理 ====================

    @Override
    public List<StyleConfigResponseDTO> getAllActiveConfigs() {
        try {
            // 先从缓存获取（使用统一的缓存Key常量）
            Object cached = cacheTemplate.get(CacheKeyConstants.STYLE_CONFIG_ALL);
            if (cached != null) {
                return (List<StyleConfigResponseDTO>) cached;
            }

            // 查询所有激活的配置值（使用QueryBuilder简化代码：4行 → 3行）
            // 注意：StyleConfigValue表没有is_deleted字段
            LambdaQueryWrapper<StyleConfigValue> wrapper = QueryBuilder.<StyleConfigValue>of()
                    .eq(StyleConfigValue::getIsActive, 1)
                    .build();

            List<StyleConfigValue> values = valueMapper.selectList(wrapper);

            // 获取所有配置项和分组
            List<StyleConfigItem> items = getAllItems();
            List<StyleConfigGroup> groups = getAllGroups();

            // 组装DTO
            List<StyleConfigResponseDTO> result = values.stream()
                    .map(value -> buildConfigDTO(value, items, groups))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

            // 缓存结果（使用统一的缓存Key常量和TTL）
            cacheTemplate.set(CacheKeyConstants.STYLE_CONFIG_ALL, result,
                CacheKeyConstants.TTL_MEDIUM, TimeUnit.SECONDS);

            return result;
        } catch (Exception e) {
            log.error("获取所有激活配置失败: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    @Override
    public List<StyleConfigResponseDTO> getConfigsByGroup(String groupCode) {
        return getAllActiveConfigs().stream()
                .filter(config -> groupCode.equals(config.getGroupCode()))
                .collect(Collectors.toList());
    }

    @Override
    public StyleConfigResponseDTO getConfigByItemCode(String itemCode) {
        return getAllActiveConfigs().stream()
                .filter(config -> itemCode.equals(config.getItemCode()))
                .findFirst()
                .orElse(null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchUpdateConfigs(BatchUpdateDTO updateDTO, String updatedBy) {
        try {
            if (updateDTO == null || updateDTO.getConfigs() == null || updateDTO.getConfigs().isEmpty()) {
                log.warn("批量更新配置失败: 配置列表为空");
                return false;
            }

            List<StyleConfigValue> updateList = new ArrayList<>();
            LocalDateTime now = LocalDateTime.now();

            for (BatchUpdateDTO.ConfigValueItem item : updateDTO.getConfigs()) {
                // 查询现有配置值（使用QueryBuilder简化代码：6行 → 4行）
                // 注意：StyleConfigValue表没有is_deleted字段
                LambdaQueryWrapper<StyleConfigValue> wrapper = QueryBuilder.<StyleConfigValue>of()
                        .eq(StyleConfigValue::getGroupCode, item.getGroupCode())
                        .eq(StyleConfigValue::getItemCode, item.getItemCode())
                        .eq(StyleConfigValue::getIsActive, 1)
                        .build();

                StyleConfigValue existing = valueMapper.selectOne(wrapper);

                if (existing != null) {
                    // 版本升级：将现有版本设为非激活
                    existing.setIsActive(0);
                    valueMapper.updateById(existing);

                    // 创建新版本
                    StyleConfigValue newValue = new StyleConfigValue();
                    newValue.setGroupCode(item.getGroupCode());
                    newValue.setItemCode(item.getItemCode());
                    newValue.setConfigValue(item.getConfigValue());
                    newValue.setVersion(existing.getVersion() + 1);
                    newValue.setIsActive(1);
                    newValue.setCreatedBy(existing.getCreatedBy());
                    newValue.setCreatedTime(existing.getCreatedTime());
                    newValue.setUpdatedBy(updatedBy);
                    newValue.setUpdatedTime(now);
                    newValue.setIsDeleted(0);

                    updateList.add(newValue);
                }
            }

            // 批量插入
            if (!updateList.isEmpty()) {
                updateList.forEach(valueMapper::insert);

                // 清除缓存
                clearCache();

                log.info("批量更新配置成功: 更新{}条, 操作人={}", updateList.size(), updatedBy);
                return true;
            }

            return false;
        } catch (Exception e) {
            log.error("批量更新配置失败: {}", e.getMessage(), e);
            throw new RuntimeException("批量更新配置失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean resetToDefault(String updatedBy) {
        try {
            // 获取所有配置项
            List<StyleConfigItem> items = getAllItems();

            boolean success = true;
            for (StyleConfigItem item : items) {
                if (!resetItemToDefault(item, updatedBy)) {
                    success = false;
                }
            }

            if (success) {
                clearCache();
                log.info("重置所有配置为默认值成功, 操作人={}", updatedBy);
            }

            return success;
        } catch (Exception e) {
            log.error("重置配置为默认值失败: {}", e.getMessage(), e);
            throw new RuntimeException("重置配置失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean resetGroupToDefault(String groupCode, String updatedBy) {
        try {
            List<StyleConfigItem> items = getItemsByGroup(groupCode);

            boolean success = true;
            for (StyleConfigItem item : items) {
                if (!resetItemToDefault(item, updatedBy)) {
                    success = false;
                }
            }

            if (success) {
                clearCache();
                log.info("重置分组配置为默认值成功: group={}, 操作人={}", groupCode, updatedBy);
            }

            return success;
        } catch (Exception e) {
            log.error("重置分组配置为默认值失败: group={}, error={}", groupCode, e.getMessage(), e);
            throw new RuntimeException("重置分组配置失败: " + e.getMessage());
        }
    }

    private boolean resetItemToDefault(StyleConfigItem item, String updatedBy) {
        try {
            // 使用QueryBuilder简化代码：6行 → 4行
            // 注意：StyleConfigValue表没有is_deleted字段
            LambdaQueryWrapper<StyleConfigValue> wrapper = QueryBuilder.<StyleConfigValue>of()
                    .eq(StyleConfigValue::getGroupCode, item.getGroupCode())
                    .eq(StyleConfigValue::getItemCode, item.getItemCode())
                    .eq(StyleConfigValue::getIsActive, 1)
                    .build();

            StyleConfigValue existing = valueMapper.selectOne(wrapper);

            if (existing != null && !item.getDefaultValue().equals(existing.getConfigValue())) {
                // 版本升级
                existing.setIsActive(0);
                valueMapper.updateById(existing);

                // 创建新版本（使用默认值）
                StyleConfigValue newValue = new StyleConfigValue();
                newValue.setGroupCode(item.getGroupCode());
                newValue.setItemCode(item.getItemCode());
                newValue.setConfigValue(item.getDefaultValue());
                newValue.setVersion(existing.getVersion() + 1);
                newValue.setIsActive(1);
                newValue.setCreatedBy(existing.getCreatedBy());
                newValue.setCreatedTime(existing.getCreatedTime());
                newValue.setUpdatedBy(updatedBy);
                newValue.setUpdatedTime(LocalDateTime.now());
                newValue.setIsDeleted(0);

                valueMapper.insert(newValue);
            }

            return true;
        } catch (Exception e) {
            log.error("重置配置项失败: itemCode={}, error={}", item.getItemCode(), e.getMessage());
            return false;
        }
    }

    // ==================== 配置导入导出 ====================

    @Override
    public ConfigExportDTO exportConfigs(String exportBy) {
        try {
            ConfigExportDTO exportDTO = new ConfigExportDTO();
            exportDTO.setExportTime(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            exportDTO.setExportBy(exportBy);
            exportDTO.setConfigs(getAllActiveConfigs());

            log.info("导出配置成功: 导出人={}, 配置数={}", exportBy, exportDTO.getConfigs().size());
            return exportDTO;
        } catch (Exception e) {
            log.error("导出配置失败: {}", e.getMessage(), e);
            throw new RuntimeException("导出配置失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean importConfigs(ConfigExportDTO exportDTO, String importBy) {
        try {
            if (exportDTO == null || exportDTO.getConfigs() == null || exportDTO.getConfigs().isEmpty()) {
                log.warn("导入配置失败: 配置列表为空");
                return false;
            }

            BatchUpdateDTO updateDTO = new BatchUpdateDTO();
            List<BatchUpdateDTO.ConfigValueItem> items = new ArrayList<>();

            for (StyleConfigResponseDTO config : exportDTO.getConfigs()) {
                BatchUpdateDTO.ConfigValueItem item = new BatchUpdateDTO.ConfigValueItem();
                item.setGroupCode(config.getGroupCode());
                item.setItemCode(config.getItemCode());
                item.setConfigValue(config.getConfigValue());
                items.add(item);
            }

            updateDTO.setConfigs(items);
            boolean result = batchUpdateConfigs(updateDTO, importBy);

            if (result) {
                log.info("导入配置成功: 导入人={}, 配置数={}", importBy, items.size());
            }

            return result;
        } catch (Exception e) {
            log.error("导入配置失败: {}", e.getMessage(), e);
            throw new RuntimeException("导入配置失败: " + e.getMessage());
        }
    }

    // ==================== 配置预览 ====================

    @Override
    public Map<String, String> previewConfigs(Map<String, String> tempConfigs) {
        Map<String, String> cssVars = new HashMap<>();

        // 获取当前所有配置
        List<StyleConfigResponseDTO> currentConfigs = getAllActiveConfigs();

        // 应用临时配置
        Map<String, String> tempMap = tempConfigs != null ? tempConfigs : Collections.emptyMap();

        for (StyleConfigResponseDTO config : currentConfigs) {
            String value = tempMap.get(config.getItemCode());
            if (value == null) {
                value = config.getConfigValue();
            }

            if (StringUtils.hasText(config.getCssVarName())) {
                cssVars.put(config.getCssVarName(), value);
            }
        }

        return cssVars;
    }

    @Override
    public Map<String, String> getCurrentCSSVariables() {
        try {
            // 先从缓存获取（使用统一的缓存Key常量）
            Object cached = cacheTemplate.get(CacheKeyConstants.STYLE_CONFIG_CSS_VARS);
            if (cached != null) {
                return (Map<String, String>) cached;
            }

            Map<String, String> cssVars = new HashMap<>();

            List<StyleConfigResponseDTO> configs = getAllActiveConfigs();
            for (StyleConfigResponseDTO config : configs) {
                if (StringUtils.hasText(config.getCssVarName()) && StringUtils.hasText(config.getConfigValue())) {
                    cssVars.put(config.getCssVarName(), config.getConfigValue());
                }
            }

            // 缓存结果（使用统一的缓存Key常量和TTL）
            cacheTemplate.set(CacheKeyConstants.STYLE_CONFIG_CSS_VARS, cssVars,
                CacheKeyConstants.TTL_MEDIUM, TimeUnit.SECONDS);

            return cssVars;
        } catch (Exception e) {
            log.error("获取CSS变量失败: {}", e.getMessage(), e);
            return Collections.emptyMap();
        }
    }

    // ==================== 缓存管理 ====================

    @Override
    public void clearCache() {
        try {
            // 清除所有样式配置缓存（使用统一的缓存Key常量）
            cacheTemplate.set(CacheKeyConstants.STYLE_CONFIG_ALL, null, 1, TimeUnit.MILLISECONDS);
            cacheTemplate.set(CacheKeyConstants.STYLE_CONFIG_GROUPS, null, 1, TimeUnit.MILLISECONDS);
            cacheTemplate.set(CacheKeyConstants.STYLE_CONFIG_CSS_VARS, null, 1, TimeUnit.MILLISECONDS);
            log.info("样式配置缓存已清除");
        } catch (Exception e) {
            log.error("清除缓存失败: {}", e.getMessage(), e);
        }
    }

    @Override
    public void warmUpCache() {
        try {
            log.info("开始预热样式配置缓存...");
            getAllActiveConfigs();
            getAllGroups();
            getCurrentCSSVariables();
            log.info("样式配置缓存预热完成");
        } catch (Exception e) {
            log.error("缓存预热失败: {}", e.getMessage(), e);
        }
    }

    // ==================== 配置快照 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createSnapshot(String snapshotName, String createdBy) {
        // TODO: 实现配置快照功能（需要额外的快照表）
        log.info("创建配置快照: name={}, createdBy={}", snapshotName, createdBy);
        return 0L;
    }

    @Override
    public List<ConfigSnapshotDTO> getAllSnapshots() {
        // TODO: 实现获取所有快照
        return Collections.emptyList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean restoreSnapshot(Long snapshotId, String restoredBy) {
        // TODO: 实现恢复快照
        log.info("恢复配置快照: id={}, restoredBy={}", snapshotId, restoredBy);
        return false;
    }

    @Override
    public boolean deleteSnapshot(Long snapshotId) {
        // TODO: 实现删除快照
        log.info("删除配置快照: id={}", snapshotId);
        return false;
    }

    // ==================== 私有辅助方法 ====================

    private StyleConfigResponseDTO buildConfigDTO(StyleConfigValue value,
                                                   List<StyleConfigItem> items,
                                                   List<StyleConfigGroup> groups) {
        try {
            StyleConfigResponseDTO dto = new StyleConfigResponseDTO();
            dto.setGroupCode(value.getGroupCode());
            dto.setItemCode(value.getItemCode());
            dto.setConfigValue(value.getConfigValue());

            // 查找配置项
            StyleConfigItem item = items.stream()
                    .filter(i -> i.getGroupCode().equals(value.getGroupCode())
                            && i.getItemCode().equals(value.getItemCode()))
                    .findFirst()
                    .orElse(null);

            if (item != null) {
                dto.setItemName(item.getItemName());
                dto.setValueType(item.getValueType());
                dto.setDefaultValue(item.getDefaultValue());
                dto.setCssVarName(item.getCssVarName());
                dto.setInputType(item.getInputType());
                dto.setDescription(item.getDescription());
            }

            // 查找分组
            StyleConfigGroup group = groups.stream()
                    .filter(g -> g.getGroupCode().equals(value.getGroupCode()))
                    .findFirst()
                    .orElse(null);

            if (group != null) {
                dto.setGroupName(group.getGroupName());
            }

            return dto;
        } catch (Exception e) {
            log.error("构建配置DTO失败: {}", e.getMessage());
            return null;
        }
    }
}
