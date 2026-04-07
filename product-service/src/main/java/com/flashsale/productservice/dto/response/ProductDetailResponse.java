package com.flashsale.productservice.dto.response;

import com.flashsale.productservice.domain.Product;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ProductDetailResponse {

    private Long productId;
    private String productName;
    private String description;
    private BigDecimal price;
    private BigDecimal seckillPrice;
    private Integer status;
    private Long activityId;
    private LocalDateTime seckillStartTime;
    private LocalDateTime seckillEndTime;
    private String servedBy;
    private boolean fromCache;

    public static ProductDetailResponse from(Product product, String servedBy, boolean fromCache) {
        ProductDetailResponse response = new ProductDetailResponse();
        response.setProductId(product.getProductId());
        response.setProductName(product.getProductName());
        response.setDescription(product.getDescription());
        response.setPrice(product.getPrice());
        response.setSeckillPrice(product.getSeckillPrice());
        response.setStatus(product.getStatus());
        response.setActivityId(product.getActivityId());
        response.setSeckillStartTime(product.getSeckillStartTime());
        response.setSeckillEndTime(product.getSeckillEndTime());
        response.setServedBy(servedBy);
        response.setFromCache(fromCache);
        return response;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getSeckillPrice() {
        return seckillPrice;
    }

    public void setSeckillPrice(BigDecimal seckillPrice) {
        this.seckillPrice = seckillPrice;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Long getActivityId() {
        return activityId;
    }

    public void setActivityId(Long activityId) {
        this.activityId = activityId;
    }

    public LocalDateTime getSeckillStartTime() {
        return seckillStartTime;
    }

    public void setSeckillStartTime(LocalDateTime seckillStartTime) {
        this.seckillStartTime = seckillStartTime;
    }

    public LocalDateTime getSeckillEndTime() {
        return seckillEndTime;
    }

    public void setSeckillEndTime(LocalDateTime seckillEndTime) {
        this.seckillEndTime = seckillEndTime;
    }

    public String getServedBy() {
        return servedBy;
    }

    public void setServedBy(String servedBy) {
        this.servedBy = servedBy;
    }

    public boolean isFromCache() {
        return fromCache;
    }

    public void setFromCache(boolean fromCache) {
        this.fromCache = fromCache;
    }
}
