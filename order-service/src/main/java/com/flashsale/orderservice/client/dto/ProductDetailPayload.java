package com.flashsale.orderservice.client.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ProductDetailPayload {

    private Long productId;
    private BigDecimal price;
    private BigDecimal seckillPrice;
    private Integer status;
    private Long activityId;
    private LocalDateTime seckillStartTime;
    private LocalDateTime seckillEndTime;

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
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
}
