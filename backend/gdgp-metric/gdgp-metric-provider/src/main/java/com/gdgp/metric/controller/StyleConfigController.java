package com.gdgp.metric.controller;

import com.gdgp.metric.dto.StyleConfigDTO.*;
import com.gdgp.metric.entity.StyleConfigGroup;
import com.gdgp.metric.entity.StyleConfigItem;
import com.gdgp.metric.service.StyleConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 样式配置Controller
 */
@RestController
@RequestMapping("/v1/style-config")
public class StyleConfigController {

    private static final Logger log = LoggerFactory.getLogger(StyleConfigController.class);

    @Autowired
    private StyleConfigService styleConfigService;

    // ==================== 分组管理 ====================

    /**
     * 获取所有分组
     */
    @GetMapping("/groups")
    public List<StyleConfigGroup> listGroups() {
        try {
            return styleConfigService.getAllGroups();
        } catch (Exception e) {
            log.error("获取分组列表失败: {}", e.getMessage(), e);
            throw new RuntimeException("获取分组列表失败: " + e.getMessage());
        }
    }

    /**
     * 根据类型获取分组
     */
    @GetMapping("/groups/category/{category}")
    public List<StyleConfigGroup> listGroupsByCategory(@PathVariable String category) {
        try {
            return styleConfigService.getGroupsByCategory(category);
        } catch (Exception e) {
            log.error("获取分组列表失败: category={}, error={}", category, e.getMessage(), e);
            throw new RuntimeException("获取分组列表失败: " + e.getMessage());
        }
    }

    // ==================== 配置项管理 ====================

    /**
     * 获取所有配置项
     */
    @GetMapping("/items")
    public List<StyleConfigItem> listItems() {
        try {
            return styleConfigService.getAllItems();
        } catch (Exception e) {
            log.error("获取配置项列表失败: {}", e.getMessage(), e);
            throw new RuntimeException("获取配置项列表失败: " + e.getMessage());
        }
    }

    /**
     * 根据分组获取配置项
     */
    @GetMapping("/items/group/{groupCode}")
    public List<StyleConfigItem> listItemsByGroup(@PathVariable String groupCode) {
        try {
            return styleConfigService.getItemsByGroup(groupCode);
        } catch (Exception e) {
            log.error("获取配置项列表失败: groupCode={}, error={}", groupCode, e.getMessage(), e);
            throw new RuntimeException("获取配置项列表失败: " + e.getMessage());
        }
    }

    // ==================== 配置值管理 ====================

    /**
     * 获取所有激活的配置值
     */
    @GetMapping("/values")
    public List<StyleConfigResponseDTO> listAllConfigs() {
        try {
            return styleConfigService.getAllActiveConfigs();
        } catch (Exception e) {
            log.error("获取配置值列表失败: {}", e.getMessage(), e);
            throw new RuntimeException("获取配置值列表失败: " + e.getMessage());
        }
    }

