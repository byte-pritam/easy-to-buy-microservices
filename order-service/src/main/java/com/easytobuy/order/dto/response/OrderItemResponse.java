package com.easytobuy.order.dto.response;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long productId,
        String productname,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal subTotal
) {
}
