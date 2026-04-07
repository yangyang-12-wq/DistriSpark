package com.flashsale.inventoryservice.mapper;

import com.flashsale.inventoryservice.domain.Inventory;
import org.apache.ibatis.annotations.Param;

public interface InventoryMapper {

    Inventory findByProductId(@Param("productId") Long productId);

    int deductAvailableStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);
}
