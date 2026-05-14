package com.literature.common.exception;

/**
 * 未登录异常（401）
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException() {
        super("未登录或登录已过期");
    }

    public UnauthorizedException(String message) {
        super(message);
    }
}
