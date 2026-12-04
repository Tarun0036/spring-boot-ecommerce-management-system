
package com.amal.ecommerce.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class OrderStatusHistoryTest {

    @Test
    void defaultConstructor_ShouldCreateObject() {
        OrderStatusHistory history = new OrderStatusHistory();

        assertNotNull(history);
        assertNull(history.getId());
        assertNull(history.getStatus());
        assertNull(history.getChangedAt());
        assertNull(history.getOrder());
    }

    @Test
    void gettersAndSetters_ShouldWorkCorrectly() {
        OrderStatusHistory history = new OrderStatusHistory();

        LocalDateTime changedAt = LocalDateTime.now();
        Order order = new Order();

        history.setId(1L);
        history.setStatus(OrderStatus.PENDING);
        history.setChangedAt(changedAt);
        history.setOrder(order);

        assertEquals(1L, history.getId());
        assertEquals(OrderStatus.PENDING, history.getStatus());
        assertEquals(changedAt, history.getChangedAt());
        assertSame(order, history.getOrder());
    }

    @Test
    void onCreate_ShouldSetChangedAt() {
        OrderStatusHistory history = new OrderStatusHistory();

        assertNull(history.getChangedAt());

        history.onCreate();

        assertNotNull(history.getChangedAt());
        assertFalse(history.getChangedAt().isAfter(LocalDateTime.now()));
    }
}
