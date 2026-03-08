-- 添加完整的字体、字号、间距配置项
USE ads;

-- 1. 添加"按钮布局"分组
INSERT INTO style_config_group (group_code, group_name, group_category, display_order, description, is_active, created_time, updated_time, is_deleted)
VALUES ('buttonLayout', '按钮布局', 'component', 23, '按钮尺寸、间距、自适应布局配置', 1, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE description = '按钮尺寸、间距、自适应布局配置';

-- 2. 添加按钮布局配置项
INSERT INTO style_config_item (group_code, item_code, item_name, value_type, default_value, css_var_name, input_type, is_required, display_order, description, created_time, updated_time, is_deleted)
VALUES
('buttonLayout', 'buttonMinWidth', '按钮最小宽度', 'size', '80px', '--button-min-width', 'text', 0, 1, '按钮最小宽度，防止文字换行', NOW(), NOW(), 0),
('buttonLayout', 'buttonPaddingH', '按钮左右内边距', 'size', '16px', '--button-padding-horizontal', 'text', 0, 2, '按钮左右内边距', NOW(), NOW(), 0),
('buttonLayout', 'buttonPaddingV', '按钮上下内边距', 'size', '8px', '--button-padding-vertical', 'text', 0, 3, '按钮上下内边距', NOW(), NOW(), 0),
('buttonLayout', 'buttonGap', '按钮间距', 'size', '12px', '--button-gap', 'text', 0, 4, '按钮之间的间距', NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE default_value = VALUES(default_value);

-- 3. 添加侧边栏激活文字颜色
INSERT INTO style_config_item (group_code, item_code, item_name, value_type, default_value, css_var_name, input_type, is_required, display_order, description, created_time, updated_time, is_deleted)
VALUES ('sidebar', 'sidebarActiveTextColor', '激活菜单文字色', 'color', '#ffffff', '--sidebar-active-text-color', 'color-picker', 0, 8, '菜单激活时的文字颜色', NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE default_value = VALUES(default_value);

-- 4. 添加顶部导航配置项
INSERT INTO style_config_item (group_code, item_code, item_name, value_type, default_value, css_var_name, input_type, is_required, display_order, description, created_time, updated_time, is_deleted)
VALUES
('header', 'headerIconSize', '顶部图标大小', 'size', '20px', '--header-icon-size', 'text', 0, 5, '顶部导航栏图标大小', NOW(), NOW(), 0),
('header', 'headerTitleSize', '顶部标题字号', 'font-size', '18px', '--header-title-size', 'text', 0, 6, '顶部导航栏标题字号', NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE default_value = VALUES(default_value);

-- 5. 初始化配置值
INSERT INTO style_config_value (group_code, item_code, config_value, version, is_active, created_by, created_time, updated_time, is_deleted)
VALUES
('buttonLayout', 'buttonMinWidth', '80px', 1, 1, 'SYSTEM', NOW(), NOW(), 0),
('buttonLayout', 'buttonPaddingH', '16px', 1, 1, 'SYSTEM', NOW(), NOW(), 0),
('buttonLayout', 'buttonPaddingV', '8px', 1, 1, 'SYSTEM', NOW(), NOW(), 0),
('buttonLayout', 'buttonGap', '12px', 1, 1, 'SYSTEM', NOW(), NOW(), 0),
('sidebar', 'sidebarActiveTextColor', '#ffffff', 1, 1, 'SYSTEM', NOW(), NOW(), 0),
('header', 'headerIconSize', '20px', 1, 1, 'SYSTEM', NOW(), NOW(), 0),
('header', 'headerTitleSize', '18px', 1, 1, 'SYSTEM', NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE config_value = VALUES(config_value);

-- 6. 更新现有侧边栏配置，确保使用绿色主题
UPDATE style_config_value
SET config_value = '#22c55e'
WHERE item_code = 'sidebarBgColor';

UPDATE style_config_value
SET config_value = '#dcfce7'
WHERE item_code = 'sidebarTextColor';

UPDATE style_config_value
SET config_value = '#052e16'
WHERE item_code = 'submenuBgColor';

UPDATE style_config_value
SET config_value = '#14532d'
WHERE item_code = 'submenuHoverBg';

UPDATE style_config_value
SET config_value = '#16a34a'
WHERE item_code = 'sidebarActiveBg';

-- 验证
SELECT '✅ 字体、字号、按钮布局配置已添加' as '';
SELECT * FROM style_config_item WHERE group_code IN ('buttonLayout', 'header') ORDER BY display_order;
