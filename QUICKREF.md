# PRS 指标定义系统 - 快速参考

> **版本**: v1.0.0 | **状态**: 95% 完成 | **更新**: 2026-03-09

---

## 🎯 项目概述

**企业级数据分析平台** - 完整的7步指标定义流程，从数据源接入到指标超市

### 核心特性
- ✅ **维度驱动SQL生成引擎** - 配置化SQL自动生成
- ✅ **统一API架构** - metricType区分BASE/COMPOUND/DERIVED
- ✅ **维度血缘追踪** - 自动计算公共维度
- ✅ **两级缓存** - Caffeine (本地) + Redis (分布式)
- ✅ **架构可视化** - Neo4j + @antv/g6

---

## 🚀 一键启动

```bash
./quick-start.sh
```

**手动启动**:
```bash
# 后端 (port 21050)
cd backend/gdgp-metric/gdgp-metric-provider && mvn spring-boot:run

# 前端 (port 5173)
cd frontend/metric-app && npm run dev
```

---

## 📊 项目数据

| 类型 | 数量 | 说明 |
|------|------|------|
| 数据源 | 2个 | MySQL连接 |
| 维度表 | 11个 | date, customer, product等 |
| 事实表 | 8个 | 日常业务事实表 |
| 基础指标 | 22条 | L0层指标 |
| **复合指标** | **10条** | **L1+层指标** |
| 计算结果 | 1021条 | 已计算数据 |

---

## 📖 核心文档

| 文档 | 用途 | 位置 |
|------|------|------|
| **README.md** | 项目说明和快速开始 | 根目录 |
| **CLAUDE.md** | 开发指南和最佳实践 | 根目录 |
| **TODO.md** | 任务清单和进度跟踪 | 根目录 |
| **DEPRECATED.md** | 废弃代码清单 | 根目录 |
| **docs/README.md** | 文档导航中心 | docs/ |

---

## 🏗️ 7步工作流程

```
1. 数据源接入 → 2. 维度定义 → 3. 事实表接入
    ↓
4. 基础指标定义 (L0) → 5. 复合指标定义 (L1+)
    ↓
6. 脚本管理 → 7. 指标超市
```

**路由映射**:
- `/datasource` - 数据源管理
- `/dimension/table` - 维度表管理（含维度关系维护）
- `/fact-table` - 事实表管理
- `/metric` - 指标定义（基础+复合统一入口）
- `/script` - 脚本管理
- `/metric-market` - 指标超市

---

## 🛠️ 技术栈

### 后端
- Spring Boot 2.7.17
- MyBatis-Plus 3.5.1
- MySQL 8.0+ / Redis 6.0+
- Neo4j 4.4+ (可选)

### 前端
- Vue 3.3.4 + Vite 4.4.9
- Element Plus 2.3.14
- @antv/g6 5.0.51
- ECharts 5.4.3

---

## 🔍 常用命令

### 后端开发
```bash
cd backend/gdgp-metric/gdgp-metric-provider

# 运行
mvn spring-boot:run

# 打包
mvn clean package -DskipTests

# 测试
mvn test
```

### 前端开发
```bash
cd frontend/metric-app

# 安装依赖
npm install

# 运行
npm run dev

# 构建
npm run build
```

### 数据库
```bash
# 连接
mysql -u root -p900110 ads

# 初始化
mysql -u root -p900110 ads < backend/gdgp-metric/gdgp-metric-provider/src/main/resources/sql/schema/init-database.sql
```

---

## 📚 开发指南

### ⚠️ 关键规范

1. **永不修改未使用的代码**
   - 前端：先检查router config，确认组件实际使用
   - 后端：检查Controller→Service映射和继承关系

2. **MyBatis-Plus条件查询**
   ```java
   // ✅ 正确
   if (StringUtils.hasText(name)) {
       wrapper.like(Entity::getName, name);
   }

   // ❌ 错误
   wrapper.like(Entity::getName, null);
   ```

3. **ServiceImpl方法重写**
   ```java
   // ❌ 错误 - 无限递归
   @Override
   public IPage<Entity> page(...) {
       return this.page(...);  // 调用自己！
   }

   // ✅ 正确
   @Override
   public IPage<Entity> page(...) {
       return super.page(...);  // 或不重写
   }
   ```

### 统一API架构

```javascript
// ✅ 使用统一API
import { listMetricBase } from '@/api/metric-base'

// 查询所有指标
listMetricBase({ current: 1, size: 10 })

// 查询基础指标
listMetricBase({ metricType: 'BASE', current: 1, size: 10 })

// 查询复合指标
listMetricBase({ metricType: 'COMPOUND', current: 1, size: 10 })
```

---

## 🔧 服务配置

| 服务 | 地址 | 用途 |
|------|------|------|
| 前端 | http://localhost:5173 | 开发服务器 |
| 后端 | http://localhost:21050 | REST API |
| API文档 | http://localhost:21050/doc.html | Swagger/Knife4j |
| MySQL | localhost:3306 | 主数据库 |
| Redis | localhost:6379 | 缓存 |
| Neo4j | bolt://localhost:7687 | 图谱（可选） |

---

## 📞 获取帮助

- 📖 [完整开发指南](./CLAUDE.md)
- 📊 [任务清单](./TODO.md)
- 📚 [文档中心](./docs/README.md)

---

**最后更新**: 2026-03-09
**项目路径**: `/Users/gonghang/Desktop/产品/prs-design`
