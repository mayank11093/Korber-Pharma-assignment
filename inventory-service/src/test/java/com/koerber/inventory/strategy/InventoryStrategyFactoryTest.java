package com.koerber.inventory.strategy;

import com.koerber.inventory.strategy.impl.InventoryFefoStrategy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InventoryStrategyFactoryTest {

    InventoryStrategyFactory factory = new InventoryStrategyFactory();

    @Test
    void getStrategyFEFO() {
        InventoryStrategy inventoryStrategy = factory.getStrategy(StrategyType.FEFO);
        assertInstanceOf(InventoryFefoStrategy.class, inventoryStrategy);
    }

    @Test
    void getStrategyMSFO() {
        Exception exception = assertThrows(UnsupportedOperationException.class, () -> factory.getStrategy(StrategyType.MSFO));
        assertEquals("MSFO strategy not supported", exception.getMessage());
        assertEquals("MSFO strategy not supported", exception.getMessage());
    }

    @Test
    void getStrategyNullInput() {
        Exception exception = assertThrows(UnsupportedOperationException.class, () -> factory.getStrategy(null));
        assertEquals("null strategy not supported", exception.getMessage());
    }
}