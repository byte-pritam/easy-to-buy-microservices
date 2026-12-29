package com.easytobuy.inventory.service;

import com.easytobuy.inventory.dto.request.InventoryItemRequest;
import com.easytobuy.inventory.dto.request.InventoryRequest;
import com.easytobuy.inventory.dto.request.InventoryReserveRequest;
import com.easytobuy.inventory.dto.response.InventoryReservationResponse;
import com.easytobuy.inventory.dto.response.InventoryResponse;
import com.easytobuy.inventory.entity.Inventory;
import com.easytobuy.inventory.entity.InventoryReservation;
import com.easytobuy.inventory.enums.ReservationStatus;
import com.easytobuy.inventory.exception.InventoryAlreadyExist;
import com.easytobuy.inventory.exception.InventoryNotFound;
import com.easytobuy.inventory.mapper.InventoryMapper;
import com.easytobuy.inventory.repository.InventoryRepository;
import com.easytobuy.inventory.repository.InventoryReservationRepository;
import com.sun.net.httpserver.HttpsServer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
@Transactional
public class InventoryServiceImpl implements InventoryService {

    private InventoryRepository inventoryRepository;
    private InventoryMapper inventoryMapper;
    private InventoryReservationRepository inventoryReservationRepository;

    @Autowired
    public InventoryServiceImpl(InventoryRepository inventoryRepository,
                                InventoryMapper inventoryMapper,
                                InventoryReservationRepository inventoryReservationRepository) {
        this.inventoryRepository = inventoryRepository;
        this.inventoryMapper = inventoryMapper;
        this.inventoryReservationRepository = inventoryReservationRepository;
    }


    @Override

    public InventoryResponse createInventory(InventoryRequest request) {
        System.out.println("request :" + request);
        if (inventoryRepository.findByProductId(request.productId()).isPresent()) {
            throw new InventoryAlreadyExist("Inventory already exist with product Id : "
                    + request.productId());

        }
        Inventory savedInventory = inventoryRepository.saveAndFlush(
                inventoryMapper.toEntity(request));
        System.out.println("Saved : " + savedInventory);
        return inventoryMapper.toInventoryResponse(savedInventory);
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryResponse getInventoryByProductId(Long productId) {

        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new InventoryNotFound("Inventory not found : " + productId));
        return inventoryMapper.toInventoryResponse(inventory);
    }

    @Override
    public InventoryReservationResponse reserverStock(Long orderId, InventoryReserveRequest request) {

        // convert list to sorted map

        Map<Long, Integer> items = new TreeMap<>();

        for (InventoryItemRequest item : request.items()) {

            if (items != null) {
                items.put(item.productId(), item.quantity());
            } else {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Duplicate product with product id : " + item.productId());
            }
        }
// check for existing reservation
        Optional<InventoryReservation> reservation = inventoryReservationRepository.findLockByOrderId(orderId);

        InventoryReservation existing;
        if (reservation.isPresent()) {
            existing = reservation.get();
            if (!existing.getItems().equals(items)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Order already has a different cart");
            }
            return inventoryMapper.toInventoryReservationResponse(existing);
        }
// create Inventory reservation
        InventoryReservation inventoryReservation = new InventoryReservation();
        inventoryReservation.setOrderId(orderId);
        inventoryReservation.setItems(items);
        inventoryReservation.setStatus(ReservationStatus.RESERVED);

        inventoryReservationRepository.saveAndFlush(inventoryReservation);
// step 4 process each product
        for (Map.Entry<Long, Integer> item : items.entrySet()) {
            Inventory stock = lockStock(item.getKey());
            int quantity = item.getValue();

            // Step 5 validate stock
            if (stock.getAvailableQuantity() < quantity) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Stock is insufficient for product : " + item.getKey());
            }

            // step 6 Reduce available quantity
            stock.setAvailableQuantity(stock.getAvailableQuantity() - quantity);

            // step 7 Increase reserve quantity
            stock.setReserveQuantity(stock.getReserveQuantity() + quantity);

        }

        return inventoryMapper.toInventoryReservationResponse(inventoryReservation);

    }

    @Override
    public InventoryReservationResponse confirmStock(Long orderId) {
       return finish(orderId, ReservationStatus.CONFIRMED);
    }

    @Override
    public InventoryReservationResponse releaseStock(Long orderId) {

        return finish(orderId, ReservationStatus.RELEASED);
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryReservationResponse getOrderReservation(Long orderId) {
        InventoryReservation response= inventoryReservationRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Order not found in reservation :"+orderId));
        return inventoryMapper.toInventoryReservationResponse(response);
    }


    private Inventory lockStock(Long productId) {
        return inventoryRepository.findLockedByProductId(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No inventory found for product Id : " + productId));
    }


    private InventoryReservationResponse finish(Long orderId, ReservationStatus status){
        System.out.println("ststus : "+status);
        // Step 1 fetch and lock the reservation
        InventoryReservation reservation = inventoryReservationRepository.findLockByOrderId(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No reservation found for order ID :"+orderId));
        // step2 handle duplicate request
        if(reservation.getStatus() == status){
           return inventoryMapper.toInventoryReservationResponse(reservation);
        }

        //validate reservation status
        if(reservation.getStatus() != ReservationStatus.RESERVED ){
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Already "+reservation.getStatus());
        }
        //step 4 process reserved product
        Map<Long, Integer> items = new TreeMap<>();
        items.putAll(reservation.getItems());
        for(Map.Entry<Long, Integer> item : items.entrySet()){
            Inventory stock = lockStock(item.getKey());
            int quantity = item.getValue();
            //step 5 validate reserve quantity

            if(stock.getReserveQuantity() < quantity){
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Inconsistent reserved quantity");
            }
            //step 6 remove reserve quantity
            stock.setReserveQuantity(stock.getReserveQuantity() - quantity);

            //step 7 Restore available stock
            if(status == ReservationStatus.RELEASED){
            stock.setAvailableQuantity(stock.getAvailableQuantity() +quantity);
            }
        }

        // update reservation status
        reservation.setStatus(status);
        //synchronized timestamp changes
        inventoryReservationRepository.flush();
        return inventoryMapper.toInventoryReservationResponse(reservation);
    }


}
