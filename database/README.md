# Database 数据库目录

本目录用于存放知识库（ADS数据库）相关的所有文件和文档。

## 📁 目录结构

```
database/
├── schema/          # 建表语句（DDL）
│   ├── init-database.sql         # 完整数据库初始化脚本
│   ├── tables/                   # 各表独立建表语句
│   └── indexes/                  # 索引定义
│
├── seed/           # 初始化数据（DML）
│   ├── dimension-data.sql        # 维度数据初始化
│   ├── master-data.sql           # 主数据（配置表等）
│   └── test-data.sql             # 测试数据
│
└── docs/           # 数据库设计文档
    ├── README.md                  # 数据库设计说明
    ├── ERD.md                     # 实体关系图
    ├── data-dictionary.md         # 数据字典
    └── migration-history.md       # 迁移历史
```

## 🗂️ 文件说明

### schema/ - 建表语句

- **init-database.sql**: 完整的数据库初始化脚本，包含：
  - 创建数据库
  - 创建所有表
  - 创建索引
  - 创建视图/存储过程（如适用）

- **tables/**: 各表的独立DDL文件（可选），便于单独维护

- **indexes/**: 索引定义（可选），用于性能优化

### seed/ - 初始化数据

- **dimension-data.sql**: 维度表数据（dim_date, dim_customer等）
- **master-data.sql**: 配置表主数据（如聚合函数配置、数据类型配置等）
- **test-data.sql**: 测试用的示例数据

### docs/ - 设计文档

- **README.md**: 数据库设计概述
- **ERD.md**: 实体关系图（可使用Mermaid语法）
- **data-dictionary.md**: 详细的数据字典
- **migration-history.md**: Schema变更历史记录

## 🚀 使用指南

### 首次初始化数据库

```bash
# 1. 创建数据库并执行建表语句
mysql -u root -p < schema/init-database.sql

# 2. 导入维度数据
mysql -u root -p ads < seed/dimension-data.sql

# 3. 导入主数据
mysql -u root -p ads < seed/master-data.sql

# 4. （可选）导入测试数据
mysql -u root -p ads < seed/test-data.sql
```

### 日常开发中的Schema变更

1. 修改对应的schema文件
2. 在 `docs/migration-history.md` 中记录变更
3. 如需要，创建新的seed文件

## 📋 命名规范

- SQL文件：使用小写字母和连字符，如 `dim-table-def.sql`
- 文档文件：使用小写字母和连字符，如 `data-dictionary.md`
- 版本号：使用日期格式，如 `v2026-03-10-metric-optimization.sql`

## ⚠️ 注意事项

1. **Schema文件应该是幂等的**：可以重复执行而不会报错（使用 `IF NOT EXISTS`）
2. **Seed文件应该使用 `INSERT IGNORE` 或 `ON DUPLICATE KEY UPDATE`**
3. **所有变更都应该有对应的文档记录**
4. **重要变更前先备份数据库**

## 🔗 相关文档

- [后端数据库配置](../backend/gdgp-metric/gdgp-metric-provider/src/main/resources/application.yml)
- [项目README](../README.md)
- [系统设计文档](../docs/设计文档/系统设计文档.md)
