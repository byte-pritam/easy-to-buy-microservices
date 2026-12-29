package com.easytobuy.inventory.service;

import com.easytobuy.inventory.dto.request.InventoryRequest;
import com.easytobuy.inventory.dto.request.InventoryReserveRequest;
import com.easytobuy.inventory.dto.response.InventoryReservationResponse;
import com.easytobuy.inventory.dto.response.InventoryResponse;
import com.easytobuy.inventory.entity.InventoryReservation;

public interface InventoryService {
    // Create Inventory
    public InventoryResponse createInventory(InventoryRequest request);
    // get Inventory
    public InventoryResponse getInventoryByProductId(Long productId);
    // Reserve Inventory
    public InventoryReservationResponse reserverStock(Long orderId, InventoryReserveRequest request);
    // confirm inventory
    public InventoryReservationResponse confirmStock(Long orderId);
    // release inventory
    public InventoryReservationResponse releaseStock(Long orderId);
    //get reservation
    public InventoryReservationResponse getOrderReservation(Long orderId);

}
