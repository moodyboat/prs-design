package com.gdgp.metric.util;

import com.gdgp.metric.common.Result;

/**
 * 统一响应构建器
 * <p>
 * 简化Result对象的创建，提供链式调用
 * 支持成功、失败、分页等多种场景
 *
 * @author Claude Code
 * @since 2026-03-10
 */
public class ResultBuilder<T> {

    private Integer code;
    private String message;
    private T data;
    private Long timestamp;

    private ResultBuilder() {
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 创建构建器
     */
    public static <T> ResultBuilder<T> of() {
        return new ResultBuilder<>();
    }

    /**
     * 设置成功状态
     */
    public ResultBuilder<T> success() {
        this.code = 0;
        this.message = "操作成功";
        return this;
    }

    /**
     * 设置成功状态并指定消息
     */
    public ResultBuilder<T> success(String message) {
        this.code = 0;
        this.message = message;
        return this;
    }

    /**
     * 设置失败状态
     */
    public ResultBuilder<T> error() {
        this.code = -1;
        this.message = "操作失败";
        return this;
    }

    /**
     * 设置失败状态并指定消息
     */
    public ResultBuilder<T> error(String message) {
        this.code = -1;
        this.message = message;
        return this;
    }

    /**
     * 设置失败状态并指定错误码和消息
     */
    public ResultBuilder<T> error(Integer code, String message) {
        this.code = code;
        this.message = message;
        return this;
    }

    /**
     * 设置响应数据
     */
    public ResultBuilder<T> data(T data) {
        this.data = data;
        return this;
    }

    /**
     * 设置消息
     */
    public ResultBuilder<T> message(String message) {
        this.message = message;
        return this;
    }

    /**
     * 设置错误码
     */
    public ResultBuilder<T> code(Integer code) {
        this.code = code;
        return this;
    }

    /**
     * 构建Result对象
     */
    public Result<T> build() {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        result.setData(data);
        result.setTimestamp(timestamp);
        return result;
    }

    // ========== 快捷静态方法 ==========

    /**
     * 快速创建成功响应（无数据）
     */
    public static <T> Result<T> ok() {
        return Result.success();
    }

    /**
     * 快速创建成功响应（带数据）
     */
    public static <T> Result<T> ok(T data) {
        return Result.success(data);
    }

    /**
     * 快速创建成功响应（带消息和数据）
     */
    public static <T> Result<T> ok(String message, T data) {
        return Result.success(message, data);
    }

    /**
     * 快速创建失败响应（默认消息）
     */
    public static <T> Result<T> fail() {
        return Result.error("操作失败");
    }

    /**
     * 快速创建失败响应（指定消息）
     */
    public static <T> Result<T> fail(String message) {
        return Result.error(message);
    }

    /**
     * 快速创建失败响应（指定错误码和消息）
     */
    public static <T> Result<T> fail(Integer code, String message) {
        return Result.error(code, message);
    }

    /**
     * 创建分页响应（Result包装）
     */
    public static <T> Result<com.baomidou.mybatisplus.core.metadata.IPage<T>> okPage(
            com.baomidou.mybatisplus.core.metadata.IPage<T> pageData) {
        return ok("查询成功", pageData);
    }

    /**
     * 创建分页响应（带消息）
     */
    public static <T> Result<com.baomidou.mybatisplus.core.metadata.IPage<T>> okPage(
            String message,
            com.baomidou.mybatisplus.core.metadata.IPage<T> pageData) {
        return ok(message, pageData);
    }
}
