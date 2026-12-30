package com.easytobuy.order.entity;

import com.easytobuy.order.OrderRepository;
import com.easytobuy.order.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderId;
    private Long customerId;

    private String shippingAddress;
    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    @OneToMany(
            mappedBy = "order",
            cascade = CascadeType.PERSIST
    )
    @OrderBy("productId ASC")
    private List<OrderItem> items= new ArrayList<>() ;
    private BigDecimal totalAmount= BigDecimal.ZERO;
    @CreationTimestamp
    private LocalDateTime createdAt;

    public Order(Long customerId,String address){
        this.customerId =customerId;
        this.shippingAddress = address;
    }

    public void addItem(Long productId, String name, BigDecimal price,int quantity){
        OrderItem orderItem = new OrderItem(this,productId, name,price, quantity);
        items.add(orderItem);
        totalAmount = totalAmount.add(orderItem.subTotal());
    }

    public void changeStatus(OrderStatus status){
        this.status = status;
    }
}
