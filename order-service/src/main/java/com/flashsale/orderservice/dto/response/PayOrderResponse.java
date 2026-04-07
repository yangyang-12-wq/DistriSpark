package com.flashsale.orderservice.dto.response;

import com.flashsale.common.payment.PaymentSubmitResponse;

public class PayOrderResponse {

    private Long orderId;
    private Long paymentId;
    private String paymentNo;
    private String paymentStatus;
    private String message;
    private boolean idempotent;

    public static PayOrderResponse from(PaymentSubmitResponse response) {
        PayOrderResponse payOrderResponse = new PayOrderResponse();
        payOrderResponse.setOrderId(response.getOrderId());
        payOrderResponse.setPaymentId(response.getPaymentId());
        payOrderResponse.setPaymentNo(response.getPaymentNo());
        payOrderResponse.setPaymentStatus(response.getPaymentStatus());
        payOrderResponse.setMessage(response.getMessage());
        payOrderResponse.setIdempotent(response.isIdempotent());
        return payOrderResponse;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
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

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isIdempotent() {
        return idempotent;
    }

    public void setIdempotent(boolean idempotent) {
        this.idempotent = idempotent;
    }
}
