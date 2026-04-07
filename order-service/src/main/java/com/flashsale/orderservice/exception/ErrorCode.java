package com.flashsale.orderservice.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    INVALID_PARAM(1001, "Invalid request parameter", HttpStatus.BAD_REQUEST),
    PRODUCT_NOT_FOUND(2001, "Product not found", HttpStatus.NOT_FOUND),
    PRODUCT_NOT_AVAILABLE(2002, "Product is not available for seckill", HttpStatus.BAD_REQUEST),
    SECKILL_NOT_STARTED(2003, "Seckill has not started", HttpStatus.BAD_REQUEST),
    SECKILL_ALREADY_ENDED(2004, "Seckill has ended", HttpStatus.BAD_REQUEST),
    SOLD_OUT(2005, "Stock is not enough", HttpStatus.BAD_REQUEST),
    DUPLICATE_ORDER(2006, "Duplicate order is not allowed", HttpStatus.BAD_REQUEST),
    ORDER_NOT_FOUND(3001, "Order not found", HttpStatus.NOT_FOUND),
    ORDER_NOT_PAYABLE(3002, "Order status does not allow payment", HttpStatus.BAD_REQUEST),
    REMOTE_SERVICE_ERROR(4001, "Remote service call failed", HttpStatus.INTERNAL_SERVER_ERROR),
    MESSAGE_SEND_FAILED(4002, "Failed to publish stock confirmation message", HttpStatus.INTERNAL_SERVER_ERROR),
    PAYMENT_REQUEST_FAILED(4003, "Failed to accept payment request", HttpStatus.INTERNAL_SERVER_ERROR),
    SYSTEM_ERROR(5000, "System error", HttpStatus.INTERNAL_SERVER_ERROR);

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
