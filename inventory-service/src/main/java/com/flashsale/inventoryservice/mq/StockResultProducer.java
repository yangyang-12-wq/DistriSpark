package com.flashsale.inventoryservice.mq;

import com.flashsale.common.mq.StockResultEvent;

import java.util.concurrent.CompletableFuture;

public interface StockResultProducer {

    CompletableFuture<Void> send(StockResultEvent event);
}
