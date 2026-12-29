package com.easytobuy.inventory.exception;

public class InventoryNotFound extends RuntimeException{

    public InventoryNotFound(String message){
        super(message);
    }
}
