package com.amal.ecommerce.dto;

import com.amal.ecommerce.entity.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponseDTO(
        Long paymentId,
        Long orderId,
        BigDecimal amount,
        PaymentStatus status,
        String paymentMethod,
        LocalDateTime createdAt
) {}
