package com.flashsale.productservice.controller;

import com.flashsale.common.response.ApiResponse;
import com.flashsale.productservice.dto.request.UpdateProductRequest;
import com.flashsale.productservice.dto.response.CacheOperationResponse;
import com.flashsale.productservice.dto.response.InstanceStatsResponse;
import com.flashsale.productservice.dto.response.ProductDetailResponse;
import com.flashsale.productservice.dto.response.ProductSummaryResponse;
import com.flashsale.productservice.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ApiResponse<List<ProductSummaryResponse>> listProducts() {
        return ApiResponse.success(productService.listProducts());
    }

    @GetMapping("/stats/instance")
    public ApiResponse<InstanceStatsResponse> getInstanceStats() {
        return ApiResponse.success(productService.getInstanceStats());
    }

    @GetMapping("/{productId}")
    public ApiResponse<ProductDetailResponse> getProductDetail(
            @PathVariable @Positive(message = "productId must be greater than 0") Long productId) {
        return ApiResponse.success(productService.getProductDetail(productId));
    }

    @PutMapping("/{productId}")
    public ApiResponse<ProductDetailResponse> updateProduct(
            @PathVariable @Positive(message = "productId must be greater than 0") Long productId,
            @Valid @RequestBody UpdateProductRequest request) {
        return ApiResponse.success(productService.updateProduct(productId, request));
    }

    @DeleteMapping("/cache/{productId}")
    public ApiResponse<CacheOperationResponse> clearProductCache(
            @PathVariable @Positive(message = "productId must be greater than 0") Long productId) {
        return ApiResponse.success(productService.clearProductCache(productId));
    }
}
