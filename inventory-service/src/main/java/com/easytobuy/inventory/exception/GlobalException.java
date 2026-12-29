package com.easytobuy.inventory.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalException {

    @ExceptionHandler(InventoryAlreadyExist.class)
    public ResponseEntity<Map<String, Object>> handleInventoryExist(InventoryAlreadyExist ex){
        Map<String , Object> error = new HashMap<>();

        error.put("message", ex.getMessage());
        error.put("status", HttpStatus.CONFLICT);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(InventoryNotFound.class)
    public ResponseEntity<Map<String, Object>> handleInventoryNotFound(InventoryNotFound ex){
        Map<String , Object> error = new HashMap<>();

        error.put("message", ex.getMessage());
        error.put("status", HttpStatus.NOT_FOUND);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }
}
