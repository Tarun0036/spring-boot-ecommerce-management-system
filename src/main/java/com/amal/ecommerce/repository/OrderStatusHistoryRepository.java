package com.amal.ecommerce.repository;

import com.amal.ecommerce.entity.OrderStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderStatusHistoryRepository extends JpaRepository<OrderStatusHistory, Long>
{
    List<OrderStatusHistory> findAllByOrderIdOrderByChangedAtAsc(Long orderId);
}
