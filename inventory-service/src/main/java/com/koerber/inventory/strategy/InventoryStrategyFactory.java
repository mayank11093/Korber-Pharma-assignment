package com.koerber.inventory.strategy;

import com.koerber.inventory.strategy.impl.InventoryFefoStrategy;
import org.springframework.stereotype.Component;

@Component
public class InventoryStrategyFactory {
    public InventoryStrategy getStrategy(StrategyType type) {
        if (type == null) {
            throw new UnsupportedOperationException("null strategy not supported");
        }
        return switch (type) {
            case FEFO -> new InventoryFefoStrategy();
            // add more strategy types here
            default ->
                    throw new UnsupportedOperationException(type + " strategy not supported"); // default placeholder, can extend later
        };
    }
}
