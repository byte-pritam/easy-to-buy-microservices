package com.easytobuy.product.dto.request;

import java.math.BigDecimal;

public record ProductCreateRequest(
        String productName,
        String description,
        String category,
        BigDecimal price,
        boolean active
) {
}
