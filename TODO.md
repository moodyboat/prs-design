# 代码改进任务清单

> **来源**: 代码审查报告（2026-03-07）+ 复核验证
> **审查报告**:
> - [综合审查报告](./docs/代码审查/代码审查报告_2026-03-07.md) - 43个问题
> - [前端专项审查](./docs/代码审查/前端专项审查报告_2026-03-07.md) - 58个问题
> - [复核报告](./docs/代码审查/代码审查问题复核报告_2026-03-07.md) - 验证结果

> **索引说明**: 每个问题代码格式：`类别-序号-名称`（如 `HC-001`）
> - `HC` = Hard Code（硬编码）
> - `LOG` = Logging（日志）
> - `RE` = Reuse（代码复用）
> - `UC` = Unused Code（死代码）
> - `DS` = Documentation（文档）

---

## 🔴 P0 紧急任务（需立即修复）- 5个问题

### 🔐 配置安全问题

- [ ] **[索引: backend/.../application.yml:17]**
  **HC-001: 移除数据库密码硬编码**
  - 问题: Line 17 使用明文密码 `password: "900110"`
  - ⚠️ **额外发现**: Line 56 Neo4j密码也硬编码 `password: "19900110"`
  - 修复: 改为环境变量 `${DB_PASSWORD:900110}`
  - 📖 [配置管理规范](./CLAUDE.md#配置说明)
  - 🔍 验证: `grep -n "password.*=" backend/.../application.yml`

- [ ] **[索引: backend/.../application.yml:19-22]**
  **HC-009: 移除Redis缓存配置硬编码**
  - 问题: host, port, database, timeout 都硬编码
  - 修复: 改为环境变量配置
  ```yaml
  host: ${REDIS_HOST:localhost}
  port: ${REDIS_PORT:6379}
  database: ${REDIS_DB:0}
  password: ${REDIS_PASSWORD:}
  ```

- [ ] **[索引: backend/.../application.yml:2]**
  **HC-002: 移除服务端口硬编码**
  - 修复: `${SERVER_PORT:21050}`

### 📝 日志质量问题

- [ ] **[索引: backend/.../src/main/java]**
  **LOG-001: 清理所有System.out.println（66处）**
  - 搜索: `grep -rn "System.out.println" backend/`
  - 影响: 生产日志混乱，无法控制日志级别
  - 修复: 使用 SLF4J Logger
  - 🔍 验证: `grep -c "System.out.println" backend/`

### 🔴 前端未使用文件

- [ ] **[索引: frontend/metric-app/src/api/dimension-spine.js]**
  **UC-009: 注释未使用的dimension-spine.js**
  - ⚠️ **复核结果**: 原报告称4个文件未使用，复核发现仅此1个未使用
  - 其他3个文件实际被使用（data-quality.js, cache.js, exchange-rate.js）
  - 修复: 使用 @deprecated 注释标记

---

## 🟡 P1 重要任务 - 30个问题

### 💻 后端硬编码（3个）

- [ ] **[索引: backend/.../ConfigController.java:92-105]**
  **HC-003: 指标类型改用枚举**
  - 问题: 代码中字符串判断 `"BASE"`, `"COMPOUND"` 分散
  - 实际数量: **10+处**
  - 修复: 创建 `MetricType` 枚举

- [ ] **[索引: backend/.../application.yml:15]**
  **HC-010: 移除数据库连接硬编码**
  - 问题: `localhost:3306` 硬编码
  - 修复: `${DB_HOST:localhost}:${DB_PORT:3306}`

### 💻 前端硬编码（5类，56处）

- [ ] **[索引: frontend/metric-app/src/views]**
  **HC-006: 硬编码的分页大小（28处）**
  - 问题: `:page-sizes="[10, 20, 50, 100]"` 和 `size: 10` 重复
  - 实际数量:
    - `:page-sizes="[10, 20, 50, 100]"`: **18处**
    - `size: 10`: **10处**
  - 修复: 创建 `src/constants/pagination.js`

- [ ] **[索引: frontend/metric-app/src/views]**
  **HC-007: 硬编码的魔法数字（15处）**
  - 问题: `size: 1000`, `size: 10000` 用于选择器
  - 实际数量:
    - `size: 1000`: **13处**
    - `size: 10000`: **2处**
  - 修复: 使用 `PAGINATION.SELECTOR_SIZE`

- [ ] **[索引: frontend/metric-app/src/views]**
  **HC-008: 硬编码的指标类型字符串（13处）**
  - 问题: `'BASE'`, `'COMPOUND'`, `'DERIVED'` 重复出现
  - 实际数量: **13处**
  - 修复: 创建 `src/constants/metric.js`

- [ ] **[索引: frontend/metric-app/src/views]**
  **HC-011: 硬编码的状态映射**
  - 问题: `'0': '未激活'`, `'1': '已激活'` 重复定义
  - 修复: 统一使用 STATUS 常量

- [ ] **[索引: frontend/metric-app/src/views]**
  **HC-012: 硬编码的聚合函数列表**
  - 问题: 聚合函数下拉选项在多个组件重复
  - 修复: 创建 `src/constants/aggregation.js`

### 🔄 代码复用问题（7个）

- [ ] **[索引: backend/.../controller]**
  **RE-001: 创建BaseController抽取分页查询逻辑**
  - 问题: 12处重复的分页查询代码
  - 修复: 创建 `BaseController` 抽取公共方法

- [ ] **[索引: frontend/metric-app/src/views]**
  **RE-002: 创建usePagination组合式函数**
  - 问题: 每个列表页面都写相同的分页逻辑（18处）
  - 修复: 创建 `src/composables/usePagination.js`

- [ ] **[索引: backend/.../service/impl]**
  **RE-004: 统一参数校验**
  - 问题: 15+处相同的参数校验逻辑
  - 修复: 使用 `@Valid` 和自定义校验注解

- [ ] **[索引: backend/.../service/impl]**
  **RE-005: 统一Entity ↔ DTO转换**
  - 问题: BeanUtils.copyProperties 重复使用
  - 修复: 统一使用 MapStruct

- [ ] **[索引: backend/.../service/impl]**
  **RE-007: 创建CacheTemplate工具类**
  - 问题: 缓存put/get/delete代码重复
  - 修复: 抽取为工具类

- [ ] **[索引: backend/.../service/impl]**
  **RE-009: 创建DateUtil工具类**
  - 问题: 日期格式化代码重复
  - 修复: 抽取为工具类

- [ ] **[索引: backend/.../service/impl]**
  **RE-011: 统一JSON处理配置**
  - 问题: Jackson 序列化配置重复
  - 修复: 统一配置

### 🔧 未使用的API方法（15个，待验证）

⚠️ **注意**: 复核发现UC-010（dimension.js的2个方法）根本不存在，其他待验证

- [ ] **[索引: frontend/metric-app/src/api/factTable.js]**
  **UC-011: 验证并注释未使用的factTable方法（3个）**
  - 方法: `getFactTable`, `getFactField`, `listFieldUsage`
  - 需要先验证是否真的未使用

- [ ] **[索引: frontend/metric-app/src/api/metric-base.js]**
  **UC-012: 验证并注释未使用的metric-base方法**
  - 需要先验证

- [ ] **[索引: frontend/metric-app/src/api/metric-version.js]**
  **UC-013: 验证并注释未使用的metric-version方法**
  - 需要先验证

- [ ] **[索引: frontend/metric-app/src/api/script.js]**
  **UC-014: 验证并注释未使用的script方法（4个）**
  - 需要先验证

- [ ] **[索引: frontend/metric-app/src/api/metric-compound.js]**
  **UC-015: 验证并注释metric-compound.js的所有方法**
  - 需要先验证

### 🧧 后端死代码清理（1个）

- [ ] **[索引: backend/.../service/impl]**
  **UC-003: 删除未使用的私有方法**
  - 搜索: Service 中未使用的私有方法
  - 手动检查每个 Service 类

---

## 🟢 P2 一般任务 - 10个问题

### 📖 文档规范（4个）

- [ ] **[索引: backend/.../test]**
  **DS-004: 补充单元测试**
  - 目标: 覆盖率 > 70%
  - 当前状态: 约 20%

- [ ] **[索引: backend/.../resources]**
  **DS-005: 添加Spring Profile配置**
  - 修复: 创建 `application-local.yml`, `application-prod.yml`

- [ ] **[索引: backend/.../resources]**
  **DS-006: 统一日志配置**
  - 修复: 统一配置 logback.xml

- [ ] **[索引: docs]**
  **DS-007: 完善API文档**
  - 修复: 补充 `@ApiOperation`, `@ApiParam` 注解

### 🔌 API优化（2个）

- [ ] **[索引: backend/.../controller]**
  **API-001: 统一API参数命名**
  - 修复: 统一使用驼峰命名

- [ ] **[索引: backend/.../controller]**
  **API-002: 确保所有API使用统一响应格式**
  - 标准: Result 包装

### 🎨 前端优化（4个）

- [ ] **[索引: frontend/metric-app/src/api]**
  **FE-001: 统一API调用方式**
  - 修复: 在 `src/utils/request/index.js` 统一导出

- [ ] **[索引: frontend/metric-app/src/components]**
  **FE-002: 创建通用表格组件**
  - 修复: 创建 `BaseTable.vue` 组件

- [ ] **[索引: frontend/metric-app/src/views]**
  **FE-003: 添加TypeScript类型定义**
  - 修复: 为 API 添加 TypeScript 接口

- [ ] **[索引: frontend/metric-app/src/views]**
  **FE-004: 优化组件复用**
  - 修复: 提取状态标签、操作按钮等为可复用组件

### ⚡ 性能优化（1个）

- [ ] **[索引: backend/.../service/impl]**
  **OPT-001: 解决N+1查询问题**
  - 修复: 使用 JOIN 代替多次查询，添加索引

---

## ✅ 完成标准

### 代码质量
- [ ] 代码重复率 < 5%
- [ ] 硬编码数量 < 10处
- [ ] 无 System.out.println
- [ ] 所有配置外部化

### 测试覆盖
- [ ] 单元测试覆盖率 > 70%
- [ ] 关键业务逻辑有测试

---

## 📊 进度跟踪

- 🔴 P0: 0/5 (0%)
- 🟡 P1: 0/30 (0%)
- 🟢 P2: 0/10 (0%)
- **总体**: 0/45 (0%)

---

## 🔍 搜索命令

### 查找硬编码
```bash
# 数据库密码
grep -rn "900110\|19900110" backend/

# System.out.println
grep -rn "System.out.println" backend/

# 分页大小硬编码
grep -rn ":page-sizes=\"\[10, 20, 50, 100\]\"" frontend/
grep -rn "size: 10," frontend/

# 魔法数字
grep -rn "size.*1000\|size.*10000" frontend/

# 指标类型字符串
grep -rn "'BASE'\|'COMPOUND'\|'DERIVED'" frontend/
```

---

**最后更新**: 2026-03-07
**复核状态**: P0完成，P1部分完成，P2待复核
**误判已删除**: HC-017, LOG-002, UC-010, HC-015, HC-016

**相关资源**:
- [代码审查报告](./docs/代码审查/代码审查报告_2026-03-07.md)
- [前端专项审查](./docs/代码审查/前端专项审查报告_2026-03-07.md)
- [复核报告](./docs/代码审查/代码审查问题复核报告_2026-03-07.md) - **重要！**
- [开发指南](./CLAUDE.md)
