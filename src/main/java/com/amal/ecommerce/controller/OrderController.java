package com.amal.ecommerce.controller;

import com.amal.ecommerce.dto.OrderResponseDTO;
import com.amal.ecommerce.dto.OrderStatusHistoryResponseDTO;
import com.amal.ecommerce.entity.Order;
import com.amal.ecommerce.entity.OrderStatus;
import com.amal.ecommerce.service.OrderService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.ConstraintViolationException;
import java.security.Principal;
import java.util.List;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

import org.springframework.validation.annotation.Validated;

@RestController
@RequestMapping("/api/orders")
@Validated
public class OrderController
{
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/checkout")
    public ResponseEntity<OrderResponseDTO> checkout(Principal principal) {

        Long userId = orderService.getUserIdByEmail(principal.getName());

        OrderResponseDTO order = orderService.checkout(userId);

        return ResponseEntity.ok(order);
    }

    @GetMapping
    public ResponseEntity<List<OrderResponseDTO>> getUserOrders(Principal principal) {

        Long userId = orderService.getUserIdByEmail(principal.getName());

        List<OrderResponseDTO> orders = orderService.getUserOrders(userId);

        return ResponseEntity.ok(orders);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponseDTO> getOrderById(
            @PathVariable Long orderId,
            Principal principal) {

        Long userId = orderService.getUserIdByEmail(principal.getName());

        OrderResponseDTO order = orderService.getOrderById(orderId, userId);

        return ResponseEntity.ok(order);
    }

    @PatchMapping("/{orderId}/status")
    public ResponseEntity<OrderResponseDTO> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam OrderStatus status) {

        OrderResponseDTO updatedOrder =
                orderService.updateOrderStatus(orderId, status);

        return ResponseEntity.ok(updatedOrder);
    }

    @GetMapping("/{orderId}/history")
    public ResponseEntity<List<OrderStatusHistoryResponseDTO>> getOrderStatusHistory(
            @PathVariable Long orderId,
            Principal principal) {

        Long userId = orderService.getUserIdByEmail(principal.getName());

        // Verify that this order belongs to the logged-in user
        orderService.getOrderById(orderId, userId);

        List<OrderStatusHistoryResponseDTO> history =
                orderService.getOrderStatusHistory(orderId);

        return ResponseEntity.ok(history);
    }

    @GetMapping("/all")
    public ResponseEntity<Page<OrderResponseDTO>> getAllOrders(
            @Min(0)
            @RequestParam(defaultValue = "0") int page,

            @Min(0)
            @Max(100)
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        Sort sort = direction.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return ResponseEntity.ok(orderService.getAllOrders(pageable));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<String> handleConstraintViolation(
            ConstraintViolationException ex) {

        return ResponseEntity
                .badRequest()
                .body(ex.getMessage());
    }
}
