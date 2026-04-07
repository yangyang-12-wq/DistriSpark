package com.flashsale.orderservice.client;

import com.flashsale.common.inventory.ReleaseStockRequest;
import com.flashsale.common.inventory.ReserveStockRequest;
import com.flashsale.common.inventory.ReserveStockResponse;

public interface InventoryServiceClient {

    ReserveStockResponse reserveStock(ReserveStockRequest request);

    void releaseStock(ReleaseStockRequest request);
}
