package com.easytobuy.inventory.entity;

import com.easytobuy.inventory.enums.ReservationStatus;
import jakarta.persistence.*;
import jakarta.websocket.server.ServerEndpoint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class InventoryReservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reservationId;

    @Column(name = "order_id")
    private Long orderId;

    @Enumerated(EnumType.STRING)
    private ReservationStatus status;

    @ElementCollection
    @CollectionTable(
            name = "reservation_items",
            joinColumns = @JoinColumn(name = "reservation_id")
    )
    @MapKeyColumn(name = "product_id")
    @Column(name = "quantity")
    private Map<Long, Integer> items = new HashMap<>();

    public InventoryReservation(Long orderId, Map<Long, Integer> items){
        this.orderId = orderId;
        this.items.putAll(items);
    }

    //    @Column(name = "product_id")
//    private Long productId;
//    private Integer quantity;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PreUpdate
    public void updateCreated(){
        this.updatedAt = LocalDateTime.now();
    }

    @PrePersist
    public void createTime(){
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

}
