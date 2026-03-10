# 数据库迁移历史 (Migration History)

记录数据库Schema的所有变更历史。

## 📝 使用说明

- 按时间倒序记录（最新的在最上面）
- 每次变更都应该记录：日期、版本号、变更内容、影响范围
- 重要变更应该有对应的SQL脚本备份

---

## 2026-03-10

### v2.0.0 - 架构重构（BaseEntity引入）

**变更类型**: 🏗️ 架构升级
**影响范围**: 所有实体表
**向后兼容**: ✅ 是

#### 变更内容

1. **引入BaseEntity基类**
   - 所有实体表统一包含公共字段：
     - `id` (BIGINT, AUTO_INCREMENT, PRIMARY KEY)
     - `created_by` (VARCHAR(50))
     - `created_time` (DATETIME)
     - `updated_by` (VARCHAR(50))
     - `updated_time` (DATETIME)
     - `is_deleted` (TINYINT, 逻辑删除)

2. **统一自动填充机制**
   - Service层继承`BaseService<Mapper, Entity>`
   - 自动填充`created_by`, `updated_by`, `created_time`, `updated_time`
   - 自动设置`is_deleted = 0`

3. **代码优化成果**
   - 移除了22处硬编码的`setCreatedBy/setUpdatedBy`
   - 移除了4处`@Lazy`循环依赖
   - 引入Event-Driven架构消除Service耦合

#### 影响的表

所有以下表都包含BaseEntity字段：
- `metric_base_info`
- `metric_dimension`
- `metric_component`
- `metric_script`
- `metric_version`
- `dim_table_def`
- `dim_field_def`
- `dimension_relation`
- `data_table_def`
- `data_field_def`
- `data_source_config`
- 等所有业务表...

#### 迁移脚本

```sql
-- 示例：为现有表添加BaseEntity字段（如果缺失）
ALTER TABLE metric_base_info
ADD COLUMN created_by VARCHAR(50) COMMENT '创建人',
ADD COLUMN created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
ADD COLUMN updated_by VARCHAR(50) COMMENT '更新人',
ADD COLUMN updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
ADD COLUMN is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记';
```

#### 回滚方案

```sql
-- 如需回滚，删除新增的字段
ALTER TABLE metric_base_info
DROP COLUMN created_by,
DROP COLUMN created_time,
DROP COLUMN updated_by,
DROP COLUMN updated_time,
DROP COLUMN is_deleted;
```

---

## 2026-03-09

### v1.9.0 - 维度字段管理重构

**变更类型**: 🔧 字段重构
**影响范围**: `dim_field_def`表
**向后兼容**: ❌ 否（需要数据迁移）

#### 变更内容

1. **字段类型重构**
   ```sql
   -- 旧字段（已删除）
   is_dimension INTEGER(1)  -- 1=维度, 0=非维度, null=未设置

   -- 新字段（当前使用）
   field_usage_type VARCHAR(20)  -- "维度"/"属性"/null
   ```

2. **业务逻辑增强**
   - 当`field_usage_type = "维度"`时，`dimension_name`必须有值
   - 当`field_usage_type = "属性"`或`null`时，`dimension_name`必须为`null`
   - 自动排序：按`enum_count` DESC（枚举值多的在前）

3. **前端对齐**
   - 使用中文字符串值：`"维度"` / `"属性"`
   - 不再使用数字：`1` / `0`

#### 迁移脚本

```sql
-- Step 1: 添加新字段
ALTER TABLE dim_field_def
ADD COLUMN field_usage_type VARCHAR(20) COMMENT '字段用途类型（维度/属性）' AFTER column_name;

-- Step 2: 迁移数据
UPDATE dim_field_def
SET field_usage_type = CASE
    WHEN is_dimension = 1 THEN '维度'
    WHEN is_dimension = 0 THEN '属性'
    ELSE NULL
END;

-- Step 3: 数据一致性校验
UPDATE dim_field_def
SET dimension_name = NULL
WHERE field_usage_type IN ('属性', NULL) AND dimension_name IS NOT NULL;

-- Step 4: 删除旧字段
ALTER TABLE dim_field_def DROP COLUMN is_dimension;

-- Step 5: 添加索引
CREATE INDEX idx_field_usage ON dim_field_def(field_usage_type);
```

#### 回滚方案

