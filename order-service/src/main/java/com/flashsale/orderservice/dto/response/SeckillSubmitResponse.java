package com.flashsale.orderservice.dto.response;

public class SeckillSubmitResponse {

    private Long orderId;
    private String orderNo;
    private String orderStatus;
    private String message;

    public SeckillSubmitResponse() {
    }

    public SeckillSubmitResponse(Long orderId, String orderNo, String orderStatus, String message) {
        this.orderId = orderId;
        this.orderNo = orderNo;
        this.orderStatus = orderStatus;
        this.message = message;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
