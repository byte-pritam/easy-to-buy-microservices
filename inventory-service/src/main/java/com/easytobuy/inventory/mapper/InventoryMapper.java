package com.easytobuy.inventory.mapper;

import com.easytobuy.inventory.dto.request.InventoryRequest;
import com.easytobuy.inventory.dto.response.InventoryReservationResponse;
import com.easytobuy.inventory.dto.response.InventoryResponse;
import com.easytobuy.inventory.entity.Inventory;
import com.easytobuy.inventory.entity.InventoryReservation;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Component
public class InventoryMapper {
    // Inventory request to entity
    public Inventory toEntity(InventoryRequest request){
        Inventory inventory = new Inventory();
        inventory.setAvailableQuantity(request.availableQuantity());
        inventory.setProductId(request.productId());
        inventory.setReserveQuantity(0);
        return inventory;
    }
    // Entity to Inventory Response
    public InventoryResponse toInventoryResponse(Inventory inventory){
        return new InventoryResponse(
                inventory.getInventoryId(),
                inventory.getProductId(),
                inventory.getAvailableQuantity(),
                inventory.getReserveQuantity(),
                LocalDateTime.now()
        );
    }

    public InventoryReservationResponse toInventoryReservationResponse(InventoryReservation reservation){
        InventoryReservationResponse response = new InventoryReservationResponse(
                reservation.getReservationId(),
                reservation.getOrderId(),
                Map.copyOf(reservation.getItems()),
                reservation.getStatus(),
                reservation.getCreatedAt(),
                reservation.getUpdatedAt()
        );
        return response;
    }
    // List of entity to List of Response

    public List<InventoryResponse> toInventoryResponseList(List<Inventory> list){
        return list.stream()
                .map(this::toInventoryResponse)
                .toList();
    }
}
