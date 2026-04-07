package com.flashsale.orderservice.mq;

import com.flashsale.common.mq.StockConfirmCommand;
import com.flashsale.orderservice.config.OrderProperties;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
public class KafkaStockConfirmProducer implements StockConfirmProducer {

    private final KafkaTemplate<String, StockConfirmCommand> kafkaTemplate;
    private final OrderProperties properties;

    public KafkaStockConfirmProducer(
            KafkaTemplate<String, StockConfirmCommand> kafkaTemplate,
            OrderProperties properties) {
        this.kafkaTemplate = kafkaTemplate;
        this.properties = properties;
    }

    @Override
    public CompletableFuture<Void> send(StockConfirmCommand command) {
        return kafkaTemplate.send(
                        properties.getStockConfirmTopic(),
                        command.getOrderId().toString(),
                        command
                )
                .thenAccept(result -> {
                });
    }
}
