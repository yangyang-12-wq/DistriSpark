package com.flashsale.productservice.dto.response;

import com.flashsale.productservice.domain.Product;

import java.math.BigDecimal;

public class ProductSummaryResponse {

    private Long productId;
    private String productName;
    private String description;
    private BigDecimal price;
    private BigDecimal seckillPrice;
    private String servedBy;

    public static ProductSummaryResponse from(Product product, String servedBy) {
        ProductSummaryResponse response = new ProductSummaryResponse();
        response.setProductId(product.getProductId());
        response.setProductName(product.getProductName());
        response.setDescription(product.getDescription());
        response.setPrice(product.getPrice());
        response.setSeckillPrice(product.getSeckillPrice());
        response.setServedBy(servedBy);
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

    public String getServedBy() {
        return servedBy;
    }

    public void setServedBy(String servedBy) {
        this.servedBy = servedBy;
    }
}
