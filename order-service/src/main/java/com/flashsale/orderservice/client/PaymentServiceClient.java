package com.flashsale.orderservice.client;

import com.flashsale.common.payment.PaymentSubmitRequest;
import com.flashsale.common.payment.PaymentSubmitResponse;

public interface PaymentServiceClient {

    PaymentSubmitResponse submitPayment(PaymentSubmitRequest request);
}