```sql
-- 如需回滚，恢复旧字段
ALTER TABLE dim_field_def
ADD COLUMN is_dimension INTEGER(1) COMMENT '是否为维度（1=是，0=否，null=未设置）';

UPDATE dim_field_def
SET is_dimension = CASE
    WHEN field_usage_type = '维度' THEN 1
    WHEN field_usage_type = '属性' THEN 0
    ELSE NULL
END;

ALTER TABLE dim_field_def DROP COLUMN field_usage_type;
DROP INDEX idx_field_usage ON dim_field_def;
```

---

## 2026-03-08

### v1.8.0 - 统一API架构

**变更类型**: 🎯 API整合
**影响范围**: `metric_base_info`表及API层
**向后兼容**: ✅ 是

#### 变更内容

1. **指标类型统一**
   - 废弃：`metric_compound`独立模块
   - 统一：通过`metric_type`字段区分（BASE/COMPOUND/DERIVED）

2. **API端点整合**
   ```
   废弃: POST /v1/metric/compound/list
   统一: POST /v1/metric/base/list?metricType=COMPOUND
   ```

3. **数据库变更**
   - `metric_base_info`表添加`metric_type`字段
   - `metric_base_info`表添加`metric_level`字段（L0/L1/L2）

#### 迁移脚本

```sql
-- 添加指标类型和层级字段
ALTER TABLE metric_base_info
ADD COLUMN metric_type VARCHAR(20) COMMENT '指标类型（BASE/COMPOUND/DERIVED）' AFTER metric_name,
ADD COLUMN metric_level INT DEFAULT 0 COMMENT '指标层级（0=L0, 1=L1, 2=L2）' AFTER metric_type;

-- 数据迁移
UPDATE metric_base_info
SET metric_type = 'BASE',
    metric_level = 0
WHERE metric_type IS NULL;

-- 添加索引
CREATE INDEX idx_metric_type ON metric_base_info(metric_type);
CREATE INDEX idx_metric_level ON metric_base_info(metric_level);
```

---

## 2026-03-07

### v1.7.0 - 导航结构优化

**变更类型**: 🎨 UI重构
**影响范围**: 无（仅前端变更）
**向后兼容**: ✅ 是

#### 变更内容

1. **菜单合并**
   - 废弃"数据源管理"顶级菜单 → 合并到"数据管理"
   - 废弃"维度管理"顶级菜单 → 合并到"数据管理"
   - 废弃"事实表管理"顶级菜单 → 合并到"数据管理"

2. **Tab页整合**
   - `/dimension/table` 新增"维度列表查询"Tab
   - 废弃独立的"维度关系维护"路由

3. **API新增**
   ```
   GET /v1/dimension/table/dimension-list
   ```

---

## 2026-03-06

### v1.6.0 - 字段映射缓存优化

**变更类型**: ⚡ 性能优化
**影响范围**: Redis缓存策略
**向后兼容**: ✅ 是

#### 变更内容

1. **二级缓存架构**
   - L1: Caffeine本地缓存（5分钟过期）
   - L2: Redis分布式缓存（1小时过期）

2. **缓存Key格式**
   ```
   field:mapping:{table_code}
   ```

3. **缓存失效策略**
   - 表配置更新时自动失效
   - 支持手动清空：`POST /v1/cache/clear/field-mapping`

---

## 2026-03-05

### v1.5.0 - 审计日志完善

**变更类型**: 📊 数据治理
**影响范围**: `audit_log`表
**向后兼容**: ✅ 是

#### 变更内容

1. **审计字段统一**
   - 所有表添加`created_by`, `created_time`, `updated_by`, `updated_time`
   - 自动填充当前用户和时间戳

2. **审计日志表**
   - 记录所有INSERT/UPDATE/DELETE操作
   - 存储变更前后的JSON快照

#### 迁移脚本

```sql
-- 为缺失审计字段的表添加字段
ALTER TABLE {table_name}
ADD COLUMN created_by VARCHAR(50) COMMENT '创建人',
ADD COLUMN created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
ADD COLUMN updated_by VARCHAR(50) COMMENT '更新人',
ADD COLUMN updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';
```

---

## 2026-03-04

### v1.4.0 - 维度脊生成机制

**变更类型**: 🏗️ 核心架构
**影响范围**: SQL生成引擎
**向后兼容**: ✅ 是

