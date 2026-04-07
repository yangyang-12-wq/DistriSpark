package com.flashsale.orderservice.client.impl;

import com.flashsale.common.inventory.ReleaseStockRequest;
import com.flashsale.common.inventory.ReserveStockRequest;
import com.flashsale.common.inventory.ReserveStockResponse;
import com.flashsale.common.response.ApiResponse;
import com.flashsale.orderservice.client.InventoryServiceClient;
import com.flashsale.orderservice.config.OrderProperties;
import com.flashsale.orderservice.exception.BusinessException;
import com.flashsale.orderservice.exception.ErrorCode;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class HttpInventoryServiceClient implements InventoryServiceClient {

    private final RestClient restClient;

    public HttpInventoryServiceClient(RestClient.Builder builder, OrderProperties properties) {
        this.restClient = builder.baseUrl(properties.getInventoryServiceBaseUrl()).build();
    }

    @Override
    public ReserveStockResponse reserveStock(ReserveStockRequest request) {
        try {
            ApiResponse<ReserveStockResponse> response = restClient.post()
                    .uri("/api/inventories/seckill/reserve")
                    .body(request)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
            if (response == null || response.getCode() != 0 || response.getData() == null) {
                throw new BusinessException(ErrorCode.REMOTE_SERVICE_ERROR);
            }
            return response.getData();
        } catch (RestClientException ex) {
            throw new BusinessException(ErrorCode.REMOTE_SERVICE_ERROR);
        }
    }

    @Override
    public void releaseStock(ReleaseStockRequest request) {
        try {
            ApiResponse<Void> response = restClient.post()
                    .uri("/api/inventories/seckill/release")
                    .body(request)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
            if (response == null || response.getCode() != 0) {
                throw new BusinessException(ErrorCode.REMOTE_SERVICE_ERROR);
            }
        } catch (RestClientException ex) {
            throw new BusinessException(ErrorCode.REMOTE_SERVICE_ERROR);
        }
    }
}
