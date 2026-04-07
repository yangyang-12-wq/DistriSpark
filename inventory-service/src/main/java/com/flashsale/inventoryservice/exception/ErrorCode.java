package com.flashsale.inventoryservice.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    INVALID_PARAM(1001, "请求参数错误", HttpStatus.BAD_REQUEST),
    INVENTORY_NOT_FOUND(3001, "库存不存在", HttpStatus.NOT_FOUND),
    STOCK_NOT_ENOUGH(3002, "库存不足", HttpStatus.BAD_REQUEST),
    PURCHASE_LIMIT_EXCEEDED(3003, "超过限购次数", HttpStatus.BAD_REQUEST),
    RESERVATION_NOT_FOUND(3004, "库存预留记录不存在", HttpStatus.NOT_FOUND),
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
