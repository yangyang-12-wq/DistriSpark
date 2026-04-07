package com.flashsale.paymentservice.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    INVALID_PARAM(1001, "Invalid request parameter", HttpStatus.BAD_REQUEST),
    PAYMENT_NOT_FOUND(3001, "Payment not found", HttpStatus.NOT_FOUND),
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
