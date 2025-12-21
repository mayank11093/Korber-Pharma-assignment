package com.koerber.inventory.service;

import com.koerber.inventory.dto.BatchDto;
import com.koerber.inventory.dto.InventoryResponse;
import com.koerber.inventory.dto.InventoryUpdateRequest;
import com.koerber.inventory.exception.ErrorCode;
import com.koerber.inventory.exception.InventoryServiceException;
import com.koerber.inventory.model.InventoryBatch;
import com.koerber.inventory.model.ProductInventory;
import com.koerber.inventory.repository.InventoryBatchRepository;
import com.koerber.inventory.strategy.InventoryStrategyFactory;
import com.koerber.inventory.strategy.StrategyType;
import com.koerber.inventory.strategy.impl.InventoryFefoStrategy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    InventoryBatchRepository inventoryBatchRepository;
    @Mock
    InventoryStrategyFactory inventoryStrategyFactory;
    @Mock
    InventoryFefoStrategy inventoryFefoStrategy;
    @InjectMocks
    InventoryService inventoryService;

    @Test
    void getBatchesSorted() {
        List<InventoryBatch> inventoryBatches = List.of(
                constructInventoryBatch(1L, 0L, LocalDate.now().plusDays(10)),
                constructInventoryBatch(2L, 30L, LocalDate.now().minusDays(5)),
                constructInventoryBatch(3L, 20L, LocalDate.now().plusDays(20)),
                constructInventoryBatch(4L, 40L, LocalDate.now().plusDays(20))
        );
        when(inventoryBatchRepository.findByProductIdOrderByExpiryDateAsc(1001L))
                .thenReturn(inventoryBatches);
        InventoryResponse inventoryResponse = inventoryService.getBatchesSorted(1001L);
        assertEquals(1001L, inventoryResponse.productId());
        assertEquals("Headphones", inventoryResponse.productName());
        assertEquals(3, inventoryResponse.batches().size());
        assertEquals(2L, inventoryResponse.batches().get(0).batchId());
        assertEquals(30L, inventoryResponse.batches().get(0).quantity());
        assertEquals(3L, inventoryResponse.batches().get(1).batchId());
        assertEquals(20L, inventoryResponse.batches().get(1).quantity());
        assertEquals(4L, inventoryResponse.batches().get(2).batchId());
        assertEquals(40L, inventoryResponse.batches().get(2).quantity());
        verify(inventoryBatchRepository).findByProductIdOrderByExpiryDateAsc(1001L);
    }

    @Test
    void getBatchesSortedProductNotFound() {
        when(inventoryBatchRepository.findByProductIdOrderByExpiryDateAsc(1001L))
                .thenReturn(null);
        InventoryServiceException exception = assertThrows(InventoryServiceException.class, () -> inventoryService.getBatchesSorted(1001L));
        assertEquals("Product with id 1001 not found.", exception.getMessage());
        assertEquals(ErrorCode.PRODUCT_NOT_FOUND, exception.getErrorCode());

        when(inventoryBatchRepository.findByProductIdOrderByExpiryDateAsc(1001L))
                .thenReturn(Collections.emptyList());
        InventoryServiceException exception1 = assertThrows(InventoryServiceException.class, () -> inventoryService.getBatchesSorted(1001L));
        assertEquals("Product with id 1001 not found.", exception1.getMessage());
        assertEquals(ErrorCode.PRODUCT_NOT_FOUND, exception.getErrorCode());

        verify(inventoryBatchRepository, times(2)).findByProductIdOrderByExpiryDateAsc(1001L);
    }

    @Test
    void reserveInventory() {
        List<InventoryBatch> inventoryBatches = List.of(
                constructInventoryBatch(1L, 0L, LocalDate.now().plusDays(10)),
                constructInventoryBatch(2L, 30L, LocalDate.now().minusDays(5)),
                constructInventoryBatch(3L, 20L, LocalDate.now().plusDays(20)),
                constructInventoryBatch(4L, 40L, LocalDate.now().plusDays(20))
        );
        when(inventoryBatchRepository.findByProductIdOrderByExpiryDateAsc(1001L))
                .thenReturn(inventoryBatches);
        when(inventoryStrategyFactory.getStrategy(StrategyType.FEFO)).thenReturn(inventoryFefoStrategy);
        when(inventoryFefoStrategy.reserve(inventoryBatches, 40L))
                .thenReturn(List.of(2L, 3L));
        ProductInventory productInventory = inventoryService.reserveInventory(new InventoryUpdateRequest(1001L, 40L));
        assertEquals(1001L, productInventory.productId());
        assertEquals("Headphones", productInventory.productName());
        assertEquals(2, productInventory.batchIds().size());
        assertEquals(2L, productInventory.batchIds().get(0));
        assertEquals(3L, productInventory.batchIds().get(1));
        verify(inventoryFefoStrategy).reserve(inventoryBatches, 40L);
        verify(inventoryBatchRepository).saveAll(inventoryBatches);
        verify(inventoryStrategyFactory).getStrategy(StrategyType.FEFO);
        verify(inventoryBatchRepository).findByProductIdOrderByExpiryDateAsc(1001L);
    }

    @Test
    void reserveInventoryProductNotFound() {
        when(inventoryBatchRepository.findByProductIdOrderByExpiryDateAsc(1001L))
                .thenReturn(null);
        InventoryServiceException exception = assertThrows(InventoryServiceException.class, () -> inventoryService.reserveInventory(new InventoryUpdateRequest(1001L, 10L)));
        assertEquals("Product with id 1001 not found.", exception.getMessage());
        assertEquals(ErrorCode.PRODUCT_NOT_FOUND, exception.getErrorCode());

        when(inventoryBatchRepository.findByProductIdOrderByExpiryDateAsc(1001L))
                .thenReturn(Collections.emptyList());
        InventoryServiceException exception1 = assertThrows(InventoryServiceException.class, () -> inventoryService.reserveInventory(new InventoryUpdateRequest(1001L, 10L)));
        assertEquals("Product with id 1001 not found.", exception1.getMessage());
        assertEquals(ErrorCode.PRODUCT_NOT_FOUND, exception.getErrorCode());

        verify(inventoryBatchRepository, times(2)).findByProductIdOrderByExpiryDateAsc(1001L);
    }

    private InventoryBatch constructInventoryBatch(Long batchId, long quantity, LocalDate expiryDate) {
        InventoryBatch batch = new InventoryBatch();
        batch.setBatchId(batchId);
        batch.setProductId(1001L);
        batch.setProductName("Headphones");
        batch.setQuantity(quantity);
        batch.setExpiryDate(expiryDate);
        return batch;
    }

    private BatchDto constructBatchDto(Long batchId, Long quantity, LocalDate expiryDate) {
        return new BatchDto(batchId, quantity, expiryDate);
    }
}