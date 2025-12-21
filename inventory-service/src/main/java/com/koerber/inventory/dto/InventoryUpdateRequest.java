package com.koerber.inventory.dto;

public record InventoryUpdateRequest(Long productId, Long quantity) { }
