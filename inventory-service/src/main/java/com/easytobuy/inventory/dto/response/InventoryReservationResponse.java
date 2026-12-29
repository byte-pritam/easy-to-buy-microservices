package com.easytobuy.inventory.dto.response;

import com.easytobuy.inventory.enums.ReservationStatus;

import java.time.LocalDateTime;
import java.util.Map;

/*
Used to return reservation information to the Order Service.
* */
public record InventoryReservationResponse(
        Long reservationId,
        Long orderId,
        Map<Long, Integer> items,
        ReservationStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
