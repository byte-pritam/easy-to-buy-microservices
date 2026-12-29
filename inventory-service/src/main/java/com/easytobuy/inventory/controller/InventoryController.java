package com.easytobuy.inventory.controller;

import com.easytobuy.inventory.dto.request.InventoryRequest;
import com.easytobuy.inventory.dto.request.InventoryReserveRequest;
import com.easytobuy.inventory.dto.response.InventoryReservationResponse;
import com.easytobuy.inventory.dto.response.InventoryResponse;
import com.easytobuy.inventory.service.InventoryService;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    private InventoryService inventoryService;

    @Autowired
    public InventoryController(InventoryService inventoryService){
        this.inventoryService = inventoryService;
    }

    @PostMapping
    public InventoryResponse createStock(@RequestBody InventoryRequest request){
        return inventoryService.createInventory(request);
    }

    @GetMapping("/{productId}")
    public  InventoryResponse getInventoryByProductId(@PathVariable Long productId){
       return inventoryService.getInventoryByProductId(productId);
    }

    @PutMapping("/reservations/{orderId}")
    public InventoryReservationResponse reserverStock(@PathVariable Long orderId,@RequestBody InventoryReserveRequest request){
        return inventoryService.reserverStock(orderId,request);
    }

    @PostMapping("/reservations/{orderId}/confirm")
    public InventoryReservationResponse confirmStock(@PathVariable Long orderId){
        return inventoryService.confirmStock(orderId);
    }

    @PostMapping("/reservations/{orderId}/release")
    public InventoryReservationResponse releaseStock(@PathVariable Long orderId){
        return inventoryService.releaseStock(orderId);
    }

    @GetMapping("/reservations/{orderId}")
    public InventoryReservationResponse getOrderReservation(@PathVariable Long orderId){
        return inventoryService.getOrderReservation(orderId);
    }
}
