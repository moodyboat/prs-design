package com.gdgp.metric.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * BaseController基础控制器
 * <p>
 * 提供通用的分页查询方法，减少子Controller中的重复代码
 * </p>
 *
 * @param <T> 实体类型
 * @author Claude Code
 * @since 2026-03-07
 */
public abstract class BaseController<T> {

    protected final Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 通用分页查询方法
     *
     * @param service  Service实例
     * @param query    查询条件对象（包含current, size等分页参数）
     * @param wrapperConsumer LambdaQueryWrapper构建函数
     * @param <S>      Service类型
     * @return 分页结果
     */
    protected <S extends IService<T>> IPage<T> pageQuery(
            S service,
            PageQuery query,
            Consumer<LambdaQueryWrapper<T>> wrapperConsumer) {

        // 构建分页对象
        Page<T> page = new Page<>(
                query.getCurrent() != null ? query.getCurrent() : 1,
                query.getSize() != null ? query.getSize() : 10
        );

        // 构建查询条件
        LambdaQueryWrapper<T> wrapper = new LambdaQueryWrapper<>();
        wrapperConsumer.accept(wrapper);

        // 执行分页查询
        IPage<T> result = service.page(page, wrapper);

        logger.debug("分页查询结果: current={}, size={}, total={}",
                result.getCurrent(), result.getSize(), result.getTotal());

        return result;
    }


    /**
     * 分页查询参数基类
     */
    public static class PageQuery {
        private Integer current = 1;
        private Integer size = 10;
        private String keyword;
        private String sortBy;
        private String sortOrder = "desc";

        public Integer getCurrent() {
            return current;
        }

        public void setCurrent(Integer current) {
            this.current = current;
        }

        public Integer getSize() {
            return size;
        }

        public void setSize(Integer size) {
            this.size = size;
        }

        public String getKeyword() {
            return keyword;
        }

        public void setKeyword(String keyword) {
            this.keyword = keyword;
        }

        public String getSortBy() {
            return sortBy;
        }

        public void setSortBy(String sortBy) {
            this.sortBy = sortBy;
        }

        public String getSortOrder() {
            return sortOrder;
        }

        public void setSortOrder(String sortOrder) {
            this.sortOrder = sortOrder;
        }
    }
}