#### 变更内容

1. **维度脊动态生成**
   - 废弃物理表`dim_spine`
   - 改为运行时动态生成SQL子查询

2. **生成逻辑**
   ```sql
   -- 根据 dimension_relation 配置生成
   SELECT DISTINCT
       dim1.field1,
       dim2.field2
   FROM dim_table1 dim1
   CROSS JOIN dim_table2 dim2
   ```

3. **API新增**
   ```
   POST /v1/dimension/spine/generate
   GET /v1/dimension/spine/preview
   ```

---

## 2026-03-03

### v1.3.0 - 复合指标计算引擎

**变更类型**: 🧮 核心功能
**影响范围**: `metric_calc_result`表
**向后兼容**: ✅ 是

#### 变更内容

1. **DELETE + INSERT模式**
   - 每次计算先删除旧数据，再插入新数据
   - 避免重复数据

2. **SQL生成逻辑**
   ```sql
   DELETE FROM metric_calc_result
   WHERE metric_code = 'COMPOUND_1' AND etl_date = '2026-03-10';

   INSERT INTO metric_calc_result (...)
   SELECT
       (child1.metric_value / child2.metric_value) * 100 AS metric_value
   FROM ({dimension spine SQL}) DIM
   LEFT JOIN (...) child1 ON ...
   LEFT JOIN (...) child2 ON ...;
   ```

---

## 2026-03-02

### v1.2.0 - 指标维度继承机制

**变更类型**: 🔄 自动化
**影响范围**: `metric_base_info`表
**向后兼容**: ✅ 是

#### 变更内容

1. **维度自动继承**
   - L0基础指标：从事实表配置继承维度
   - L1+复合指标：自动计算子指标维度的交集

2. **API新增**
   ```
   POST /v1/metric/dimension/calculate-common?compoundMetricCode={code}
   ```

3. **存储格式**
   ```json
   "dimensions": "[{\"dim_source\":\"USER\",\"dim_field_code\":\"customer_no\",\"priority\":1}]"
   ```

---

## 2026-03-01

### v1.1.0 - 初始化版本

**变更类型**: 🎉 初始发布
**影响范围**: 全部表
**向后兼容**: N/A

#### 变更内容

1. **核心表创建**
   - 元数据配置表（8张）
   - 指标定义表（5张）
   - 计算结果表（1张）
   - 系统配置表（6张）
   - 审计版本表（5张）

2. **初始数据**
   - 聚合函数配置（SUM/COUNT/AVG/MIN/MAX）
   - 数据类型配置（VARCHAR/INT/DECIMAL/DATE/DATETIME）
   - 字段用途配置（维度/属性）

---

## 📋 版本规范

### 版本号规则

- **Major.Minor.Patch**: 如`2.0.0`
  - **Major**: 架构重构、不兼容变更
  - **Minor**: 新功能、向后兼容
  - **Patch**: Bug修复、小优化

### 变更类型标识

- 🏗️ 架构升级 - 影响系统架构
- 🔧 字段重构 - 表结构变更
- 🎯 API整合 - API端点变更
- 🎨 UI重构 - 前端变更
- ⚡ 性能优化 - 性能提升
- 📊 数据治理 - 数据质量
- 🧮 核心功能 - 业务逻辑
- 🔄 自动化 - 自动化增强
- 🎉 初始发布 - 初始版本

### 向后兼容性

- ✅ **兼容**: 无需数据迁移，平滑升级
- ⚠️ **部分兼容**: 需要小范围调整
- ❌ **不兼容**: 必须执行数据迁移脚本

---

## 🔄 迁移执行流程

### 标准流程

1. **备份数据库**
   ```bash
   mysqldump -u root -p ads > backup_$(date +%Y%m%d).sql
   ```

2. **在测试环境验证**
   - 执行迁移脚本
   - 运行测试用例
   - 验证数据完整性

3. **生产环境执行**
   - 选择低峰期（如凌晨2:00）
   - 先执行SELECT语句验证
   - 再执行ALTER/UPDATE语句
   - 验证执行结果

4. **回滚准备**
   - 准备回滚脚本
   - 监控系统日志
   - 必要时立即回滚

5. **文档更新**
   - 记录执行时间
   - 记录执行结果
   - 更新本文件

---

**最后更新**: 2026-03-10
**维护人**: 开发团队
