package com.flashsale.orderservice.client.impl;

import com.flashsale.common.response.ApiResponse;
import com.flashsale.orderservice.client.ProductServiceClient;
import com.flashsale.orderservice.client.dto.ProductDetailPayload;
import com.flashsale.orderservice.config.OrderProperties;
import com.flashsale.orderservice.exception.BusinessException;
import com.flashsale.orderservice.exception.ErrorCode;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Component
public class HttpProductServiceClient implements ProductServiceClient {

    private final RestClient restClient;

    public HttpProductServiceClient(RestClient.Builder builder, OrderProperties properties) {
        this.restClient = builder.baseUrl(properties.getProductServiceBaseUrl()).build();
    }

    @Override
    public ProductDetailPayload getProduct(Long productId) {
        try {
            ApiResponse<ProductDetailPayload> response = restClient.get()
                    .uri("/api/products/{productId}", productId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
            if (response == null || response.getCode() != 0 || response.getData() == null) {
                throw new BusinessException(ErrorCode.REMOTE_SERVICE_ERROR);
            }
            return response.getData();
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 404) {
                throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
            }
            throw new BusinessException(ErrorCode.REMOTE_SERVICE_ERROR);
        } catch (RestClientException ex) {
            throw new BusinessException(ErrorCode.REMOTE_SERVICE_ERROR);
        }
    }
}
