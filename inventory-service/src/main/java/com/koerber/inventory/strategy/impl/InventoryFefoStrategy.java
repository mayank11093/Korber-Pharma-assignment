package com.koerber.inventory.strategy.impl;

import com.koerber.inventory.exception.ErrorCode;
import com.koerber.inventory.exception.InventoryServiceException;
import com.koerber.inventory.model.InventoryBatch;
import com.koerber.inventory.strategy.InventoryStrategy;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class InventoryFefoStrategy implements InventoryStrategy {
    @Override
    public List<InventoryBatch> sortBatches(List<InventoryBatch> batches) {
        batches.sort(Comparator.comparing(InventoryBatch::getExpiryDate));
        return batches;
    }

    @Override
    public List<Long> reserve(List<InventoryBatch> batches, Long quantityToReserve) {
        List<Long> reservedBatchIds = new ArrayList<>();
        long remaining = quantityToReserve;
        for (InventoryBatch b : batches) {
            if (remaining <= 0) break;
            if (b.getExpiryDate().isAfter(LocalDate.now())) {
                long take = Math.min(b.getQuantity(), remaining);
                if (take > 0) {
                    b.setQuantity(b.getQuantity() - take);
                    reservedBatchIds.add(b.getBatchId());
                    remaining -= take;
                }
            }
        }
        if (remaining > 0) throw new InventoryServiceException("Insufficient inventory", ErrorCode.INSUFFICIENT_STOCK);
        return reservedBatchIds;
    }
}
