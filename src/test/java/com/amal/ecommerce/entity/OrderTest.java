
package com.amal.ecommerce.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    @Test
    void defaultConstructor_ShouldInitializeItems() {
        Order order = new Order();

        assertNotNull(order);
        assertNull(order.getId());
        assertNull(order.getTotalAmount());
        assertNull(order.getStatus());
        assertNull(order.getCreatedAt());
        assertNull(order.getUser());
        assertNotNull(order.getItems());
        assertTrue(order.getItems().isEmpty());
    }

    @Test
    void gettersAndSetters_ShouldWorkCorrectly() {
        Order order = new Order();

        User user = new User();
        BigDecimal totalAmount = new BigDecimal("119999.00");

        order.setId(1L);
        order.setTotalAmount(totalAmount);
        order.setStatus(OrderStatus.PENDING);
        order.setUser(user);

        assertEquals(1L, order.getId());
        assertEquals(totalAmount, order.getTotalAmount());
        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertSame(user, order.getUser());
    }

    @Test
    void addItem_ShouldAddItemAndSetOrderReference() {
        Order order = new Order();
        OrderItem item = new OrderItem();

        order.addItem(item);

        assertEquals(1, order.getItems().size());
        assertSame(item, order.getItems().get(0));
        assertSame(order, item.getOrder());
    }

    @Test
    void getItems_ShouldReturnAssignedItemsList() {
        Order order = new Order();

        ArrayList<OrderItem> items = new ArrayList<>();
        OrderItem item = new OrderItem();
        items.add(item);

        // The entity does not have a setItems() method.
        // Verify that its returned list can be modified.
        order.getItems().add(item);

        assertEquals(1, order.getItems().size());
        assertSame(item, order.getItems().get(0));
    }

    @Test
    void onCreate_ShouldSetCreatedAt() {
        Order order = new Order();

        assertNull(order.getCreatedAt());

        order.onCreate();

        assertNotNull(order.getCreatedAt());
        assertFalse(order.getCreatedAt().isAfter(LocalDateTime.now()));
    }
}
