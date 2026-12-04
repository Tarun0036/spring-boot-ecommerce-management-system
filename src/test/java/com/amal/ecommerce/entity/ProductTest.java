
package com.amal.ecommerce.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {

    @Test
    void defaultConstructor_ShouldInitializeDefaultValues() {
        Product product = new Product();

        assertNotNull(product);
        assertNull(product.getId());
        assertNull(product.getName());
        assertNull(product.getDescription());
        assertNull(product.getPrice());
        assertNull(product.getQuantity());
        assertNull(product.getCategory());
        assertTrue(product.getActive());
        assertNull(product.getCreatedAt());
    }

    @Test
    void settersAndGetters_ShouldWorkCorrectly() {
        Product product = new Product();

        Category category = new Category();
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 4, 10, 30);
        BigDecimal price = new BigDecimal("119999.00");

        product.setId(1L);
        product.setName("Apple iPhone 17 Pro");
        product.setDescription("Apple smartphone");
        product.setPrice(price);
        product.setQuantity(14);
        product.setCategory(category);
        product.setActive(false);
        product.setCreatedAt(createdAt);

        assertEquals(1L, product.getId());
        assertEquals("Apple iPhone 17 Pro", product.getName());
        assertEquals("Apple smartphone", product.getDescription());
        assertEquals(price, product.getPrice());
        assertEquals(14, product.getQuantity());
        assertSame(category, product.getCategory());
        assertFalse(product.getActive());
        assertEquals(createdAt, product.getCreatedAt());
    }

    @Test
    void onCreate_ShouldSetCreatedAt() {
        Product product = new Product();

        assertNull(product.getCreatedAt());

        product.onCreate();

        assertNotNull(product.getCreatedAt());
        assertFalse(product.getCreatedAt().isAfter(LocalDateTime.now()));
    }

    @Test
    void setActive_ShouldAllowNullValue() {
        Product product = new Product();

        product.setActive(null);

        assertNull(product.getActive());
    }

    @Test
    void setCategory_ShouldAllowNullValue() {
        Product product = new Product();

        product.setCategory(null);

        assertNull(product.getCategory());
    }
}
