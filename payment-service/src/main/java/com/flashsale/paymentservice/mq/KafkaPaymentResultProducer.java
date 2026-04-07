package com.flashsale.paymentservice.mq;

import com.flashsale.common.mq.PaymentResultEvent;
import com.flashsale.paymentservice.config.PaymentProperties;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
public class KafkaPaymentResultProducer implements PaymentResultProducer {

    private final KafkaTemplate<String, PaymentResultEvent> kafkaTemplate;
    private final PaymentProperties properties;

    public KafkaPaymentResultProducer(
            KafkaTemplate<String, PaymentResultEvent> kafkaTemplate,
            PaymentProperties properties) {
        this.kafkaTemplate = kafkaTemplate;
        this.properties = properties;
    }

    @Override
    public CompletableFuture<Void> send(PaymentResultEvent event) {
        return kafkaTemplate.send(
                        properties.getPaymentResultTopic(),
                        event.getOrderId().toString(),
                        event
                )
                .thenAccept(result -> {
                });
    }
}
