# 数据库目录快速验证指南

验证 `database/` 目录设置是否正确。

## ✅ 验证清单

### 1. 目录结构验证

```bash
# 检查目录结构
tree database -L 2

# 预期输出：
# database/
# ├── README.md
# ├── schema/
# │   ├── README.md
# │   ├── init-database.sql -> ../../../backend/gdgp-metric/gdgp-metric-provider/src/main/resources/sql/schema/init-database.sql
# │   ├── tables/
# │   └── indexes/
# ├── seed/
# │   └── README.md
# └── docs/
#     ├── ERD.md
#     ├── README.md
#     ├── data-dictionary.md
#     └── migration-history.md
```

### 2. 符号链接验证

```bash
# 检查符号链接是否有效
ls -la database/schema/init-database.sql

# 应显示：
# lrwxr-xr-x  1 user  staff  97  时间  init-database.sql -> ../../../backend/...

# 验证目标文件存在
test -f database/schema/init-database.sql && echo "✅ 链接有效" || echo "❌ 链接无效"
```

### 3. 文档完整性验证

```bash
# 检查所有文档文件
for file in database/docs/*.md; do
    if [ -f "$file" ]; then
        echo "✅ $file"
    else
        echo "❌ $file 缺失"
    fi
done
```

### 4. 数据库连接验证

```bash
# 验证MySQL连接
mysql -u root -p900110 -e "SELECT 1 AS test;"
# 预期输出：+------+
#           | test |
#           +------+
#           |    1 |
#           +------+

# 验证数据库存在
mysql -u root -p900110 -e "SHOW DATABASES LIKE 'ads';"
# 预期输出：+----------+
#           | Database |
#           +----------+
#           | ads      |
#           +----------+
```

### 5. Schema验证

```bash
# 检查表结构（如果已初始化）
mysql -u root -p900110 ads -e "
SELECT
    table_name AS '表名',
    table_rows AS '行数',
    ROUND(data_length / 1024 / 1024, 2) AS '大小MB'
FROM information_schema.tables
WHERE table_schema = 'ads'
ORDER BY table_name;
"
```

### 6. 主数据验证

```bash
# 验证配置表有数据
mysql -u root -p900110 ads -e "
SELECT 'data_type_config' AS table_name, COUNT(*) AS row_count FROM data_type_config
UNION ALL
SELECT 'aggregation_function_config', COUNT(*) FROM aggregation_function_config
UNION ALL
SELECT 'field_usage_config', COUNT(*) FROM field_usage_config;
"
# 预期：每个表至少有3条记录
```

---

## 🚀 快速初始化测试

### 测试1: 创建测试数据库

```bash
# 创建测试数据库
mysql -u root -p900110 -e "
DROP DATABASE IF EXISTS ads_test;
CREATE DATABASE ads_test CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
"

# 执行初始化脚本
mysql -u root -p900110 ads_test < database/schema/init-database.sql

# 验证表创建
mysql -u root -p900110 ads_test -e "SHOW TABLES;"
# 预期：显示25+张表
```

### 测试2: 导入主数据

```bash
# 如果有主数据SQL文件
mysql -u root -p900110 ads_test < database/seed/00-master-data.sql

# 验证数据
mysql -u root -p900110 ads_test -e "SELECT * FROM data_type_config;"
```

### 测试3: 清理测试数据库

```bash
mysql -u root -p900110 -e "DROP DATABASE IF EXISTS ads_test;"
```

---

## 🔍 常见问题排查

### 问题1: 符号链接无效

**症状**: `ls -la` 显示链接存在，但 `test -f` 报错

**解决**:
```bash
# 删除旧链接
rm database/schema/init-database.sql

# 重新创建链接
cd database/schema
ln -sf ../../../backend/gdgp-metric/gdgp-metric-provider/src/main/resources/sql/schema/init-database.sql init-database.sql
```

### 问题2: 找不到目标文件

**症状**: `test: ../../../backend/...: No such file or directory`

**解决**:
```bash
# 检查backend目录是否存在
ls -la backend/gdgp-metric/gdgp-metric-provider/src/main/resources/sql/schema/

# 如果不存在，先执行后端构建
cd backend/gdgp-metric/gdgp-metric-provider
mvn clean compile
```

### 问题3: MySQL连接失败

**症状**: `Can't connect to MySQL server`

**解决**:
```bash
# 检查MySQL服务状态
# macOS
brew services list | grep mysql
# 启动MySQL
brew services start mysql

# Linux
sudo systemctl status mysql
# 启动MySQL
sudo systemctl start mysql
```

### 问题4: 权限不足

**症状**: `Access denied for user 'root'@'localhost'`

**解决**:
```bash
# 重置密码或使用正确密码
mysql -u root -p

# 或在项目中检查密码配置
cat backend/gdgp-metric/gdgp-metric-provider/src/main/resources/application.yml | grep password
```

---

## 📋 自动化验证脚本

保存为 `database/verify.sh`：

```bash
#!/bin/bash

echo "🔍 数据库目录验证脚本"
echo "========================"

# 1. 目录结构
echo ""
echo "1️⃣ 检查目录结构..."
if [ -d "database/schema" ] && [ -d "database/seed" ] && [ -d "database/docs" ]; then
    echo "✅ 目录结构正确"
else
    echo "❌ 目录结构不完整"
    exit 1
fi

# 2. 文档文件
echo ""
echo "2️⃣ 检查文档文件..."
required_docs=("README.md" "ERD.md" "data-dictionary.md" "migration-history.md")
all_exist=true
for doc in "${required_docs[@]}"; do
    if [ -f "database/docs/$doc" ]; then
        echo "✅ $doc"
    else
        echo "❌ $doc 缺失"
        all_exist=false
    fi
done

# 3. 符号链接
echo ""
echo "3️⃣ 检查符号链接..."
if [ -L "database/schema/init-database.sql" ]; then
    if [ -f "database/schema/init-database.sql" ]; then
        echo "✅ 符号链接有效"
    else
        echo "⚠️  符号链接存在但目标文件不存在"
    fi
else
    echo "⚠️  符号链接不存在（可选）"
fi

# 4. MySQL连接
echo ""
echo "4️⃣ 检查MySQL连接..."
if mysql -u root -p900110 -e "SELECT 1;" &> /dev/null; then
    echo "✅ MySQL连接成功"
else
    echo "❌ MySQL连接失败（请检查密码和端口）"
fi

# 5. 数据库存在
echo ""
echo "5️⃣ 检查ads数据库..."
if mysql -u root -p900110 -e "USE ads;" &> /dev/null; then
    echo "✅ ads数据库存在"
    table_count=$(mysql -u root -p900110 ads -e "SHOW TABLES;" | wc -l)
    echo "   当前有 $((table_count - 1)) 张表"
else
    echo "⚠️  ads数据库不存在（首次运行时正常）"
fi

echo ""
echo "========================"
echo "✅ 验证完成！"
```

**使用方法**:

```bash
# 赋予执行权限
chmod +x database/verify.sh

# 执行验证
./database/verify.sh
```

---

## 📚 相关文档

- [数据库目录概述](../database/README.md)
- [Schema说明](schema/README.md)
- [Seed说明](seed/README.md)
- [项目README](../README.md)

---

**最后更新**: 2026-03-10
**维护人**: 开发团队
