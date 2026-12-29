package com.easytobuy.inventory.dto.response;

import java.time.LocalDateTime;
/*
* Used to return inventory information.
* */
public record InventoryResponse(
        Long inventoryId,
        Long productId,
        Integer availableQuantity,
        Integer reserveQuantity,
        LocalDateTime updatedAt
) {
}
