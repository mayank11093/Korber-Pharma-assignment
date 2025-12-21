package com.koerber.inventory.strategy;

import com.koerber.inventory.model.InventoryBatch;

import java.util.List;

public interface InventoryStrategy {
    List<InventoryBatch> sortBatches(List<InventoryBatch> batches);
    List<Long> reserve(List<InventoryBatch> batches, Long quantityToReserve);
}
