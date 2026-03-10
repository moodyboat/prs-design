package com.gdgp.metric.exception;

/**
 * 业务异常
 * <p>
 * 用于封装业务逻辑错误，会被全局异常处理器捕获并返回友好的错误信息
 *
 * @author Claude Code
 * @since 2026-03-10
 */
public class BusinessException extends RuntimeException {

    private Integer code;
    private String message;

    /**
     * 构造函数
     *
     * @param message 错误消息
     */
    public BusinessException(String message) {
        super(message);
        this.code = -1;
        this.message = message;
    }

    /**
     * 构造函数
     *
     * @param code    错误码
     * @param message 错误消息
     */
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    /**
     * 构造函数（带原因）
     *
     * @param message 错误消息
     * @param cause   原因
     */
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
        this.code = -1;
        this.message = message;
    }

    /**
     * 构造函数（带原因和错误码）
     *
     * @param code    错误码
     * @param message 错误消息
     * @param cause   原因
     */
    public BusinessException(Integer code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
