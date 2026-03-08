-- 添加通用背景色配置项
USE ads;

-- 1. 添加"通用样式"分组
INSERT INTO style_config_group (group_code, group_name, group_category, display_order, description, is_active, created_time, updated_time, is_deleted)
VALUES ('common', '通用样式', 'global', 0, '通用背景色、边框色等全局样式', 1, NOW(), NOW(), 0);

-- 2. 添加通用背景色配置项
INSERT INTO style_config_item (group_code, item_code, item_name, value_type, default_value, css_var_name, input_type, is_required, display_order, description, created_time, updated_time, is_deleted)
VALUES
('common', 'bgPage', '页面背景色', 'color', '#f0f2f5', '--bg-page', 'color-picker', 1, 1, '页面整体背景色', NOW(), NOW(), 0),
('common', 'bgCard', '卡片背景色', 'color', '#ffffff', '--bg-card', 'color-picker', 1, 2, '卡片、面板背景色', NOW(), NOW(), 0),
('common', 'bgLight', '浅色背景', 'color', '#f5f7fa', '--bg-light', 'color-picker', 0, 3, '浅色区域背景（表格表头、工具栏等）', NOW(), NOW(), 0),
('common', 'bgLighter', '更浅背景', 'color', '#fafafa', '--bg-lighter', 'color-picker', 0, 4, '更浅的背景色（悬停、选中行等）', NOW(), NOW(), 0),
('common', 'bgPrimaryLight', '主色浅背景', 'color', '#ecf5ff', '--bg-primary-light', 'color-picker', 0, 5, '主色调的浅色背景（用于强调、高亮）', NOW(), NOW(), 0),
('common', 'bgInfoLight', '信息色浅背景', 'color', '#f0f9ff', '--bg-info-light', 'color-picker', 0, 6, '信息色的浅色背景', NOW(), NOW(), 0);

-- 3. 初始化配置值
INSERT INTO style_config_value (group_code, item_code, config_value, version, is_active, created_by, created_time, updated_time, is_deleted)
VALUES
('common', 'bgPage', '#f0f2f5', 1, 1, 'SYSTEM', NOW(), NOW(), 0),
('common', 'bgCard', '#ffffff', 1, 1, 'SYSTEM', NOW(), NOW(), 0),
('common', 'bgLight', '#f5f7fa', 1, 1, 'SYSTEM', NOW(), NOW(), 0),
('common', 'bgLighter', '#fafafa', 1, 1, 'SYSTEM', NOW(), NOW(), 0),
('common', 'bgPrimaryLight', '#ecf5ff', 1, 1, 'SYSTEM', NOW(), NOW(), 0),
('common', 'bgInfoLight', '#f0f9ff', 1, 1, 'SYSTEM', NOW(), NOW(), 0);

-- 4. 添加顶部导航栏配置（黑色背景）
INSERT INTO style_config_item (group_code, item_code, item_name, value_type, default_value, css_var_name, input_type, is_required, display_order, description, created_time, updated_time, is_deleted)
VALUES ('header', 'headerBgColor', '顶部导航背景', 'color', '#001529', '--header-bg-color', 'color-picker', 1, 2, '顶部导航栏背景颜色', NOW(), NOW(), 0);

INSERT INTO style_config_value (group_code, item_code, config_value, version, is_active, created_by, created_time, updated_time, is_deleted)
VALUES ('header', 'headerBgColor', '#001529', 1, 1, 'SYSTEM', NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE config_value = '#001529';

-- 验证
SELECT '✅ 通用背景色配置已添加' as '';
SELECT * FROM style_config_item WHERE group_code = 'common';
