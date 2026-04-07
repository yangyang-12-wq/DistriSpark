package com.flashsale.inventoryservice.service;

import com.flashsale.common.inventory.ReleaseStockRequest;
import com.flashsale.common.inventory.ReserveStockRequest;
import com.flashsale.common.inventory.ReserveStockResponse;
import com.flashsale.common.mq.StockConfirmCommand;
import com.flashsale.inventoryservice.dto.response.InventoryResponse;
import com.flashsale.inventoryservice.dto.response.StockReservationResponse;

public interface InventoryService {

    InventoryResponse getInventory(Long productId);

    StockReservationResponse getReservation(Long orderId);

    ReserveStockResponse reserveStock(ReserveStockRequest request);

    void releaseStock(ReleaseStockRequest request);

    void processStockConfirmCommand(StockConfirmCommand command);

    void handleStockConfirmDeadLetter(StockConfirmCommand command);

    void retryPendingResultEvents();
}
