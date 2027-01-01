package com.easytobuy.order.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@Slf4j
public class CustomerClient {

    public record Customer(
            Long customerId,
            String address
    ){}

    private final RestClient restClient;

    public CustomerClient(@LoadBalanced RestClient.Builder builder,
                          @Value("${services.customer}") String url){
        this.restClient = builder.baseUrl(url).build();
    }

    public Customer getCustomer(Long id){
        log.info("customer details fetched ofr customer Id :{}", id);
        return restClient.get()
                .uri("/{id}",id)
                .retrieve()
                .body(Customer.class);
    }
}
