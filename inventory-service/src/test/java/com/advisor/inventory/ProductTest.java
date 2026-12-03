package com.advisor.inventory;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ProductTest {

    private final Product product = new Product(1L, "Mouse", "Test", BigDecimal.TEN, 5);

    @Test
    void reservesWhenStockIsAvailable() {
        assertTrue(product.reserve(3));
        assertEquals(2, product.getStock());
    }

    @Test
    void rejectsWhenStockIsInsufficient() {
        assertFalse(product.reserve(6));
        assertEquals(5, product.getStock());
    }
}
