package com.easytobuy.inventory.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.easytobuy.inventory.dto.request.InventoryRequest;
import com.easytobuy.inventory.dto.request.InventoryReserveRequest;
import com.easytobuy.inventory.dto.response.InventoryReservationResponse;
import com.easytobuy.inventory.dto.response.InventoryResponse;
import com.easytobuy.inventory.service.InventoryService;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Inventory")
@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    private InventoryService inventoryService;

    @Autowired
    public InventoryController(InventoryService inventoryService){
        this.inventoryService = inventoryService;
    }

    @Operation(summary = "Create stock for a product")
    @PostMapping
    public InventoryResponse createStock(@RequestBody InventoryRequest request){
        return inventoryService.createInventory(request);
    }

    @Operation(summary = "Get stock by product ID")
    @GetMapping("/{productId}")
    public  InventoryResponse getInventoryByProductId(@PathVariable Long productId){
       return inventoryService.getInventoryByProductId(productId);
    }

    @Operation(summary = "Reserve stock for an order")
    @PutMapping("/reservations/{orderId}")
    public InventoryReservationResponse reserverStock(@PathVariable Long orderId,@RequestBody InventoryReserveRequest request){
        return inventoryService.reserverStock(orderId,request);
    }

    @Operation(summary = "Confirm a reservation")
    @PostMapping("/reservations/{orderId}/confirm")
    public InventoryReservationResponse confirmStock(@PathVariable Long orderId){
        return inventoryService.confirmStock(orderId);
    }

    @Operation(summary = "Release a reservation")
    @PostMapping("/reservations/{orderId}/release")
    public InventoryReservationResponse releaseStock(@PathVariable Long orderId){
        return inventoryService.releaseStock(orderId);
    }

    @Operation(summary = "Get a reservation by order ID")
    @GetMapping("/reservations/{orderId}")
    public InventoryReservationResponse getOrderReservation(@PathVariable Long orderId){
        return inventoryService.getOrderReservation(orderId);
    }
}
