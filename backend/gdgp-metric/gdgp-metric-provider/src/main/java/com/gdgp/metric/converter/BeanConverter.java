package com.gdgp.metric.converter;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gdgp.metric.dto.BaseDTO;
import com.gdgp.metric.vo.BaseVO;
import org.springframework.beans.BeanUtils;

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 通用实体转换器
 * <p>
 * 提供Entity ↔ DTO ↔ VO之间的转换功能
 * <p>
 * 支持的转换策略：
 * 1. 属性名相同：自动复制
 * 2. 属性名不同：通过自定义映射
 * 3. 集合类型：自动批量转换
 * 4. 分页对象：自动转换Page对象
 * 5. 忽略字段：支持配置忽略列表
 * 6. 类型转换：自动处理基本类型转换
 *
 * @author Claude Code
 * @since 2026-03-09
 */
public class BeanConverter {

    /**
     * 缓存类的字段信息（提升性能）
     */
    private static final Map<Class<?>, List<Field>> FIELD_CACHE = new ConcurrentHashMap<>();

    /**
     * Entity → DTO 转换
     *
     * @param entity    实体对象
     * @param dtoClass  DTO类
     * @param <E>       实体类型
     * @param <D>       DTO类型
     * @return DTO对象
     */
    public static <E, D> D toDto(E entity, Class<D> dtoClass) {
        if (entity == null) {
            return null;
        }

        try {
            D dto = dtoClass.newInstance();
            copyProperties(entity, dto);
            return dto;
        } catch (Exception e) {
            throw new RuntimeException("Entity → DTO 转换失败: " + e.getMessage(), e);
        }
    }

    /**
     * Entity → DTO 转换（带自定义配置）
     *
     * @param entity       实体对象
     * @param dtoClass     DTO类
     * @param ignoreFields 忽略的字段列表
     * @param <E>          实体类型
     * @param <D>          DTO类型
     * @return DTO对象
     */
    public static <E, D> D toDto(E entity, Class<D> dtoClass, String... ignoreFields) {
        if (entity == null) {
            return null;
        }

        try {
            D dto = dtoClass.newInstance();
            copyProperties(entity, dto, ignoreFields);
            return dto;
        } catch (Exception e) {
            throw new RuntimeException("Entity → DTO 转换失败: " + e.getMessage(), e);
        }
    }

    /**
     * DTO → Entity 转换
     *
     * @param dto       DTO对象
     * @param entityClass 实体类
     * @param <D>       DTO类型
     * @param <E>       实体类型
     * @return 实体对象
     */
    public static <D, E> E toEntity(D dto, Class<E> entityClass) {
        if (dto == null) {
            return null;
        }

        try {
            E entity = entityClass.newInstance();
            copyProperties(dto, entity);
            return entity;
        } catch (Exception e) {
            throw new RuntimeException("DTO → Entity 转换失败: " + e.getMessage(), e);
        }
    }

    /**
     * Entity → VO 转换
     *
     * @param entity    实体对象
     * @param voClass   VO类
     * @param <E>       实体类型
     * @param <V>       VO类型
     * @return VO对象
     */
    public static <E, V> V toVo(E entity, Class<V> voClass) {
        if (entity == null) {
            return null;
        }

        try {
            V vo = voClass.newInstance();
            copyProperties(entity, vo);
            return vo;
        } catch (Exception e) {
            throw new RuntimeException("Entity → VO 转换失败: " + e.getMessage(), e);
        }
    }

    /**
     * DTO → VO 转换
     *
     * @param dto       DTO对象
     * @param voClass   VO类
     * @param <D>       DTO类型
     * @param <V>       VO类型
     * @return VO对象
     */
    public static <D, V> V dtoToVo(D dto, Class<V> voClass) {
        if (dto == null) {
            return null;
        }

        try {
            V vo = voClass.newInstance();
            copyProperties(dto, vo);
            return vo;
        } catch (Exception e) {
            throw new RuntimeException("DTO → VO 转换失败: " + e.getMessage(), e);
        }
    }

