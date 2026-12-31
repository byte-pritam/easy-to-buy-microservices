package com.easytobuy.apiGateway;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
/*
* This class used for Swagger UI documentation only
* */
@Configuration
@Profile("local-swagger")
class LocalInventoryRoutes {
    @Bean
    RouteLocator inventoryTestingRoutes(RouteLocatorBuilder routes) {
        return routes.routes()
                .route("local-stock-create", r -> r.path("/api/v1/inventory")
                        .and().method(HttpMethod.POST).uri("lb://inventory-service"))
                .route("local-reservations", r -> r.path("/api/v1/inventory/reservations/**")
                        .and().method(HttpMethod.GET, HttpMethod.PUT, HttpMethod.POST)
                        .uri("lb://inventory-service"))
                .build();
    }
}
