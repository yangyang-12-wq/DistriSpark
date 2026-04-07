package com.flashsale.paymentservice.dto.response;

import com.flashsale.paymentservice.domain.Payment;

import java.math.BigDecimal;

public class PaymentQueryResponse {

    private Long paymentId;
    private String paymentNo;
    private Long orderId;
    private Long userId;
    private BigDecimal paymentAmount;
    private String paymentStatus;
    private String notifyStatus;
    private Integer retryCount;
    private String lastError;

    public static PaymentQueryResponse from(Payment payment) {
        PaymentQueryResponse response = new PaymentQueryResponse();
        response.setPaymentId(payment.getPaymentId());
        response.setPaymentNo(payment.getPaymentNo());
        response.setOrderId(payment.getOrderId());
        response.setUserId(payment.getUserId());
        response.setPaymentAmount(payment.getPaymentAmount());
        response.setPaymentStatus(payment.getPaymentStatus());
        response.setNotifyStatus(payment.getNotifyStatus());
        response.setRetryCount(payment.getRetryCount());
        response.setLastError(payment.getLastError());
        return response;
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(Long paymentId) {
        this.paymentId = paymentId;
    }

    public String getPaymentNo() {
        return paymentNo;
    }

    public void setPaymentNo(String paymentNo) {
        this.paymentNo = paymentNo;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public BigDecimal getPaymentAmount() {
        return paymentAmount;
    }

    public void setPaymentAmount(BigDecimal paymentAmount) {
        this.paymentAmount = paymentAmount;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getNotifyStatus() {
        return notifyStatus;
    }

    public void setNotifyStatus(String notifyStatus) {
        this.notifyStatus = notifyStatus;
    }

    public Integer getRetryCount() {
        return retryCount;
    }

    public void setRetryCount(Integer retryCount) {
        this.retryCount = retryCount;
    }

    public String getLastError() {
        return lastError;
    }

    public void setLastError(String lastError) {
        this.lastError = lastError;
    }
}
