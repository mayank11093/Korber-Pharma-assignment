package com.koerber.order.dto;

public record InventoryUpdateRequest(Long productId, Integer quantity) { }
