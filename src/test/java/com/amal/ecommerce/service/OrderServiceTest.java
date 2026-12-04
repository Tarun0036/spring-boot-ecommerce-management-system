
package com.amal.ecommerce.service;

import com.amal.ecommerce.dto.CartItemResponseDTO;
import com.amal.ecommerce.dto.OrderResponseDTO;
import com.amal.ecommerce.dto.OrderStatusHistoryResponseDTO;
import com.amal.ecommerce.entity.*;
import com.amal.ecommerce.exception.ResourceNotFoundException;
import com.amal.ecommerce.repository.OrderRepository;
import com.amal.ecommerce.repository.OrderStatusHistoryRepository;
import com.amal.ecommerce.repository.ProductRepository;
import com.amal.ecommerce.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CartService cartService;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private OrderStatusHistoryRepository orderStatusHistoryRepository;

    @InjectMocks
    private OrderService orderService;

    // --------------------------------------------------
    // Helper methods
    // --------------------------------------------------

    private User createUser() {
        User user = new User();
        user.setId(1L);
        user.setName("Test User");
        user.setEmail("test@example.com");
        user.setPassword("password");
        user.setRole("USER");
        return user;
    }

    private Product createProduct(
            Long id,
            String name,
            BigDecimal price,
            int quantity) {

        Product product = new Product();
        product.setId(id);
        product.setName(name);
        product.setPrice(price);
        product.setQuantity(quantity);
        return product;
    }

    private Order createOrder(
            Long id,
            OrderStatus status) {

        Order order = new Order();
        order.setId(id);
        order.setStatus(status);
        order.setTotalAmount(new BigDecimal("200.00"));
        order.setUser(createUser());
        return order;
    }

    private Order createOrderWithItem(
            Long id,
            OrderStatus status,
            Product product,
            int quantity) {

        Order order = createOrder(id, status);

        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(quantity);
        item.setPrice(product.getPrice());

        order.addItem(item);

        return order;
    }

    // --------------------------------------------------
    // CHECKOUT TESTS
    // --------------------------------------------------

    @Test
    void checkout_ShouldCreateOrder_WhenCartContainsItems() {

        User user = createUser();

        Product product1 = createProduct(
                1L, "Laptop",
                new BigDecimal("50000.00"), 10);

        Product product2 = createProduct(
                2L, "Mouse",
                new BigDecimal("1000.00"), 20);

        List<CartItemResponseDTO> cartItems = List.of(
                new CartItemResponseDTO(
                        1L, "Laptop",
                        new BigDecimal("50000.00"),
                        1, new BigDecimal("50000.00")),

                new CartItemResponseDTO(
                        2L, "Mouse",
                        new BigDecimal("1000.00"),
                        2, new BigDecimal("2000.00"))
        );

        when(cartService.getCartItems(1L)).thenReturn(cartItems);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product1));

        when(productRepository.findById(2L))
                .thenReturn(Optional.of(product2));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> {
                    Order order = invocation.getArgument(0);
                    order.setId(100L);
                    return order;
                });

        OrderResponseDTO response = orderService.checkout(1L);

        assertEquals(100L, response.orderId());
        assertEquals(OrderStatus.PENDING, response.status());
        assertEquals(
                new BigDecimal("52000.00"),
                response.totalAmount());

        assertEquals(2, response.items().size());

        assertEquals(9, product1.getQuantity());
        assertEquals(18, product2.getQuantity());

        ArgumentCaptor<Order> captor =
                ArgumentCaptor.forClass(Order.class);

        verify(orderRepository).save(captor.capture());

        Order savedOrder = captor.getValue();

        assertEquals(2, savedOrder.getItems().size());
        assertEquals(savedOrder, savedOrder.getItems().get(0).getOrder());

        verify(productRepository, times(2)).save(any(Product.class));
        verify(orderStatusHistoryRepository).save(any(OrderStatusHistory.class));
        verify(cartService).clearCart(1L);
    }

    @Test
    void checkout_ShouldThrowException_WhenCartIsEmpty() {

        when(cartService.getCartItems(1L))
                .thenReturn(List.of());

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.checkout(1L)
        );

        verifyNoInteractions(userRepository);
        verifyNoInteractions(orderRepository);
    }

    @Test
    void checkout_ShouldThrowException_WhenUserDoesNotExist() {

        when(cartService.getCartItems(1L))
                .thenReturn(List.of(
                        new CartItemResponseDTO(
                                1L, "Laptop",
                                new BigDecimal("50000.00"),
                                1, new BigDecimal("50000.00"))
                ));

        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> orderService.checkout(1L)
        );

        assertEquals("User not found", exception.getMessage());

        verifyNoInteractions(orderRepository);
    }

    @Test
    void checkout_ShouldThrowException_WhenProductDoesNotExist() {

        when(cartService.getCartItems(1L))
                .thenReturn(List.of(
                        new CartItemResponseDTO(
                                99L, "Laptop",
                                new BigDecimal("50000.00"),
                                1, new BigDecimal("50000.00"))
                ));

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(createUser()));

        when(productRepository.findById(99L))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> orderService.checkout(1L)
        );

        assertEquals("Product not found", exception.getMessage());

        verify(orderRepository, never()).save(any(Order.class));
        verify(cartService, never()).clearCart(1L);
    }

    @Test
    void checkout_ShouldThrowException_WhenStockIsInsufficient() {

        Product product = createProduct(
                1L, "Laptop",
                new BigDecimal("50000.00"), 1);

        when(cartService.getCartItems(1L))
                .thenReturn(List.of(
                        new CartItemResponseDTO(
                                1L, "Laptop",
                                new BigDecimal("50000.00"),
                                2, new BigDecimal("100000.00"))
                ));

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(createUser()));

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> orderService.checkout(1L)
        );

        assertEquals(
                "Insufficient stock for product: Laptop",
                exception.getMessage());

        assertEquals(1, product.getQuantity());

        verify(productRepository, never()).save(any(Product.class));
        verify(orderRepository, never()).save(any(Order.class));
    }

    // --------------------------------------------------
    // USER ID BY EMAIL
    // --------------------------------------------------

    @Test
    void getUserIdByEmail_ShouldReturnUserId() {

        when(cartService.getUserIdByEmail("test@example.com"))
                .thenReturn(1L);

        Long result =
                orderService.getUserIdByEmail("test@example.com");

        assertEquals(1L, result);

        verify(cartService).getUserIdByEmail("test@example.com");
    }

    // --------------------------------------------------
    // GET USER ORDERS
    // --------------------------------------------------

    @Test
    void getUserOrders_ShouldReturnOrders() {

        Order order1 = createOrder(1L, OrderStatus.PENDING);
        Order order2 = createOrder(2L, OrderStatus.CONFIRMED);

        when(orderRepository.findByUserId(1L))
                .thenReturn(List.of(order1, order2));

        List<OrderResponseDTO> response =
                orderService.getUserOrders(1L);

        assertEquals(2, response.size());
        assertEquals(1L, response.get(0).orderId());
        assertEquals(2L, response.get(1).orderId());

        verify(orderRepository).findByUserId(1L);
    }

    @Test
    void getUserOrders_ShouldReturnEmptyList_WhenNoOrdersExist() {

        when(orderRepository.findByUserId(1L))
                .thenReturn(List.of());

        List<OrderResponseDTO> response =
                orderService.getUserOrders(1L);

        assertTrue(response.isEmpty());
    }

    // --------------------------------------------------
    // GET ORDER BY ID
    // --------------------------------------------------

    @Test
    void getOrderById_ShouldReturnOrder_WhenOrderExists() {

        Order order = createOrder(1L, OrderStatus.PENDING);

        when(orderRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(order));

        OrderResponseDTO response =
                orderService.getOrderById(1L, 1L);

        assertEquals(1L, response.orderId());
        assertEquals(OrderStatus.PENDING, response.status());
    }

    @Test
    void getOrderById_ShouldThrowException_WhenOrderDoesNotExist() {

        when(orderRepository.findByIdAndUserId(99L, 1L))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.getOrderById(99L, 1L)
        );

        assertEquals("Order not found", exception.getMessage());
    }

    // --------------------------------------------------
    // ORDER STATUS TRANSITIONS
    // --------------------------------------------------


    @Test
    void updateOrderStatus_ShouldRejectPendingToShipped() {

        Order order = createOrder(10L, OrderStatus.PENDING);

        when(orderRepository.findById(10L))
                .thenReturn(Optional.of(order));

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.updateOrderStatus(10L, OrderStatus.SHIPPED)
        );

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void updateOrderStatus_ShouldRejectPendingToProcessing() {

        Order order = createOrder(11L, OrderStatus.PENDING);

        when(orderRepository.findById(11L))
                .thenReturn(Optional.of(order));

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.updateOrderStatus(11L, OrderStatus.PROCESSING)
        );

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void updateOrderStatus_ShouldUpdateStatus_WhenTransitionIsValid() {

        Order order = createOrder(1L, OrderStatus.PENDING);

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponseDTO response =
                orderService.updateOrderStatus(1L, OrderStatus.CONFIRMED);

        assertEquals(OrderStatus.CONFIRMED, response.status());

        verify(orderStatusHistoryRepository)
                .save(any(OrderStatusHistory.class));
    }

    @Test
    void updateOrderStatus_ShouldAllowPendingToCancelled() {

        Order order = createOrder(1L, OrderStatus.PENDING);

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponseDTO response =
                orderService.updateOrderStatus(1L, OrderStatus.CANCELLED);

        assertEquals(OrderStatus.CANCELLED, response.status());
    }

    @Test
    void updateOrderStatus_ShouldAllowConfirmedToProcessing() {

        Order order = createOrder(1L, OrderStatus.CONFIRMED);

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponseDTO response =
                orderService.updateOrderStatus(1L, OrderStatus.PROCESSING);

        assertEquals(OrderStatus.PROCESSING, response.status());
    }

    @Test
    void updateOrderStatus_ShouldAllowProcessingToShipped() {

        Order order = createOrder(1L, OrderStatus.PROCESSING);

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponseDTO response =
                orderService.updateOrderStatus(1L, OrderStatus.SHIPPED);

        assertEquals(OrderStatus.SHIPPED, response.status());
    }

    @Test
    void updateOrderStatus_ShouldAllowShippedToDelivered() {

        Order order = createOrder(1L, OrderStatus.SHIPPED);

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponseDTO response =
                orderService.updateOrderStatus(1L, OrderStatus.DELIVERED);

        assertEquals(OrderStatus.DELIVERED, response.status());
    }

    @Test
    void updateOrderStatus_ShouldThrowException_WhenPendingToProcessing() {

        Order order = createOrder(1L, OrderStatus.PENDING);

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.updateOrderStatus(1L, OrderStatus.PROCESSING)
        );

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void updateOrderStatus_ShouldThrowException_WhenConfirmedToShipped() {

        Order order = createOrder(2L, OrderStatus.CONFIRMED);

        when(orderRepository.findById(2L))
                .thenReturn(Optional.of(order));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> orderService.updateOrderStatus(2L, OrderStatus.SHIPPED)
        );

        assertEquals(
                "Invalid order status transition: CONFIRMED -> SHIPPED",
                exception.getMessage());

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void updateOrderStatus_ShouldThrowException_WhenDeliveredOrderChanges() {

        Order order = createOrder(4L, OrderStatus.DELIVERED);

        when(orderRepository.findById(4L))
                .thenReturn(Optional.of(order));

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.updateOrderStatus(4L, OrderStatus.PENDING)
        );

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void updateOrderStatus_ShouldThrowException_WhenCancelledOrderChanges() {

        Order order = createOrder(5L, OrderStatus.CANCELLED);

        when(orderRepository.findById(5L))
                .thenReturn(Optional.of(order));

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.updateOrderStatus(5L, OrderStatus.PENDING)
        );

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void updateOrderStatus_ShouldThrowException_WhenOrderDoesNotExist() {

        when(orderRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.updateOrderStatus(999L, OrderStatus.CONFIRMED)
        );

        assertEquals("Order not found", exception.getMessage());

        verify(orderRepository, never()).save(any(Order.class));
    }

    // --------------------------------------------------
    // ORDER CANCELLATION AND STOCK RESTORATION
    // --------------------------------------------------

    @Test
    void updateOrderStatus_ShouldRestoreStock_WhenOrderIsCancelled() {

        Product product = createProduct(
                1L, "Laptop",
                new BigDecimal("100.00"), 10);

        Order order = createOrderWithItem(
                1L, OrderStatus.PENDING, product, 2);

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponseDTO response =
                orderService.updateOrderStatus(1L, OrderStatus.CANCELLED);

        assertEquals(OrderStatus.CANCELLED, response.status());
        assertEquals(12, product.getQuantity());

        verify(productRepository).save(product);
        verify(orderRepository).save(order);
    }

    @Test
    void updateOrderStatus_ShouldRestoreStockForMultipleItems() {

        Product product1 = createProduct(
                1L, "Laptop",
                new BigDecimal("50000.00"), 5);

        Product product2 = createProduct(
                2L, "Mouse",
                new BigDecimal("1000.00"), 10);

        Order order = createOrderWithItem(
                1L, OrderStatus.PENDING, product1, 2);

        OrderItem secondItem = new OrderItem();
        secondItem.setProduct(product2);
        secondItem.setQuantity(3);
        secondItem.setPrice(product2.getPrice());
        order.addItem(secondItem);

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        orderService.updateOrderStatus(1L, OrderStatus.CANCELLED);

        assertEquals(7, product1.getQuantity());
        assertEquals(13, product2.getQuantity());

        verify(productRepository, times(2)).save(any(Product.class));
    }

    // --------------------------------------------------
    // ORDER STATUS HISTORY
    // --------------------------------------------------

    @Test
    void getOrderStatusHistory_ShouldReturnHistory_WhenHistoryExists() {

        OrderStatusHistory pending = new OrderStatusHistory();
        pending.setStatus(OrderStatus.PENDING);
        pending.setChangedAt(LocalDateTime.of(2026, 12, 1, 10, 0));

        OrderStatusHistory confirmed = new OrderStatusHistory();
        confirmed.setStatus(OrderStatus.CONFIRMED);
        confirmed.setChangedAt(LocalDateTime.of(2026, 12, 2, 10, 0));

        when(orderStatusHistoryRepository
                .findAllByOrderIdOrderByChangedAtAsc(6L))
                .thenReturn(List.of(pending, confirmed));

        List<OrderStatusHistoryResponseDTO> response =
                orderService.getOrderStatusHistory(6L);

        assertEquals(2, response.size());
        assertEquals(OrderStatus.PENDING, response.get(0).status());
        assertEquals(OrderStatus.CONFIRMED, response.get(1).status());
    }

    @Test
    void getOrderStatusHistory_ShouldThrowException_WhenHistoryIsEmpty() {

        when(orderStatusHistoryRepository
                .findAllByOrderIdOrderByChangedAtAsc(99L))
                .thenReturn(List.of());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.getOrderStatusHistory(99L)
        );

        assertEquals("Order status history not found", exception.getMessage());
    }

    // --------------------------------------------------
    // GET ALL ORDERS
    // --------------------------------------------------

    @Test
    void getAllOrders_ShouldReturnAllOrders() {

        Order order1 = createOrder(1L, OrderStatus.PENDING);
        Order order2 = createOrder(2L, OrderStatus.CONFIRMED);

        Pageable pageable = PageRequest.of(0, 10);

        Page<Order> orderPage = new PageImpl<>(
                List.of(order2, order1),
                pageable,
                2
        );

        when(orderRepository.findAll(pageable))
                .thenReturn(orderPage);

        Page<OrderResponseDTO> response =
                orderService.getAllOrders(pageable);

        assertEquals(2, response.getContent().size());
        assertEquals(2L, response.getContent().get(0).orderId());
        assertEquals(1L, response.getContent().get(1).orderId());
        assertEquals(2, response.getTotalElements());

        verify(orderRepository).findAll(pageable);
    }

    @Test
    void getAllOrders_ShouldReturnEmptyPage_WhenNoOrdersExist() {

        Pageable pageable = PageRequest.of(0, 10);

        Page<Order> emptyPage = new PageImpl<>(
                List.of(),
                pageable,
                0
        );

        when(orderRepository.findAll(pageable))
                .thenReturn(emptyPage);

        Page<OrderResponseDTO> response =
                orderService.getAllOrders(pageable);

        assertTrue(response.getContent().isEmpty());
        assertEquals(0, response.getTotalElements());
    }

    @Test
    void updateOrderStatus_shouldRejectInvalidTransitionFromProcessing() {
        Order order = createOrder(1L, OrderStatus.PROCESSING);

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.updateOrderStatus(1L, OrderStatus.PENDING)
        );
    }

    @Test
    void updateOrderStatus_shouldRejectInvalidTransitionFromShipped() {
        Order order = createOrder(1L, OrderStatus.SHIPPED);

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.updateOrderStatus(1L, OrderStatus.PENDING)
        );
    }
}
