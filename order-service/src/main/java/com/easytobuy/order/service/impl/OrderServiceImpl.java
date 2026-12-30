package com.easytobuy.order.service.impl;

import com.easytobuy.order.OrderRepository;
import com.easytobuy.order.client.ShopClient;
import com.easytobuy.order.dto.request.CreateOrderRequest;
import com.easytobuy.order.dto.request.OrderItemRequest;
import com.easytobuy.order.dto.response.OrderResponse;
import com.easytobuy.order.entity.Order;
import com.easytobuy.order.enums.OrderStatus;
import com.easytobuy.order.mapper.OrderMapper;
import com.easytobuy.order.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import com.easytobuy.order.client.ShopClient.Customer;
import com.easytobuy.order.client.ShopClient.Product;
import com.easytobuy.order.client.ShopClient.Reservation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository repository;
    private final OrderMapper orderMapper;
    private final ShopClient shopClient;

    @Autowired
    OrderServiceImpl(OrderRepository orderRepository, OrderMapper orderMapper, ShopClient shopClient){
        this.repository = orderRepository;
        this.orderMapper = orderMapper;
        this.shopClient = shopClient;
    }

    // create order
    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
    // Step 1 Get Customer details
       Customer customer = shopClient.customer(request.customerId());

    // Strep 2 Create order entity
        Order order = new Order(customer.customerId(), customer.address());

        // Step fetch product details
        for(OrderItemRequest item : request.items()){
            Product product = shopClient.product(item.productId());
            if(!product.active()){
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Product is not active");
            }
            // add product and calculate amount
            order.addItem(
                    product.productId(),
                    product.productName(),
                    product.price(),
                    item.quantity()
            );
        }
        // save oder
        repository.saveAndFlush(order);
        // reserver order
        Reservation reservation = shopClient.reserve(order.getOrderId(), request.items());
        if(reservation == null || !reservation.status().equals("RESERVED")){
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Stock was not reserved");
        }
        // update order status
        order.changeStatus(OrderStatus.CREATED);
        return orderMapper.toOrderResponse(order);

    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId) {
        return orderMapper.toOrderResponse(findOrder(orderId));
    }

    @Override
    @Transactional
    public OrderResponse cancelOrder(Long orderId) {
        // step 1 Find order
        Order order = findOrder(orderId);

        // check order status
        if(order.getStatus() != OrderStatus.CREATED){
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Only created order can be cancelled");
        }
        // step 3 release inventory
        Reservation reservation = shopClient.release(orderId);
        if(reservation == null || !reservation.status().equals("RELEASED")){
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Stock was not released "+orderId);
        }
        //cancel order
        order.changeStatus(OrderStatus.CANCELLED);
        return orderMapper.toOrderResponse(order);

    }

    private Order findOrder(Long orderId){
        Order order= repository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException( HttpStatus.NOT_FOUND,
                        "Order not found : "+orderId));
        return (order);
    }
}
