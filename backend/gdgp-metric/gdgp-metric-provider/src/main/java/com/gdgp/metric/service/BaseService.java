package com.gdgp.metric.service;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gdgp.metric.context.UserContext;
import com.gdgp.metric.converter.BeanConverter;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 基础服务类
 * 所有 ServiceImpl 的公共基类，提供通用功能：
 *
 * 1. 自动填充公共字段：
 *    - createdBy / createdTime（保存时）
 *    - updatedBy / updatedTime（更新时）
 *
 * 2. 通用业务逻辑：
 *    - 软删除过滤
 *    - 时间字段自动填充
 *
 * 3. 统一事务管理
 *
 * 4. Entity ↔ DTO ↔ VO 转换
 *    - 提供便捷的转换方法
 *    - 支持批量转换和分页转换
 *
 * @param <M> Mapper 接口
 * @param <E> Entity 实体类
 */
public abstract class BaseService<M extends BaseMapper<E>, E> extends ServiceImpl<M, E> {

    /**
     * 转换服务（延迟加载）
     */
    private ConverterService converterService;

    /**
     * 保存实体（自动填充创建字段）
     *
     * @param entity 实体对象
     * @return 是否保存成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean save(E entity) {
        fillCreatedFields(entity);
        return super.save(entity);
    }

    /**
     * 批量保存实体（自动填充创建字段）
     *
     * @param entityList 实体列表
     * @return是否保存成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveBatch(java.util.Collection<E> entityList) {
        if (entityList != null && !entityList.isEmpty()) {
            for (E entity : entityList) {
                fillCreatedFields(entity);
            }
        }
        return super.saveBatch(entityList);
    }

    /**
     * 根据ID更新实体（自动填充更新字段）
     *
     * @param entity 实体对象
     * @return 是否更新成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateById(E entity) {
        fillUpdatedFields(entity);
        return super.updateById(entity);
    }

    /**
     * 填充创建字段
     * 在保存实体时自动调用
     *
     * @param entity 实体对象
     */
    protected void fillCreatedFields(E entity) {
        try {
            // 使用反射填充字段（避免依赖具体 Entity 类型）
            java.lang.reflect.Field createdByField = entity.getClass().getSuperclass().getDeclaredField("createdBy");
            createdByField.setAccessible(true);
            if (createdByField.get(entity) == null) {
                createdByField.set(entity, UserContext.getCurrentUsername());
            }

            java.lang.reflect.Field createdTimeField = entity.getClass().getSuperclass().getDeclaredField("createdTime");
            createdTimeField.setAccessible(true);
            if (createdTimeField.get(entity) == null) {
                createdTimeField.set(entity, LocalDateTime.now());
            }

            java.lang.reflect.Field isDeletedField = entity.getClass().getSuperclass().getDeclaredField("isDeleted");
            isDeletedField.setAccessible(true);
            if (isDeletedField.get(entity) == null) {
                isDeletedField.set(entity, 0);
            }
        } catch (Exception e) {
            // 如果反射失败，忽略异常（可能字段不存在）
            // 子类可以覆盖此方法提供自定义实现
        }
    }

    /**
     * 填充更新字段
     * 在更新实体时自动调用
     *
     * @param entity 实体对象
     */
    protected void fillUpdatedFields(E entity) {
        try {
            // 使用反射填充字段
            java.lang.reflect.Field updatedByField = entity.getClass().getSuperclass().getDeclaredField("updatedBy");
            updatedByField.setAccessible(true);
            updatedByField.set(entity, UserContext.getCurrentUsername());

            java.lang.reflect.Field updatedTimeField = entity.getClass().getSuperclass().getDeclaredField("updatedTime");
            updatedTimeField.setAccessible(true);
            updatedTimeField.set(entity, LocalDateTime.now());
        } catch (Exception e) {
            // 如果反射失败，忽略异常
        }
    }

    // ========== Entity ↔ DTO ↔ VO 转换方法 ==========

    /**
     * Entity → DTO 转换
     *
     * @param entity   实体对象
     * @param dtoClass DTO类
     * @param <D>      DTO类型
     * @return DTO对象
     */
    protected <D> D toDto(E entity, Class<D> dtoClass) {
        return BeanConverter.toDto(entity, dtoClass);
    }

    /**
     * Entity → DTO 转换（忽略字段）
     *
     * @param entity       实体对象
     * @param dtoClass     DTO类
     * @param ignoreFields 忽略的字段
     * @param <D>          DTO类型
     * @return DTO对象
     */
    protected <D> D toDto(E entity, Class<D> dtoClass, String... ignoreFields) {
        return BeanConverter.toDto(entity, dtoClass, ignoreFields);
    }

    /**
     * DTO → Entity 转换
     *
     * @param dto         DTO对象
     * @param entityClass 实体类
     * @param <D>         DTO类型
     * @return 实体对象
     */
    protected <D> E toEntity(D dto, Class<E> entityClass) {
        return BeanConverter.toEntity(dto, entityClass);
    }

    /**
     * Entity → VO 转换
     *
     * @param entity   实体对象
     * @param voClass  VO类
     * @param <V>      VO类型
     * @return VO对象
     */
    protected <V> V toVo(E entity, Class<V> voClass) {
        return BeanConverter.toVo(entity, voClass);
    }

    /**
     * 批量 Entity → DTO 转换
     *
     * @param entities  实体列表
     * @param dtoClass  DTO类
     * @param <D>       DTO类型
     * @return DTO列表
     */
    protected <D> List<D> toDtoList(List<E> entities, Class<D> dtoClass) {
        return BeanConverter.toDtoList(entities, dtoClass);
    }

    /**
     * 批量 Entity → VO 转换
     *
     * @param entities  实体列表
     * @param voClass   VO类
     * @param <V>       VO类型
     * @return VO列表
     */
    protected <V> List<V> toVoList(List<E> entities, Class<V> voClass) {
        return BeanConverter.toVoList(entities, voClass);
    }

    /**
     * Page<Entity> → Page<DTO> 转换
     *
     * @param entityPage 实体分页对象
     * @param dtoClass   DTO类
     * @param <D>        DTO类型
     * @return DTO分页对象
     */
    protected <D> IPage<D> toDtoPage(IPage<E> entityPage, Class<D> dtoClass) {
        return BeanConverter.toDtoPage(entityPage, dtoClass);
    }

    /**
     * Page<Entity> → Page<VO> 转换
     *
     * @param entityPage 实体分页对象
     * @param voClass    VO类
     * @param <V>        VO类型
     * @return VO分页对象
     */
    protected <V> IPage<V> toVoPage(IPage<E> entityPage, Class<V> voClass) {
        return BeanConverter.toVoPage(entityPage, voClass);
    }
}
