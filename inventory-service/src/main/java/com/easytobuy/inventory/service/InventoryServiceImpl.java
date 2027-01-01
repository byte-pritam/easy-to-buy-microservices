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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
@Transactional
@Slf4j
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
        log.info("Inventory request for createinventory :{}",request);
        if (inventoryRepository.findByProductId(request.productId()).isPresent()) {
            log.warn("Inventory already exist for product ID:{}", request.productId());
            throw new InventoryAlreadyExist("Inventory already exist with product Id : "
                    + request.productId());

        }
        Inventory savedInventory = inventoryRepository.saveAndFlush(
                inventoryMapper.toEntity(request));
        log.info("Inventory saved for productID :{}", request.productId());
        return inventoryMapper.toInventoryResponse(savedInventory);
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryResponse getInventoryByProductId(Long productId) {
        log.info("Fetching inventory for product ID: {}", productId);
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new InventoryNotFound("Inventory not found : " + productId));
        log.info("Inventory fetched  for product Id :", productId);
        return inventoryMapper.toInventoryResponse(inventory);
    }

    @Override
    public InventoryReservationResponse reserverStock(Long orderId, InventoryReserveRequest request) {

        // convert list to sorted map
        log.info("Reserve stock for orderId :{}", orderId);

        Map<Long, Integer> items = new TreeMap<>();

        for (InventoryItemRequest item : request.items()) {

            if (items != null) {
                items.put(item.productId(), item.quantity());
            } else {
                log.warn("Duplicate product with productId :{}", item.productId());
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Duplicate product with product id : " + item.productId());
            }
        }
// check for existing reservation
        Optional<InventoryReservation> reservation = inventoryReservationRepository.findLockByOrderId(orderId);
        log.info("check existing inventory with lock with orderId:{}",orderId);
        InventoryReservation existing;
        if (reservation.isPresent()) {
            existing = reservation.get();
            if (!existing.getItems().equals(items)) {
                log.info("Order already in different cart with order iD: {}", orderId);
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
        log.info("Order is reserved for orderId :{}", orderId);
        inventoryReservationRepository.saveAndFlush(inventoryReservation);
// step 4 process each product
        for (Map.Entry<Long, Integer> item : items.entrySet()) {
            Inventory stock = lockStock(item.getKey());
            int quantity = item.getValue();

            // Step 5 validate stock
            if (stock.getAvailableQuantity() < quantity) {
                log.info("Stock is insufficient for product id:{}", item.getKey());
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Stock is insufficient for product : " + item.getKey());
            }

            // step 6 Reduce available quantity
            stock.setAvailableQuantity(stock.getAvailableQuantity() - quantity);

            // step 7 Increase reserve quantity
            stock.setReserveQuantity(stock.getReserveQuantity() + quantity);

        }
        log.info("item reservation successfully for orderId :{}", orderId);
        return inventoryMapper.toInventoryReservationResponse(inventoryReservation);

    }

    @Override
    public InventoryReservationResponse confirmStock(Long orderId) {
        log.info("Order confirmation started for orderId: {}", orderId);
       return finish(orderId, ReservationStatus.CONFIRMED);
    }

    @Override
    public InventoryReservationResponse releaseStock(Long orderId) {
        log.info("Stock release started for orderId:{}", orderId);
        return finish(orderId, ReservationStatus.RELEASED);
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryReservationResponse getOrderReservation(Long orderId) {
        InventoryReservation response= inventoryReservationRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Order not found in reservation :"+orderId));
        log.info("Order reservation returned for orderId : {}", orderId);
        return inventoryMapper.toInventoryReservationResponse(response);
    }


    private Inventory lockStock(Long productId) {
        log.info("Lock acquired for product iD: {}", productId);
        return inventoryRepository.findLockedByProductId(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No inventory found for product Id : " + productId));
    }


    private InventoryReservationResponse finish(Long orderId, ReservationStatus status){
        log.info("finish method started  for orderId :{}", orderId);
        // Step 1 fetch and lock the reservation
        InventoryReservation reservation = inventoryReservationRepository.findLockByOrderId(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No reservation found for order ID :"+orderId));
        // step2 handle duplicate request
        if(reservation.getStatus() == status){
            log.info("Duplicate request for item reservation orderId :{}", orderId);
           return inventoryMapper.toInventoryReservationResponse(reservation);
        }

        //validate reservation status
        if(reservation.getStatus() != ReservationStatus.RESERVED ){
            log.info("Item already reserved for order ID :{}", orderId);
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
                log.info("Stock not available for item id :{}", item.getKey());
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Inconsistent reserved quantity");
            }
            //step 6 remove reserve quantity
            stock.setReserveQuantity(stock.getReserveQuantity() - quantity);

            //step 7 Restore available stock
            if(status == ReservationStatus.RELEASED){
                log.info("Item is released for item Id :{}", item.getKey());
            stock.setAvailableQuantity(stock.getAvailableQuantity() +quantity);
            }
        }

        // update reservation status
        reservation.setStatus(status);
        //synchronized timestamp changes
        inventoryReservationRepository.flush();
        log.info("Item reservation successfully with request :{}", reservation);
        return inventoryMapper.toInventoryReservationResponse(reservation);
    }


}
