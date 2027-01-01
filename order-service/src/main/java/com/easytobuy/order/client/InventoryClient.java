package com.easytobuy.order.client;

import com.easytobuy.order.dto.request.OrderItemRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
@Slf4j
public class InventoryClient {

    private final RestClient restClient;

    public InventoryClient(@LoadBalanced RestClient.Builder restClient,
                           @Value("${services.inventory}") String url){
        this.restClient = restClient.baseUrl(url).build();
    }
// Request DTO
    public record InventoryReserveRequest(
        List<OrderItemRequest> items
    ){}

    // Response DTO
    public record ReservationResponse(
            Long orderId,
            String status
    ){}
// API call Reserver stock
    public ReservationResponse reserveStock(Long orderId, List<OrderItemRequest> items){
        log.info("RestClient call to inventory service from order to reserve stock");
        return restClient.put()
                .uri("/reservations/{orderId}",orderId)
                .body(new InventoryReserveRequest(items))
                .retrieve()
                .body(ReservationResponse.class);
    }
    // Release stock
    public  ReservationResponse releaseStock(Long orderId){
        log.info("RestClient call to inventory service from order to release stock");
        return restClient.post()
                .uri("/reservations/{orderId}/release",orderId)
                .retrieve()
                .body(ReservationResponse.class);
    }

    //Get reservation details

    public ReservationResponse getReservationDetails(Long orderId){
        log.info("RestClient call to inventory service from order to get reservation details");
        return restClient.get()
                .uri("/reservations/{orderId}", orderId)
                .retrieve()
                .body(ReservationResponse.class);
    }

}
















