package com.flashsale.orderservice.mq;

import com.flashsale.common.mq.StockConfirmCommand;

import java.util.concurrent.CompletableFuture;

public interface StockConfirmProducer {

    CompletableFuture<Void> send(StockConfirmCommand command);
}
