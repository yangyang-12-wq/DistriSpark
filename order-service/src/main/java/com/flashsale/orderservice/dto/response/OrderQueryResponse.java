package com.flashsale.orderservice.dto.response;

import com.flashsale.orderservice.domain.Order;
import com.flashsale.orderservice.support.OrderStatus;

import java.math.BigDecimal;

public class OrderQueryResponse {

    private Long orderId;
    private String orderNo;
    private Long userId;
    private Long productId;
    private Long activityId;
    private Integer quantity;
    private BigDecimal orderAmount;
    private String orderStatus;
    private String statusMessage;

    public static OrderQueryResponse fromOrder(Order order) {
        OrderQueryResponse response = new OrderQueryResponse();
        response.setOrderId(order.getOrderId());
        response.setOrderNo(order.getOrderNo());
        response.setUserId(order.getUserId());
        response.setProductId(order.getProductId());
        response.setActivityId(order.getActivityId());
        response.setQuantity(order.getQuantity());
        response.setOrderAmount(order.getOrderAmount());
        response.setOrderStatus(order.getOrderStatus());
        response.setStatusMessage(resolveStatusMessage(order.getOrderStatus(), order.getStatusReason()));
        return response;
    }

    private static String resolveStatusMessage(String orderStatus, String statusReason) {
        if (statusReason != null && !statusReason.isBlank()) {
            return statusReason;
        }
        if (OrderStatus.PENDING_STOCK.name().equals(orderStatus)) {
            return "Awaiting stock confirmation";
        }
        if (OrderStatus.CREATED.name().equals(orderStatus)) {
            return "Order created";
        }
        if (OrderStatus.PAID.name().equals(orderStatus)) {
            return "Payment succeeded";
        }
        if (OrderStatus.PAY_FAILED.name().equals(orderStatus)) {
            return "Payment failed";
        }
        if (OrderStatus.FAILED.name().equals(orderStatus)) {
            return "Order failed";
        }
        return orderStatus;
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

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Long getActivityId() {
        return activityId;
    }

    public void setActivityId(Long activityId) {
        this.activityId = activityId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getOrderAmount() {
        return orderAmount;
    }

    public void setOrderAmount(BigDecimal orderAmount) {
        this.orderAmount = orderAmount;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public void setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
    }
}
