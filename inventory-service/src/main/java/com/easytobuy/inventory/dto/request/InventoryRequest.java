package com.easytobuy.inventory.dto.request;

import java.time.LocalDateTime;

/*
Used when creating the initial stock for a product.
 */
public record InventoryRequest(
        Long productId,
        Integer availableQuantity
        //Integer reserveQuantity
) {
}
