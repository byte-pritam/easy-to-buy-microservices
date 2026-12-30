package com.easytobuy.order.mapper;

import com.easytobuy.order.dto.response.OrderItemResponse;
import com.easytobuy.order.dto.response.OrderResponse;
import com.easytobuy.order.entity.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class OrderMapper {

    public OrderResponse toOrderResponse(Order order){
        List<OrderItemResponse> items = order.getItems()
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getProductId(),
                        item.getProductName(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.subTotal()
                )).toList();
        return new OrderResponse(
                order.getOrderId(),
                order.getCustomerId(),
                order.getShippingAddress(),
                items,
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt()
        );
    }
}
