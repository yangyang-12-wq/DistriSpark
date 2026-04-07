package com.flashsale.paymentservice.controller;

import com.flashsale.common.payment.PaymentSubmitRequest;
import com.flashsale.common.payment.PaymentSubmitResponse;
import com.flashsale.common.response.ApiResponse;
import com.flashsale.paymentservice.dto.response.PaymentQueryResponse;
import com.flashsale.paymentservice.service.PaymentService;
import jakarta.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ApiResponse<PaymentSubmitResponse> submitPayment(@RequestBody PaymentSubmitRequest request) {
        return ApiResponse.success(paymentService.submitPayment(request));
    }

    @GetMapping("/orders/{orderId}")
    public ApiResponse<PaymentQueryResponse> getPaymentByOrderId(@PathVariable @Positive Long orderId) {
        return ApiResponse.success(paymentService.getPaymentByOrderId(orderId));
    }
}
