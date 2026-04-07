package com.flashsale.paymentservice.service;

import com.flashsale.common.payment.PaymentSubmitRequest;
import com.flashsale.common.payment.PaymentSubmitResponse;
import com.flashsale.paymentservice.dto.response.PaymentQueryResponse;

public interface PaymentService {

    PaymentSubmitResponse submitPayment(PaymentSubmitRequest request);

    PaymentQueryResponse getPaymentByOrderId(Long orderId);

    void retryPendingNotifications();
}
