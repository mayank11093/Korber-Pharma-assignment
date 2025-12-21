package com.koerber.inventory.strategy.impl;

import com.koerber.inventory.exception.ErrorCode;
import com.koerber.inventory.exception.InventoryServiceException;
import com.koerber.inventory.model.InventoryBatch;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InventoryFefoStrategyTest {

    @Test
    void sortBatches() {
        InventoryBatch inventoryBatch1 = constructInventoryBatch(1L, 10, LocalDate.now());
        InventoryBatch inventoryBatch2 = constructInventoryBatch(2L, 32, LocalDate.now().minusDays(5));
        InventoryBatch inventoryBatch3 = constructInventoryBatch(3L, 62, LocalDate.now().minusDays(10));
        List<InventoryBatch> inputList = Arrays.asList(inventoryBatch1, inventoryBatch2, inventoryBatch3);
        InventoryFefoStrategy strategy = new InventoryFefoStrategy();
        List<InventoryBatch> sortedList = strategy.sortBatches(inputList);
        assertEquals(inventoryBatch3, sortedList.get(0));
        assertEquals(inventoryBatch2, sortedList.get(1));
        assertEquals(inventoryBatch1, sortedList.get(2));
    }

    @Test
    void reserveWithAvailableQuantity() {
        InventoryBatch inventoryBatch1 = constructInventoryBatch(1L, 10, LocalDate.now().minusDays(10));
        InventoryBatch inventoryBatch2 = constructInventoryBatch(2L, 5, LocalDate.now().plusDays(15));
        InventoryBatch inventoryBatch3 = constructInventoryBatch(3L, 20, LocalDate.now().plusDays(20));
        List<InventoryBatch> inputList = Arrays.asList(inventoryBatch1, inventoryBatch2, inventoryBatch3);
        InventoryFefoStrategy strategy = new InventoryFefoStrategy();
        List<Long> reservedBatchIds = strategy.reserve(inputList, 12L);
        assertEquals(2, reservedBatchIds.size());
        assertEquals(2, reservedBatchIds.get(0));
        assertEquals(3, reservedBatchIds.get(1));
        assertEquals(10, inventoryBatch1.getQuantity());
        assertEquals(0, inventoryBatch2.getQuantity());
        assertEquals(13, inventoryBatch3.getQuantity());

    }

    @Test
    void reserveWithLessAvailableQuantity() {
        InventoryBatch inventoryBatch1 = constructInventoryBatch(1L, 10, LocalDate.now().plusDays(10));
        InventoryBatch inventoryBatch2 = constructInventoryBatch(2L, 5, LocalDate.now().plusDays(5));
        InventoryBatch inventoryBatch3 = constructInventoryBatch(3L, 20, LocalDate.now().plusDays(20));
        List<InventoryBatch> inputList = Arrays.asList(inventoryBatch2, inventoryBatch1, inventoryBatch3);
        InventoryFefoStrategy strategy = new InventoryFefoStrategy();
        InventoryServiceException exception =  assertThrows(InventoryServiceException.class, ()->strategy.reserve(inputList, 40L));
        assertEquals("Insufficient inventory", exception.getMessage());
        assertEquals(ErrorCode.INSUFFICIENT_STOCK, exception.getErrorCode());
    }

    private InventoryBatch constructInventoryBatch(Long batchId, long quantity, LocalDate expiryDate) {
        InventoryBatch batch = new InventoryBatch();
        batch.setBatchId(batchId);
        batch.setQuantity(quantity);
        batch.setExpiryDate(expiryDate);
        return batch;
    }
}