    /**
     * 根据分组获取配置值
     */
    @GetMapping("/values/group/{groupCode}")
    public List<StyleConfigResponseDTO> listConfigsByGroup(@PathVariable String groupCode) {
        try {
            return styleConfigService.getConfigsByGroup(groupCode);
        } catch (Exception e) {
            log.error("获取配置值列表失败: groupCode={}, error={}", groupCode, e.getMessage(), e);
            throw new RuntimeException("获取配置值列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取单个配置值
     */
    @GetMapping("/values/item/{itemCode}")
    public StyleConfigResponseDTO getConfigByItem(@PathVariable String itemCode) {
        try {
            StyleConfigResponseDTO config = styleConfigService.getConfigByItemCode(itemCode);
            if (config == null) {
                throw new RuntimeException("配置项不存在: " + itemCode);
            }
            return config;
        } catch (Exception e) {
            log.error("获取配置值失败: itemCode={}, error={}", itemCode, e.getMessage(), e);
            throw new RuntimeException("获取配置值失败: " + e.getMessage());
        }
    }

    /**
     * 批量更新配置值
     */
    @PostMapping("/values/batch")
    public boolean batchUpdate(@RequestBody BatchUpdateDTO updateDTO) {
        try {
            return styleConfigService.batchUpdateConfigs(updateDTO, "SYSTEM");
        } catch (Exception e) {
            log.error("批量更新配置失败: {}", e.getMessage(), e);
            throw new RuntimeException("批量更新配置失败: " + e.getMessage());
        }
    }

    /**
     * 重置为默认配置
     */
    @PostMapping("/reset")
    public boolean resetToDefault() {
        try {
            return styleConfigService.resetToDefault("SYSTEM");
        } catch (Exception e) {
            log.error("重置配置失败: {}", e.getMessage(), e);
            throw new RuntimeException("重置配置失败: " + e.getMessage());
        }
    }

    /**
     * 重置指定分组为默认配置
     */
    @PostMapping("/reset/{groupCode}")
    public boolean resetGroupToDefault(@PathVariable String groupCode) {
        try {
            return styleConfigService.resetGroupToDefault(groupCode, "SYSTEM");
        } catch (Exception e) {
            log.error("重置分组配置失败: groupCode={}, error={}", groupCode, e.getMessage(), e);
            throw new RuntimeException("重置分组配置失败: " + e.getMessage());
        }
    }

    // ==================== 配置导入导出 ====================

    /**
     * 导出配置（JSON格式）
     */
    @GetMapping("/export")
    public ConfigExportDTO exportConfigs() {
        try {
            return styleConfigService.exportConfigs("SYSTEM");
        } catch (Exception e) {
            log.error("导出配置失败: {}", e.getMessage(), e);
            throw new RuntimeException("导出配置失败: " + e.getMessage());
        }
    }

    /**
     * 导入配置（JSON格式）
     */
    @PostMapping("/import")
    public boolean importConfigs(@RequestBody ConfigExportDTO exportDTO) {
        try {
            return styleConfigService.importConfigs(exportDTO, "SYSTEM");
        } catch (Exception e) {
            log.error("导入配置失败: {}", e.getMessage(), e);
            throw new RuntimeException("导入配置失败: " + e.getMessage());
        }
    }

    // ==================== 配置预览 ====================

    /**
     * 预览配置（生成CSS变量）
     */
    @PostMapping("/preview")
    public Map<String, String> previewConfigs(@RequestBody Map<String, String> tempConfigs) {
        try {
            return styleConfigService.previewConfigs(tempConfigs);
        } catch (Exception e) {
            log.error("预览配置失败: {}", e.getMessage(), e);
            throw new RuntimeException("预览配置失败: " + e.getMessage());
        }
    }

    /**
     * 获取当前生效的CSS变量
     */
    @GetMapping("/css-variables")
    public Map<String, String> getCurrentCSSVariables() {
        try {
            return styleConfigService.getCurrentCSSVariables();
        } catch (Exception e) {
            log.error("获取CSS变量失败: {}", e.getMessage(), e);
            throw new RuntimeException("获取CSS变量失败: " + e.getMessage());
        }
    }

    // ==================== 缓存管理 ====================

    /**
     * 清除样式配置缓存
     */
    @PostMapping("/cache/clear")
    public boolean clearCache() {
        try {
            styleConfigService.clearCache();
            return true;
        } catch (Exception e) {
            log.error("清除缓存失败: {}", e.getMessage(), e);
            throw new RuntimeException("清除缓存失败: " + e.getMessage());
        }
    }

    /**
     * 预热缓存
     */
    @PostMapping("/cache/warmup")
    public boolean warmUpCache() {
        try {
            styleConfigService.warmUpCache();
            return true;
        } catch (Exception e) {
            log.error("缓存预热失败: {}", e.getMessage(), e);
            throw new RuntimeException("缓存预热失败: " + e.getMessage());
        }
    }

    // ==================== 配置快照 ====================

    /**
     * 创建配置快照
     */
    @PostMapping("/snapshot")
    public Long createSnapshot(@RequestParam String snapshotName) {
        try {
            return styleConfigService.createSnapshot(snapshotName, "SYSTEM");
        } catch (Exception e) {
            log.error("创建快照失败: {}", e.getMessage(), e);
            throw new RuntimeException("创建快照失败: " + e.getMessage());
        }
    }

    /**
     * 获取所有快照
     */
    @GetMapping("/snapshots")
    public List<ConfigSnapshotDTO> getAllSnapshots() {
        try {
            return styleConfigService.getAllSnapshots();
        } catch (Exception e) {
            log.error("获取快照列表失败: {}", e.getMessage(), e);
            throw new RuntimeException("获取快照列表失败: " + e.getMessage());
        }
    }

    /**
     * 恢复快照
     */
    @PostMapping("/snapshot/{id}/restore")
    public boolean restoreSnapshot(@PathVariable Long id) {
        try {
            return styleConfigService.restoreSnapshot(id, "SYSTEM");
        } catch (Exception e) {
            log.error("恢复快照失败: id={}, error={}", id, e.getMessage(), e);
            throw new RuntimeException("恢复快照失败: " + e.getMessage());
        }
    }

    /**
     * 删除快照
     */
    @DeleteMapping("/snapshot/{id}")
    public boolean deleteSnapshot(@PathVariable Long id) {
        try {
            return styleConfigService.deleteSnapshot(id);
        } catch (Exception e) {
            log.error("删除快照失败: id={}, error={}", id, e.getMessage(), e);
            throw new RuntimeException("删除快照失败: " + e.getMessage());
        }
    }
}
