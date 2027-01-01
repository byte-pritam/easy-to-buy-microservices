package com.easytobuy.order.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.easytobuy.order.dto.request.CreateOrderRequest;
import com.easytobuy.order.dto.response.OrderResponse;
import com.easytobuy.order.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Orders")
@RestController
@RequestMapping("/api/v1/orders")
@Slf4j
public class OrderController {

    private final OrderService orderService;

    @Autowired
    public OrderController(OrderService orderService){
        this.orderService= orderService;
    }

    @Operation(summary = "Create an order and reserve stock")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(@RequestBody CreateOrderRequest request){
        return orderService.createOrder(request);
    }

    @Operation(summary = "Get order details")
    @GetMapping("/{orderId}")
    public OrderResponse getOrderDetails(@PathVariable Long orderId){
        return orderService.getOrderById(orderId);
    }

    @Operation(summary = "Cancel an order and release stock")
    @PostMapping("/{orderId}/cancel")
    public OrderResponse cancelOrder(@PathVariable Long orderId){
        return orderService.cancelOrder(orderId);
    }
}
