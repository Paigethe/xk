package com.literature.common.exception;

/**
 * 权限不足异常（403）
 */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException() {
        super("无权限访问该资源");
    }

    public ForbiddenException(String message) {
        super(message);
    }
}
