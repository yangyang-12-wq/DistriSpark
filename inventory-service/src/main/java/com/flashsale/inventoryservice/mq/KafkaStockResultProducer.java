package com.flashsale.inventoryservice.mq;

import com.flashsale.common.mq.StockResultEvent;
import com.flashsale.inventoryservice.config.InventoryProperties;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
public class KafkaStockResultProducer implements StockResultProducer {

    private final KafkaTemplate<String, StockResultEvent> kafkaTemplate;
    private final InventoryProperties properties;

    public KafkaStockResultProducer(
            KafkaTemplate<String, StockResultEvent> kafkaTemplate,
            InventoryProperties properties) {
        this.kafkaTemplate = kafkaTemplate;
        this.properties = properties;
    }

    @Override
    public CompletableFuture<Void> send(StockResultEvent event) {
        return kafkaTemplate.send(
                        properties.getStockResultTopic(),
                        event.getOrderId().toString(),
                        event
                )
                .thenAccept(result -> {
                });
    }
}
