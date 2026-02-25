-- 架构数据表
CREATE TABLE IF NOT EXISTS `architecture_data` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `architecture_type` VARCHAR(50) NOT NULL COMMENT '架构类型：frontend/backend/database',
  `node_id` VARCHAR(200) NOT NULL COMMENT '节点ID',
  `node_name` VARCHAR(200) NOT NULL COMMENT '节点名称',
  `node_type` VARCHAR(50) NOT NULL COMMENT '节点类型：controller/service/entity/mapper/component/route/table',
  `node_path` VARCHAR(500) COMMENT '节点路径',
  `metadata` TEXT COMMENT '节点元数据（JSON格式）',
  `scan_batch_id` VARCHAR(100) NOT NULL COMMENT '扫描批次ID',
  `scan_time` DATETIME NOT NULL COMMENT '扫描时间',
  `created_by` VARCHAR(64) COMMENT '创建人',
  `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` VARCHAR(64) COMMENT '更新人',
  `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是',
  PRIMARY KEY (`id`),
  KEY `idx_batch_id` (`scan_batch_id`),
  KEY `idx_node_id` (`node_id`),
  KEY `idx_node_type` (`node_type`),
  KEY `idx_architecture_type` (`architecture_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='架构数据表';

-- 架构血缘关系表
CREATE TABLE IF NOT EXISTS `architecture_lineage` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `source_node_id` VARCHAR(200) NOT NULL COMMENT '源节点ID',
  `target_node_id` VARCHAR(200) NOT NULL COMMENT '目标节点ID',
  `relation_type` VARCHAR(50) NOT NULL COMMENT '关系类型：calls/depends_on/queries/contains',
  `relation_detail` TEXT COMMENT '关系详情（JSON格式）',
  `scan_batch_id` VARCHAR(100) NOT NULL COMMENT '扫描批次ID',
  `scan_time` DATETIME NOT NULL COMMENT '扫描时间',
  `created_by` VARCHAR(64) COMMENT '创建人',
  `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` VARCHAR(64) COMMENT '更新人',
  `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是',
  PRIMARY KEY (`id`),
  KEY `idx_batch_id` (`scan_batch_id`),
  KEY `idx_source_node` (`source_node_id`),
  KEY `idx_target_node` (`target_node_id`),
  KEY `idx_relation_type` (`relation_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='架构血缘关系表';
