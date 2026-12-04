
package com.amal.ecommerce.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class PaymentTest {

    @Test
    void defaultConstructor_ShouldCreatePayment() {
        Payment payment = new Payment();

        assertNotNull(payment);
        assertNull(payment.getId());
        assertNull(payment.getOrder());
        assertNull(payment.getAmount());
        assertNull(payment.getStatus());
        assertNull(payment.getPaymentMethod());
        assertNull(payment.getCreatedAt());
    }

    @Test
    void gettersAndSetters_ShouldWorkCorrectly() {
        Payment payment = new Payment();

        Order order = new Order();
        BigDecimal amount = new BigDecimal("119999.00");
        LocalDateTime createdAt = LocalDateTime.now();

        payment.setId(1L);
        payment.setOrder(order);
        payment.setAmount(amount);
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setPaymentMethod("UPI");
        payment.setCreatedAt(createdAt);

        assertEquals(1L, payment.getId());
        assertSame(order, payment.getOrder());
        assertEquals(amount, payment.getAmount());
        assertEquals(PaymentStatus.SUCCESS, payment.getStatus());
        assertEquals("UPI", payment.getPaymentMethod());
        assertEquals(createdAt, payment.getCreatedAt());
    }

    @Test
    void onCreate_ShouldSetCreatedAt() {
        Payment payment = new Payment();

        assertNull(payment.getCreatedAt());

        payment.onCreate();

        assertNotNull(payment.getCreatedAt());
        assertFalse(payment.getCreatedAt().isAfter(LocalDateTime.now()));
    }
}
