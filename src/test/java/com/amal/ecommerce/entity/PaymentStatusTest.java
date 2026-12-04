
package com.amal.ecommerce.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PaymentStatusTest {

    @Test
    void shouldContainAllPaymentStatuses() {
        PaymentStatus[] statuses = PaymentStatus.values();

        assertEquals(4, statuses.length);
        assertArrayEquals(
                new PaymentStatus[]{
                        PaymentStatus.PENDING,
                        PaymentStatus.SUCCESS,
                        PaymentStatus.FAILED,
                        PaymentStatus.REFUNDED
                },
                statuses
        );
    }

    @Test
    void valueOf_ShouldReturnCorrectStatus() {
        assertEquals(PaymentStatus.PENDING, PaymentStatus.valueOf("PENDING"));
        assertEquals(PaymentStatus.SUCCESS, PaymentStatus.valueOf("SUCCESS"));
        assertEquals(PaymentStatus.FAILED, PaymentStatus.valueOf("FAILED"));
        assertEquals(PaymentStatus.REFUNDED, PaymentStatus.valueOf("REFUNDED"));
    }
}
