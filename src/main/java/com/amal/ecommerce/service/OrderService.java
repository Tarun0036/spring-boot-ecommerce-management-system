package com.amal.ecommerce.service;

import com.amal.ecommerce.dto.CartItemResponseDTO;
import com.amal.ecommerce.dto.OrderStatusHistoryResponseDTO;
import com.amal.ecommerce.entity.Order;
import com.amal.ecommerce.entity.OrderItem;
import com.amal.ecommerce.entity.OrderStatus;
import com.amal.ecommerce.entity.Product;
import com.amal.ecommerce.exception.ResourceNotFoundException;
import com.amal.ecommerce.repository.OrderRepository;
import com.amal.ecommerce.repository.ProductRepository;
import com.amal.ecommerce.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.amal.ecommerce.dto.OrderResponseDTO;
import com.amal.ecommerce.dto.OrderItemResponseDTO;

import java.math.BigDecimal;
import java.util.List;

import com.amal.ecommerce.entity.OrderStatusHistory;
import com.amal.ecommerce.repository.OrderStatusHistoryRepository;

@Service
@Transactional
public class OrderService
{
    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderStatusHistoryRepository orderStatusHistoryRepository;
    public OrderService(
            OrderRepository orderRepository,
            CartService cartService,
            ProductRepository productRepository,
            UserRepository userRepository,
            OrderStatusHistoryRepository orderStatusHistoryRepository) {

        this.orderRepository = orderRepository;
        this.cartService = cartService;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.orderStatusHistoryRepository = orderStatusHistoryRepository;
    }

    public  OrderResponseDTO checkout(Long userId)  {

        List<CartItemResponseDTO> cartItems = cartService.getCartItems(userId);

        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException("Cannot checkout with an empty cart");
        }

        Order order = new Order();

        order.setUser(
                userRepository.findById(userId)
                        .orElseThrow(() -> new RuntimeException("User not found"))

        );

        order.setStatus(OrderStatus.PENDING);

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItemResponseDTO cartItem : cartItems) {

            Product product = productRepository.findById(cartItem.productId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            if (product.getQuantity() < cartItem.quantity())
            {
                throw new IllegalArgumentException(
                        "Insufficient stock for product: " + product.getName()
                );
            }

            BigDecimal itemSubtotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(cartItem.quantity()));

            OrderItem orderItem = new OrderItem();

            orderItem.setProduct(product);
            orderItem.setQuantity(cartItem.quantity());
            orderItem.setPrice(product.getPrice());

            order.addItem(orderItem);

            totalAmount = totalAmount.add(itemSubtotal);

            // Reduce available inventory
            product.setQuantity(product.getQuantity() - cartItem.quantity());

            productRepository.save(product);
        }

        order.setTotalAmount(totalAmount);

        Order savedOrder = orderRepository.save(order);

        OrderStatusHistory history = new OrderStatusHistory();

        history.setOrder(savedOrder);
        history.setStatus(savedOrder.getStatus());

        orderStatusHistoryRepository.save(history);

        cartService.clearCart(userId);

        return convertToDTO(savedOrder);
    }

    private OrderResponseDTO convertToDTO(Order order) {

        List<OrderItemResponseDTO> items = order.getItems()
                .stream()
                .map(item -> new OrderItemResponseDTO(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getPrice(),
                        item.getPrice().multiply(
                                BigDecimal.valueOf(item.getQuantity())
                        )
                ))
                .toList();

        return new OrderResponseDTO(
                order.getId(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt(),
                items
        );
    }

    public Long getUserIdByEmail(String email) {
        return cartService.getUserIdByEmail(email);
    }

    public List<OrderResponseDTO> getUserOrders(Long userId) {

        List<Order> orders = orderRepository.findByUserId(userId);

        return orders.stream()
                .map(this::convertToDTO)
                .toList();
    }

    public OrderResponseDTO getOrderById(Long orderId, Long userId) {

        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        return convertToDTO(order);
    }

    private void validateStatusTransition(
            OrderStatus currentStatus,
            OrderStatus newStatus) {

        boolean isValid = switch (currentStatus) {

            case PENDING ->
                    newStatus == OrderStatus.CONFIRMED ||
                            newStatus == OrderStatus.CANCELLED;

            case CONFIRMED ->
                    newStatus == OrderStatus.PROCESSING;

            case PROCESSING ->
                    newStatus == OrderStatus.SHIPPED;

            case SHIPPED ->
                    newStatus == OrderStatus.DELIVERED;

            case DELIVERED, CANCELLED -> false;
        };

        if (!isValid) {
            throw new IllegalArgumentException(
                    "Invalid order status transition: "
                            + currentStatus + " -> " + newStatus);
        }
    }


    

    public OrderResponseDTO updateOrderStatus(Long orderId, OrderStatus status) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found"));

        validateStatusTransition(order.getStatus(), status);

        // Restore product stock when an order is cancelled
        if (status == OrderStatus.CANCELLED) {

            for (OrderItem item : order.getItems()) {

                Product product = item.getProduct();

                product.setQuantity(
                        product.getQuantity() + item.getQuantity()
                );

                productRepository.save(product);
            }
        }

        order.setStatus(status);

        OrderStatusHistory history = new OrderStatusHistory();

        history.setOrder(order);
        history.setStatus(status);

        orderStatusHistoryRepository.save(history);

        Order updatedOrder = orderRepository.save(order);

        return convertToDTO(updatedOrder);
    }

    public List<OrderStatusHistoryResponseDTO> getOrderStatusHistory(Long orderId) {

        List<OrderStatusHistory> history =
                orderStatusHistoryRepository
                        .findAllByOrderIdOrderByChangedAtAsc(orderId);

        if (history.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Order status history not found");
        }

        return history.stream()
                .map(item -> new OrderStatusHistoryResponseDTO(
                        item.getStatus(),
                        item.getChangedAt()
                ))
                .toList();
    }

    public Page<OrderResponseDTO> getAllOrders(Pageable pageable) {
        return orderRepository.findAll(pageable)
                .map(this::convertToDTO);
    }
}
