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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PaymentService
{
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public PaymentService(PaymentRepository paymentRepository,
                          OrderRepository orderRepository)
    {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    public PaymentResponseDTO processPayment(PaymentRequestDTO request)
    {

        if (!"UPI".equalsIgnoreCase(request.paymentMethod())
                && !"CARD".equalsIgnoreCase(request.paymentMethod())
                && !"FAIL".equalsIgnoreCase(request.paymentMethod())) {
            throw new IllegalArgumentException("Invalid payment method");
        }

        Order order = orderRepository.findById(request.orderId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found"));

        List<Payment> previousPayments =
                paymentRepository.findAllByOrderIdOrderByCreatedAtDesc(order.getId());

        if (!previousPayments.isEmpty()
                && previousPayments.get(0).getStatus() != PaymentStatus.FAILED) {

            throw new IllegalArgumentException(
                    "Payment cannot be retried for this order");
        }

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending orders can be paid");
        }

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentMethod(request.paymentMethod());

        // Simulate successful payment
        if ("FAIL".equalsIgnoreCase(request.paymentMethod())) {
            payment.setStatus(PaymentStatus.FAILED);
        } else {
            payment.setStatus(PaymentStatus.SUCCESS);
        }

        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            order.setStatus(OrderStatus.CONFIRMED);
        }

        Payment savedPayment = paymentRepository.save(payment);
        orderRepository.save(order);

        return convertToDTO(savedPayment);
    }

    private PaymentResponseDTO convertToDTO(Payment payment) {

        return new PaymentResponseDTO(
                payment.getId(),
                payment.getOrder().getId(),
                payment.getAmount(),
                payment.getStatus(),
                payment.getPaymentMethod(),
                payment.getCreatedAt()
        );
    }

    public PaymentResponseDTO getPaymentByOrderId(Long orderId) {

        List<Payment> payments =
                paymentRepository.findAllByOrderIdOrderByCreatedAtDesc(orderId);

        if (payments.isEmpty()) {
            throw new ResourceNotFoundException("Payment not found");
        }

        return convertToDTO(payments.get(0));
    }

    public List<PaymentResponseDTO> getPaymentHistory(Long orderId) {

        List<Payment> payments =
                paymentRepository.findAllByOrderIdOrderByCreatedAtDesc(orderId);

        if (payments.isEmpty()) {
            throw new ResourceNotFoundException("Payment history not found");
        }

        return payments.stream()
                .map(this::convertToDTO)
                .toList();
    }
}
