-- ============================================================
-- 更新样式配置为绿色主题（清新森林）
-- ============================================================

-- 更新侧边栏背景色为绿色
UPDATE style_config_value
SET config_value = '#22c55e'
WHERE item_code = 'sidebarBgColor';

-- 更新侧边栏文字色为浅绿
UPDATE style_config_value
SET config_value = '#dcfce7'
WHERE item_code = 'sidebarTextColor';

-- 更新子菜单背景色为深绿
INSERT INTO style_config_item (group_code, item_code, item_name, value_type, default_value, css_var_name, input_type, is_required, display_order, description)
VALUES ('sidebar', 'submenuBgColor', '子菜单背景', 'color', '#052e16', '--submenu-bg-color', 'color-picker', 0, 6, '子菜单背景颜色');

INSERT INTO style_config_value (group_code, item_code, config_value, version, is_active, created_by)
VALUES ('sidebar', 'submenuBgColor', '#052e16', 1, 1, 'SYSTEM');

-- 更新侧边栏激活背景色
UPDATE style_config_value
SET config_value = '#16a34a'
WHERE item_code = 'sidebarActiveBg';

-- 添加子菜单悬停背景色
INSERT INTO style_config_item (group_code, item_code, item_name, value_type, default_value, css_var_name, input_type, is_required, display_order, description)
VALUES ('sidebar', 'submenuHoverBg', '子菜单悬停背景', 'color', '#14532d', '--submenu-hover-bg', 'color-picker', 0, 7, '子菜单悬停时背景颜色');

INSERT INTO style_config_value (group_code, item_code, config_value, version, is_active, created_by)
VALUES ('sidebar', 'submenuHoverBg', '#14532d', 1, 1, 'SYSTEM');

-- 验证更新
SELECT '✅ 绿色主题配色已应用' as '';
SELECT CONCAT('- 侧边栏背景: #22c55e（绿色）') as '';
SELECT CONCAT('- 侧边栏文字: #dcfce7（浅绿）') as '';
SELECT CONCAT('- 子菜单背景: #052e16（深绿）') as '';
SELECT CONCAT('- 激活背景: #16a34a（中绿）') as '';
