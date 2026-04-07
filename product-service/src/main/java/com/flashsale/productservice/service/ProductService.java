package com.flashsale.productservice.service;

import com.flashsale.productservice.dto.request.UpdateProductRequest;
import com.flashsale.productservice.dto.response.CacheOperationResponse;
import com.flashsale.productservice.dto.response.InstanceStatsResponse;
import com.flashsale.productservice.dto.response.ProductDetailResponse;
import com.flashsale.productservice.dto.response.ProductSummaryResponse;

import java.util.List;

public interface ProductService {

    List<ProductSummaryResponse> listProducts();

    ProductDetailResponse getProductDetail(Long productId);

    ProductDetailResponse updateProduct(Long productId, UpdateProductRequest request);

    CacheOperationResponse clearProductCache(Long productId);

    InstanceStatsResponse getInstanceStats();

    void warmupProductCache();
}
