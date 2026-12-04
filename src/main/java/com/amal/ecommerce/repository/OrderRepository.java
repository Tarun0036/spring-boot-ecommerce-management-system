package com.amal.ecommerce.repository;

import com.amal.ecommerce.entity.Order;
import com.amal.ecommerce.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long>
{
    List<Order> findByUserId(Long userId);

    Optional<Order> findByIdAndUserId(Long id, Long userId);

    List<Order> findAllByStatus(OrderStatus status);

    Page<Order> findAll(Pageable pageable);


}
