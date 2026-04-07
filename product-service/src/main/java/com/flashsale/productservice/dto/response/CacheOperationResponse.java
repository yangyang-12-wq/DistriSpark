package com.flashsale.productservice.dto.response;

public class CacheOperationResponse {

    private Long productId;
    private boolean cleared;
    private String servedBy;

    public CacheOperationResponse(Long productId, boolean cleared, String servedBy) {
        this.productId = productId;
        this.cleared = cleared;
        this.servedBy = servedBy;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public boolean isCleared() {
        return cleared;
    }

    public void setCleared(boolean cleared) {
        this.cleared = cleared;
    }

    public String getServedBy() {
        return servedBy;
    }

    public void setServedBy(String servedBy) {
        this.servedBy = servedBy;
    }
}
