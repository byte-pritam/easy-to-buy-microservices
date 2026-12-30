package com.easytobuy.order.client;

import com.easytobuy.order.dto.request.OrderItemRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;

@Component
public class ShopClient {
    public record Customer(
            Long customerId,
            String address
    ){
    }

    public record Product(
            Long productId,
            String productName,
            BigDecimal price,
            boolean active
    ){

    }
    public record Reservation(
            Long orderId,
            String status
    ){ }

    public record Cart(
            List<OrderItemRequest> items
    ){

    }

    private final RestClient http = RestClient.create();

    private final String customers;
    private final String products;
    private final String reservations;

    public ShopClient(
            @Value("${services.customer}") String customers,
            @Value("${services.product}") String products,
            @Value("${services.inventory}") String inventory
    ){
        this.customers = customers;
        this.products = products;
        this.reservations = inventory+"/reservations/{id}";
    }

    // call customer service
    public Customer customer(Long id){
        Customer c = http.get().uri(customers + "/{id}", id)
                .retrieve()
                .body(Customer.class);
        System.out.println("Customer : "+c);
        return c;
    }
    // call Product service

    public Product product(Long id){
        return  http.get()
                .uri(products+"{id}", id)
                .retrieve()
                .body(Product.class);
    }
// reserve inventory
    public Reservation reserve(
            Long orderId,
            List<OrderItemRequest> items
    ){
        return http.put()
                .uri(reservations,orderId)
                .body(new Cart(items))
                .retrieve()
                .body(Reservation.class);
    }

    // release

    public Reservation release(
            Long orderId
    ){
        return http.post()
                .uri(reservations+"/release",orderId)
                .retrieve()
                .body(Reservation.class);
    }

}















