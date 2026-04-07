package com.flashsale.inventoryservice.dto.response;

import com.flashsale.inventoryservice.domain.StockReservation;

public class StockReservationResponse {

    private Long orderId;
    private Long userId;
    private Long productId;
    private Long activityId;
    private Integer quantity;
    private String reservationStatus;
    private String eventStatus;
    private String failureReason;

    public static StockReservationResponse from(StockReservation reservation) {
        StockReservationResponse response = new StockReservationResponse();
        response.setOrderId(reservation.getOrderId());
        response.setUserId(reservation.getUserId());
        response.setProductId(reservation.getProductId());
        response.setActivityId(reservation.getActivityId());
        response.setQuantity(reservation.getQuantity());
        response.setReservationStatus(reservation.getReservationStatus());
        response.setEventStatus(reservation.getEventStatus());
        response.setFailureReason(reservation.getFailureReason());
        return response;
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

    public String getReservationStatus() {
        return reservationStatus;
    }

    public void setReservationStatus(String reservationStatus) {
        this.reservationStatus = reservationStatus;
    }

    public String getEventStatus() {
        return eventStatus;
    }

    public void setEventStatus(String eventStatus) {
        this.eventStatus = eventStatus;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }
}
