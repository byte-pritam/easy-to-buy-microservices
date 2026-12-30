package com.easytobuy.order.service.impl;

import com.easytobuy.order.OrderRepository;
import com.easytobuy.order.client.CustomerClient;
import com.easytobuy.order.client.InventoryClient;
import com.easytobuy.order.client.ProductClient;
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
import com.easytobuy.order.client.CustomerClient.Customer;
import com.easytobuy.order.client.ProductClient.Product;
import com.easytobuy.order.client.InventoryClient.ReservationResponse;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository repository;
    private final OrderMapper orderMapper;
    private final CustomerClient customerClient;
    private final ProductClient productClient;
    private final InventoryClient inventoryClient;

    @Autowired
    OrderServiceImpl(OrderRepository orderRepository, OrderMapper orderMapper,
                     CustomerClient customerClient,
                     ProductClient productClient,
                     InventoryClient inventoryClient){
        this.repository = orderRepository;
        this.orderMapper = orderMapper;
        this.customerClient = customerClient;
        this.productClient = productClient;
        this.inventoryClient = inventoryClient;
    }

    // create order
    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
    // Step 1 Get Customer details
       Customer customer = customerClient.getCustomer(request.customerId());

    // Strep 2 Create order entity
        Order order = new Order(customer.customerId(), customer.address());

        // Step fetch product details
        for(OrderItemRequest item : request.items()){
            Product product = productClient.getProduct(item.productId());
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
        ReservationResponse reservation = inventoryClient.reserveStock(order.getOrderId(), request.items()) ;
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
        ReservationResponse reservation = inventoryClient.releaseStock(orderId);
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
