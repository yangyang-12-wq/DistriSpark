package com.flashsale.inventoryservice.controller;

import com.flashsale.common.inventory.ReleaseStockRequest;
import com.flashsale.common.inventory.ReserveStockRequest;
import com.flashsale.common.inventory.ReserveStockResponse;
import com.flashsale.common.response.ApiResponse;
import com.flashsale.inventoryservice.dto.response.InventoryResponse;
import com.flashsale.inventoryservice.dto.response.StockReservationResponse;
import com.flashsale.inventoryservice.service.InventoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventories")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/{productId}")
    public ApiResponse<InventoryResponse> getInventory(@PathVariable Long productId) {
        return ApiResponse.success(inventoryService.getInventory(productId));
    }

    @GetMapping("/reservations/{orderId}")
    public ApiResponse<StockReservationResponse> getReservation(@PathVariable Long orderId) {
        return ApiResponse.success(inventoryService.getReservation(orderId));
    }

    @PostMapping("/seckill/reserve")
    public ApiResponse<ReserveStockResponse> reserveStock(@RequestBody ReserveStockRequest request) {
        return ApiResponse.success(inventoryService.reserveStock(request));
    }

    @PostMapping("/seckill/release")
    public ApiResponse<Void> releaseStock(@RequestBody ReleaseStockRequest request) {
        inventoryService.releaseStock(request);
        return ApiResponse.success(null);
    }
}
