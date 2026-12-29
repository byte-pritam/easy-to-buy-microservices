package com.easytobuy.inventory.dto.request;
/*
Used to represent a single product in an order.
* */
public record InventoryItemRequest(
    Long productId,
    Integer quantity
) {
}