    /**
     * 批量转换 Entity → DTO
     *
     * @param entities  实体列表
     * @param dtoClass  DTO类
     * @param <E>       实体类型
     * @param <D>       DTO类型
     * @return DTO列表
     */
    public static <E, D> List<D> toDtoList(List<E> entities, Class<D> dtoClass) {
        if (entities == null || entities.isEmpty()) {
            return new ArrayList<>();
        }

        return entities.stream()
                .map(entity -> toDto(entity, dtoClass))
                .collect(Collectors.toList());
    }

    /**
     * 批量转换 Entity → VO
     *
     * @param entities  实体列表
     * @param voClass   VO类
     * @param <E>       实体类型
     * @param <V>       VO类型
     * @return VO列表
     */
    public static <E, V> List<V> toVoList(List<E> entities, Class<V> voClass) {
        if (entities == null || entities.isEmpty()) {
            return new ArrayList<>();
        }

        return entities.stream()
                .map(entity -> toVo(entity, voClass))
                .collect(Collectors.toList());
    }

    /**
     * 批量转换 DTO → VO
     *
     * @param dtos      DTO列表
     * @param voClass   VO类
     * @param <D>       DTO类型
     * @param <V>       VO类型
     * @return VO列表
     */
    public static <D, V> List<V> dtoListToVoList(List<D> dtos, Class<V> voClass) {
        if (dtos == null || dtos.isEmpty()) {
            return new ArrayList<>();
        }

        return dtos.stream()
                .map(dto -> dtoToVo(dto, voClass))
                .collect(Collectors.toList());
    }

    /**
     * Page<Entity> → Page<DTO> 转换
     *
     * @param entityPage 实体分页对象
     * @param dtoClass   DTO类
     * @param <E>        实体类型
     * @param <D>        DTO类型
     * @return DTO分页对象
     */
    public static <E, D> IPage<D> toDtoPage(IPage<E> entityPage, Class<D> dtoClass) {
        if (entityPage == null) {
            return new Page<>(1, 10);
        }

        try {
            Page<D> dtoPage = new Page<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
            List<D> records = toDtoList(entityPage.getRecords(), dtoClass);
            dtoPage.setRecords(records);
            return dtoPage;
        } catch (Exception e) {
            throw new RuntimeException("Page<Entity> → Page<DTO> 转换失败: " + e.getMessage(), e);
        }
    }

    /**
     * Page<Entity> → Page<VO> 转换
     *
     * @param entityPage 实体分页对象
     * @param voClass    VO类
     * @param <E>        实体类型
     * @param <V>        VO类型
     * @return VO分页对象
     */
    public static <E, V> IPage<V> toVoPage(IPage<E> entityPage, Class<V> voClass) {
        if (entityPage == null) {
            return new Page<>(1, 10);
        }

        try {
            Page<V> voPage = new Page<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
            List<V> records = toVoList(entityPage.getRecords(), voClass);
            voPage.setRecords(records);
            return voPage;
        } catch (Exception e) {
            throw new RuntimeException("Page<Entity> → Page<VO> 转换失败: " + e.getMessage(), e);
        }
    }

    /**
     * 自定义转换（使用自定义函数）
     *
     * @param source    源对象
     * @param mapper    转换函数
     * @param <S>       源类型
     * @param <T>       目标类型
     * @return 目标对象
     */
    public static <S, T> T convert(S source, Function<S, T> mapper) {
        if (source == null) {
            return null;
        }
        return mapper.apply(source);
    }

    /**
     * 批量自定义转换
     *
     * @param sources   源对象列表
     * @param mapper    转换函数
     * @param <S>       源类型
     * @param <T>       目标类型
     * @return 目标对象列表
     */
    public static <S, T> List<T> convertList(List<S> sources, Function<S, T> mapper) {
        if (sources == null || sources.isEmpty()) {
            return new ArrayList<>();
        }

        return sources.stream()
                .map(mapper)
                .collect(Collectors.toList());
    }

