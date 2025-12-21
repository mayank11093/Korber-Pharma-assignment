package com.koerber.inventory.service;

import com.koerber.inventory.dto.BatchDto;
import com.koerber.inventory.dto.InventoryResponse;
import com.koerber.inventory.dto.InventoryUpdateRequest;
import com.koerber.inventory.exception.ErrorCode;
import com.koerber.inventory.exception.InventoryServiceException;
import com.koerber.inventory.model.InventoryBatch;
import com.koerber.inventory.model.ProductInventory;
import com.koerber.inventory.repository.InventoryBatchRepository;
import com.koerber.inventory.strategy.InventoryStrategy;
import com.koerber.inventory.strategy.InventoryStrategyFactory;
import com.koerber.inventory.strategy.StrategyType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InventoryService {
    private final InventoryBatchRepository repository;
    private final InventoryStrategyFactory factory;

    public InventoryService(InventoryBatchRepository repository, InventoryStrategyFactory factory) {
        this.repository = repository;
        this.factory = factory;
    }

    public InventoryResponse getBatchesSorted(Long productId) {
        List<InventoryBatch> batches = repository.findByProductIdOrderByExpiryDateAsc(productId);
        if(batches == null || batches.isEmpty()){
            throw new InventoryServiceException("Product with id " + productId + " not found.", ErrorCode.PRODUCT_NOT_FOUND);
        }
        String productName = batches.get(0).getProductName();
        List<BatchDto> dto = batches.stream()
                .filter(batch-> batch.getQuantity() > 0)
                .map(b -> new BatchDto(b.getBatchId(), b.getQuantity(), b.getExpiryDate()))
                .toList();
        return new InventoryResponse(productId, productName, dto);
    }

    @Transactional
    public ProductInventory reserveInventory(InventoryUpdateRequest request) {
        List<InventoryBatch> batches = repository.findByProductIdOrderByExpiryDateAsc(request.productId());
        if(batches == null || batches.isEmpty()) {
            throw new InventoryServiceException("Product with id " + request.productId() + " not found.", ErrorCode.PRODUCT_NOT_FOUND);
        }
        InventoryStrategy strategy = factory.getStrategy(StrategyType.FEFO);
        List<Long> reserved = strategy.reserve(batches, request.quantity());
        repository.saveAll(batches); // persist updated quantities
        return new ProductInventory(request.productId(), batches.get(0).getProductName(), reserved);
    }
}
