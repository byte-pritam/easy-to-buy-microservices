package com.easytobuy.order.service;

import com.easytobuy.order.dto.request.CreateOrderRequest;
import com.easytobuy.order.dto.response.OrderResponse;

public interface OrderService {
    OrderResponse createOrder(CreateOrderRequest request);

    OrderResponse getOrderById(Long orderId);
    OrderResponse cancelOrder(Long orderId);
}