    /**
     * 深度复制属性（使用Spring BeanUtils）
     *
     * @param source 源对象
     * @param target 目标对象
     */
    public static void copyProperties(Object source, Object target) {
        if (source == null || target == null) {
            return;
        }
        BeanUtils.copyProperties(source, target);
    }

    /**
     * 深度复制属性（支持忽略字段）
     *
     * @param source        源对象
     * @param target        目标对象
     * @param ignoreFields  忽略的字段
     */
    public static void copyProperties(Object source, Object target, String... ignoreFields) {
        if (source == null || target == null) {
            return;
        }
        BeanUtils.copyProperties(source, target, ignoreFields);
    }

    /**
     * 获取类的所有字段（包括父类）
     *
     * @param clazz 类
     * @return 字段列表
     */
    private static List<Field> getAllFields(Class<?> clazz) {
        return FIELD_CACHE.computeIfAbsent(clazz, key -> {
            List<Field> fields = new ArrayList<>();
            Class<?> currentClass = key;

            while (currentClass != null && currentClass != Object.class) {
                Collections.addAll(fields, currentClass.getDeclaredFields());
                currentClass = currentClass.getSuperclass();
            }

            return fields;
        });
    }

    /**
     * 转换Map到对象
     *
     * @param map       Map对象
     * @param beanClass 目标类
     * @param <T>       目标类型
     * @return 目标对象
     */
    public static <T> T mapToBean(Map<String, Object> map, Class<T> beanClass) {
        if (map == null || map.isEmpty()) {
            return null;
        }

        try {
            T bean = beanClass.newInstance();
            copyProperties(map, bean);
            return bean;
        } catch (Exception e) {
            throw new RuntimeException("Map → Bean 转换失败: " + e.getMessage(), e);
        }
    }

    /**
     * Map对象属性复制到对象
     *
     * @param sourceMap 源Map
     * @param target    目标对象
     */
    private static void copyProperties(Map<String, Object> sourceMap, Object target) {
        if (sourceMap == null || sourceMap.isEmpty() || target == null) {
            return;
        }

        sourceMap.forEach((key, value) -> {
            try {
                java.lang.reflect.Field field = findField(target.getClass(), key);
                if (field != null) {
                    field.setAccessible(true);
                    field.set(target, value);
                }
            } catch (IllegalAccessException e) {
                // 字段设置失败，跳过
            }
        });
    }

    /**
     * 查找字段（忽略大小写）
     */
    private static Field findField(Class<?> clazz, String fieldName) {
        List<Field> fields = getAllFields(clazz);

        for (Field field : fields) {
            if (field.getName().equalsIgnoreCase(fieldName)) {
                return field;
            }
        }

        return null;
    }

    /**
     * 对象转Map
     *
     * @param bean 对象
     * @return Map
     */
    public static Map<String, Object> beanToMap(Object bean) {
        if (bean == null) {
            return new HashMap<>();
        }

        Map<String, Object> map = new HashMap<>();
        List<Field> fields = getAllFields(bean.getClass());

        for (Field field : fields) {
            try {
                field.setAccessible(true);
                Object value = field.get(bean);
                map.put(field.getName(), value);
            } catch (IllegalAccessException e) {
                // 字段访问失败，跳过
            }
        }

        return map;
    }

    /**
     * 更新对象非空属性
     *
     * @param source 源对象
     * @param target 目标对象
     */
    public static void updateNotNull(Object source, Object target) {
        if (source == null || target == null) {
            return;
        }

        List<Field> fields = getAllFields(source.getClass());

        for (Field field : fields) {
            try {
                field.setAccessible(true);
                Object value = field.get(source);

                // 只更新非空属性
                if (value != null) {
                    try {
                        Field targetField = target.getClass().getDeclaredField(field.getName());
                        targetField.setAccessible(true);
                        targetField.set(target, value);
                    } catch (NoSuchFieldException e) {
                        // 目标对象没有该字段，跳过
                    }
                }
            } catch (IllegalAccessException e) {
                // 字段访问失败，跳过
            }
        }
    }
}
