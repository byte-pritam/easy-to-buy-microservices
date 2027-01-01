package com.easytobuy.order.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

@Component
@Slf4j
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
        log.info("RestClient call to Product service from order to getProduct by ID: {}", productId);
        return restClient.get()
                .uri("/{productId}", productId)
                .retrieve()
                .body(Product.class);
    }
}
