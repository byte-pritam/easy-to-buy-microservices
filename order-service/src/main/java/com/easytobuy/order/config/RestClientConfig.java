package com.easytobuy.order.config;

import com.easytobuy.order.interceptor.CorrelationIdInterceptor;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Scope;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    // Normal RestClient for Eureka and direct URLs
    @Bean
    @Primary
    @Scope("prototype")
    public RestClient.Builder restClientBuilder(){
        return RestClient.builder();
    }

    // Load-balanced RestClient for microservices
    @Bean
    @LoadBalanced
    @Scope("prototype")
    public RestClient.Builder loadBalancedRestClientBuilder(CorrelationIdInterceptor correlationIdInterceptor) {

        return RestClient.builder()
                .requestInterceptor(correlationIdInterceptor);
    }
}
