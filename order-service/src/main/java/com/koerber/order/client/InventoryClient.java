package com.koerber.order.client;

import com.koerber.order.dto.InventoryUpdateRequest;
import com.koerber.order.dto.InventoryUpdateResponse;
import com.koerber.order.exception.ErrorCode;
import com.koerber.order.exception.OrderServiceException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class InventoryClient {

    private final RestTemplate restTemplate;

    @Value("${inventory.base-url}")
    private String baseUrl;

    public InventoryClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public ResponseEntity<InventoryUpdateResponse> reserve(Long productId, Integer quantity) {
        try{
            var body = new InventoryUpdateRequest(productId, quantity);
            return restTemplate.postForEntity(baseUrl + "/inventory/update",body, InventoryUpdateResponse.class);
        } catch (Exception e){
            throw new OrderServiceException("Failed to connect to Inventory Service", ErrorCode.REQUEST_FAILED, e);
        }
    }
}
