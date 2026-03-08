package com.gdgp.metric.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.gdgp.metric.dto.StyleConfigDTO.*;
import com.gdgp.metric.entity.StyleConfigGroup;
import com.gdgp.metric.entity.StyleConfigItem;
import com.gdgp.metric.entity.StyleConfigValue;

import java.util.List;
import java.util.Map;

/**
 * 样式配置Service接口
 */
public interface StyleConfigService extends IService<StyleConfigValue> {

    // ==================== 分组管理 ====================

    /**
     * 获取所有分组
     */
    List<StyleConfigGroup> getAllGroups();

    /**
     * 根据分组类型获取分组
     * @param category 分组类型（global/component）
     */
    List<StyleConfigGroup> getGroupsByCategory(String category);

    /**
     * 根据分组编码获取分组
     * @param groupCode 分组编码
     */
    StyleConfigGroup getGroupByCode(String groupCode);

    // ==================== 配置项管理 ====================

    /**
     * 获取所有配置项
     */
    List<StyleConfigItem> getAllItems();

    /**
     * 根据分组编码获取配置项
     * @param groupCode 分组编码
     */
    List<StyleConfigItem> getItemsByGroup(String groupCode);

    /**
     * 根据配置项编码获取配置项
     * @param itemCode 配置项编码
     */
    StyleConfigItem getItemByCode(String itemCode);

    // ==================== 配置值管理 ====================

    /**
     * 获取所有激活的配置值（带配置项信息）
     */
    List<StyleConfigResponseDTO> getAllActiveConfigs();

    /**
     * 根据分组获取配置值（带配置项信息）
     * @param groupCode 分组编码
     */
    List<StyleConfigResponseDTO> getConfigsByGroup(String groupCode);

    /**
     * 获取单个配置值（带配置项信息）
     * @param itemCode 配置项编码
     */
    StyleConfigResponseDTO getConfigByItemCode(String itemCode);

    /**
     * 批量更新配置值
     * @param updateDTO 批量更新DTO
     * @param updatedBy 更新人
     * @return 是否成功
     */
    boolean batchUpdateConfigs(BatchUpdateDTO updateDTO, String updatedBy);

    /**
     * 重置为默认配置
     * @param updatedBy 更新人
     * @return 是否成功
     */
    boolean resetToDefault(String updatedBy);

    /**
     * 重置指定分组为默认配置
     * @param groupCode 分组编码
     * @param updatedBy 更新人
     * @return 是否成功
     */
    boolean resetGroupToDefault(String groupCode, String updatedBy);

    // ==================== 配置导入导出 ====================

    /**
     * 导出配置（JSON格式）
     * @param exportBy 导出人
     * @return 导出DTO
     */
    ConfigExportDTO exportConfigs(String exportBy);

    /**
     * 导入配置（JSON格式）
     * @param exportDTO 导出DTO
     * @param importBy 导入人
     * @return 是否成功
     */
    boolean importConfigs(ConfigExportDTO exportDTO, String importBy);

    // ==================== 配置预览 ====================

    /**
     * 预览配置（生成CSS变量）
     * @param tempConfigs 临时配置值（key: itemCode, value: configValue）
     * @return CSS变量Map
     */
    Map<String, String> previewConfigs(Map<String, String> tempConfigs);

    /**
     * 获取当前生效的CSS变量
     * @return CSS变量Map
     */
    Map<String, String> getCurrentCSSVariables();

    // ==================== 缓存管理 ====================

    /**
     * 清除样式配置缓存
     */
    void clearCache();

    /**
     * 预热缓存（加载所有配置到缓存）
     */
    void warmUpCache();

    // ==================== 配置快照 ====================

    /**
     * 创建配置快照
     * @param snapshotName 快照名称
     * @param createdBy 创建人
     * @return 快照ID
     */
    Long createSnapshot(String snapshotName, String createdBy);

    /**
     * 获取所有快照
     */
    List<ConfigSnapshotDTO> getAllSnapshots();

    /**
     * 恢复快照
     * @param snapshotId 快照ID
     * @param restoredBy 恢复人
     * @return 是否成功
     */
    boolean restoreSnapshot(Long snapshotId, String restoredBy);

    /**
     * 删除快照
     * @param snapshotId 快照ID
     * @return 是否成功
     */
    boolean deleteSnapshot(Long snapshotId);
}
