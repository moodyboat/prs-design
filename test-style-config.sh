#!/bin/bash

echo "================================"
echo "前端样式配置系统测试"
echo "================================"
echo ""

FRONTEND_URL="http://localhost:5176"
BACKEND_URL="http://localhost:21050"

echo "1. 测试后端API..."
echo ""

# 测试分组API
echo "  1.1 获取分组列表..."
GROUPS_COUNT=$(curl -s "$BACKEND_URL/v1/style-config/groups" | python3 -c "import sys, json; data=json.load(sys.stdin); print(len(data))" 2>/dev/null)
if [ "$GROUPS_COUNT" = "22" ]; then
  echo "      ✅ 分组数量正确: $GROUPS_COUNT"
else
  echo "      ❌ 分组数量错误: $GROUPS_COUNT (期望22)"
fi

# 测试配置项API
echo "  1.2 获取配置项..."
ITEMS_COUNT=$(curl -s "$BACKEND_URL/v1/style-config/items" | python3 -c "import sys, json; data=json.load(sys.stdin); print(len(data))" 2>/dev/null)
if [ "$ITEMS_COUNT" -gt 0 ]; then
  echo "      ✅ 配置项数量: $ITEMS_COUNT"
else
  echo "      ❌ 配置项获取失败"
fi

# 测试配置值API
echo "  1.3 获取配置值..."
VALUES_COUNT=$(curl -s "$BACKEND_URL/v1/style-config/values" | python3 -c "import sys, json; data=json.load(sys.stdin); print(len(data))" 2>/dev/null)
if [ "$VALUES_COUNT" -gt 0 ]; then
  echo "      ✅ 配置值数量: $VALUES_COUNT"
else
  echo "      ❌ 配置值获取失败"
fi

# 测试品牌主题配置
echo "  1.4 获取品牌主题配置..."
BRAND_CONFIG=$(curl -s "$BACKEND_URL/v1/style-config/values/group/brand")
if echo "$BRAND_CONFIG" | grep -q "primaryColor"; then
  echo "      ✅ 品牌主题配置正常"
  PRIMARY_COLOR=$(echo "$BRAND_CONFIG" | python3 -c "import sys, json; data=json.load(sys.stdin); print([c for c in data if c['itemCode']=='primaryColor'][0]['configValue'])" 2>/dev/null)
  echo "      主色值: $PRIMARY_COLOR"
else
  echo "      ❌ 品牌主题配置失败"
fi

echo ""
echo "2. 测试CSS变量生成..."
echo ""

# 测试CSS变量API
echo "  2.1 获取CSS变量..."
CSS_VARS=$(curl -s "$BACKEND_URL/v1/style-config/css-variables")
if echo "$CSS_VARS" | grep -q "--el-color-primary"; then
  echo "      ✅ CSS变量生成成功"
  VAR_COUNT=$(echo "$CSS_VARS" | python3 -c "import sys, json; data=json.load(sys.stdin); print(len(data))" 2>/dev/null)
  echo "      CSS变量数量: $VAR_COUNT"
else
  echo "      ❌ CSS变量生成失败"
fi

echo ""
echo "3. 前端服务状态..."
echo ""

# 检查前端是否运行
if curl -s "$FRONTEND_URL/" > /dev/null 2>&1; then
  echo "  ✅ 前端服务正常"
  echo "  访问地址: $FRONTEND_URL"
  echo "  样式配置页面: $FRONTEND_URL/#/style-config"
else
  echo "  ❌ 前端服务无法访问"
fi

echo ""
echo "================================"
echo "测试完成"
echo "================================"
echo ""
echo "下一步："
echo "1. 在浏览器中打开: $FRONTEND_URL"
echo "2. 访问样式配置页面: $FRONTEND_URL/#/style-config"
echo "3. 测试以下功能："
echo "   - 查看分组列表（应该显示22个分组）"
echo "   - 选择品牌主题分组（应该显示5个配置项）"
echo "   - 修改主色配置并预览"
echo "   - 保存配置并验证生效"
echo ""
