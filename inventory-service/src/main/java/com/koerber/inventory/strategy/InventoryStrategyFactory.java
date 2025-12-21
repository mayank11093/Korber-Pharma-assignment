package com.koerber.inventory.strategy;

import com.koerber.inventory.strategy.impl.InventoryFefoStrategy;
import org.springframework.stereotype.Component;

@Component
public class InventoryStrategyFactory {
    public InventoryStrategy getStrategy(StrategyType type) {
        // added explicit null handling so unsupported path can be exercised in tests
        if (type == null) {
            throw new UnsupportedOperationException("null strategy not supported");
        }
        return switch (type) {
            case FEFO -> new InventoryFefoStrategy();
            // add more strategytypes here
            default ->
                    throw new UnsupportedOperationException(type + " strategy not supported"); // default placeholder, can extend later
        };
    }
}
