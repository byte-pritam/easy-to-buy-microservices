package com.easytobuy.order.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items",
            uniqueConstraints = @UniqueConstraint(
                    columnNames = {"order_id","product_id"}))
@AllArgsConstructor
@NoArgsConstructor
@Data
@ToString
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderItemId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    @ToString.Exclude
    private Order order;
    private Long productId;
    private String productName;
    private BigDecimal unitPrice;
    private int quantity;

    OrderItem(Order order, Long productId, String name, BigDecimal price, int quantity){
        this.order = order;
        this.productId = productId;
        this.productName = name;
        this.unitPrice = price;
        this.quantity = quantity;
    }

    public BigDecimal subTotal(){
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
