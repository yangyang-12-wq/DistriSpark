package com.flashsale.userservice.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    INVALID_PARAM(1001, "请求参数错误", HttpStatus.BAD_REQUEST),
    USER_ALREADY_EXISTS(2001, "用户名已存在", HttpStatus.CONFLICT),
    USER_NOT_FOUND(2002, "用户不存在", HttpStatus.NOT_FOUND),
    USERNAME_OR_PASSWORD_ERROR(2003, "用户名或密码错误", HttpStatus.UNAUTHORIZED),
    SYSTEM_ERROR(5000, "系统异常", HttpStatus.INTERNAL_SERVER_ERROR);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

    ErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }
}
