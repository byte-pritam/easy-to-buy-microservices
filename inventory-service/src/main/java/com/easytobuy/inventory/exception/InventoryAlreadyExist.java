package com.easytobuy.inventory.exception;

import org.springframework.http.ResponseEntity;

import java.util.Map;

public class InventoryAlreadyExist extends RuntimeException{

    public InventoryAlreadyExist(String msg){
        super(msg);
    }
}
