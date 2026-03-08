/**
 * 样式配置系统 - 浏览器Console测试脚本
 *
 * 使用方法：
 * 1. 打开浏览器访问: http://localhost:5176/#/style-config
 * 2. 打开开发者工具（F12 或 Cmd+Option+I）
 * 3. 切换到 Console 标签
 * 4. 复制并粘贴下面的代码
 * 5. 按回车执行
 */

(async function runTests() {
  console.log('==========================================');
  console.log('🧪 样式配置系统 - 浏览器端测试');
  console.log('==========================================\n');

  const results = [];

  // 测试1: Vue应用已挂载
  console.log('📍 测试1: 检查Vue应用...');
  try {
    const app = document.querySelector('#app');
    const hasApp = !!app;
    results.push({ test: 'Vue应用挂载', pass: hasApp });
    console.log(`   ${hasApp ? '✅' : '❌'} Vue应用: ${hasApp ? '已挂载' : '未找到'}\n`);
  } catch (e) {
    console.log(`   ❌ 错误: ${e.message}\n`);
  }

  // 测试2: 分组导航存在
  console.log('📍 测试2: 检查分组导航...');
  try {
    const groupNav = document.querySelector('.group-nav');
    const groupTree = document.querySelector('.group-tree');
    results.push({
      test: '分组导航',
      pass: !!groupNav && !!groupTree
    });
    console.log(`   ${!!groupNav ? '✅' : '❌'} 分组导航区: ${!!groupNav ? '存在' : '未找到'}`);
    console.log(`   ${!!groupTree ? '✅' : '❌'} 分组树: ${!!groupTree ? '存在' : '未找到'}\n`);
  } catch (e) {
    console.log(`   ❌ 错误: ${e.message}\n`);
  }

  // 测试3: 配置编辑区存在
  console.log('📍 测试3: 检查配置编辑区...');
  try {
    const configArea = document.querySelector('.config-area');
    const configCards = document.querySelectorAll('.config-area .el-card');
    results.push({
      test: '配置编辑区',
      pass: !!configArea && configCards.length > 0
    });
    console.log(`   ${!!configArea ? '✅' : '❌'} 配置区: ${!!configArea ? '存在' : '未找到'}`);
    console.log(`   📊 卡片数量: ${configCards.length}\n`);
  } catch (e) {
    console.log(`   ❌ 错误: ${e.message}\n`);
  }

  // 测试4: 按钮组件存在
  console.log('📍 测试4: 检查操作按钮...');
  try {
    const buttons = document.querySelectorAll('button');
    const hasExport = Array.from(buttons).some(btn => btn.textContent.includes('导出'));
    const hasImport = Array.from(buttons).some(btn => btn.textContent.includes('导入'));
    const hasReset = Array.from(buttons).some(btn => btn.textContent.includes('重置'));

    results.push({
      test: '操作按钮',
      pass: hasExport && hasImport && hasReset
    });
    console.log(`   ${hasExport ? '✅' : '❌'} 导出按钮: ${hasExport ? '存在' : '未找到'}`);
    console.log(`   ${hasImport ? '✅' : '❌'} 导入按钮: ${hasImport ? '存在' : '未找到'}`);
    console.log(`   ${hasReset ? '✅' : '❌'} 重置按钮: ${hasReset ? '存在' : '未找到'}\n`);
  } catch (e) {
    console.log(`   ❌ 错误: ${e.message}\n`);
  }

  // 测试5: CSS变量已注入
  console.log('📍 测试5: 检查CSS变量...');
  try {
    const root = document.documentElement;
    const primaryColor = root.style.getPropertyValue('--el-color-primary');
    const successColor = root.style.getPropertyValue('--el-color-success');

    results.push({
      test: 'CSS变量注入',
      pass: !!primaryColor && !!successColor
    });
    console.log(`   ${!!primaryColor ? '✅' : '❌'} --el-color-primary: ${primaryColor || '未设置'}`);
    console.log(`   ${!!successColor ? '✅' : '❌'} --el-color-success: ${successColor || '未设置'}\n`);
  } catch (e) {
    console.log(`   ❌ 错误: ${e.message}\n`);
  }

  // 测试6: 路由信息
  console.log('📍 测试6: 检查路由...');
  try {
    const hash = window.location.hash;
    results.push({
      test: '路由',
      pass: hash.includes('style-config')
    });
    console.log(`   ${hash.includes('style-config') ? '✅' : '⚠️'} 当前路由: ${hash}\n`);
  } catch (e) {
    console.log(`   ❌ 错误: ${e.message}\n`);
  }

  // 测试7: 检查Element Plus组件
  console.log('📍 测试7: 检查Element Plus组件...');
  try {
    const elButtons = document.querySelectorAll('.el-button');
    const elCards = document.querySelectorAll('.el-card');
    const elInputs = document.querySelectorAll('.el-input');

    results.push({
      test: 'Element Plus组件',
      pass: elButtons.length > 0 && elCards.length > 0
    });
    console.log(`   📊 Element Plus按钮: ${elButtons.length}个`);
    console.log(`   📊 Element Plus卡片: ${elCards.length}个`);
    console.log(`   📊 Element Plus输入框: ${elInputs.length}个\n`);
  } catch (e) {
    console.log(`   ❌ 错误: ${e.message}\n`);
  }

  // 测试8: API调用（通过检查网络请求）
  console.log('📍 测试8: 检查API调用...');
  console.log('   ℹ️  打开Network标签查看API请求');
  console.log('   应该看到以下请求:');
  console.log('      - GET /v1/style-config/groups');
  console.log('      - GET /v1/style-config/values');
  console.log('');

  // 测试9: 检查Pinia Store
  console.log('📍 测试9: 检查Pinia Store...');
  try {
    // 尝试访问Vue devtools
    const hasPinia = typeof window.__PINIA__ !== 'undefined';
    results.push({
      test: 'Pinia Store',
      pass: hasPinia
    });
    console.log(`   ${hasPinia ? '✅' : '⚠️'} Pinia: ${hasPinia ? '已检测' : '未检测（需要Vue DevTools）'}\n`);
  } catch (e) {
    console.log(`   ❌ 错误: ${e.message}\n`);
  }

  // 测试10: 性能检查
  console.log('📍 测试10: 性能检查...');
  try {
    const perfData = performance.getEntriesByType('navigation')[0];
    const loadTime = perfData.loadEventEnd - perfData.fetchStart;
    results.push({
      test: '页面加载性能',
      pass: loadTime < 5000
    });
    console.log(`   ⏱️ 页面加载时间: ${loadTime.toFixed(0)}ms`);
    console.log(`   ${loadTime < 5000 ? '✅' : '⚠️'} 性能: ${loadTime < 5000 ? '良好' : '需要优化'}\n`);
  } catch (e) {
    console.log(`   ❌ 错误: ${e.message}\n`);
  }

  // 生成测试报告
  console.log('==========================================');
  console.log('📊 测试结果汇总');
  console.log('==========================================');

  const passed = results.filter(r => r.pass).length;
  const total = results.length;

  results.forEach((r, i) => {
    console.log(`${i + 1}. ${r.test}: ${r.pass ? '✅ 通过' : '❌ 失败'}`);
  });

  console.log('');
  console.log(`总计: ${passed}/${total} 通过 (${(passed/total*100).toFixed(0)}%)`);
  console.log('');

  if (passed === total) {
    console.log('🎉 所有测试通过！');
  } else {
    console.log('⚠️ 部分测试未通过，请检查相关功能');
  }

  console.log('');
  console.log('==========================================');
  console.log('🔍 手动测试建议');
  console.log('==========================================');
  console.log('');
  console.log('1. 点击左侧"品牌主题"分组');
  console.log('2. 查看右侧是否显示5个颜色配置项');
  console.log('3. 点击"主色"颜色选择器，选择新颜色');
  console.log('4. 点击"预览"按钮，查看样式变化');
  console.log('5. 点击"保存"按钮，保存配置');
  console.log('6. 刷新页面，验证配置已保存');
  console.log('');

  // 返回测试结果
  return {
    total: total,
    passed: passed,
    failed: total - passed,
    results: results
  };
})().catch(err => {
  console.error('❌ 测试执行失败:', err);
});
