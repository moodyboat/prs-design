-- ============================================================
-- 全局样式配置系统 - 数据库初始化脚本
-- 创建日期: 2026-03-08
-- 说明: 包含3张核心表 + 22个分组 + 40+配置项的默认数据
-- ============================================================

-- ============================================================
-- 表1: 样式分组表 (style_config_group)
-- ============================================================
CREATE TABLE IF NOT EXISTS style_config_group (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分组ID',
  group_code VARCHAR(50) NOT NULL UNIQUE COMMENT '分组编码（如：brand, menu, button）',
  group_name VARCHAR(100) NOT NULL COMMENT '分组名称',
  group_category VARCHAR(20) NOT NULL COMMENT '分组类型（global/component）',
  display_order INT DEFAULT 0 COMMENT '显示顺序',
  description VARCHAR(500) COMMENT '分组描述',
  is_active TINYINT DEFAULT 1 COMMENT '是否激活',
  created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  is_deleted TINYINT DEFAULT 0,
  INDEX idx_category (group_category),
  INDEX idx_order (display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='样式分组表';

-- ============================================================
-- 表2: 样式配置项表 (style_config_item)
-- ============================================================
CREATE TABLE IF NOT EXISTS style_config_item (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '配置项ID',
  group_code VARCHAR(50) NOT NULL COMMENT '所属分组编码',
  item_code VARCHAR(50) NOT NULL COMMENT '配置项编码（如：primaryColor, fontSize）',
  item_name VARCHAR(100) NOT NULL COMMENT '配置项名称',
  value_type VARCHAR(20) NOT NULL COMMENT '值类型（color/font-size/spacing等）',
  default_value VARCHAR(200) COMMENT '默认值',
  css_var_name VARCHAR(100) COMMENT 'CSS变量名（如：--el-color-primary）',
  input_type VARCHAR(20) DEFAULT 'color-picker' COMMENT '输入控件类型',
  value_options VARCHAR(1000) COMMENT '可选值列表（JSON）',
  is_required TINYINT DEFAULT 0 COMMENT '是否必填',
  display_order INT DEFAULT 0 COMMENT '显示顺序',
  description VARCHAR(500) COMMENT '配置项说明',
  created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  is_deleted TINYINT DEFAULT 0,
  UNIQUE KEY uk_group_item (group_code, item_code),
  INDEX idx_group (group_code),
  INDEX idx_item (item_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='样式配置项表';

-- ============================================================
-- 表3: 样式配置值表 (style_config_value)
-- ============================================================
CREATE TABLE IF NOT EXISTS style_config_value (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '配置值ID',
  group_code VARCHAR(50) NOT NULL COMMENT '分组编码',
  item_code VARCHAR(50) NOT NULL COMMENT '配置项编码',
  config_value VARCHAR(500) COMMENT '配置值',
  version INT DEFAULT 1 COMMENT '版本号',
  is_active TINYINT DEFAULT 1 COMMENT '是否激活',
  created_by VARCHAR(50) COMMENT '创建人',
  created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_by VARCHAR(50) COMMENT '更新人',
  updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  is_deleted TINYINT DEFAULT 0,
  UNIQUE KEY uk_group_item_ver (group_code, item_code, version),
  KEY idx_group_item (group_code, item_code),
  KEY idx_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='样式配置值表';

-- ============================================================
-- 初始化分组数据 (22个预定义分组)
-- ============================================================

-- 全局级分组 (4个)
INSERT INTO style_config_group (group_code, group_name, group_category, display_order, description) VALUES
('brand', '品牌主题', 'global', 1, '系统主色调、成功色、警告色、危险色、信息色等品牌颜色'),
('typography', '排版系统', 'global', 2, '字体族、标题字号、正文字号、小字号等排版相关配置'),
('spacing', '间距系统', 'global', 3, '极小间距、小间距、中间距、大间距、超大间距等间距规范'),
('borderRadius', '圆角系统', 'global', 4, '小圆角、中圆角、大圆角、圆形等圆角规范');

-- 组件级分组 (18个)
INSERT INTO style_config_group (group_code, group_name, group_category, display_order, description) VALUES
('menu', '导航菜单', 'component', 5, '侧边栏菜单、顶部导航菜单的样式配置'),
('header', '顶部导航栏', 'component', 6, '顶部导航栏背景、高度、文字样式等'),
('sidebar', '侧边栏', 'component', 7, '侧边栏背景、宽度、折叠样式等'),
('button', '按钮', 'component', 8, '按钮尺寸、圆角、边框等样式'),
('table', '表格', 'component', 9, '表头背景、边框、行高、斑马纹等'),
('form', '表单', 'component', 10, '表单标签、输入框间距等'),
('input', '输入框', 'component', 11, '输入框边框、圆角、高度、背景色等'),
('card', '卡片', 'component', 12, '卡片背景、边框、圆角、阴影等'),
('dialog', '对话框', 'component', 13, '对话框圆角、遮罩层透明度等'),
('tabs', '标签页', 'component', 14, '标签页边框、激活状态样式等'),
('pagination', '分页', 'component', 15, '分页按钮样式、激活状态等'),
('select', '下拉选择', 'component', 16, '下拉框边框、选项样式等'),
('switch', '开关', 'component', 17, '开关尺寸、颜色等'),
('radioCheckbox', '单选/复选', 'component', 18, '单选框、复选框的尺寸、颜色等'),
('link', '文字链接', 'component', 19, '链接颜色、悬停状态等'),
('alert', '提示信息', 'component', 20, '提示框边框、图标大小等'),
('badge', '徽章', 'component', 21, '徽章背景、尺寸、圆角等'),
('empty', '空状态', 'component', 22, '空状态图标大小、文字颜色等');

-- ============================================================
-- 初始化配置项数据 (40+配置项)
-- ============================================================

-- 1. 品牌主题分组 (5项)
INSERT INTO style_config_item (group_code, item_code, item_name, value_type, default_value, css_var_name, input_type, is_required, display_order, description) VALUES
('brand', 'primaryColor', '主色', 'color', '#409EFF', '--el-color-primary', 'color-picker', 1, 1, '系统主色调，用于按钮、链接、激活状态等'),
('brand', 'successColor', '成功色', 'color', '#67C23A', '--el-color-success', 'color-picker', 1, 2, '成功状态颜色，用于成功提示、成功按钮等'),
('brand', 'warningColor', '警告色', 'color', '#E6A23C', '--el-color-warning', 'color-picker', 1, 3, '警告状态颜色，用于警告提示、警告按钮等'),
('brand', 'dangerColor', '危险色', 'color', '#F56C6C', '--el-color-danger', 'color-picker', 1, 4, '危险状态颜色，用于删除按钮、错误提示等'),
('brand', 'infoColor', '信息色', 'color', '#909399', '--el-color-info', 'color-picker', 1, 5, '信息状态颜色，用于中性提示、禁用状态等');

-- 2. 排版系统分组 (8项)
INSERT INTO style_config_item (group_code, item_code, item_name, value_type, default_value, css_var_name, input_type, is_required, display_order, description) VALUES
('typography', 'fontFamily', '字体族', 'font-family', '"Helvetica Neue", Helvetica, "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", "微软雅黑", Arial, sans-serif', '--el-font-family', 'text', 1, 1, '系统默认字体族'),
('typography', 'fontSizeH1', 'H1字号', 'font-size', '32px', '--el-font-size-h1', 'text', 0, 2, '一级标题字号'),
('typography', 'fontSizeH2', 'H2字号', 'font-size', '28px', '--el-font-size-h2', 'text', 0, 3, '二级标题字号'),
('typography', 'fontSizeH3', 'H3字号', 'font-size', '24px', '--el-font-size-h3', 'text', 0, 4, '三级标题字号'),
('typography', 'fontSizeBase', '正文字号', 'font-size', '14px', '--el-font-size-base', 'text', 1, 5, '正文默认字号'),
('typography', 'fontSizeSmall', '小字号', 'font-size', '12px', '--el-font-size-small', 'text', 1, 6, '小号文字字号'),
('typography', 'fontSizeExtraSmall', '极小字号', 'font-size', '10px', '--el-font-size-extra-small', 'text', 0, 7, '极小号文字字号'),
('typography', 'lineHeight', '行高', 'line-height', '1.5', '--el-line-height', 'text', 0, 8, '正文默认行高');

-- 3. 间距系统分组 (5项)
INSERT INTO style_config_item (group_code, item_code, item_name, value_type, default_value, css_var_name, input_type, is_required, display_order, description) VALUES
('spacing', 'spacingXs', '极小间距', 'spacing', '4px', '--el-spacing-xs', 'text', 0, 1, '极小间距，用于紧密排列的元素'),
('spacing', 'spacingSm', '小间距', 'spacing', '8px', '--el-spacing-sm', 'text', 0, 2, '小间距，用于相关元素之间'),
('spacing', 'spacingMd', '中间距', 'spacing', '16px', '--el-spacing-md', 'text', 1, 3, '中间距，用于一般间距'),
('spacing', 'spacingLg', '大间距', 'spacing', '24px', '--el-spacing-lg', 'text', 0, 4, '大间距，用于分组元素'),
('spacing', 'spacingXl', '超大间距', 'spacing', '32px', '--el-spacing-xl', 'text', 0, 5, '超大间距，用于主要分区');

-- 4. 圆角系统分组 (4项)
INSERT INTO style_config_item (group_code, item_code, item_name, value_type, default_value, css_var_name, input_type, is_required, display_order, description) VALUES
('borderRadius', 'radiusSm', '小圆角', 'border-radius', '2px', '--el-border-radius-sm', 'text', 0, 1, '小圆角，用于标签、徽章等小元素'),
('borderRadius', 'radiusBase', '中圆角', 'border-radius', '4px', '--el-border-radius-base', 'text', 1, 2, '中圆角，用于输入框、按钮等标准元素'),
('borderRadius', 'radiusLg', '大圆角', 'border-radius', '8px', '--el-border-radius-lg', 'text', 0, 3, '大圆角，用于卡片、对话框等大元素'),
('borderRadius', 'radiusCircle', '圆形', 'border-radius', '50%', '--el-border-radius-circle', 'text', 0, 4, '圆形，用于头像、图标按钮');

-- 5. 导航菜单分组 (6项)
INSERT INTO style_config_item (group_code, item_code, item_name, value_type, default_value, css_var_name, input_type, is_required, display_order, description) VALUES
('menu', 'menuBgColor', '菜单背景色', 'color', '#ffffff', '--el-menu-bg-color', 'color-picker', 1, 1, '菜单背景颜色'),
('menu', 'menuTextColor', '菜单文字色', 'color', '#303133', '--el-menu-text-color', 'color-picker', 1, 2, '菜单文字颜色'),
('menu', 'menuActiveColor', '菜单激活色', 'color', '#409EFF', '--el-menu-active-color', 'color-picker', 1, 3, '菜单激活状态文字颜色'),
('menu', 'menuHoverBg', '菜单悬停背景', 'color', '#ecf5ff', '--el-menu-hover-bg-color', 'color-picker', 0, 4, '菜单悬停时背景颜色'),
('menu', 'menuItemHeight', '菜单项高度', 'size', '56px', '--el-menu-item-height', 'text', 0, 5, '菜单项高度'),
('menu', 'menuHorizontalHeight', '水平菜单高度', 'size', '60px', '--el-menu-horizontal-height', 'text', 0, 6, '水平菜单高度');

-- 6. 顶部导航栏分组 (4项)
INSERT INTO style_config_item (group_code, item_code, item_name, value_type, default_value, css_var_name, input_type, is_required, display_order, description) VALUES
('header', 'headerHeight', '顶部导航高度', 'size', '60px', '--header-height', 'text', 1, 1, '顶部导航栏高度'),
('header', 'headerBgColor', '顶部导航背景', 'color', '#ffffff', '--header-bg-color', 'color-picker', 1, 2, '顶部导航栏背景颜色'),
('header', 'headerTextColor', '顶部导航文字', 'color', '#303133', '--header-text-color', 'color-picker', 1, 3, '顶部导航栏文字颜色'),
('header', 'headerBorderColor', '顶部导航边框', 'color', '#dcdfe6', '--header-border-color', 'color-picker', 0, 4, '顶部导航栏底部边框颜色');

-- 7. 侧边栏分组 (5项)
INSERT INTO style_config_item (group_code, item_code, item_name, value_type, default_value, css_var_name, input_type, is_required, display_order, description) VALUES
('sidebar', 'sidebarWidth', '侧边栏宽度', 'size', '240px', '--sidebar-width', 'text', 1, 1, '侧边栏展开时宽度'),
('sidebar', 'sidebarCollapsedWidth', '侧边栏折叠宽度', 'size', '64px', '--sidebar-collapsed-width', 'text', 0, 2, '侧边栏折叠时宽度'),
('sidebar', 'sidebarBgColor', '侧边栏背景', 'color', '#304156', '--sidebar-bg-color', 'color-picker', 1, 3, '侧边栏背景颜色'),
('sidebar', 'sidebarTextColor', '侧边栏文字', 'color', '#bfcbd9', '--sidebar-text-color', 'color-picker', 1, 4, '侧边栏文字颜色'),
('sidebar', 'sidebarActiveBg', '侧边栏激活背景', 'color', '#409EFF', '--sidebar-active-bg', 'color-picker', 0, 5, '侧边栏菜单激活背景');

-- 8. 按钮分组 (6项)
INSERT INTO style_config_item (group_code, item_code, item_name, value_type, default_value, css_var_name, input_type, is_required, display_order, description) VALUES
('button', 'buttonMinWidth', '按钮最小宽度', 'size', '80px', '--el-button-min-width', 'text', 0, 1, '按钮最小宽度'),
('button', 'buttonHeightLarge', '大按钮高度', 'size', '40px', '--el-button-height-large', 'text', 0, 2, '大号按钮高度'),
('button', 'buttonHeightDefault', '默认按钮高度', 'size', '32px', '--el-button-height-default', 'text', 1, 3, '默认按钮高度'),
('button', 'buttonHeightSmall', '小按钮高度', 'size', '24px', '--el-button-height-small', 'text', 0, 4, '小号按钮高度'),
('button', 'buttonBorderRadius', '按钮圆角', 'border-radius', '4px', '--el-button-border-radius', 'text', 0, 5, '按钮圆角大小'),
('button', 'buttonFontWeight', '按钮字重', 'font-weight', '500', '--el-button-font-weight', 'text', 0, 6, '按钮文字粗细');

-- 9. 表格分组 (7项)
INSERT INTO style_config_item (group_code, item_code, item_name, value_type, default_value, css_var_name, input_type, is_required, display_order, description) VALUES
('table', 'tableBorderColor', '表格边框色', 'color', '#EBEEF5', '--el-table-border-color', 'color-picker', 1, 1, '表格边框颜色'),
('table', 'tableHeaderBgColor', '表头背景色', 'color', '#F5F7FA', '--el-table-header-bg-color', 'color-picker', 1, 2, '表头背景颜色'),
('table', 'tableRowHoverBg', '行悬停背景', 'color', '#F5F7FA', '--el-table-row-hover-bg', 'color-picker', 0, 3, '表格行悬停时背景颜色'),
('table', 'tableCurrentRowBg', '当前行背景', 'color', '#ecf5ff', '--el-table-current-row-bg', 'color-picker', 0, 4, '当前选中行背景颜色'),
('table', 'tableTextColor', '表格文字色', 'color', '#606266', '--el-table-text-color', 'color-picker', 1, 5, '表格文字颜色'),
('table', 'tableHeaderTextColor', '表头文字色', 'color', '#909399', '--el-table-header-text-color', 'color-picker', 1, 6, '表头文字颜色'),
('table', 'tableFontSize', '表格字号', 'font-size', '14px', '--el-table-font-size', 'text', 0, 7, '表格文字大小');

-- 10. 表单分组 (3项)
INSERT INTO style_config_item (group_code, item_code, item_name, value_type, default_value, css_var_name, input_type, is_required, display_order, description) VALUES
('form', 'formLabelFontWeight', '表单标签字重', 'font-weight', '500', '--el-form-label-font-weight', 'text', 0, 1, '表单标签文字粗细'),
('form', 'formLabelFontSize', '表单标签字号', 'font-size', '14px', '--el-form-label-font-size', 'text', 0, 2, '表单标签文字大小'),
('form', 'formItemMarginBottom', '表单项下边距', 'spacing', '22px', '--el-form-item-margin-bottom', 'text', 0, 3, '表单项之间的间距');

-- 11. 输入框分组 (6项)
INSERT INTO style_config_item (group_code, item_code, item_name, value_type, default_value, css_var_name, input_type, is_required, display_order, description) VALUES
('input', 'inputHeight', '输入框高度', 'size', '32px', '--el-input-height', 'text', 1, 1, '默认输入框高度'),
('input', 'inputHeightLarge', '大输入框高度', 'size', '40px', '--el-input-height-large', 'text', 0, 2, '大号输入框高度'),
('input', 'inputHeightSmall', '小输入框高度', 'size', '24px', '--el-input-height-small', 'text', 0, 3, '小号输入框高度'),
('input', 'inputBorderRadius', '输入框圆角', 'border-radius', '4px', '--el-input-border-radius', 'text', 0, 4, '输入框圆角大小'),
('input', 'inputBorderColor', '输入框边框色', 'color', '#DCDFE6', '--el-input-border-color', 'color-picker', 1, 5, '输入框边框颜色'),
('input', 'inputBgColor', '输入框背景色', 'color', '#ffffff', '--el-input-bg-color', 'color-picker', 0, 6, '输入框背景颜色');

-- 12. 卡片分组 (5项)
INSERT INTO style_config_item (group_code, item_code, item_name, value_type, default_value, css_var_name, input_type, is_required, display_order, description) VALUES
('card', 'cardBorderRadius', '卡片圆角', 'border-radius', '8px', '--el-card-border-radius', 'text', 0, 1, '卡片圆角大小'),
('card', 'cardBgColor', '卡片背景色', 'color', '#ffffff', '--el-card-bg-color', 'color-picker', 1, 2, '卡片背景颜色'),
('card', 'cardPadding', '卡片内边距', 'spacing', '20px', '--el-card-padding', 'text', 0, 3, '卡片内容内边距'),
('card', 'cardBorder', '卡片边框', 'border', '1px solid #EBEEF5', '--el-card-border', 'text', 0, 4, '卡片边框样式'),
('card', 'cardShadow', '卡片阴影', 'box-shadow', '0 2px 12px 0 rgba(0,0,0,0.1)', '--el-card-shadow', 'text', 0, 5, '卡片阴影样式');

-- 13. 对话框分组 (4项)
INSERT INTO style_config_item (group_code, item_code, item_name, value_type, default_value, css_var_name, input_type, is_required, display_order, description) VALUES
('dialog', 'dialogBorderRadius', '对话框圆角', 'border-radius', '8px', '--el-dialog-border-radius', 'text', 0, 1, '对话框圆角大小'),
('dialog', 'dialogMarginTop', '对话框顶部边距', 'spacing', '15vh', '--el-dialog-margin-top', 'text', 0, 2, '对话框距离顶部距离'),
('dialog', 'dialogBgColor', '对话框背景色', 'color', '#ffffff', '--el-dialog-bg-color', 'color-picker', 1, 3, '对话框背景颜色'),
('dialog', 'overlayOpacity', '遮罩层透明度', 'opacity', '0.5', '--el-overlay-opacity', 'text', 0, 4, '遮罩层透明度（0-1）');

-- 14. 标签页分组 (4项)
INSERT INTO style_config_item (group_code, item_code, item_name, value_type, default_value, css_var_name, input_type, is_required, display_order, description) VALUES
('tabs', 'tabsBorderColor', '标签页边框色', 'color', '#E4E7ED', '--el-tabs-border-color', 'color-picker', 1, 1, '标签页边框颜色'),
('tabs', 'tabsActiveColor', '标签页激活色', 'color', '#409EFF', '--el-color-primary', 'color-picker', 1, 2, '标签页激活状态文字颜色'),
('tabs', 'tabsHoverBg', '标签页悬停背景', 'color', '#F5F7FA', '--el-tabs-hover-bg', 'color-picker', 0, 3, '标签页悬停时背景颜色'),
('tabs', 'tabsItemPadding', '标签页内边距', 'spacing', '12px 20px', '--el-tabs-item-padding', 'text', 0, 4, '标签页项内边距');

-- 15. 分页分组 (3项)
INSERT INTO style_config_item (group_code, item_code, item_name, value_type, default_value, css_var_name, input_type, is_required, display_order, description) VALUES
('pagination', 'paginationButtonBgColor', '分页按钮背景', 'color', '#ffffff', '--el-pagination-button-bg-color', 'color-picker', 1, 1, '分页按钮背景颜色'),
('pagination', 'paginationButtonColor', '分页按钮文字', 'color', '#606266', '--el-pagination-button-color', 'color-picker', 1, 2, '分页按钮文字颜色'),
('pagination', 'paginationBorderRadius', '分页按钮圆角', 'border-radius', '2px', '--el-pagination-border-radius', 'text', 0, 3, '分页按钮圆角大小');

-- 16. 下拉选择分组 (4项)
INSERT INTO style_config_item (group_code, item_code, item_name, value_type, default_value, css_var_name, input_type, is_required, display_order, description) VALUES
('select', 'selectBorderColor', '下拉框边框色', 'color', '#DCDFE6', '--el-border-color', 'color-picker', 1, 1, '下拉框边框颜色'),
('select', 'selectBgColor', '下拉框背景色', 'color', '#ffffff', '--el-fill-color-blank', 'color-picker', 0, 2, '下拉框背景颜色'),
('select', 'selectOptionHoverBg', '选项悬停背景', 'color', '#F5F7FA', '--el-select-option-hover-bg', 'color-picker', 0, 3, '下拉选项悬停背景'),
('select', 'selectOptionSelectedBg', '选项选中背景', 'color', '#ECF5FF', '--el-select-option-selected-bg', 'color-picker', 0, 4, '下拉选项选中背景');

-- 17. 开关分组 (3项)
INSERT INTO style_config_item (group_code, item_code, item_name, value_type, default_value, css_var_name, input_type, is_required, display_order, description) VALUES
('switch', 'switchOnColor', '开关开启色', 'color', '#409EFF', '--el-switch-on-color', 'color-picker', 1, 1, '开关开启时颜色'),
('switch', 'switchOffColor', '开关关闭色', 'color', '#DCDFE6', '--el-switch-off-color', 'color-picker', 1, 2, '开关关闭时颜色'),
('switch', 'switchSize', '开关尺寸', 'size', 'medium', '--el-switch-size', 'select', 0, 3, '开关尺寸（small/medium/large）');

-- 18. 单选/复选分组 (4项)
INSERT INTO style_config_item (group_code, item_code, item_name, value_type, default_value, css_var_name, input_type, is_required, display_order, description) VALUES
('radioCheckbox', 'radioCheckedColor', '单选选中色', 'color', '#409EFF', '--el-radio-checked-bg-color', 'color-picker', 1, 1, '单选框选中时颜色'),
('radioCheckbox', 'checkboxCheckedColor', '复选选中色', 'color', '#409EFF', '--el-checkbox-checked-bg-color', 'color-picker', 1, 2, '复选框选中时颜色'),
('radioCheckbox', 'radioCheckboxSize', '单选/复选尺寸', 'size', '14px', '--el-radio-checkbox-size', 'text', 0, 3, '单选框、复选框尺寸'),
('radioCheckbox', 'radioCheckboxBorderRadius', '单选/复选圆角', 'border-radius', '2px', '--el-radio-checkbox-border-radius', 'text', 0, 4, '复选框圆角大小');

-- 19. 文字链接分组 (3项)
INSERT INTO style_config_item (group_code, item_code, item_name, value_type, default_value, css_var_name, input_type, is_required, display_order, description) VALUES
('link', 'linkFontColor', '链接颜色', 'color', '#409EFF', '--el-link-font-color', 'color-picker', 1, 1, '链接默认颜色'),
('link', 'linkHoverColor', '链接悬停色', 'color', '#66b1ff', '--el-link-hover-font-color', 'color-picker', 1, 2, '链接悬停时颜色'),
('link', 'linkActiveColor', '链接激活色', 'color', '#3a8ee6', '--el-link-active-font-color', 'color-picker', 0, 3, '链接激活时颜色');

-- 20. 提示信息分组 (5项)
INSERT INTO style_config_item (group_code, item_code, item_name, value_type, default_value, css_var_name, input_type, is_required, display_order, description) VALUES
('alert', 'alertSuccessBg', '成功提示背景', 'color', '#f0f9eb', '--el-color-success-light-9', 'color-picker', 0, 1, '成功提示框背景色'),
('alert', 'alertWarningBg', '警告提示背景', 'color', '#fdf6ec', '--el-color-warning-light-9', 'color-picker', 0, 2, '警告提示框背景色'),
('alert', 'alertDangerBg', '危险提示背景', 'color', '#fef0f0', '--el-color-danger-light-9', 'color-picker', 0, 3, '危险提示框背景色'),
('alert', 'alertInfoBg', '信息提示背景', 'color', '#f4f4f5', '--el-color-info-light-9', 'color-picker', 0, 4, '信息提示框背景色'),
('alert', 'alertPadding', '提示框内边距', 'spacing', '12px 16px', '--el-alert-padding', 'text', 0, 5, '提示框内边距');

-- 21. 徽章分组 (4项)
INSERT INTO style_config_item (group_code, item_code, item_name, value_type, default_value, css_var_name, input_type, is_required, display_order, description) VALUES
('badge', 'badgeBgColor', '徽章背景色', 'color', '#F56C6C', '--el-badge-bg-color', 'color-picker', 1, 1, '徽章默认背景色'),
('badge', 'badgeTextColor', '徽章文字色', 'color', '#ffffff', '--el-badge-text-color', 'color-picker', 1, 2, '徽章文字颜色'),
('badge', 'badgeSize', '徽章尺寸', 'size', 'small', '--el-badge-size', 'select', 0, 3, '徽章尺寸（small/medium/large）'),
('badge', 'badgeBorderRadius', '徽章圆角', 'border-radius', '10px', '--el-badge-border-radius', 'text', 0, 4, '徽章圆角大小');

-- 22. 空状态分组 (3项)
INSERT INTO style_config_item (group_code, item_code, item_name, value_type, default_value, css_var_name, input_type, is_required, display_order, description) VALUES
('empty', 'emptyIconSize', '空状态图标大小', 'size', '80px', '--el-empty-icon-size', 'text', 0, 1, '空状态图标尺寸'),
('empty', 'emptyTextColor', '空状态文字色', 'color', '#909399', '--el-empty-text-color', 'color-picker', 1, 2, '空状态文字颜色'),
('empty', 'emptyDescTextColor', '空状态描述文字色', 'color', '#A8ABB2', '--el-empty-desc-text-color', 'color-picker', 0, 3, '空状态描述文字颜色');

-- ============================================================
-- 初始化配置值数据 (使用默认值)
-- ============================================================
INSERT INTO style_config_value (group_code, item_code, config_value, version, is_active, created_by)
SELECT
    group_code,
    item_code,
    default_value,
    1 as version,
    1 as is_active,
    'SYSTEM' as created_by
FROM style_config_item
WHERE is_deleted = 0;

-- ============================================================
-- 验证数据
-- ============================================================
-- 查看分组数量
SELECT '=== 分组统计 ===' as '';
SELECT group_category as '分组类型', COUNT(*) as '数量'
FROM style_config_group
WHERE is_deleted = 0
GROUP BY group_category;

-- 查看配置项数量
SELECT '=== 配置项统计 ===' as '';
SELECT group_code as '分组编码', COUNT(*) as '配置项数量'
FROM style_config_item
WHERE is_deleted = 0
GROUP BY group_code
ORDER BY group_code;

-- 查看配置值数量
SELECT '=== 配置值统计 ===' as '';
SELECT COUNT(*) as '总配置值数量'
FROM style_config_value
WHERE is_deleted = 0 AND is_active = 1;

-- ============================================================
-- 完成
-- ============================================================
SELECT '✅ 全局样式配置系统数据库初始化完成！' as '';
SELECT CONCAT('- 22个样式分组已创建') as '';
SELECT CONCAT('- 40+配置项已创建') as '';
SELECT CONCAT('- 配置值已使用默认值初始化') as '';
