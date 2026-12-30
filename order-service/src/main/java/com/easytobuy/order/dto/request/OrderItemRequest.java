package com.easytobuy.order.dto.request;

public record OrderItemRequest(
        Long productId,
        Integer quantity
) {
}
