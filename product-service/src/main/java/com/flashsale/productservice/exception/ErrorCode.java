package com.flashsale.productservice.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    INVALID_PARAM(1001, "请求参数错误", HttpStatus.BAD_REQUEST),
    PRODUCT_NOT_FOUND(2001, "商品不存在", HttpStatus.NOT_FOUND),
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
