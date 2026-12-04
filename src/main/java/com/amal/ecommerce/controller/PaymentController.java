package com.amal.ecommerce.controller;

import com.amal.ecommerce.dto.PaymentRequestDTO;
import com.amal.ecommerce.dto.PaymentResponseDTO;
import com.amal.ecommerce.service.OrderService;
import com.amal.ecommerce.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController
{
    private final PaymentService paymentService;
    private final OrderService orderService;

    public PaymentController(PaymentService paymentService,
                             OrderService orderService) {
        this.paymentService = paymentService;
        this.orderService = orderService;
    }

    @PostMapping("/process")
    public ResponseEntity<PaymentResponseDTO> processPayment(
            @Valid @RequestBody PaymentRequestDTO request,
            Principal principal) {

        Long userId = orderService.getUserIdByEmail(principal.getName());

        // Verify that the order belongs to the logged-in user
        orderService.getOrderById(request.orderId(), userId);

        PaymentResponseDTO response = paymentService.processPayment(request);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<PaymentResponseDTO> getPaymentByOrderId(
            @PathVariable Long orderId,
            Principal principal) {

        Long userId = orderService.getUserIdByEmail(principal.getName());

        // Verify order ownership
        orderService.getOrderById(orderId, userId);

        PaymentResponseDTO response =
                paymentService.getPaymentByOrderId(orderId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/order/{orderId}/history")
    public ResponseEntity<List<PaymentResponseDTO>> getPaymentHistory(
            @PathVariable Long orderId,
            Principal principal) {

        Long userId = orderService.getUserIdByEmail(principal.getName());

        orderService.getOrderById(orderId, userId);

        List<PaymentResponseDTO> history =
                paymentService.getPaymentHistory(orderId);

        return ResponseEntity.ok(history);
    }

}
