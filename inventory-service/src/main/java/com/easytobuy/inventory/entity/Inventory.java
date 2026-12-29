package com.easytobuy.inventory.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "inventory")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long inventoryId;
    private Long productId;
    private Integer availableQuantity;
    private Integer reserveQuantity = 0;
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    public void updateTimeStamp() {
        updatedAt = LocalDateTime.now();
    }
/*
    void hold(Integer quantity) {
        if (quantity < 0 || quantity > availableQuantity) {
            throw new RuntimeException("Insufficient stock availability" + productId);
        }
        availableQuantity = availableQuantity - quantity;
        reserveQuantity = reserveQuantity + quantity;
    }

    void finish(Integer quantity, boolean release) {
        if (quantity < 0 || quantity > reserveQuantity) {
            throw new RuntimeException("Inconsistent reservation");
        }
        reserveQuantity = reserveQuantity - quantity;
        if (release) {
            availableQuantity = availableQuantity + quantity;
        }
    }*/

}
