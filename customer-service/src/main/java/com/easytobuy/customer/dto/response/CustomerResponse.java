package com.easytobuy.customer.dto.response;

import java.time.LocalDateTime;

public record CustomerResponse(
        Long customerId,
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        String address,
        LocalDateTime createdAt
) {
}
