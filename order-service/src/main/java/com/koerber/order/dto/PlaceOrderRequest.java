package com.koerber.order.dto;

public record PlaceOrderRequest(Long productId, Integer quantity) {
}
