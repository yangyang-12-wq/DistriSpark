package com.flashsale.paymentservice.mq;

import com.flashsale.common.mq.PaymentResultEvent;

import java.util.concurrent.CompletableFuture;

public interface PaymentResultProducer {

    CompletableFuture<Void> send(PaymentResultEvent event);
}
