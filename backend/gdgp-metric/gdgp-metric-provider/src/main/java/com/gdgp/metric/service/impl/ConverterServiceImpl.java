package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.gdgp.metric.converter.BeanConverter;
import com.gdgp.metric.service.ConverterService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 转换服务实现
 * <p>
 * 基于BeanConverter实现的通用转换服务
 *
 * @author Claude Code
 * @since 2026-03-09
 */
@Service
public class ConverterServiceImpl implements ConverterService {

    @Override
    public <E, D> D toDto(E entity, Class<D> dtoClass) {
        return BeanConverter.toDto(entity, dtoClass);
    }

    @Override
    public <E, D> D toDto(E entity, Class<D> dtoClass, String... ignoreFields) {
        return BeanConverter.toDto(entity, dtoClass, ignoreFields);
    }

    @Override
    public <D, E> E toEntity(D dto, Class<E> entityClass) {
        return BeanConverter.toEntity(dto, entityClass);
    }

    @Override
    public <E, V> V toVo(E entity, Class<V> voClass) {
        return BeanConverter.toVo(entity, voClass);
    }

    @Override
    public <D, V> V dtoToVo(D dto, Class<V> voClass) {
        return BeanConverter.dtoToVo(dto, voClass);
    }

    @Override
    public <E, D> List<D> toDtoList(List<E> entities, Class<D> dtoClass) {
        return BeanConverter.toDtoList(entities, dtoClass);
    }

    @Override
    public <E, V> List<V> toVoList(List<E> entities, Class<V> voClass) {
        return BeanConverter.toVoList(entities, voClass);
    }

    @Override
    public <D, V> List<V> dtoListToVoList(List<D> dtos, Class<V> voClass) {
        return BeanConverter.dtoListToVoList(dtos, voClass);
    }

    @Override
    public <E, D> IPage<D> toDtoPage(IPage<E> entityPage, Class<D> dtoClass) {
        return BeanConverter.toDtoPage(entityPage, dtoClass);
    }

    @Override
    public <E, V> IPage<V> toVoPage(IPage<E> entityPage, Class<V> voClass) {
        return BeanConverter.toVoPage(entityPage, voClass);
    }
}
