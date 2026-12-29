package com.easytobuy.inventory.dto.request;

import com.easytobuy.inventory.enums.ReservationStatus;

import java.util.List;
/*
Used when the Order Service requests the Inventory Service to reserve multiple products.
* */
public record InventoryReserveRequest(
      List<InventoryItemRequest> items
) {
}
