package com.easytobuy.order.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

@Component
public class ProductClient {

    private final RestClient restClient;

    public ProductClient(@LoadBalanced RestClient.Builder builder,
                         @Value("${services.product}") String url){
        this.restClient = builder.baseUrl(url).build();
    }
    public record Product(
        Long productId,
        String productName,
        BigDecimal price,
        boolean active
    ){}

    public Product getProduct(Long productId){
        return restClient.get()
                .uri("/{productId}", productId)
                .retrieve()
                .body(Product.class);
    }
}
