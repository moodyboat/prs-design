package com.gdgp.metric.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.gdgp.metric.converter.BeanConverter;

import java.util.List;

/**
 * 转换服务接口
 * <p>
 * 提供Entity ↔ DTO ↔ VO之间的转换功能
 * <p>
 * 使用场景：
 * 1. Controller层：Entity → DTO/VO
 * 2. Service层：DTO → Entity
 * 3. 跨层传递：DTO ↔ VO
 *
 * @author Claude Code
 * @since 2026-03-09
 */
public interface ConverterService {

    /**
     * Entity → DTO
     *
     * @param entity   实体对象
     * @param dtoClass DTO类
     * @param <E>      实体类型
     * @param <D>      DTO类型
     * @return DTO对象
     */
    <E, D> D toDto(E entity, Class<D> dtoClass);

    /**
     * Entity → DTO（忽略字段）
     *
     * @param entity       实体对象
     * @param dtoClass     DTO类
     * @param ignoreFields 忽略的字段
     * @param <E>          实体类型
     * @param <D>          DTO类型
     * @return DTO对象
     */
    <E, D> D toDto(E entity, Class<D> dtoClass, String... ignoreFields);

    /**
     * DTO → Entity
     *
     * @param dto         DTO对象
     * @param entityClass 实体类
     * @param <D>         DTO类型
     * @param <E>         实体类型
     * @return 实体对象
     */
    <D, E> E toEntity(D dto, Class<E> entityClass);

    /**
     * Entity → VO
     *
     * @param entity   实体对象
     * @param voClass  VO类
     * @param <E>      实体类型
     * @param <V>      VO类型
     * @return VO对象
     */
    <E, V> V toVo(E entity, Class<V> voClass);

    /**
     * DTO → VO
     *
     * @param dto     DTO对象
     * @param voClass VO类
     * @param <D>     DTO类型
     * @param <V>     VO类型
     * @return VO对象
     */
    <D, V> V dtoToVo(D dto, Class<V> voClass);

    /**
     * 批量 Entity → DTO
     *
     * @param entities 实体列表
     * @param dtoClass DTO类
     * @param <E>      实体类型
     * @param <D>      DTO类型
     * @return DTO列表
     */
    <E, D> List<D> toDtoList(List<E> entities, Class<D> dtoClass);

    /**
     * 批量 Entity → VO
     *
     * @param entities 实体列表
     * @param voClass  VO类
     * @param <E>      实体类型
     * @param <V>      VO类型
     * @return VO列表
     */
    <E, V> List<V> toVoList(List<E> entities, Class<V> voClass);

    /**
     * 批量 DTO → VO
     *
     * @param dtos    DTO列表
     * @param voClass VO类
     * @param <D>     DTO类型
     * @param <V>     VO类型
     * @return VO列表
     */
    <D, V> List<V> dtoListToVoList(List<D> dtos, Class<V> voClass);

    /**
     * Page<Entity> → Page<DTO>
     *
     * @param entityPage 实体分页对象
     * @param dtoClass   DTO类
     * @param <E>        实体类型
     * @param <D>        DTO类型
     * @return DTO分页对象
     */
    <E, D> IPage<D> toDtoPage(IPage<E> entityPage, Class<D> dtoClass);

    /**
     * Page<Entity> → Page<VO>
     *
     * @param entityPage 实体分页对象
     * @param voClass    VO类
     * @param <E>        实体类型
     * @param <V>        VO类型
     * @return VO分页对象
     */
    <E, V> IPage<V> toVoPage(IPage<E> entityPage, Class<V> voClass);
}
