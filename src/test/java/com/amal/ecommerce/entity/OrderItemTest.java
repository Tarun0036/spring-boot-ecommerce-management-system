
package com.amal.ecommerce.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class OrderItemTest {

    @Test
    void gettersAndSetters_ShouldWorkCorrectly() {
        OrderItem item = new OrderItem();

        Order order = new Order();
        Product product = new Product();

        BigDecimal price = new BigDecimal("119999.00");

        item.setId(1L);
        item.setQuantity(2);
        item.setPrice(price);
        item.setOrder(order);
        item.setProduct(product);

        assertEquals(1L, item.getId());
        assertEquals(2, item.getQuantity());
        assertEquals(price, item.getPrice());
        assertSame(order, item.getOrder());
        assertSame(product, item.getProduct());
    }

    @Test
    void getters_ShouldReturnNullForUninitializedFields() {
        OrderItem item = new OrderItem();

        assertNull(item.getId());
        assertNull(item.getQuantity());
        assertNull(item.getPrice());
        assertNull(item.getOrder());
        assertNull(item.getProduct());
    }
}
