package com.flashsale.inventoryservice.mq;

import com.flashsale.common.mq.StockConfirmCommand;
import com.flashsale.inventoryservice.service.InventoryService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class InventoryKafkaConsumer {

    private final InventoryService inventoryService;

    public InventoryKafkaConsumer(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @KafkaListener(
            topics = "${app.inventory.stock-confirm-topic}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeStockConfirm(StockConfirmCommand command) {
        inventoryService.processStockConfirmCommand(command);
    }

    @KafkaListener(
            topics = "${app.inventory.stock-confirm-dlt-topic}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeStockConfirmDeadLetter(StockConfirmCommand command) {
        inventoryService.handleStockConfirmDeadLetter(command);
    }
}
