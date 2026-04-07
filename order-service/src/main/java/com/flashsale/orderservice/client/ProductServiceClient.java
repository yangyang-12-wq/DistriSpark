package com.flashsale.orderservice.client;

import com.flashsale.orderservice.client.dto.ProductDetailPayload;

public interface ProductServiceClient {

    ProductDetailPayload getProduct(Long productId);
}
