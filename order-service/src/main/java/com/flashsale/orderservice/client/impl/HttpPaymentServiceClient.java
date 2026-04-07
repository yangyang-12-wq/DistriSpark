package com.flashsale.orderservice.client.impl;

import com.flashsale.common.payment.PaymentSubmitRequest;
import com.flashsale.common.payment.PaymentSubmitResponse;
import com.flashsale.common.response.ApiResponse;
import com.flashsale.orderservice.client.PaymentServiceClient;
import com.flashsale.orderservice.config.OrderProperties;
import com.flashsale.orderservice.exception.BusinessException;
import com.flashsale.orderservice.exception.ErrorCode;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class HttpPaymentServiceClient implements PaymentServiceClient {

    private final RestClient restClient;

    public HttpPaymentServiceClient(RestClient.Builder builder, OrderProperties properties) {
        this.restClient = builder.baseUrl(properties.getPaymentServiceBaseUrl()).build();
    }

    @Override
    public PaymentSubmitResponse submitPayment(PaymentSubmitRequest request) {
        try {
            ApiResponse<PaymentSubmitResponse> response = restClient.post()
                    .uri("/api/payments")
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
}
