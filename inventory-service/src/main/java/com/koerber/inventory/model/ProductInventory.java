package com.koerber.inventory.model;

import java.util.List;

public record ProductInventory(Long productId, String productName, List<Long> batchIds) {
}
