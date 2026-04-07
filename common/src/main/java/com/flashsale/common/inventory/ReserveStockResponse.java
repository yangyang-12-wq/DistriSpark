package com.flashsale.common.inventory;

public class ReserveStockResponse {

    private boolean success;
    private boolean idempotent;
    private String code;
    private String message;
    private Long orderId;
    private Long productId;
    private Integer quantity;

    public static ReserveStockResponse success(Long orderId, Long productId, Integer quantity, boolean idempotent) {
        ReserveStockResponse response = new ReserveStockResponse();
        response.setSuccess(true);
        response.setIdempotent(idempotent);
        response.setCode("RESERVED");
        response.setMessage("stock reserved");
        response.setOrderId(orderId);
        response.setProductId(productId);
        response.setQuantity(quantity);
        return response;
    }

    public static ReserveStockResponse failure(String code, String message) {
        ReserveStockResponse response = new ReserveStockResponse();
        response.setSuccess(false);
        response.setCode(code);
        response.setMessage(message);
        return response;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public boolean isIdempotent() {
        return idempotent;
    }

    public void setIdempotent(boolean idempotent) {
        this.idempotent = idempotent;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
