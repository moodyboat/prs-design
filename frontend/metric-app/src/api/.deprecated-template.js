/**
 * 未使用API方法标准注释模板
 *
 * 使用说明：
 * 1. 复制本模板到需要标记的API方法上
 * 2. 根据实际情况修改 @todo 内容
 * 3. 注释掉函数体实现
 * 4. 保留 export 语句以便后续恢复
 *
 * @template
 */

/**
 * @deprecated 当前版本未使用，保留供未来功能扩展
 * @todo [描述需要实现的功能场景]
 * @example
 * // 使用场景示例：
 * // 在实现 XXX 功能时需要调用此方法
 * // 业务逻辑：[说明]
 *
 * @since v1.0
 * @author Claude
 * @date 2026-03-07
 *
 * @see [相关API文档链接]
 * @see [相关Issue链接]
 */
// export const methodName = (params) => {
//   /**
//    * 方法功能说明
//    * @param {Object} params - 参数说明
//    * @returns {Promise} 返回值说明
//    */
//   return request({
//     url: '/api/v1/endpoint',
//     method: 'get',
//     params
//   })
// }

// ============ 各类场景示例 ============

/**
 * @deprecated 功能未实现，暂未使用
 * @todo 实现数据质量检查功能后启用
 *
 * @example
 * // 使用场景：数据质量检查模块
 * // 需要实现：数据完整性、准确性、一致性校验
 */
// export const getDataQualityCheck = (params) => { }

/**
 * @deprecated 当前版本未使用，保留供未来功能扩展
 * @todo 实现字段详情功能时启用
 *
 * @example
 * // 使用场景：维度字段详情页
 * // 需要实现：查看字段元数据、使用统计、血缘关系
 */
// export const getDimensionField = (fieldCode) => { }

/**
 * @deprecated 请直接使用其他API中的对应方法
 * @see metric-base.js#create
 * @note 此方法是别名，为保持API一致性已废弃
 */
// export const create = (data) => createCompoundMetric(data)

/**
 * @deprecated 当前版本未使用
 * @todo 实现版本历史清理功能时启用
 *
 * @warning 此操作涉及数据删除，需要添加二次确认
 * @example
 * // 使用场景：版本管理
 * // 需要实现：清理N个月前的历史版本数据
 */
// export const cleanHistoryVersions = () => { }

/**
 * @deprecated 功能未实现，暂未使用
 * @todo 实现脚本自动生成功能时启用
 *
 * @example
 * // 使用场景：复合指标配置
 * // 需要实现：根据指标定义自动生成SQL脚本
 */
// export const autoGenerateScript = (metricCode) => { }
