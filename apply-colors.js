/**
 * 一键应用现代化配色
 *
 * 在浏览器Console中执行此脚本，立即应用新配色
 */

(function applyModernColorScheme() {
  console.log('🎨 开始应用现代化配色方案...');

  const modernColors = {
    // 品牌色
    '--el-color-primary': '#6366f1',
    '--el-color-primary-light-3': '#818cf8',
    '--el-color-primary-light-5': '#a5b4fc',
    '--el-color-primary-light-7': '#c7d2fe',
    '--el-color-primary-light-8': '#dbeafe',
    '--el-color-primary-light-9': '#e0e7ff',
    '--el-color-primary-dark-2': '#4f46e5',

    '--el-color-success': '#10b981',
    '--el-color-success-light-3': '#34d399',
    '--el-color-success-light-5': '#6ee7b7',
    '--el-color-success-light-7': '#a7f3d0',
    '--el-color-success-light-8': '#bbf7d0',
    '--el-color-success-light-9': '#d1fae5',
    '--el-color-success-dark-2': '#059669',

    '--el-color-warning': '#f59e0b',
    '--el-color-warning-light-3': '#fbbf24',
    '--el-color-warning-light-5': '#fcd34d',
    '--el-color-warning-light-7': '#fef3c7',
    '--el-color-warning-light-8': '#fef9c3',
    '--el-color-warning-light-9': '#fffbeb',
    '--el-color-warning-dark-2': '#d97706',

    '--el-color-danger': '#ef4444',
    '--el-color-danger-light-3': '#f87171',
    '--el-color-danger-light-5': '#fca5a5',
    '--el-color-danger-light-7': '#fecaca',
    '--el-color-danger-light-8': '#fee2e2',
    '--el-color-danger-light-9': '#fef2f2',
    '--el-color-danger-dark-2': '#dc2626',

    '--el-color-info': '#64748b',
    '--el-color-info-light-3': '#94a3b8',
    '--el-color-info-light-5': '#cbd5e1',
    '--el-color-info-light-7': '#e2e8f0',
    '--el-color-info-light-8': '#e9ecef',
    '--el-color-info-light-9': '#f1f5f9',
    '--el-color-info-dark-2': '#475569',

    // 按钮圆角
    '--el-button-border-radius': '8px',
    '--el-border-radius-base': '4px',
    '--el-border-radius-small': '2px',
    '--el-border-radius-large': '12px',

    // 卡片样式
    '--el-card-border-radius': '12px',
    '--el-card-shadow': '0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06)',

    // 表格样式
    '--el-table-header-bg-color': '#f8fafc',
    '--el-table-row-hover-bg': '#f1f5f9',
    '--el-table-current-row-bg': '#e0e7ff',

    // 输入框样式
    '--el-input-border-color': '#d1d5db',
    '--el-input-border-radius': '8px',

    // 菜单样式
    '--el-menu-hover-bg-color': '#f3f4f6',

    // 侧边栏
    '--sidebar-bg-color': '#1e293b'
  };

  const root = document.documentElement;
  let appliedCount = 0;

  Object.entries(modernColors).forEach(([key, value]) => {
    root.style.setProperty(key, value);
    appliedCount++;
  });

  console.log(`✅ 已应用 ${appliedCount} 个样式变量`);
  console.log('');
  console.log('🎨 新配色方案：');
  console.log('   主色: #6366f1 (靛蓝)');
  console.log('   成功: #10b981 (翡翠绿)');
  console.log('   警告: #f59e0b (琥珀)');
  console.log('   危险: #ef4444 (鲜红)');
  console.log('   信息: #64748b (石板灰)');
  console.log('');
  console.log('💡 提示：');
  console.log('   - 按钮更圆润（8px）');
  console.log('   - 卡片更柔和（12px圆角）');
  console.log('   - 整体更现代、更专业');
  console.log('');
  console.log('✨ 配色应用完成！页面样式已更新。');

  return {
    success: true,
    applied: appliedCount,
    colors: modernColors
  };
})();
