package com.gdgp.metric.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;

/**
 * 样式配置DTO类
 */
public class StyleConfigDTO {

    /**
     * 样式配置响应DTO
     */
    public static class StyleConfigResponseDTO implements Serializable {
        private static final long serialVersionUID = 1L;

        private String groupCode;
        private String groupName;
        private String itemCode;
        private String itemName;
        private String valueType;
        private String configValue;
        private String defaultValue;
        private String cssVarName;
        private String inputType;
        private String description;

        // Getters and Setters
        public String getGroupCode() { return groupCode; }
        public void setGroupCode(String groupCode) { this.groupCode = groupCode; }

        public String getGroupName() { return groupName; }
        public void setGroupName(String groupName) { this.groupName = groupName; }

        public String getItemCode() { return itemCode; }
        public void setItemCode(String itemCode) { this.itemCode = itemCode; }

        public String getItemName() { return itemName; }
        public void setItemName(String itemName) { this.itemName = itemName; }

        public String getValueType() { return valueType; }
        public void setValueType(String valueType) { this.valueType = valueType; }

        public String getConfigValue() { return configValue; }
        public void setConfigValue(String configValue) { this.configValue = configValue; }

        public String getDefaultValue() { return defaultValue; }
        public void setDefaultValue(String defaultValue) { this.defaultValue = defaultValue; }

        public String getCssVarName() { return cssVarName; }
        public void setCssVarName(String cssVarName) { this.cssVarName = cssVarName; }

        public String getInputType() { return inputType; }
        public void setInputType(String inputType) { this.inputType = inputType; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    /**
     * 批量更新配置值DTO
     */
    public static class BatchUpdateDTO implements Serializable {
        private static final long serialVersionUID = 1L;

        private List<ConfigValueItem> configs;

        public static class ConfigValueItem implements Serializable {
            private static final long serialVersionUID = 1L;

            @NotBlank(message = "分组编码不能为空")
            @Size(max = 50, message = "分组编码长度不能超过50")
            private String groupCode;

            @NotBlank(message = "配置项编码不能为空")
            @Size(max = 50, message = "配置项编码长度不能超过50")
            private String itemCode;

            @NotBlank(message = "配置值不能为空")
            @Size(max = 500, message = "配置值长度不能超过500")
            private String configValue;

            // Getters and Setters
            public String getGroupCode() { return groupCode; }
            public void setGroupCode(String groupCode) { this.groupCode = groupCode; }

            public String getItemCode() { return itemCode; }
            public void setItemCode(String itemCode) { this.itemCode = itemCode; }

            public String getConfigValue() { return configValue; }
            public void setConfigValue(String configValue) { this.configValue = configValue; }
        }

        // Getters and Setters
        public List<ConfigValueItem> getConfigs() { return configs; }
        public void setConfigs(List<ConfigValueItem> configs) { this.configs = configs; }
    }

    /**
     * 配置导入导出DTO
     */
    public static class ConfigExportDTO implements Serializable {
        private static final long serialVersionUID = 1L;

        private String exportTime;
        private String exportBy;
        private List<StyleConfigResponseDTO> configs;

        // Getters and Setters
        public String getExportTime() { return exportTime; }
        public void setExportTime(String exportTime) { this.exportTime = exportTime; }

        public String getExportBy() { return exportBy; }
        public void setExportBy(String exportBy) { this.exportBy = exportBy; }

        public List<StyleConfigResponseDTO> getConfigs() { return configs; }
        public void setConfigs(List<StyleConfigResponseDTO> configs) { this.configs = configs; }
    }

    /**
     * 配置快照DTO
     */
    public static class ConfigSnapshotDTO implements Serializable {
        private static final long serialVersionUID = 1L;

        private Long id;
        private String snapshotName;
        private String snapshotData;
        private String createdBy;
        private String createdTime;

        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getSnapshotName() { return snapshotName; }
        public void setSnapshotName(String snapshotName) { this.snapshotName = snapshotName; }

        public String getSnapshotData() { return snapshotData; }
        public void setSnapshotData(String snapshotData) { this.snapshotData = snapshotData; }

        public String getCreatedBy() { return createdBy; }
        public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

        public String getCreatedTime() { return createdTime; }
        public void setCreatedTime(String createdTime) { this.createdTime = createdTime; }
    }
}
