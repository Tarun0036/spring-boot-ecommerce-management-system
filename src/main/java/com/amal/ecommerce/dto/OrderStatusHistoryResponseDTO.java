package com.amal.ecommerce.dto;

import com.amal.ecommerce.entity.OrderStatus;

import java.time.LocalDateTime;

public record OrderStatusHistoryResponseDTO(
        OrderStatus status,
        LocalDateTime changedAt
) {
}
