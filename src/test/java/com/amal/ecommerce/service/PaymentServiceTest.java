package com.amal.ecommerce.service;

import com.amal.ecommerce.dto.PaymentRequestDTO;
import com.amal.ecommerce.dto.PaymentResponseDTO;
import com.amal.ecommerce.entity.Order;
import com.amal.ecommerce.entity.OrderStatus;
import com.amal.ecommerce.entity.Payment;
import com.amal.ecommerce.entity.PaymentStatus;
import com.amal.ecommerce.exception.ResourceNotFoundException;
import com.amal.ecommerce.repository.OrderRepository;
import com.amal.ecommerce.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceTest
{

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private PaymentService paymentService;

    @Test
    void processPayment_ShouldReturnSuccess_WhenPaymentIsSuccessful() {

        // Arrange
        Order order = new Order();
        order.setId(1L);
        order.setTotalAmount(new BigDecimal("5000.00"));
        order.setStatus(OrderStatus.PENDING);

        PaymentRequestDTO request =
                new PaymentRequestDTO(1L, "UPI");

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(paymentRepository.findAllByOrderIdOrderByCreatedAtDesc(anyLong()))
                .thenReturn(List.of());

        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        PaymentResponseDTO response =
                paymentService.processPayment(request);

        // Assert
        assertEquals(PaymentStatus.SUCCESS, response.status());
        assertEquals(new BigDecimal("5000.00"), response.amount());
        assertEquals("UPI", response.paymentMethod());
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());

        verify(paymentRepository).save(any(Payment.class));
        verify(orderRepository).save(order);
    }

    @Test
    void processPayment_ShouldReturnFailed_WhenPaymentFails() {

        // Arrange
        Order order = new Order();
        order.setId(2L);
        order.setTotalAmount(new BigDecimal("3000.00"));
        order.setStatus(OrderStatus.PENDING);

        PaymentRequestDTO request =
                new PaymentRequestDTO(2L, "FAIL");

        when(orderRepository.findById(2L))
                .thenReturn(Optional.of(order));

        when(paymentRepository.findAllByOrderIdOrderByCreatedAtDesc(anyLong()))
                .thenReturn(List.of());

        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        PaymentResponseDTO response =
                paymentService.processPayment(request);

        // Assert
        assertEquals(PaymentStatus.FAILED, response.status());
        assertEquals(OrderStatus.PENDING, order.getStatus());

        verify(paymentRepository).save(any(Payment.class));
        verify(orderRepository).save(order);
    }

    @Test
    void processPayment_ShouldThrowException_WhenPaymentAlreadyExists() {

        Order order = new Order();
        order.setId(3L);
        order.setTotalAmount(new BigDecimal("2000.00"));
        order.setStatus(OrderStatus.PENDING);

        PaymentRequestDTO request =
                new PaymentRequestDTO(3L, "UPI");

        Payment existingPayment = new Payment();
        existingPayment.setStatus(PaymentStatus.SUCCESS);

        when(orderRepository.findById(3L))
                .thenReturn(Optional.of(order));

        when(paymentRepository.findAllByOrderIdOrderByCreatedAtDesc(3L))
                .thenReturn(List.of(existingPayment));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.processPayment(request)
        );

        assertEquals(
                "Payment cannot be retried for this order",
                exception.getMessage()
        );

        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void processPayment_ShouldThrowException_WhenPaymentMethodIsInvalid() {

        // Arrange
        PaymentRequestDTO request =
                new PaymentRequestDTO(4L, "CASH");

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.processPayment(request)
        );

        assertEquals("Invalid payment method", exception.getMessage());

        verify(orderRepository, never()).findById(anyLong());
        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void processPayment_ShouldThrowException_WhenOrderIsNotPending() {

        // Arrange
        Order order = new Order();
        order.setId(5L);
        order.setTotalAmount(new BigDecimal("4000.00"));
        order.setStatus(OrderStatus.SHIPPED);

        PaymentRequestDTO request =
                new PaymentRequestDTO(5L, "UPI");

        when(orderRepository.findById(5L))
                .thenReturn(Optional.of(order));

        when(paymentRepository.findAllByOrderIdOrderByCreatedAtDesc(anyLong()))
                .thenReturn(List.of());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.processPayment(request)
        );

        assertEquals(
                "Only pending orders can be paid",
                exception.getMessage()
        );

        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void processPayment_ShouldReturnSuccess_WhenRetryingFailedPayment() {

        Order order = new Order();
        order.setId(6L);
        order.setTotalAmount(new BigDecimal("6000.00"));
        order.setStatus(OrderStatus.PENDING);

        Payment failedPayment = new Payment();
        failedPayment.setStatus(PaymentStatus.FAILED);

        PaymentRequestDTO request =
                new PaymentRequestDTO(6L, "UPI");

        when(orderRepository.findById(6L))
                .thenReturn(Optional.of(order));

        when(paymentRepository.findAllByOrderIdOrderByCreatedAtDesc(6L))
                .thenReturn(List.of(failedPayment));

        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PaymentResponseDTO response =
                paymentService.processPayment(request);

        assertEquals(PaymentStatus.SUCCESS, response.status());
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
        assertEquals(new BigDecimal("6000.00"), response.amount());

        verify(paymentRepository, times(1)).save(any(Payment.class));
        verify(orderRepository, times(1)).save(order);
    }

    @Test
    void getPaymentHistory_ShouldReturnAllPayments() {

        Payment failedPayment = new Payment();
        failedPayment.setId(4L);
        failedPayment.setStatus(PaymentStatus.FAILED);

        Payment successfulPayment = new Payment();
        successfulPayment.setId(6L);
        successfulPayment.setStatus(PaymentStatus.SUCCESS);

        Order order = new Order();
        order.setId(5L);

        failedPayment.setOrder(order);
        successfulPayment.setOrder(order);

        when(paymentRepository
                .findAllByOrderIdOrderByCreatedAtDesc(5L))
                .thenReturn(List.of(successfulPayment, failedPayment));

        List<PaymentResponseDTO> result =
                paymentService.getPaymentHistory(5L);

        assertEquals(2, result.size());
        assertEquals(6L, result.get(0).paymentId());
        assertEquals(4L, result.get(1).paymentId());
        assertEquals(PaymentStatus.SUCCESS, result.get(0).status());
        assertEquals(PaymentStatus.FAILED, result.get(1).status());
    }

    @Test
    void getPaymentHistory_ShouldThrowException_WhenNoPaymentsExist() {

        when(paymentRepository
                .findAllByOrderIdOrderByCreatedAtDesc(5L))
                .thenReturn(List.of());

        assertThrows(ResourceNotFoundException.class,
                () -> paymentService.getPaymentHistory(5L));
    }

    @Test
    void processPayment_ShouldReturnSuccess_WhenPaymentMethodIsCard() {

        Order order = new Order();
        order.setId(7L);
        order.setTotalAmount(new BigDecimal("7000.00"));
        order.setStatus(OrderStatus.PENDING);

        PaymentRequestDTO request =
                new PaymentRequestDTO(7L, "CARD");

        when(orderRepository.findById(7L))
                .thenReturn(Optional.of(order));

        when(paymentRepository.findAllByOrderIdOrderByCreatedAtDesc(7L))
                .thenReturn(List.of());

        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PaymentResponseDTO response =
                paymentService.processPayment(request);

        assertEquals(PaymentStatus.SUCCESS, response.status());
        assertEquals("CARD", response.paymentMethod());
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());

        verify(paymentRepository).save(any(Payment.class));
        verify(orderRepository).save(order);
    }

    @Test
    void processPayment_ShouldThrowException_WhenOrderDoesNotExist() {

        PaymentRequestDTO request =
                new PaymentRequestDTO(8L, "UPI");

        when(orderRepository.findById(8L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> paymentService.processPayment(request)
        );

        verify(paymentRepository, never())
                .save(any(Payment.class));
    }

    @Test
    void getPaymentByOrderId_ShouldReturnLatestPayment() {

        Order order = new Order();
        order.setId(9L);

        order.setTotalAmount(new BigDecimal("9000.00"));

        Payment payment = new Payment();
        payment.setId(10L);
        payment.setOrder(order);
        payment.setAmount(new BigDecimal("9000.00"));
        payment.setPaymentMethod("UPI");
        payment.setStatus(PaymentStatus.SUCCESS);

        when(paymentRepository.findAllByOrderIdOrderByCreatedAtDesc(9L))
                .thenReturn(List.of(payment));

        PaymentResponseDTO response =
                paymentService.getPaymentByOrderId(9L);

        assertNotNull(response);
        assertEquals(10L, response.paymentId());
        assertEquals(9L, response.orderId());
        assertEquals(PaymentStatus.SUCCESS, response.status());
        assertEquals("UPI", response.paymentMethod());
    }

    @Test
    void getPaymentByOrderId_ShouldThrowException_WhenNoPaymentsExist() {

        when(paymentRepository.findAllByOrderIdOrderByCreatedAtDesc(9L))
                .thenReturn(List.of());

        assertThrows(
                ResourceNotFoundException.class,
                () -> paymentService.getPaymentByOrderId(9L)
        );
    }
}
