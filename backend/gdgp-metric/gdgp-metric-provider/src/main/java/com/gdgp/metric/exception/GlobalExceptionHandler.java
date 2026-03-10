package com.gdgp.metric.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * <p>
 * 统一处理所有异常，避免每个Controller都重复try-catch
 *
 * @author Claude Code
 * @since 2026-03-10
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理业务异常
     */
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.OK)
    public com.gdgp.metric.common.Result<Void> handleBusinessException(
            BusinessException e,
            HttpServletRequest request) {

        log.warn("业务异常: {} - URI: {}", e.getMessage(), request.getRequestURI());
        return com.gdgp.metric.common.Result.error(e.getCode(), e.getMessage());
    }

    /**
     * 处理参数校验异常（@Valid）
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public com.gdgp.metric.common.Result<Void> handleValidationException(
            MethodArgumentNotValidException e,
            HttpServletRequest request) {

        String message = e.getBindingResult().getAllErrors().stream()
                .map(error -> {
                    if (error instanceof FieldError) {
                        FieldError fieldError = (FieldError) error;
                        return fieldError.getField() + ": " + fieldError.getDefaultMessage();
                    }
                    return error.getDefaultMessage();
                })
                .collect(Collectors.joining(", "));

        log.warn("参数校验失败: {} - URI: {}", message, request.getRequestURI());
        return com.gdgp.metric.common.Result.error(400, "参数校验失败: " + message);
    }

    /**
     * 处理约束违反异常（@Validated）
     */
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public com.gdgp.metric.common.Result<Void> handleConstraintViolationException(
            ConstraintViolationException e,
            HttpServletRequest request) {

        String message = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining(", "));

        log.warn("约束违反: {} - URI: {}", message, request.getRequestURI());
        return com.gdgp.metric.common.Result.error(400, "参数校验失败: " + message);
    }

    /**
     * 处理绑定异常
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public com.gdgp.metric.common.Result<Void> handleBindException(
            BindException e,
            HttpServletRequest request) {

        String message = e.getAllErrors().stream()
                .map(error -> {
                    if (error instanceof FieldError) {
                        FieldError fieldError = (FieldError) error;
                        return fieldError.getField() + ": " + fieldError.getDefaultMessage();
                    }
                    return error.getDefaultMessage();
                })
                .collect(Collectors.joining(", "));

        log.warn("参数绑定失败: {} - URI: {}", message, request.getRequestURI());
        return com.gdgp.metric.common.Result.error(400, "参数绑定失败: " + message);
    }

    /**
     * 处理所有未捕获的异常
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public com.gdgp.metric.common.Result<Void> handleException(
            Exception e,
            HttpServletRequest request) {

        log.error("系统异常: {} - URI: {}", e.getMessage(), request.getRequestURI(), e);
        return com.gdgp.metric.common.Result.error(500, "系统错误，请稍后重试");
    }
}
